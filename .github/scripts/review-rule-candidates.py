"""Collect merged review evidence and render proposed review rules."""
import json
import os
import subprocess
import sys
from datetime import date, timedelta
from pathlib import Path

work = Path(os.environ["RUNNER_TEMP"]) / "rule-candidates"


def gh(*args):
    return json.loads(subprocess.check_output(["gh", *args], text=True))


def pages(endpoint):
    return [item for page in gh("api", "--paginate", "--slurp", endpoint)
            for item in page]


def collect():
    today = date.today()
    end = today - timedelta(days=today.weekday())
    start = end - timedelta(days=7)
    repo = os.environ["GITHUB_REPOSITORY"]
    pulls = gh("pr", "list", "--repo", repo, "--state", "merged", "--limit", "1000",
               "--search", f"merged:{start}..{end - timedelta(days=1)}",
               "--json", "number,title")
    if len(pulls) == 1000:
        raise ValueError("PR 조회 한도에 도달했습니다.")
    work.mkdir(exist_ok=True)
    sources = set()
    for pull in pulls:
        endpoint = f"repos/{repo}/pulls/{pull['number']}"
        files = [f for f in pages(endpoint + "/files?per_page=100")
                 if f["filename"].startswith("backend/")]
        if not files:
            continue
        notes = []
        for kind in ["reviews", "comments"]:
            for note in pages(f"{endpoint}/{kind}?per_page=100"):
                if (note.get("user") or {}).get("type") != "User" or not note.get("body"):
                    continue
                notes.append({k: note.get(k) for k in
                              ("html_url", "body", "path", "in_reply_to_id", "id")})
                sources.add(note["html_url"])
        if notes:
            evidence = dict(pull, notes=notes, files=[
                {"path": f["filename"], "patch": f.get("patch")} for f in files])
            (work / f"pr-{pull['number']}.json").write_text(json.dumps(evidence, ensure_ascii=False))
    (work / "sources.json").write_text(json.dumps(sorted(sources)))
    output("has_reviews", str(bool(sources)).lower())
    output("week", str(start))


def output(key, value):
    with open(os.environ["GITHUB_OUTPUT"], "a") as stream:
        print(f"{key}={value}", file=stream)


def render():
    items = json.loads(os.environ["RESULT"])["items"]
    sources = set(json.loads((work / "sources.json").read_text()))
    rules, body = [], []
    for i, item in enumerate(items, 1):
        fields = [item[k].strip() for k in ("rule", "when", "before", "after", "source")]
        rule, when, before, after, source = fields
        if source not in sources or any(not f or len(f.splitlines()) != 1 for f in fields):
            raise ValueError("후보 문구 또는 출처를 확인해 주세요.")
        rules.append(f"- {rule} [근거 리뷰]({source})")
        body.extend([f"### {i}. {rule}", "", f"- 적용 조건: {when}",
                     f"- 변경 전 예시: {before}", f"- 변경 후 예시: {after}",
                     f"- [근거 리뷰]({source})", ""])
    if items:
        (work / "rules.md").write_text("\n".join(rules) + "\n")
        (work / "body.md").write_text(
            f"이번 주 백엔드 리뷰에서 공통 기준 후보 {len(items)}건을 추렸습니다. "
            "팀에서 채택할 항목만 남겨 머지해 주세요.\n\n" + "\n".join(body))
    output("has_items", str(bool(items)).lower())


if __name__ == "__main__":
    {"collect": collect, "render": render}[sys.argv[1]]()
