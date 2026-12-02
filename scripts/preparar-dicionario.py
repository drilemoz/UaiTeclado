#!/usr/bin/env python3
"""Prepare a pinned, offline pt-BR frequency asset; no user data is involved."""
import argparse
import hashlib
import pathlib
import re
import sys
import unicodedata
import urllib.error
import urllib.request

COMMIT = '525f9b560de45753a5ea01069454e72e9aa541c6'
BLOB = '2aa0e7b7d924143a2694a194bf9b9bbe8afe3da2'
URL = f'https://raw.githubusercontent.com/hermitdave/FrequencyWords/{COMMIT}/content/2018/pt_br/pt_br_50k.txt'
ROOT = pathlib.Path(__file__).resolve().parents[1]
OUTPUT = ROOT / 'app/src/main/assets/lexicon/pt_br.tsv'
WORD = re.compile(r'[a-záàâãéêíóôõúüç]{1,32}\Z')


def prepare(raw):
    counts = {}
    for line in raw.decode('utf-8-sig').splitlines():
        parts = line.split()
        if len(parts) != 2:
            continue
        word = unicodedata.normalize('NFC', parts[0].lower())
        if not WORD.fullmatch(word) or not parts[1].isascii() or not parts[1].isdigit():
            continue
        if len(word) == 1 and word not in 'aoée':
            continue
        count = int(parts[1])
        if count > 0:
            counts[word] = max(counts.get(word, 0), count)
    return sorted(counts.items(), key=lambda item: (-item[1], item[0]))


def read_source(source: pathlib.Path | None) -> bytes:
    if source:
        return source.read_bytes()
    try:
        with urllib.request.urlopen(URL, timeout=60) as response:
            return response.read(2_000_001)
    except urllib.error.URLError as exc:
        hint = "Use --source com uma cópia local do arquivo oficial" if not OUTPUT.exists() else "Rerun quando houver rede ou mantenha o arquivo já gerado"
        raise SystemExit(f'Não foi possível baixar o dicionário pt-BR fixado ({exc.reason}). {hint}.') from exc


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=pathlib.Path, help='Use a local copy of the exact upstream file')
    args = parser.parse_args()
    raw = read_source(args.source)
    digest = hashlib.sha1(f'blob {len(raw)}\0'.encode() + raw).hexdigest()
    if digest != BLOB:
        raise SystemExit(f'Dicionário não corresponde à revisão fixada: {digest}')
    entries = prepare(raw)
    if not 30000 <= len(entries) <= 50000:
        raise SystemExit(f'Quantidade inesperada de palavras: {len(entries)}')
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    temporary = OUTPUT.with_suffix('.tmp')
    temporary.write_text(''.join(f'{word}\t{count}\n' for word, count in entries), encoding='utf-8')
    temporary.replace(OUTPUT)
    print(f'Dicionário pt-BR: {len(entries)} palavras em {OUTPUT.relative_to(ROOT)}')


if __name__ == '__main__':
    main()
