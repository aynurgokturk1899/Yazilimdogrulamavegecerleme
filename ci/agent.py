"""Select new input combinations with a local causal language model and check real HTTP responses."""
import json
import re
from html.parser import HTMLParser
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

import numpy as np
import requests

from deploy import running
from model import REVISION, load


class Reply(HTMLParser):
    def __init__(self):
        super().__init__()
        self.depth = 0
        self.text = ""

    def handle_starttag(self, tag, attrs):
        if tag == "span" and (self.depth or dict(attrs).get("class") == "reply"):
            self.depth += 1

    def handle_endtag(self, tag):
        if tag == "span" and self.depth:
            self.depth -= 1

    def handle_data(self, data):
        if self.depth:
            self.text += data


def choose(tokenizer, model, covered, goal, variants):
    # Constrain the model to one of three labels. Never execute model output as code.
    options = "\n".join(f"{label}. {question}" for label, question in zip("ABC", variants))
    prompt = (f"<|im_start|>user\nAs QA engineer, select the most useful extra Turkish input for: {goal}. "
              f"Existing tests: {covered}.\n{options}\nAnswer A, B or C.<|im_end|>\n<|im_start|>assistant\n")
    return rank(tokenizer, model, prompt, variants)


def rank(tokenizer, model, prompt, variants):
    ids = np.array([tokenizer.encode(prompt).ids], dtype=np.int64)
    inputs = {"input_ids": ids, "attention_mask": np.ones_like(ids),
              "position_ids": np.arange(ids.size, dtype=np.int64)[None, :]}
    for node in model.get_inputs():
        if node.name.startswith("past_key_values."):
            inputs[node.name] = np.empty((1, node.shape[1], 0, node.shape[3]), dtype=np.float32)
    logits = model.run(["logits"], inputs)[0][0, -1]
    scores = [float(logits[tokenizer.encode(label).ids[0]]) for label in "ABC"]
    if not np.isfinite(scores).all():
        raise ValueError("Invalid LLM scores")
    return variants[int(np.argmax(scores))], scores


def generate_cases(tokenizer, model, covered):
    # Compose a question one phrase at a time. Keep assertions independent of the model.
    days = ["bugün", "YARIN", "Bugün,"]
    topics = ["ilaçlarım", "menü", "planım"]
    requests_to_show = ["göster", "listele", "göster!"]
    scenarios = [
        ("combined plan", [days, ["ilaç ve öğün", "menü + reçete", "hap ve yemek"], requests_to_show],
         ["Öğünler", "İlaçlar"]),
        ("unsupported date", [["dün", "gelecek hafta", "pazar"], topics, requests_to_show],
         ["Tek bir gün seçin"]),
        ("reject plan edits", [days, topics, ["değiştir", "azalt", "artır"]],
         ["Yalnızca kayıtlı planı gösterebilirim"]),
    ]
    for goal, slots, expected in scenarios:
        parts, scores = [], []
        for options in slots:
            prompt = f"{goal}. Continue this question: {' '.join(parts)}"
            phrase, logits = choose(tokenizer, model, covered, prompt, options)
            parts.append(phrase)
            scores.append(logits)
        yield goal, " ".join(parts), scores, expected


def diagnose(tokenizer, model, case, log):
    # Only pass exception class names to the model, never raw request or log data.
    exceptions = sorted(set(re.findall(r"\b[A-Za-z]+Exception\b", log)))[:5]
    missing = [text for text in case["expected"] if text not in case["actual"]]
    status = case["status"]
    if status in (401, 403) or 300 <= status < 400:
        checks = ["session cookie", "patient role", "login redirect"]
    elif status >= 500:
        checks = ["controller exception", "repository query", "template rendering"]
    else:
        checks = ["question normalization", "response rules", "reply span extraction"]
    result = {"missing": missing, "exceptions": exceptions, "checks": checks}
    options = "\n".join(f"{label}. {check}" for label, check in zip("ABC", checks))
    prompt = (f"<|im_start|>user\nSelect the first diagnostic check for {case['goal']}. "
              f"HTTP {status}, missing {missing}, empty reply: {not case['actual']}, "
              f"log exceptions: {exceptions}.\n{options}\nAnswer A, B or C.<|im_end|>\n<|im_start|>assistant\n")
    try:
        result["suggested_first_check"], result["logits"] = rank(tokenizer, model, prompt, checks)
    except Exception as error:
        result["analysis_error"] = type(error).__name__
    return result


def run(jar, report):
    names = []
    for suite in ("PlanAssistantTest", "AssistantQueryTest"):
        xml = jar.parent / f"surefire-reports/TEST-service.{suite}.xml"
        cases = list(ET.parse(xml).iter("testcase"))
        if not cases:
            raise ValueError(f"Missing test results for {suite}")
        names.extend(case.attrib["name"] for case in cases)
    covered = ", ".join(names)
    report["existing_tests"] = covered
    tokenizer, model = load()
    cases = [
        ("reject two dates", ["Bugün ve yarın planım", "BUGÜN yarın menü", "yarın bugün ilaçlarım"], "Tek bir gün seçin"),
        ("blank input", ["", "   ", "\t"], "1–200"),
        ("more than 200 characters", ["x" * 201, "a" * 210, "b" * 250], "1–200"),
        ("unknown topic", ["Hava nasıl?", "abcxyz", "Merhaba"], "Örneğin"),
        ("meal query", ["BUGÜN MENÜ", "yarın kahvaltı", "bugün yemek"], "Öğünler"),
    ]
    with running(jar, "agent-server") as root, requests.Session() as client:
        client.trust_env = False
        credentials = dict(username="agentUser", password="agent-test")
        for path, data, destination in [
            ("/auth/register", dict(credentials, role="PATIENT", phone="05000000002"), "/auth/login"),
            ("/auth/login", dict(credentials, selectedRole="PATIENT"), "/app/dashboard"),
        ]:
            result = client.post(root + path, data=data, timeout=15)
            if result.status_code != 200 or result.url != root + destination:
                raise RuntimeError(f"Setup failed at {path}")
        inputs = [(goal, *choose(tokenizer, model, covered, goal, variants), [expected])
                  for goal, variants, expected in cases]
        inputs.extend(generate_cases(tokenizer, model, covered))
        log = Path("target/agent-server.log")
        for goal, question, scores, expected in inputs:
            offset = log.stat().st_size
            response = client.post(root + "/app/ai_assistant", data={"question": question},
                                   allow_redirects=False, timeout=15)
            parser = Reply()
            parser.feed(response.content.decode("utf-8"))
            passed = response.status_code == 200 and all(text in parser.text for text in expected)
            report["cases"].append(dict(goal=goal, question=question, logits=scores,
                                        status=response.status_code, expected=expected,
                                        actual=parser.text, passed=passed))
            if not passed:
                case = report["cases"][-1]
                with log.open("rb") as stream:
                    stream.seek(offset)
                    case["diagnosis"] = diagnose(tokenizer, model, case, stream.read(65536).decode(errors="replace"))
            print("PASS" if passed else "FAIL", goal)
    if not all(case["passed"] for case in report["cases"]):
        raise AssertionError("Assistant response mismatch. See target/agent-report.json")


if __name__ == "__main__":
    report = {"model": "SmolLM2-135M-Instruct", "revision": REVISION, "cases": [], "passed": False}
    try:
        run(Path(sys.argv[1]), report)
        report["passed"] = True
    except Exception as error:
        report["error"] = type(error).__name__
        raise
    finally:
        Path("target/agent-report.json").write_text(
            json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
