import os
import re
import subprocess
import sys

HANGUL_RE = re.compile(r"[가-힣]")


def run_git(args: list[str]) -> str:
    return subprocess.check_output(["git", *args], text=True).strip()


def get_commit_messages() -> list[str]:
    event_name = os.getenv("GITHUB_EVENT_NAME", "")
    if event_name == "pull_request":
        base = os.getenv("PR_BASE_SHA")
        head = os.getenv("PR_HEAD_SHA")
        if not base or not head:
            return []
        rev_range = f"{base}..{head}"
    else:
        before = os.getenv("GITHUB_EVENT_BEFORE", "")
        sha = os.getenv("GITHUB_SHA", "HEAD")
        if before and before != "0000000000000000000000000000000000000000":
            rev_range = f"{before}..{sha}"
        else:
            rev_range = sha

    output = run_git(["log", "--format=%s", rev_range])
    return [line.strip() for line in output.splitlines() if line.strip()]


def main() -> int:
    errors: list[str] = []

    pr_title = os.getenv("PR_TITLE", "").strip()
    if pr_title and not HANGUL_RE.search(pr_title):
        errors.append(f"PR 제목에 한국어가 없습니다: {pr_title}")

    for message in get_commit_messages():
        if not HANGUL_RE.search(message):
            errors.append(f"커밋 메시지에 한국어가 없습니다: {message}")

    if errors:
        print("한국어 커밋 메시지 검증 실패")
        for error in errors:
            print(f"- {error}")
        print("예시: feat(백엔드): JWT 인증 필터 추가")
        return 1

    print("한국어 커밋 메시지 검증 통과")
    return 0


if __name__ == "__main__":
    sys.exit(main())
