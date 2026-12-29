"""Keeps the chapters and the code the same.

<!-- code: path -->  the block below is that whole file. Run without --check to copy it in again.
<!-- part: path -->  the block below is a piece of that file, word for word.
"""
import pathlib
import re
import sys
import textwrap

ROOT = pathlib.Path(__file__).resolve().parent.parent
BLOCK = re.compile(r"<!-- (code|part): (\S+) -->\n```(\w*)\n(.*?)\n```", re.S)
check = "--check" in sys.argv
bad = []


def flat(text):
    return "\n".join(line.strip() for line in text.splitlines() if line.strip())


for page in [ROOT / "README.md", *sorted((ROOT / "chapters").glob("*.md"))]:
    text = page.read_text()

    def fix(m):
        kind, path, lang, body = m.groups()
        file = ROOT / path
        if not file.is_file():
            bad.append(f"{page.name}: there is no {path}")
            return m[0]
        code = file.read_text().strip("\n")
        if kind == "part":
            if flat(body) not in flat(code):
                bad.append(f"{page.name}: this isn't in {path}:\n{textwrap.indent(body, '    ')}")
            return m[0]
        if body != code and check:
            bad.append(f"{page.name}: {path} has changed")
        return f"<!-- code: {path} -->\n```{lang}\n{code}\n```"

    new = BLOCK.sub(fix, text)
    if len(re.findall(r"^<!-- (?:code|part): ", text, re.M)) != len(BLOCK.findall(text)):
        bad.append(f"{page.name}: a marker has no code block right below it")
    for link in re.findall(r"\]\((?!https?://|#|mailto:)([^)#\s]+)", re.sub(r"```.*?```", "", text, flags=re.S)):
        if not (page.parent / link).exists():
            bad.append(f"{page.name}: broken link {link}")
    if new != text and not check:
        page.write_text(new)

print("\n".join(bad) or "The chapters match the code.")
sys.exit(bool(bad))
