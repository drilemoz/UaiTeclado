#!/usr/bin/env python3
"""Build the offline municipality name asset from IBGE, with a pinned public mirror as fallback."""
import argparse
import hashlib
import json
import pathlib
import time
import unicodedata
import urllib.request

URL = 'https://servicodados.ibge.gov.br/api/v1/localidades/municipios'
# IBGE sometimes answers 403 to CI runners. MIT-licensed mirror, pinned by commit and hash.
MIRROR = ('https://raw.githubusercontent.com/kelvins/municipios-brasileiros/'
          '503e2f70bbf1b4b7ec0b1f68b09086ccc38fe861/json/municipios.json')
MIRROR_SHA256 = 'b14992cbd4a2a6b383f2165cd9b1a997df5da4d8081017bd2c83582f9996bf64'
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


def download(url, attempts=3):
    request = urllib.request.Request(url, headers={'User-Agent': 'UaiTeclado-build'})
    for attempt in range(attempts):
        try:
            with urllib.request.urlopen(request, timeout=45) as response:
                return response.read(12_000_001)
        except OSError:
            if attempt == attempts - 1:
                raise
            time.sleep(2 ** attempt)


def parse(raw):
    if len(raw) > 12_000_000:
        raise ValueError('Resposta excede limite de tamanho')
    return prepare(json.loads(raw.decode('utf-8-sig')))


def mirror_rows(raw):
    if hashlib.sha256(raw).hexdigest() != MIRROR_SHA256:
        raise ValueError('Cópia reserva não corresponde à revisão fixada')
    # The mirror annotates a former name in parentheses; IBGE names never contain it.
    return [{'id': row['codigo_ibge'], 'nome': row['nome'].split(' (')[0]}
            for row in json.loads(raw.decode('utf-8-sig'))]


def fetch(get=download, fallback=None):
    try:
        return parse(get(URL)), 'IBGE'
    except (OSError, ValueError) as exc:
        print(f'::warning::IBGE indisponível ({exc}); usando a cópia reserva fixada')
    rows = (fallback or mirror_rows)(get(MIRROR))
    return prepare(rows), 'cópia reserva'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=pathlib.Path, help='JSON local da API IBGE')
    args = parser.parse_args()
    try:
        names, origin = (parse(args.source.read_bytes()), 'arquivo local') if args.source else fetch()
    except (OSError, ValueError) as exc:
        raise SystemExit(f'Base nacional não gerada: {exc}') from None
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    tmp = OUTPUT.with_suffix('.tmp')
    tmp.write_text('\n'.join(names) + '\n', encoding='utf-8')
    tmp.replace(OUTPUT)
    print(f'{origin}: {len(names)} nomes distintos de municípios incorporados')


if __name__ == '__main__':
    main()
