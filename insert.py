#!/usr/bin/env python3
import sys
from pathlib import Path


def main():
    if len(sys.argv) != 3:
        print("Usage: python insert.py <repo_path> <list.txt>")
        sys.exit(1)

    repo = Path(sys.argv[1]).resolve()
    list_file = Path(sys.argv[2])

    if not repo.is_dir():
        print(f"Error: repo folder not found: {repo}")
        sys.exit(1)
    if not list_file.is_file():
        print(f"Error: list file not found: {list_file}")
        sys.exit(1)

    created, skipped, failed = 0, 0, 0

    # utf-8-sig handles a BOM if the .txt was saved by Notepad/PowerShell
    with open(list_file, "r", encoding="utf-8-sig") as f:
        for line in f:
            rel = line.strip().strip('"').strip("'")

            # skip empty lines and comments
            if not rel or rel.startswith("#"):
                continue

            target = (repo / rel).resolve()

            # safety: don't write outside the repo
            if repo not in target.parents and target != repo:
                print(f"[SKIP]   outside repo: {rel}")
                failed += 1
                continue

            if target.exists():
                print(f"[EXISTS] {rel}")
                skipped += 1
                continue

            try:
                target.parent.mkdir(parents=True, exist_ok=True)
                target.touch()
                print(f"[OK]     {rel}")
                created += 1
            except OSError as e:
                print(f"[FAIL]   {rel} -> {e}")
                failed += 1

    print(f"\nDone. Created: {created} | Already existed: {skipped} | Failed: {failed}")


if __name__ == "__main__":
    main()