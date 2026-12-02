#!/usr/bin/env python3
"""Check AGP output metadata and package all standalone APKs for GitHub release."""
import json
import pathlib
import shutil
import zipfile
import re

ROOT = pathlib.Path(__file__).resolve().parents[1]
ABIS = {'armeabi-v7a', 'arm64-v8a', 'x86', 'x86_64'}


def valid_version(version):
    return re.fullmatch(r'[0-9]{1,4}\.[0-9]{1,4}\.[0-9]{1,4}(?:-(?:alpha|beta)\.[0-9]{1,6})?', version) is not None


def prepare(outputs, destination, version, code, lexicon):
    if not valid_version(version) or type(code) is not int or not 1 <= code <= 2_100_000_000:
        raise ValueError('Versão ou versionCode inválido')
    metadata = json.loads((outputs / 'output-metadata.json').read_text(encoding='utf-8'))
    if metadata.get('applicationId') != 'com.alsistemas.uaiteclado':
        raise ValueError('Identidade do aplicativo inesperada')
    found = {}
    for element in metadata['elements']:
        filters = element['filters']
        if not filters:
            abi = 'universal'
        elif len(filters) == 1 and filters[0]['filterType'] == 'ABI' and filters[0]['value'] in ABIS:
            abi = filters[0]['value']
        else:
            raise ValueError(f'Filtro inesperado: {filters}')
        if abi in found or element['versionCode'] != code or element['versionName'] != version:
            raise ValueError(f'Variante duplicada ou versão divergente: {abi}')
        file = outputs / element['outputFile']
        if file.parent != outputs or not file.is_file() or file.suffix != '.apk':
            raise ValueError(f'APK ausente ou inválido: {file}')
        with zipfile.ZipFile(file) as apk:
            if apk.read('assets/lexicon/pt_br.tsv') != lexicon:
                raise ValueError(f'Dicionário divergente: {abi}')
            libs = {n.split('/')[1] for n in apk.namelist() if n.startswith('lib/') and n.endswith('.so')}
            if not libs <= (ABIS if abi == 'universal' else {abi}):
                raise ValueError(f'Bibliotecas incompatíveis: {abi}: {libs}')
            print(f'{abi}: bibliotecas nativas={sorted(libs)}')
        found[abi] = file
    if set(found) != ABIS | {'universal'}:
        raise ValueError(f'Variantes ausentes: {(ABIS | {"universal"}) - set(found)}')
    destination.mkdir(parents=True, exist_ok=True)
    for abi, file in sorted(found.items()):
        # Universal variant uses the singular prefix without ABI suffix.
        name = f'UaiTeclado-v{version}' + ('' if abi == 'universal' else f'-{abi}') + '.apk'
        shutil.copyfile(file, destination / name)
    return found


if __name__ == '__main__':
    props = dict(line.split('=', 1) for line in (ROOT / 'version.properties').read_text().splitlines() if '=' in line)
    version = props['versionName']
    prepare(ROOT / 'app/build/outputs/apk/release', ROOT / 'release', version, int(props['versionCode']),
            (ROOT / 'app/src/main/assets/lexicon/pt_br.tsv').read_bytes())
