import importlib.util
import pathlib
import unittest

spec = importlib.util.spec_from_file_location('municipios', pathlib.Path(__file__).with_name('preparar-municipios.py'))
m = importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)

class MunicipalitiesTest(unittest.TestCase):
    def fixture(self):
        # Synthetic rows test validation only, not official city coverage.
        rows = [{'id': int(f'{uf}{i:05d}'), 'nome': 'Cidade ' + chr(65 + i // 26) + chr(65 + i % 26) + ' ' + chr(65 + u // 26) + chr(65 + u % 26)}
                for u, uf in enumerate(sorted(m.UFS)) for i in range(205)]
        rows[0]['nome'] = 'Uberla\u0302ndia'
        rows[1]['nome'] = 'Uberaba'
        rows[2]['nome'] = 'Iguatama'
        return rows
    def test_complete_normalized(self):
        result = m.prepare(self.fixture())
        self.assertEqual(len(result), 5535)
        self.assertIn('Uberlândia', result)
        self.assertEqual(result, sorted(result))
    def test_incomplete(self):
        with self.assertRaises(ValueError): m.prepare(self.fixture()[:100])
    def test_duplicate_id(self):
        rows = self.fixture(); rows[1]['id'] = rows[0]['id']
        with self.assertRaises(ValueError): m.prepare(rows)
    def test_missing_state(self):
        rows = self.fixture(); rows[-205:] = [{'id': 3105000+i, 'nome': r['nome']} for i,r in enumerate(rows[-205:])]
        with self.assertRaises(ValueError): m.prepare(rows)
    def test_invalid_name(self):
        rows = self.fixture(); rows[3]['nome'] = 'bad\nname'
        with self.assertRaises(ValueError): m.prepare(rows)
    def test_fallback_when_ibge_refuses(self):
        def get(url):
            if url == m.URL: raise OSError('HTTP Error 403: Forbidden')
            return b'mirror'
        names, origin = m.fetch(get, lambda raw: self.fixture())
        self.assertEqual(origin, 'cópia reserva')
        self.assertIn('Uberlândia', names)
    def test_altered_mirror_is_rejected(self):
        with self.assertRaises(ValueError): m.mirror_rows(b'[]')

if __name__ == '__main__': unittest.main()
