import importlib.util
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location('bench', Path(__file__).with_name('avaliar-hunspell.py'))
bench = importlib.util.module_from_spec(spec)
spec.loader.exec_module(bench)


class Fake:
    def spell(self, word):
        return word in ('casa', 'casas')

    def suggest(self, word):
        return ['casa', 'casas']


class EvaluationTest(unittest.TestCase):
    def test_case_file(self):
        rows = bench.load_cases(bench.CASES)
        self.assertEqual(len(rows), 67)
        self.assertEqual(sum(k == 'erro' for k, _, _ in rows), 37)

    def test_duplicate_and_invalid_rows(self):
        with tempfile.TemporaryDirectory() as temp:
            path = Path(temp) / 'cases.tsv'
            for raw in ('erro\tcassa\tcasa\nerro\tcassa\tcasa\n', 'erro\tcasa\tcasa\n', 'valida\tcasa\tcassa\n', 'erro\tcassa\tcasa\n'):
                path.write_text(raw, encoding='utf-8')
                with self.assertRaises(ValueError):
                    bench.load_cases(path)

    def test_metrics(self):
        report = bench.evaluate(Fake(), [('erro', 'cassa', 'casa'), ('erro', 'cassas', 'casas'), ('valida', 'casas', 'casas'), ('protegida', 'GitHub', 'GitHub')], 3)
        self.assertEqual((report['top1'], report['top3'], report['protegidas_rejeitadas']), (1, 2, 1))
        self.assertEqual(report['consulta']['amostras'], 12)
        self.assertEqual(report['sugestao']['amostras'], 6)
        self.assertEqual(bench.timing(list(range(1, 21)))['p95_ms'], 19)

    def test_controls(self):
        class Broken(Fake):
            def spell(self, word): return True
        with self.assertRaises(ValueError):
            bench.evaluate(Broken(), [], 3)
        with self.assertRaises(ValueError):
            bench.evaluate(Fake(), [], 0)

    def test_real_native_with_synthetic_affixes(self):
        with tempfile.TemporaryDirectory() as temp:
            prefix = Path(temp) / 'pt_BR'
            prefix.with_suffix('.aff').write_text('SET UTF-8\nTRY abcdefghijklmnopqrstuvwxyz\nSFX S Y 1\nSFX S 0 s .\n', encoding='utf-8')
            prefix.with_suffix('.dic').write_text('2\ncasa/S\nteclado\n', encoding='utf-8')
            try:
                engine = bench.Hunspell(prefix)
            except OSError as exc:
                self.skipTest(f'Biblioteca nativa opcional não disponível: {exc}')
            try:
                self.assertTrue(engine.spell('casas'))
                self.assertFalse(engine.spell('tecladdo'))
                self.assertIn('teclado', engine.suggest('tecladdo'))
                r = bench.evaluate(engine, [('erro','tecladdo','teclado'),('valida','casas','casas'),('protegida','GitHub','GitHub')])
                self.assertEqual((r['top3'], r['validas_rejeitadas'], r['protegidas_rejeitadas']), (1,0,1))
            finally:
                engine.close()


if __name__ == '__main__':
    unittest.main()
