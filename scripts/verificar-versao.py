#!/usr/bin/env python3
"""Fail before Android compilation if release metadata is inconsistent."""
from pathlib import Path
import re


def validate(root: Path) -> str:
    props = dict(line.split('=', 1) for line in (root / 'version.properties').read_text(encoding='utf-8').splitlines() if '=' in line)
    version = props.get('versionName', '')
    if not re.fullmatch(r'[0-9]{1,4}\.[0-9]{1,4}\.[0-9]{1,4}(-(alpha|beta)\.[0-9]{1,6})?', version):
        raise ValueError('versionName inválido')
    if not re.fullmatch(r'[1-9][0-9]*', props.get('versionCode', '')):
        raise ValueError('versionCode inválido')
    notes = (root / 'app/src/main/assets/alsistemas/release-notes.txt').read_text(encoding='utf-8')
    if not notes.splitlines() or notes.splitlines()[0].strip() != version:
        raise ValueError('Notas de versão divergentes: atualize release-notes.txt para ' + version)
    if len(notes.encode('utf-8')) > 120000:
        raise ValueError('Notas de versão muito longas')
    return version


if __name__ == '__main__':
    print('Versão validada: ' + validate(Path(__file__).resolve().parents[1]))
