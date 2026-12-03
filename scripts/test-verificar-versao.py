import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('verificar', Path(__file__).with_name('verificar-versao.py'))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)
ROOT = Path(__file__).resolve().parents[1]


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
        self.gradle.write_text(self.gradle.read_text().replace('releaseVersion.getProperty("versionCode").toInt()', '93').replace('releaseVersion.getProperty("versionName")', '"0.1.0-beta.35"'))
        with self.assertRaisesRegex(ValueError, 'Gradle deve ler'):
            module.validate(self.root)

    def test_next_version_needs_no_gradle_edit(self):
        self.props.write_text('versionName=0.1.0-beta.38\nversionCode=96\n')
        self.notes.write_text('0.1.0-beta.38\n')
        self.assertEqual('0.1.0-beta.38', module.validate(self.root))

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
