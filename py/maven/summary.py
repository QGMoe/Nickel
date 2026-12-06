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

"""Summary一下，这样在review的时候知道是啥"""
import hashlib
import os
import xml.etree.ElementTree as ElementTree
from pathlib import Path

from .config import OUTPUT_DIR

POM_NAMESPACE = {"maven": "http://maven.apache.org/POM/4.0.0"}

def sha256(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()

def summary_pom() -> list[str]:
    summaries = []
    poms : list[Path] = sorted(OUTPUT_DIR.rglob("*.pom"))
    for pom in poms:
        root = ElementTree.parse(pom).getroot()
        def get(tag) -> str: return root.findtext(f"maven:{tag}", namespaces=POM_NAMESPACE, default="???")
        summaries.append(f"""
## {pom.name}
- 坐标：{get('groupId')}:{get('artifactId')}:{get('version')}；
- 名称：{get('name')}；
- 描述：{get('description')}；
- 主页：{get('url')}；
        """)
    return summaries

def main():
    content = f"""
# 准备发布到 Maven Central

- 触发方式：{os.environ.get("GITHUB_EVENT_NAME", "???")}
- 提交信息：{os.environ.get("GITHUB_SHA","???")}

| 文件 | 大小 / B | SHA-256 |
| --  |   ---   |  ----   |
{"\n".join(f"| {file.relative_to(OUTPUT_DIR).as_posix()} | {file.stat().st_size:,} | {sha256(file)} |" 
           for file in sorted(p for p in OUTPUT_DIR.rglob("*") if p.is_file()))}

{"\n\n".join(summary_pom())}
"""

    summary_file = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_file:
        with open(summary_file, "a", encoding="utf-8") as f:
            f.write(content)
    else: print(content)

if __name__ == "__main__":
    main()
