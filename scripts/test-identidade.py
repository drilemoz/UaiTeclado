"""Static integration guard for package migration (not a device/build test)."""
import json
from pathlib import Path
import re
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / 'app'
MAIN = APP / 'src/main'
ID = 'alsistemas.uaiteclado'
CORE = 'alsistemas.core'
ANDROID = '{http://schemas.android.com/apk/res/android}'


class IdentityTest(unittest.TestCase):
    def test_gradle_identity(self):
        gradle = (APP / 'build.gradle.kts').read_text()
        for key in ('namespace', 'applicationId'):
            self.assertEqual(re.findall(r'\b' + key + r'\s*=\s*"([^"]+)"', gradle), [ID])

    def test_manifest_and_ime(self):
        manifest = ET.parse(MAIN / 'AndroidManifest.xml').getroot()
        app = manifest.find('application')
        java = MAIN / 'java'
        for tag in ('activity', 'service'):
            for node in app.findall(tag):
                name = node.attrib[ANDROID + 'name']
                fqcn = ID + name if name.startswith('.') else name
                package, cls = fqcn.rsplit('.', 1)
                folder = java / package.replace('.', '/')
                self.assertTrue(any(re.search(r'\bclass\s+' + re.escape(cls) + r'\b', f.read_text()) for f in folder.glob('*.kt')), fqcn)
        self.assertEqual(app.find('provider').attrib[ANDROID + 'authorities'], '${applicationId}.updates')
        ime = ET.parse(MAIN / 'res/xml/input_method.xml').getroot()
        self.assertEqual(ime.attrib[ANDROID + 'settingsActivity'], ID + '.MainActivity')

    def test_kotlin_packages_match_directories(self):
        for source in ('main', 'test'):
            java = APP / 'src' / source / 'java'
            paths = list(java.rglob('*.kt'))
            self.assertTrue(paths)
            for path in paths:
                pkg = '.'.join(path.relative_to(java).parts[:-1])
                self.assertIn(pkg, (ID, CORE))
                self.assertRegex(path.read_text(), r'(?m)^package\s+' + re.escape(pkg) + r'\s*$')
        self.assertRegex((ROOT / 'benchmarks/PersonalFrequencyBenchmark.kt').read_text(), r'(?m)^package alsistemas\.uaiteclado\s*$')

    def test_core_config_and_runtime_identity(self):
        config = json.loads((MAIN / 'assets/alsistemas/config.json').read_text())
        self.assertEqual(set(config['appConfig']), {ID})
        updater = (MAIN / 'java/alsistemas/uaiteclado/UpdateTransfer.kt').read_text()
        self.assertIn('candidate.packageName == context.packageName', updater)
        self.assertIn('${context.packageName}.updates', updater)

    def test_no_obsolete_live_references(self):
        # Historical Markdown records may explicitly mention the former identifiers.
        for base in (APP, ROOT / 'benchmarks', ROOT / '.github', ROOT / 'scripts'):
            for path in base.rglob('*'):
                if path.suffix not in ('.kt', '.kts', '.xml', '.json', '.yml', '.py', '.sh', '.txt', '.properties') or path == Path(__file__).resolve():
                    continue
                text = path.read_text(encoding='utf-8')
                self.assertNotRegex(text, r'com\.alsistemas\.(?:uaiteclado|core)|com/alsistemas/(?:uaiteclado|core)', str(path))


if __name__ == '__main__':
    unittest.main()
