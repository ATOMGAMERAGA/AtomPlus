"""Reads the release data of the current version. Standard library only.

release.py version          the version number, from stonecutter.properties.toml
release.py notes [tag]      the changelog since the release with this tag, or of the current version alone
release.py modrinth <dir>   uploads the jars in <dir> that Modrinth does not have yet; needs MODRINTH_TOKEN
                            (--dry-run prints what would be sent)
"""
import json
import os
import pathlib
import re
import sys
import tomllib
import urllib.error
import urllib.request
import uuid

ROOT = pathlib.Path(__file__).resolve().parents[2]
BUILDS = ("26.2", "26.3", "26.4")
PROJECT = "Nqsdcj7f"
API = "https://api.modrinth.com"
PROPERTIES = tomllib.loads((ROOT / "stonecutter.properties.toml").read_text("utf-8"))
VERSION = PROPERTIES["mod"]["version"]


def sections(text):
    """Changelog sections as (version, text), newest first."""
    parts = re.split(r"^## +\[?v?([^\s\]]+)\]?.*$", text, flags=re.M)
    return [(parts[i], parts[i + 1].strip()) for i in range(1, len(parts), 2)]


def notes(text, version, since=None):
    """The section of this version, then the ones below it down to the version released last."""
    listed = sections(text)
    names = [name for name, _ in listed]
    if version not in names or not listed[names.index(version)][1]:
        sys.exit(f"CHANGELOG.md has nothing under '## {version}'")
    start = names.index(version)
    end = names.index(since) if since in names[start + 1:] else start + 1
    chosen = listed[start:end]
    return "\n\n".join(f"## {name}\n{body}" for name, body in chosen)


def request(path, method="GET", body=None, content_type="application/json"):
    call = urllib.request.Request(API + path, data=body, method=method, headers={
        "Authorization": os.environ["MODRINTH_TOKEN"],
        "User-Agent": "atomplus-release",
        "Content-Type": content_type,
    })
    try:
        with urllib.request.urlopen(call, timeout=120) as answer:
            data = answer.read()
    except urllib.error.HTTPError as error:
        sys.exit(f"Modrinth answered {error.code} to {method} {path}: {error.read().decode(errors='replace')[:500]}")
    return json.loads(data) if data else None


def description(build, changelog):
    games = [str(game) for game in PROPERTIES[build]["mod"]["mc_releases"]]
    relations = {
        "P7dR8mSH": "required",  # Fabric API
        "Ha28R6CL": "required",  # Fabric Language Kotlin
        "AANobbMI": "required" if build == "26.4" else "optional",  # Sodium
        "YL57xq9U": "optional",  # Iris
        "JYQhtZtO": "incompatible",  # VulkanMod
        "hbSfT032": "incompatible",  # Polydium
    }
    return {
        "project_id": PROJECT,
        "name": f"AtomPlus {VERSION} for {' and '.join(games)}",
        "version_number": f"{VERSION}+{build}",
        "changelog": changelog,
        "dependencies": [{"project_id": project, "dependency_type": kind} for project, kind in relations.items()],
        "game_versions": games,
        "version_type": "release",
        "loaders": ["fabric"],
        "featured": False,
        "file_parts": ["file"],
        "primary_file": "file",
    }


def modrinth(folder, dry_run):
    changelog = dict(sections((ROOT / "CHANGELOG.md").read_text("utf-8")))[VERSION]
    jars = {build: pathlib.Path(folder) / f"atomplus-{VERSION}+{build}.jar" for build in BUILDS}
    missing = [str(jar) for jar in jars.values() if not jar.is_file()]
    if missing:
        sys.exit(f"Missing {', '.join(missing)}")
    known = set() if dry_run else {version["version_number"] for version in request(f"/v2/project/{PROJECT}/version")}
    for build, jar in jars.items():
        data = description(build, changelog)
        if data["version_number"] in known:
            print(f"{data['version_number']} is on Modrinth already")
            continue
        if dry_run:
            print(json.dumps(data, indent=2))
            continue
        boundary = uuid.uuid4().hex
        body = (f'--{boundary}\r\nContent-Disposition: form-data; name="data"\r\nContent-Type: application/json\r\n\r\n{json.dumps(data)}\r\n'
                f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{jar.name}"\r\nContent-Type: application/java-archive\r\n\r\n').encode()
        body += jar.read_bytes() + f"\r\n--{boundary}--\r\n".encode()
        version = request("/v2/version", "POST", body, f"multipart/form-data; boundary={boundary}")
        request(f"/v3/version/{version['id']}", "PATCH", json.dumps({"environment": "client_only"}).encode())
        print(f"Uploaded {data['version_number']}")


if __name__ == "__main__":
    command, *rest = sys.argv[1:] or ["help"]
    if command == "version":
        print(VERSION)
    elif command == "notes":
        since = rest[0].removeprefix("v") if rest else None
        print(notes((ROOT / "CHANGELOG.md").read_text("utf-8"), VERSION, since))
    elif command == "modrinth":
        modrinth(rest[0], "--dry-run" in rest)
    else:
        sys.exit(__doc__)
