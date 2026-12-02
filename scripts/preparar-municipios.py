#!/usr/bin/env python3
"""Build the offline municipality name asset from the official IBGE API."""
import argparse
import json
import pathlib
import time
import unicodedata
import urllib.request

URL = 'https://servicodados.ibge.gov.br/api/v1/localidades/municipios'
OUTPUT = pathlib.Path(__file__).resolve().parents[1] / 'app/src/main/assets/lexicon/municipios.txt'
UFS = {11,12,13,14,15,16,17,21,22,23,24,25,26,27,28,29,31,32,33,35,41,42,43,50,51,52,53}


def prepare(rows):
    if not isinstance(rows, list) or not 5500 <= len(rows) <= 6000:
        raise ValueError('Quantidade inesperada de municípios IBGE')
    ids, names, states = set(), set(), set()
    for row in rows:
        code = str(row['id'])
        name = unicodedata.normalize('NFC', row['nome'].strip())
        if len(code) != 7 or not code.isascii() or not code.isdigit() or code in ids:
            raise ValueError('Código IBGE inválido ou duplicado')
        if not 2 <= len(name) <= 80 or not all(c.isalpha() or c in " -'’" for c in name):
            raise ValueError(f'Nome inválido: {name!r}')
        ids.add(code); states.add(int(code[:2])); names.add(name)
    if states != UFS or not {'Uberlândia', 'Uberaba', 'Iguatama'} <= names or len(names) < 5000:
        raise ValueError('Base IBGE incompleta')
    return sorted(names)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=pathlib.Path, help='JSON local da API IBGE')
    args = parser.parse_args()
    if args.source:
        raw = args.source.read_bytes()
    else:
        for attempt in range(3):
            try:
                with urllib.request.urlopen(URL, timeout=45) as response:
                    raw = response.read(12_000_001)
                break
            except OSError as exc:
                if attempt == 2:
                    raise SystemExit(f'IBGE indisponível; base nacional não gerada: {exc}') from None
                time.sleep(2 ** attempt)
    if len(raw) > 12_000_000:
        raise SystemExit('Resposta IBGE excede limite de tamanho')
    names = prepare(json.loads(raw))
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    tmp = OUTPUT.with_suffix('.tmp')
    tmp.write_text('\n'.join(names) + '\n', encoding='utf-8')
    tmp.replace(OUTPUT)
    print(f'IBGE: {len(names)} nomes distintos de municípios incorporados')


if __name__ == '__main__':
    main()
