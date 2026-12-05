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

"""四、上传"""
import base64
import os

import requests

from .config import BUNDLE_FILE, PUBLISHING_TYPE

API_POINT = "https://central.sonatype.com/api/v1/publisher/upload"

def auth_header() -> dict[str, str]:
    username = os.environ.get("CENTRAL_USERNAME")
    password = os.environ.get("CENTRAL_PASSWORD")
    if not username or not password:
        raise SystemExit("找不到 CENTRAL_USERNAME 或 CENTRAL_PASSWORD")
    token = base64.b64encode(f"{username}:{password}".encode()).decode()
    return {"Authorization": f"Bearer {token}"}


def main():
    if not BUNDLE_FILE.is_file():
        raise SystemExit(f"{BUNDLE_FILE} Doesn't exist!")
    with BUNDLE_FILE.open("rb") as bundle:
        response = requests.post(
            API_POINT,
            headers=auth_header(),
            params={"publishingType": PUBLISHING_TYPE},
            files={"bundle": (BUNDLE_FILE.name, bundle, "application/octet-stream")},
            timeout=300,
        )
    if not response.ok:
        raise SystemExit(f"上传失败：{response.status_code}\n{response.text}")
    print(f"上传成功，部署 ID：{response.text.strip()}")
    print("校验结果见 https://central.sonatype.com/publishing/deployments")


if __name__ == "__main__":
    main()