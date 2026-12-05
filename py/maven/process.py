#  Copyright 2026 QGMoe
#  Licensed under the Apache License, Version 2.0 (the "License");
#  you may not use this file except in compliance with the License.
#  You may obtain a copy of the License at
#
#  http://www.apache.org/licenses/LICENSE-2.0
#
#  Unless required by applicable law or agreed to in writing, software
#  distributed under the License is distributed on an "AS IS" BASIS,
#  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
#  See the License for the specific language governing permissions and
#  limitations under the License.
#
#  版权所有 2026 QGMoe
#  根据Apache许可证第2.0版（“本许可证”）许可；
#  除非符合本许可证的规定，否则你不得使用此文件。
#  你可以在此获取本许可证的副本：
#
#  http://www.apache.org/licenses/LICENSE-2.0
#
#  除非所适用法律要求或经书面同意，在本许可证下分发的软件是“按原样”分发的，
#  没有任何形式的担保或条件，不论明示或默示。
#  请查阅本许可证了解有关本许可证下许可和限制的具体要求。
#  中文译文来自开放原子开源基金会，非官方译文，如有疑议请以英文原文为准

"""一、后处理构建产物，弄出 javadoc 之类的"""
import argparse
import os
import shutil
import zipfile
from pathlib import Path

from .config import ARTIFACT, GROUP, JAR_DIR, JAR_PRE, MAVEN_MAPPING, JAVADOC_CONTENT, OUTPUT_DIR, POM_TEMPLATE

"""检测版本"""
def detect_version(jars: Path) -> str:
    prefix = f"{JAR_PRE}-"
    suffix = f"-{MAVEN_MAPPING[(None, None)]}.jar"
    versions = {
        file.name[len(prefix):-len(suffix)]
        for file in jars.iterdir()
        if len(file.name) > len(prefix) + len(suffix) and file.name.startswith(prefix) and file.name.endswith(suffix)
    }
    if len(versions) != 1:
        raise SystemExit(f"{jars} 并不刚好是一个版本，反而是 {sorted(versions) or '滚木'} 版本")
    return versions.pop()


def check_version(version: str):
    if os.environ.get("GITHUB_REF_TYPE") != "tag": # 不是 release 触发
        return
    tag = os.environ["GITHUB_REF_NAME"]
    if tag.removeprefix("v") != version:
        raise SystemExit(f"标签版本 {tag} 不等于构建版本 {version}")


def create_fake_javadoc(path: Path):
    with zipfile.ZipFile(path, "w") as jar:
        for file_name in JAVADOC_CONTENT: jar.write(Path(file_name), file_name)

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--input", type=Path, default=JAR_DIR, help=f"Gradle 模组构建产物目录，默认为 {JAR_DIR}")
    args = parser.parse_args()

    # 获取并检测版本
    version = detect_version(args.input)
    check_version(version)

    # 准备目录
    shutil.rmtree(OUTPUT_DIR, ignore_errors=True) # 清理
    artifact_dir = OUTPUT_DIR.joinpath(*GROUP.split("."), ARTIFACT)

    for (ver_suf, cls), source_suf in MAVEN_MAPPING.items():
        full_version = f"{version}-{ver_suf}" if ver_suf is not None else version
        version_dir = artifact_dir / full_version
        name_pre = f"{ARTIFACT}-{full_version}"

        if not version_dir.exists():
            version_dir.mkdir(parents=True)
            pom = POM_TEMPLATE.read_text(encoding="utf-8").format(group=GROUP, artifact=ARTIFACT, version=full_version)
            (version_dir / f"{name_pre}.pom").write_text(pom, encoding="utf-8")

        file_path = version_dir / (f"{name_pre}-{cls}.jar" if cls is not None else f"{name_pre}.jar")
        if source_suf == "javadoc": create_fake_javadoc(file_path)
        else: shutil.copyfile(args.input / f"{JAR_PRE}-{version}-{source_suf}.jar", file_path)

    print(f"成功后处理版本 {version} 的内容，输出目录 {OUTPUT_DIR}")


if __name__ == "__main__":
    main()