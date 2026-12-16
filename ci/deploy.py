"""Run only the packaged JAR, on a random loopback port with a disposable database."""
from contextlib import contextmanager
from pathlib import Path
import os
import re
import shutil
import subprocess
import sys
import time
import urllib.request


@contextmanager
def running(jar, stage):
    log = Path("target") / f"{stage}.log"
    env = {k: v for k, v in os.environ.items()
           if not k.startswith(("SPRING_", "DB_", "SERVER_"))}
    with log.open("wb") as output:
        process = subprocess.Popen([
            "java", "-jar", str(jar.resolve()), "--spring.profiles.active=local",
            "--server.address=127.0.0.1", "--server.port=0",
            "--spring.datasource.url=jdbc:h2:mem:ci;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;NON_KEYWORDS=DAY,PERIOD",
        ], cwd=jar.resolve().parent, env=env, stdout=output, stderr=subprocess.STDOUT)
        try:
            for _ in range(120):
                if process.poll() is not None:
                    raise RuntimeError(f"Application exited. See {log}")
                match = re.search(r"Tomcat started on port (\d+)", log.read_text(errors="replace"))
                if match:
                    yield "http://127.0.0.1:" + match.group(1)
                    return
                time.sleep(0.5)
            raise TimeoutError(f"Startup timed out. See {log}")
        finally:
            if process.poll() is None:
                process.terminate()
                try:
                    process.wait(timeout=12)
                except subprocess.TimeoutExpired:
                    process.kill()
                    process.wait()


if __name__ == "__main__":
    release = Path("target/release/demo6.jar")
    release.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(sys.argv[1], release)
    with running(release, "deployment") as root:
        for path, marker in [("/", b"loginForm"), ("/auth/register", b"registerForm"),
                             ("/app/dashboard", b"loginForm")]:
            with urllib.request.urlopen(root + path, timeout=15) as response:
                if response.status != 200 or marker not in response.read():
                    raise RuntimeError(f"Smoke test failed for {path}")
                print("PASS", path)
    Path("target/deploy-report.txt").write_text("PASS: packaged JAR, login, register, session redirect\n")
