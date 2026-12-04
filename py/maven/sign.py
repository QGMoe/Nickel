"""二、处理产物签名"""
import hashlib
import os
import subprocess
from pathlib import Path

from .config import OUTPUT_DIR

SUFFIXES = {".jar", ".pom"} # 要签名的文件后缀

def sign(path: Path, passphrase: str):
    command = ["gpg", "--batch", "--yes", "--armor", "--detach-sign", "--pinentry-mode", "loopback", "--passphrase-fd", "0",
               "--output", f"{path}.asc", str(path)]
    subprocess.run(command, input=passphrase, text=True, check=True)

def create_hash(path: Path):
    data = path.read_bytes()
    for algorithm in ("md5", "sha1"):
        Path(f"{path}.{algorithm}").write_text(hashlib.new(algorithm, data).hexdigest())


# noinspection pep8-naming
def main():
    私钥 = os.environ.get("GPG_PASSPHRASE")
    files = sorted(file for file in OUTPUT_DIR.rglob("*") if file.suffix in SUFFIXES)
    if not files:
        raise SystemExit(f"什么玩意，{OUTPUT_DIR} 怎么是空的")
    for file in files:
        sign(file, 私钥)
        create_hash(file)
        print(f"Signed/Hashed: {file.relative_to(OUTPUT_DIR)}")


if __name__ == "__main__":
    main()