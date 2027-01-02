import unittest
from unittest.mock import patch

from agent import diagnose


class DiagnosisTest(unittest.TestCase):
    @patch("agent.rank", return_value=("repository query", [0, 1, 0]))
    def test_server_error_keeps_only_exception_types(self, rank):
        case = dict(goal="meal query", status=500, expected=["Öğünler"], actual="")
        result = diagnose(None, None, case, "SQLException: private-record")
        self.assertEqual(["SQLException"], result["exceptions"])
        self.assertNotIn("private-record", rank.call_args.args[2])
        self.assertEqual("repository query", result["suggested_first_check"])
        self.assertEqual(["Öğünler"], result["missing"])

    @patch("agent.rank", side_effect=ValueError("bad scores"))
    def test_model_failure_preserves_redirect_evidence(self, rank):
        case = dict(goal="plan", status=302, expected=["plan"], actual="")
        result = diagnose(None, None, case, "")
        self.assertEqual("ValueError", result["analysis_error"])
        self.assertIn("session cookie", result["checks"])
        self.assertEqual(["plan"], result["missing"])


if __name__ == "__main__":
    unittest.main()
