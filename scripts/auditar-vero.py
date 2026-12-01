#!/usr/bin/env python3
"""Compare the pinned public frequency corpus against a local VERO dictionary.

Diagnostic only: does not modify the APK asset or install/download anything.
"""
import argparse
import hashlib
import importlib.util
import json
from pathlib import Path
import subprocess


def load_frequency(source):
    spec = importlib.util.spec_from_file_location('frequency', Path(__file__).with_name('preparar-dicionario.py'))
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    raw = source.read_bytes()
    digest = hashlib.sha1(f'blob {len(raw)}\0'.encode() + raw).hexdigest()
    if digest != module.BLOB:
        raise ValueError('Arquivo FrequencyWords não corresponde à revisão fixada.')
    return module.prepare(raw)


def audit(entries, dictionary, executable='hunspell'):
    dictionary = dictionary.resolve()
    paths = [Path(str(dictionary) + ext) for ext in ('.aff', '.dic')]
    if not all(p.is_file() for p in paths):
        raise ValueError('Informe o prefixo local pt_BR, com os arquivos .aff e .dic.')
    words = {word for word, _ in entries}
    # -w checks one complete word per line; exclude the machine's personal dictionary.
    # Known/unknown controls prevent treating an empty or broken response as success.
    control = 'zzzxqqqzzzxqqqzzz'
    if control in words:
        raise ValueError('Controle de auditoria presente no corpus.')
    data = '\n'.join(sorted(words | {control, 'casa'})) + '\n'
    result = subprocess.run([executable, '-d', str(dictionary), '-i', 'UTF-8',
                             '--no-default-personal', '-w'], input=data,
                            encoding='utf-8', capture_output=True, check=True, timeout=120)
    rejected = set(result.stdout.splitlines())
    if control not in rejected or 'casa' in rejected or not rejected <= words | {control, 'casa'}:
        raise ValueError('Resposta inesperada do Hunspell; verifique a versão e o dicionário.')
    rejected.remove(control)
    return {'words': len(words), 'accepted': len(words - rejected), 'rejected': len(rejected),
            'dictionary_sha256': {p.name: hashlib.sha256(p.read_bytes()).hexdigest() for p in paths},
            'frequent_rejected': [word for word, _ in entries if word in rejected][:50]}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--frequency', required=True, type=Path, help='Arquivo original FrequencyWords fixado')
    parser.add_argument('--vero', required=True, type=Path, help='Prefixo local pt_BR (sem extensão)')
    parser.add_argument('--hunspell', default='hunspell', help='Executável Hunspell local')
    args = parser.parse_args()
    try:
        report = audit(load_frequency(args.frequency), args.vero, args.hunspell)
    except (OSError, ValueError, subprocess.SubprocessError) as exc:
        parser.exit(1, f'Auditoria não concluída: {exc}\n')
    print(json.dumps(report, ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
