"""Verify the public download equals the signed CI APK and latest points to this build."""
import hashlib
import json
import os
from pathlib import Path

release = json.loads(Path("/tmp/fitrocket-latest.json").read_text())
tag = os.environ["FITROCKET_EXPECTED_TAG"]
assert release["tag_name"] == tag, "Latest release is not this version"
assert not release["draft"] and not release["prerelease"]
assert release["target_commitish"] == os.environ["GITHUB_SHA"]
asset = next(a for a in release["assets"] if a["name"] == "FitRocket.apk")
apk = Path("/tmp/FitRocket-public.apk").read_bytes()
assert apk == Path("/tmp/FitRocket.apk").read_bytes(), "Public APK differs from signed CI APK"
digest = "sha256:" + hashlib.sha256(apk).hexdigest()
assert asset["state"] == "uploaded" and asset["size"] == len(apk)
assert asset["browser_download_url"] == "https://github.com/" + os.environ["GITHUB_REPOSITORY"] + "/releases/download/" + tag + "/FitRocket.apk"
if asset.get("digest"):
    assert asset["digest"] == digest
print("Public release verified:", tag, len(apk), "bytes;", digest)
print("Public APK equals the verified signed CI APK; latest update metadata targets this commit.")
