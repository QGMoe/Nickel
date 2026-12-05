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

from pathlib import Path

# 通用配置

GROUP = "moe.qingu"
ARTIFACT = "nickel"
JAR_DIR = Path("common/build/libs")
JAR_PRE = "NickelAPI"

# 第一步 后处理构建产物

OUTPUT_DIR = Path("py/build/maven")
JAVADOC_CONTENT = [
    "README.md",
    "README_EN.md",
    "README_JA.md"
]

POM_TEMPLATE = Path("py/build/pom.template.xml")

# 第二步

MAVEN_MAPPING = {
    #版本后缀 类型 来源文件后缀
    (None,None) : "Forge",
    (None,"dev") : "Forge-dev",
    (None,"javadoc") : "javadoc",
    (None,"sources") : "sources",
    ("CRL",None) : "CRL",
    ("CRL","dev") : "CRL-dev",
    ("CRL","javadoc") : "javadoc",
    ("CRL","sources") : "sources"
}

# 第三步

BUNDLE_FILE = OUTPUT_DIR.with_suffix(".zip")

# 第四步

PUBLISHING_TYPE = "USER_MANAGED"