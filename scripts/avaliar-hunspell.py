#!/usr/bin/env python3
"""Avaliação offline opcional; não integra Hunspell ao APK nem altera assets."""
import argparse
import ctypes as C
import ctypes.util
import hashlib
import json
from pathlib import Path
import resource
import statistics
import time

ROOT = Path(__file__).resolve().parents[1]
CASES = ROOT / 'benchmarks' / 'hunspell-ptbr.tsv'


class Hunspell:
    def __init__(self, prefix, library=None):
        self.paths = [Path(str(prefix) + ext) for ext in ('.aff', '.dic')]
        if not all(p.is_file() for p in self.paths):
            raise ValueError('Informe o prefixo do dicionário local (.aff e .dic).')
        self.lib = C.CDLL(library or ctypes.util.find_library('hunspell-1.7') or ctypes.util.find_library('hunspell') or 'libhunspell-1.7.so.0')
        self.lib.Hunspell_create.argtypes = [C.c_char_p, C.c_char_p]
        self.lib.Hunspell_create.restype = C.c_void_p
        self.lib.Hunspell_destroy.argtypes = [C.c_void_p]
        self.lib.Hunspell_destroy.restype = None
        self.lib.Hunspell_get_dic_encoding.argtypes = [C.c_void_p]
        self.lib.Hunspell_get_dic_encoding.restype = C.c_char_p
        self.lib.Hunspell_spell.argtypes = [C.c_void_p, C.c_char_p]
        self.lib.Hunspell_spell.restype = C.c_int
        self.lib.Hunspell_suggest.argtypes = [C.c_void_p, C.POINTER(C.POINTER(C.c_char_p)), C.c_char_p]
        self.lib.Hunspell_suggest.restype = C.c_int
        self.lib.Hunspell_free_list.argtypes = [C.c_void_p, C.POINTER(C.POINTER(C.c_char_p)), C.c_int]
        self.lib.Hunspell_free_list.restype = None
        import os
        self.handle = self.lib.Hunspell_create(*(os.fsencode(p) for p in self.paths))
        if not self.handle:
            raise ValueError('Hunspell não abriu o dicionário.')
        try:
            self.encoding = self.lib.Hunspell_get_dic_encoding(self.handle).decode('ascii')
            if self.encoding.upper().replace('-', '') != 'UTF8':
                raise ValueError('Avaliação exige dicionário UTF-8.')
        except Exception:
            self.close()
            raise

    def spell(self, word):
        return bool(self.lib.Hunspell_spell(self.handle, word.encode('utf-8')))

    def suggest(self, word):
        out = C.POINTER(C.c_char_p)()
        count = self.lib.Hunspell_suggest(self.handle, C.byref(out), word.encode('utf-8'))
        if count < 0:
            raise ValueError('Erro na consulta Hunspell.')
        try:
            return [out[i].decode('utf-8') for i in range(count)]
        finally:
            if out:
                self.lib.Hunspell_free_list(self.handle, C.byref(out), count)

    def close(self):
        if self.handle:
            self.lib.Hunspell_destroy(self.handle)
            self.handle = None


def load_cases(path):
    rows = []
    seen = set()
    for line in path.read_text(encoding='utf-8').splitlines():
        if not line or line.startswith('#'):
            continue
        kind, word, expected = line.split('\t')
        if kind not in ('erro', 'valida', 'protegida') or not word.isalpha() or not expected.isalpha() or (kind != 'erro' and word != expected) or (kind == 'erro' and word == expected) or word in seen:
            raise ValueError(f'Caso inválido ou duplicado: {line}')
        seen.add(word)
        rows.append((kind, word, expected))
    if {kind for kind, _, _ in rows} != {'erro', 'valida', 'protegida'}:
        raise ValueError('Inclua casos das três categorias.')
    return rows


def timing(values):
    ordered = sorted(values)
    if not ordered:
        return None
    return {'amostras': len(values), 'mediana_ms': round(statistics.median(values), 4),
            'p95_ms': round(ordered[(95 * len(ordered) + 99) // 100 - 1], 4), 'max_ms': round(ordered[-1], 4)}


def evaluate(engine, cases, repeats=3):
    if not 1 <= repeats <= 20:
        raise ValueError('Repetições: 1 a 20.')
    if not engine.spell('casa') or engine.spell('zzzxqqqzzzxqqqzzz'):
        raise ValueError('Controles do dicionário falharam.')
    results, spell_times, suggest_times = [], [], []
    for kind, word, expected in cases:
        for _ in range(repeats):
            start = time.perf_counter_ns()
            accepted = engine.spell(word)
            spell_times.append((time.perf_counter_ns() - start) / 1e6)
            if kind == 'erro':
                start = time.perf_counter_ns()
                suggestions = engine.suggest(word)
                suggest_times.append((time.perf_counter_ns() - start) / 1e6)
        if kind != 'erro':
            suggestions = []
        rank = suggestions.index(expected) + 1 if expected in suggestions else None
        results.append({'tipo': kind, 'entrada': word, 'esperado': expected, 'aceita': accepted, 'posicao': rank, 'sugestoes': suggestions[:5]})
    errors = [r for r in results if r['tipo'] == 'erro']
    valid = [r for r in results if r['tipo'] == 'valida']
    protected = [r for r in results if r['tipo'] == 'protegida']
    return {'erros': len(errors), 'erros_aceitos': sum(r['aceita'] for r in errors),
            'top1': sum(r['posicao'] == 1 for r in errors), 'top3': sum(r['posicao'] in (1, 2, 3) for r in errors),
            'validas': len(valid), 'validas_rejeitadas': sum(not r['aceita'] for r in valid),
            'protegidas': len(protected), 'protegidas_rejeitadas': sum(not r['aceita'] for r in protected),
            'consulta': timing(spell_times), 'sugestao': timing(suggest_times), 'casos': results}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--vero', type=Path, required=True, help='Prefixo local .aff/.dic; nenhuma fonte baixada automaticamente')
    p.add_argument('--library', help='Caminho da biblioteca nativa Hunspell')
    p.add_argument('--cases', type=Path, default=CASES)
    p.add_argument('--repeats', type=int, default=3)
    args = p.parse_args()
    try:
        cases = load_cases(args.cases)
        before = resource.getrusage(resource.RUSAGE_SELF).ru_maxrss
        start = time.perf_counter_ns()
        engine = Hunspell(args.vero, args.library)
        load_ms = (time.perf_counter_ns() - start) / 1e6
        try:
            report = evaluate(engine, cases, args.repeats)
            report.update({'fonte': str(args.vero), 'biblioteca': str(engine.lib._name), 'carga_ms': round(load_ms, 3),
                'rss_pico_antes': before, 'rss_pico_depois': resource.getrusage(resource.RUSAGE_SELF).ru_maxrss,
                'rss_unidade': 'KiB no Linux; bytes no macOS', 'sha256': {p.name: hashlib.sha256(p.read_bytes()).hexdigest() for p in engine.paths}})
        finally:
            engine.close()
    except (OSError, ValueError, AttributeError) as e:
        p.exit(1, f'Avaliação não concluída: {e}\n')
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
