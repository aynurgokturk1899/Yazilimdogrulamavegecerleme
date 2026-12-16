from pathlib import Path
import hashlib
import onnxruntime as ort
import requests
from tokenizers import Tokenizer

REVISION = "12fd25f77366fa6b3b4b768ec3050bf629380bac"
BASE = f"https://huggingface.co/HuggingFaceTB/SmolLM2-135M-Instruct/resolve/{REVISION}"


def download(name):
    path = Path("target/models") / REVISION / name
    if not path.exists():
        path.parent.mkdir(parents=True, exist_ok=True)
        temp = path.with_suffix(".part")
        with requests.get(f"{BASE}/{name}", stream=True, timeout=120) as response:
            response.raise_for_status()
            with temp.open("wb") as output:
                for data in response.iter_content(1024 * 1024):
                    output.write(data)
        temp.replace(path)
    hashes = {
        "tokenizer.json": "9ca9acddb6525a194ec8ac7a87f24fbba7232a9a15ffa1af0c1224fcd888e47c",
        "onnx/model_quantized.onnx": "ecc1a19eece6494e2963cf74f78ace35916e8d0b803168ddd41db00979f18e39",
    }
    with path.open("rb") as stream:
        if hashlib.file_digest(stream, "sha256").hexdigest() != hashes[name]:
            raise ValueError(f"Unexpected checksum for {name}")
    return str(path)


def load():
    tokenizer = Tokenizer.from_file(download("tokenizer.json"))
    options = ort.SessionOptions()
    options.intra_op_num_threads = 2
    model = ort.InferenceSession(download("onnx/model_quantized.onnx"), options,
                                 providers=["CPUExecutionProvider"])
    return tokenizer, model
