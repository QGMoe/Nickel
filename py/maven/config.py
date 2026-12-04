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

PUBLISHING_TYPE = "USER_MANAGED"