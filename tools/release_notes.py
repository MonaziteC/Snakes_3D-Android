#!/usr/bin/env python3
"""Render the new release-note fragments between two Git revisions."""
import argparse
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
FRAGMENTS = "docs/release-notes.d"


def git(*args):
    return subprocess.check_output(["git", "-C", str(ROOT), *args])


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("previous", help="previous public release tag")
    parser.add_argument("target", help="new release tag or commit")
    args = parser.parse_args()
    try:
        previous, target = (
            git("rev-parse", "--verify", "--end-of-options", ref + "^{commit}").decode().strip()
            for ref in (args.previous, args.target)
        )
        git("merge-base", "--is-ancestor", previous, target)
        paths = git(
            "diff", "--name-only", "--diff-filter=A", "--no-renames", "-z",
            previous, target, "--", FRAGMENTS,
        ).split(b"\0")
        notes = []
        for path in sorted(paths):
            if path.endswith(b".md"):
                note = git("show", target + ":" + path.decode("utf-8")).decode("utf-8").strip()
                if note:
                    notes.append(note)
    except (subprocess.CalledProcessError, UnicodeError) as error:
        print(f"Could not generate release notes. Check the refs and release history: {error}", file=sys.stderr)
        return 1
    if notes:
        print("## 更新日志\n\n" + "\n".join(notes))
    else:
        print("本次没有新的更新日志条目。")
    return 0


if __name__ == "__main__":
    sys.exit(main())
