import importlib.util
from pathlib import Path
import tempfile
import re
import unittest
import runpy

spec = importlib.util.spec_from_file_location('verificar', Path(__file__).with_name('verificar-versao.py'))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)
ROOT = Path(__file__).resolve().parents[1]
synchronize = runpy.run_path(str(ROOT / 'scripts/sincronizar-versao.py'))['synchronize']


class ReleaseMetadataTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.root = Path(folder.name)
        self.props = self.root / 'version.properties'
        self.props.write_text('versionName=0.1.0-beta.36\nversionCode=94\n')
        self.notes = self.root / 'app/src/main/assets/alsistemas/release-notes.txt'
        self.notes.parent.mkdir(parents=True)
        self.notes.write_text('0.1.0-beta.36\n')
        self.gradle = self.root / 'app/build.gradle.kts'
        self.gradle.write_text((ROOT / 'app/build.gradle.kts').read_text())
        self.sync_gradle("0.1.0-beta.36", 94)
        self.write_docs('0.1.0-beta.36')

    def sync_gradle(self, version, code):
        gradle = self.gradle.read_text()
        gradle = re.sub(r'(?m)^(\s*versionCode\s*=(?!=)\s*).+$', lambda m: m[1] + str(code), gradle)
        gradle = re.sub(r'(?m)^(\s*versionName\s*=(?!=)\s*).+$', lambda m: m[1] + '"' + version + '"', gradle)
        self.gradle.write_text(gradle)

    def write_docs(self, version):
        heading = f'## {version} — Entrega atual\n\n## 0.1.0-beta.35 — Histórico\n'
        (self.root / 'README.md').write_text(f'# Uai Teclado — {version}\n\n' + heading, encoding='utf-8')
        for name in ('CHANGELOG.md', 'CONTINUIDADE.md'):
            (self.root / name).write_text(heading, encoding='utf-8')

    def test_current_release(self):
        self.assertTrue(module.validate(ROOT))

    def test_mismatch_fails(self):
        self.notes.write_text('0.1.0-beta.33\n')
        with self.assertRaisesRegex(ValueError, 'Notas de versão divergentes'):
            module.validate(self.root)
        self.notes.write_text('0.1.0-beta.36\n')
        self.assertEqual('0.1.0-beta.36', module.validate(self.root))
        self.notes.write_text('0.1.0-beta.36\n' + 'x' * 120001)
        with self.assertRaisesRegex(ValueError, 'muito longas'):
            module.validate(self.root)

    def test_release_77_regression(self):
        self.sync_gradle('0.1.0-beta.35', 93)
        with self.assertRaisesRegex(ValueError, 'Gradle divergente'):
            module.validate(self.root)

    def test_next_version_requires_sync(self):
        self.props.write_text('versionName=0.1.0-beta.38\nversionCode=96\n')
        self.notes.write_text('0.1.0-beta.38\n')
        self.write_docs('0.1.0-beta.38')
        with self.assertRaisesRegex(ValueError, 'Gradle divergente'):
            module.validate(self.root)
        self.sync_gradle('0.1.0-beta.38', 96)
        self.assertEqual('0.1.0-beta.38', module.validate(self.root))

    def test_missing_gradle_guard(self):
        self.gradle.write_text(self.gradle.read_text().replace('require(versionCode', 'check(versionCode'))
        with self.assertRaisesRegex(ValueError, 'Gradle deve validar'):
            module.validate(self.root)

    def test_duplicate_gradle_version(self):
        self.gradle.write_text(self.gradle.read_text() + '\nversionCode = 94\n')
        with self.assertRaisesRegex(ValueError, 'Gradle divergente'):
            module.validate(self.root)

    def test_stale_documentation(self):
        for name in ('README.md', 'CHANGELOG.md', 'CONTINUIDADE.md'):
            with self.subTest(name=name):
                path = self.root / name
                path.write_text(path.read_text(encoding='utf-8').replace('0.1.0-beta.36', '0.1.0-beta.360'), encoding='utf-8')
                with self.assertRaisesRegex(ValueError, 'Documentação divergente: ' + name):
                    module.validate(self.root)
                self.write_docs('0.1.0-beta.36')

    def test_missing_documentation(self):
        (self.root / 'CONTINUIDADE.md').unlink()
        with self.assertRaisesRegex(ValueError, 'Documentação ausente: CONTINUIDADE.md'):
            module.validate(self.root)

    def test_current_version_only_in_history_is_not_enough(self):
        path = self.root / 'CHANGELOG.md'
        path.write_text('## 0.1.0-beta.35 — Antiga\n\n## 0.1.0-beta.36 — Atual\n', encoding='utf-8')
        with self.assertRaisesRegex(ValueError, 'Documentação divergente: CHANGELOG.md'):
            module.validate(self.root)

    def test_build_86_regression(self):
        self.props.write_text('versionName=0.1.0-beta.57\nversionCode=115\n')
        self.sync_gradle('0.1.0-beta.57', 115)
        self.write_docs('0.1.0-beta.57')
        self.notes.write_text('0.1.0-beta.56\n')
        with self.assertRaisesRegex(ValueError, 'Notas de versão divergentes.*beta.57'):
            module.validate(self.root)
        self.notes.write_text('0.1.0-beta.57\n')
        self.assertEqual(module.validate(self.root), '0.1.0-beta.57')

    def test_sync_final_release_preserves_history(self):
        synchronize(self.root, '0.1.0', 118, 'Entrega final', '- Ajuste validado.')
        self.assertEqual(module.validate(self.root), '0.1.0')
        self.assertIn('## 0.1.0-beta.36', (self.root / 'CHANGELOG.md').read_text())
        self.assertEqual(self.notes.read_text(), '0.1.0\n\n- Ajuste validado.\n')

    def test_invalid_sync_does_not_change_files(self):
        before = {p: p.read_bytes() for p in self.root.rglob('*') if p.is_file()}
        for version, code in [('0.1.0', 94), ('invalid', 118), ('0.1.0', 2100000001)]:
            with self.subTest(version=version, code=code):
                with self.assertRaises(ValueError):
                    synchronize(self.root, version, code, 'Entrega final', '- Ajuste.')
                self.assertEqual(before, {p: p.read_bytes() for p in before})

    def test_invalid_code(self):
        for value in ('0', '-1', '2100000001', 'abc'):
            with self.subTest(value=value):
                self.props.write_text(f'versionName=0.1.0-beta.36\nversionCode={value}\n')
                with self.assertRaisesRegex(ValueError, 'versionCode inválido'):
                    module.validate(self.root)

    def test_duplicate_property(self):
        self.props.write_text(self.props.read_text() + 'versionCode=95\n')
        with self.assertRaisesRegex(ValueError, 'duplicada'):
            module.validate(self.root)


if __name__ == '__main__':
    unittest.main()
