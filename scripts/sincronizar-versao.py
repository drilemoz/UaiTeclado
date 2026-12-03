#!/usr/bin/env python3
"""Prepare explicit release metadata together; do not run during CI or rewrite history."""
import argparse
from pathlib import Path
import re
import runpy
import tempfile

ROOT = Path(__file__).resolve().parents[1]
validate = runpy.run_path(str(Path(__file__).with_name('verificar-versao.py')))['validate']
NOTES = 'app/src/main/assets/alsistemas/release-notes.txt'
GRADLE = 'app/build.gradle.kts'
DOCS = ('README.md', 'CHANGELOG.md', 'CONTINUIDADE.md')


def synchronize(root: Path, version: str, code: int, title: str, body: str) -> None:
    """Validate a complete candidate before writing any release metadata."""
    current = validate(root)
    old_code = int(re.search(r'^versionCode=(\d+)$', (root / 'version.properties').read_text(), re.M)[1])
    if code <= old_code or version == current:
        raise ValueError('Incremente versionName e versionCode para a nova entrega')
    if not title.strip() or '\n' in title or '\r' in title or not body.strip():
        raise ValueError('Informe título e notas da nova entrega')
    if body.splitlines()[0].strip() == version:
        raise ValueError('Forneça apenas o corpo das notas, sem a linha de versão')
    body = body.strip()
    updates = {'version.properties': f'versionName={version}\nversionCode={code}\n',
               NOTES: f'{version}\n\n{body}\n'}
    gradle = (root / GRADLE).read_text(encoding='utf-8')
    for key, value in (('versionCode', str(code)), ('versionName', f'"{version}"')):
        gradle, count = re.subn(r'(?m)^([ \t]*' + key + r'[ \t]*=(?!=)[ \t]*).+$', lambda m: m[1] + value, gradle)
        if count != 1:
            raise ValueError(f'Gradle: declaração única esperada para {key}')
    updates[GRADLE] = gradle
    section = f'## {version} — {title.strip()}\n\n{body}\n\n'
    for name in DOCS:
        old = (root / name).read_text(encoding='utf-8')
        if name == 'README.md':
            updates[name] = f'# Uai Teclado — {version}\n\n' + section + old.split('\n', 1)[1].lstrip('\n')
        else:
            updates[name] = section + old
    with tempfile.TemporaryDirectory() as folder:
        candidate = Path(folder)
        for name, content in updates.items():
            path = candidate / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(content, encoding='utf-8')
        validate(candidate)
    for name, content in updates.items():
        (root / name).write_text(content, encoding='utf-8')
    validate(root)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('version')
    parser.add_argument('code', type=int)
    parser.add_argument('--titulo', required=True)
    parser.add_argument('--notas', required=True, type=Path, help='Arquivo UTF-8 com o corpo das novas notas')
    args = parser.parse_args()
    synchronize(ROOT, args.version, args.code, args.titulo, args.notas.read_text(encoding='utf-8'))
    print('Versão sincronizada: ' + args.version)
