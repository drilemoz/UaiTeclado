"""Regression tests using synthetic ZIP fixtures, not installable APKs."""
import importlib.util
import json
from pathlib import Path
import tempfile
import unittest
import zipfile
from contextlib import redirect_stdout
from io import StringIO

spec = importlib.util.spec_from_file_location('packaging', Path(__file__).with_name('preparar-apks.py'))
packaging = importlib.util.module_from_spec(spec)
spec.loader.exec_module(packaging)


class PackagingTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.outputs = Path(temp.name) / 'outputs'
        self.outputs.mkdir()
        self.destination = Path(temp.name) / 'release'
        self.version = '0.1.0-alpha.50'
        self.code = 50
        self.lexicon = b'casa\t10\n'
        self.metadata = {'applicationId': 'com.alsistemas.uaiteclados', 'elements': []}
        for abi in sorted(packaging.ABIS | {'universal'}):
            name = f'fixture-{abi}.apk'
            self.write_fixture(name, self.lexicon, sorted(packaging.ABIS) if abi == 'universal' else [abi])
            self.metadata['elements'].append({'filters': [] if abi == 'universal' else [{'filterType': 'ABI', 'value': abi}],
                                              'versionCode': self.code, 'versionName': self.version, 'outputFile': name})

    def write_fixture(self, name, lexicon, abis):
        with zipfile.ZipFile(self.outputs / name, 'w') as apk:
            apk.writestr('assets/lexicon/pt_br.tsv', lexicon)
            for abi in abis:
                apk.writestr(f'lib/{abi}/fixture.so', b'not a native library')

    def prepare(self):
        (self.outputs / 'output-metadata.json').write_text(json.dumps(self.metadata), encoding='utf-8')
        with redirect_stdout(StringIO()):
            return packaging.prepare(self.outputs, self.destination, self.version, self.code, self.lexicon)

    def rejected(self, message):
        with self.assertRaisesRegex(ValueError, message):
            self.prepare()
        self.assertFalse(self.destination.exists())

    def test_five_variants_and_legacy_universal_name(self):
        found = self.prepare()
        self.assertEqual(set(found), packaging.ABIS | {'universal'})
        expected = {f'UaiTeclados-v{self.version}-{abi}.apk' for abi in packaging.ABIS}
        expected.add(f'UaiTeclados-v{self.version}.apk')
        self.assertEqual({p.name for p in self.destination.iterdir()}, expected)
        for abi, source in found.items():
            suffix = '' if abi == 'universal' else f'-{abi}'
            self.assertEqual((self.destination / f'UaiTeclados-v{self.version}{suffix}.apk').read_bytes(), source.read_bytes())

    def test_missing_variant(self):
        self.metadata['elements'].pop()
        self.rejected('Variantes ausentes')

    def test_duplicate_variant(self):
        self.metadata['elements'].append(dict(self.metadata['elements'][0]))
        self.rejected('Variante duplicada')

    def test_wrong_version_code(self):
        self.metadata['elements'][0]['versionCode'] -= 1
        self.rejected('versão divergente')

    def test_wrong_version_name(self):
        self.metadata['elements'][0]['versionName'] = '0.1.0-alpha.49'
        self.rejected('versão divergente')

    def test_wrong_application(self):
        self.metadata['applicationId'] = 'example.invalid'
        self.rejected('Identidade do aplicativo')

    def test_wrong_dictionary(self):
        self.write_fixture('fixture-arm64-v8a.apk', b'wrong', ['arm64-v8a'])
        self.rejected('Dicionário divergente')

    def test_wrong_native_abi(self):
        self.write_fixture('fixture-arm64-v8a.apk', self.lexicon, ['x86'])
        self.rejected('Bibliotecas incompatíveis')

    def test_missing_apk(self):
        (self.outputs / 'fixture-arm64-v8a.apk').unlink()
        self.rejected('APK ausente')

    def test_unexpected_filter(self):
        self.metadata['elements'][0]['filters'] = [{'filterType': 'DENSITY', 'value': 'hdpi'}]
        self.rejected('Filtro inesperado')


    def test_beta_and_final_names(self):
        for version in ('0.1.0-beta.1', '0.1.0'):
            with self.subTest(version=version):
                for element in self.metadata['elements']:
                    element['versionName'] = version
                    element['versionCode'] = 52
                (self.outputs / "output-metadata.json").write_text(json.dumps(self.metadata), encoding="utf-8")
                with redirect_stdout(StringIO()):
                    result = packaging.prepare(self.outputs, self.destination, version, 52, self.lexicon)
                self.assertEqual(len(result), 5)
                self.assertTrue((self.destination / f'UaiTeclados-v{version}.apk').is_file())
                for abi in packaging.ABIS:
                    self.assertTrue((self.destination / f'UaiTeclados-v{version}-{abi}.apk').is_file())

    def test_version_format(self):
        for version in ('0.1.0-alpha.51', '0.1.0-beta.1', '0.1.0', '9999.9999.9999-beta.999999'):
            self.assertTrue(packaging.valid_version(version), version)
        for version in ('v0.1.0-beta.1', '0.1.0-beta', '0.1.0-rc.1', '0.1.0-beta.1000000', '10000.1.0', '0.1.0-beta.1/../x'):
            self.assertFalse(packaging.valid_version(version), version)
            with self.assertRaisesRegex(ValueError, 'inválido'):
                packaging.prepare(self.outputs, self.destination, version, 52, self.lexicon)

    def test_invalid_version_code(self):
        for code in (0, -1, 2_100_000_001, True):
            with self.assertRaisesRegex(ValueError, 'inválido'):
                packaging.prepare(self.outputs, self.destination, self.version, code, self.lexicon)

if __name__ == '__main__':
    unittest.main()
