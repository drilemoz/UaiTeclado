import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('verificar', Path(__file__).with_name('verificar-versao.py'))
module = importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)

class ReleaseMetadataTest(unittest.TestCase):
    def test_current_release(self):
        self.assertTrue(module.validate(Path(__file__).resolve().parents[1]))

    def test_mismatch_fails(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            (root / 'version.properties').write_text('versionName=0.1.0-beta.36\nversionCode=94\n')
            notes = root / 'app/src/main/assets/alsistemas/release-notes.txt'
            notes.parent.mkdir(parents=True)
            notes.write_text('0.1.0-beta.33\n')
            with self.assertRaisesRegex(ValueError, 'Notas de versão divergentes'):
                module.validate(root)
            notes.write_text('0.1.0-beta.36\n')
            self.assertEqual('0.1.0-beta.36', module.validate(root))
            notes.write_text('0.1.0-beta.36\n' + 'x' * 120001)
            with self.assertRaisesRegex(ValueError, 'muito longas'):
                module.validate(root)

if __name__ == '__main__':
    unittest.main()
