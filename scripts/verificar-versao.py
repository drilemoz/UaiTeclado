#!/usr/bin/env python3
"""Fail before Android compilation if release metadata or its Gradle wiring is inconsistent."""
from pathlib import Path
import re


def validate(root: Path) -> str:
    props = {}
    for line in (root / 'version.properties').read_text(encoding='utf-8').splitlines():
        if not line.strip() or line.lstrip().startswith('#'):
            continue
        match = re.fullmatch(r'(versionName|versionCode)=([^\s]+)', line)
        if not match or match[1] in props:
            raise ValueError('Propriedade inválida ou duplicada em version.properties')
        props[match[1]] = match[2]
    version = props.get('versionName', '')
    if not re.fullmatch(r'[0-9]{1,4}\.[0-9]{1,4}\.[0-9]{1,4}(-(alpha|beta)\.[0-9]{1,6})?', version):
        raise ValueError('versionName inválido')
    code = props.get('versionCode', '')
    if not re.fullmatch(r'[1-9][0-9]{0,9}', code) or int(code) > 2_100_000_000:
        raise ValueError('versionCode inválido')
    notes = (root / 'app/src/main/assets/alsistemas/release-notes.txt').read_text(encoding='utf-8')
    if not notes.splitlines() or notes.splitlines()[0].strip() != version:
        raise ValueError('Notas de versão divergentes: atualize release-notes.txt para ' + version)
    if len(notes.encode('utf-8')) > 120000:
        raise ValueError('Notas de versão muito longas')
    gradle = (root / 'app/build.gradle.kts').read_text(encoding='utf-8')
    # Regression guard: the former literal values must never be reintroduced.
    loader = 'val releaseVersion = Properties().apply { rootProject.file("version.properties").inputStream().use { load(it) } }'
    if loader not in gradle or any(
        re.findall(r'^\s*' + key + r'\s*=\s*(.+?)\s*$', gradle, re.MULTILINE) != [expression]
        for key, expression in (
            ('versionCode', 'releaseVersion.getProperty("versionCode").toInt()'),
            ('versionName', 'releaseVersion.getProperty("versionName")'),
        )
    ):
        raise ValueError('Gradle deve ler versionCode e versionName diretamente de version.properties')
    # Check the current release, never require rewriting historical sections.
    for name in ('README.md', 'CHANGELOG.md', 'CONTINUIDADE.md'):
        path = root / name
        if not path.is_file():
            raise ValueError(f'Documentação ausente: {name}')
        lines = path.read_text(encoding='utf-8').splitlines()
        if name == 'README.md' and (not lines or lines[0].strip() != f'# Uai Teclado — {version}'):
            raise ValueError(f'Documentação divergente: {name} (título esperado: {version})')
        first_release = next((line for line in lines if re.match(r'^## [0-9]+\.[0-9]+\.[0-9]+', line)), '')
        if not re.match(r'^## ' + re.escape(version) + r'(?:\s|$)', first_release):
            raise ValueError(f'Documentação divergente: {name} (primeira versão esperada: {version})')
    return version


if __name__ == '__main__':
    print('Versão validada: ' + validate(Path(__file__).resolve().parents[1]))
