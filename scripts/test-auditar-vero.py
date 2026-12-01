import importlib.util
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

spec = importlib.util.spec_from_file_location('audit', Path(__file__).with_name('auditar-vero.py'))
audit = importlib.util.module_from_spec(spec)
spec.loader.exec_module(audit)


class AuditTest(unittest.TestCase):
    def test_counts_and_controls(self):
        with tempfile.TemporaryDirectory() as temp:
            prefix = Path(temp) / 'pt_BR'
            prefix.with_suffix('.aff').write_text('fixture')
            prefix.with_suffix('.dic').write_text('fixture')
            entries = [('casa', 9), ('errro', 3)]
            with patch.object(audit.subprocess, 'run', return_value=subprocess.CompletedProcess([], 0, 'errro\nzzzxqqqzzzxqqqzzz\n', '')) as runner:
                report = audit.audit(entries, prefix)
                self.assertEqual((report['accepted'], report['rejected']), (1, 1))
                self.assertEqual(report['frequent_rejected'], ['errro'])
                self.assertIn('--no-default-personal', runner.call_args.args[0])
            with patch.object(audit.subprocess, 'run', return_value=subprocess.CompletedProcess([], 0, '', '')):
                with self.assertRaises(ValueError):
                    audit.audit(entries, prefix)

    def test_missing_files(self):
        with tempfile.TemporaryDirectory() as temp:
            with self.assertRaises(ValueError):
                audit.audit([], Path(temp) / 'pt_BR')


if __name__ == '__main__':
    unittest.main()
