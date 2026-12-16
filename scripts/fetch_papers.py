import os
import re
import shutil
import time
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

NS = {"a": "http://www.w3.org/2005/Atom"}
CATEGORIES = [
    "math.NT", "math.PR", "math.CO", "math.AG", "math.LO", "math.DS",
    "math.FA", "math.AP", "math.DG", "math.AT", "math.GT", "math.RT",
    "math.OA", "math.CA", "math.NA", "math.OC", "math.CV", "math.GR",
]
# (label, from, to) in arXiv's YYYYMMDDHHMM format
ERAS = [
    ("1990s", "199101010000", "199912312359"),
    ("2000s", "200001010000", "200912312359"),
    ("2010s", "201001010000", "201912312359"),
]
PER_ERA = 150            # papers per category per era
HISTORY_CAT = "math.HO"  # history and overview of mathematics, all years
HISTORY_LIMIT = 1500
PAGE_SIZE = 500
DELAY = 3                # arXiv asks for ~3 seconds between requests
RETRIES = 3
OUT = Path("data/papers.tsv")
TMP = Path("data/papers.tsv.tmp")
BAK = Path("data/papers.tsv.bak")

YEAR_AT_END = re.compile(r", \d{4}$")
ID_YEAR = re.compile(r"/abs/(?:[^/]+/)?(\d{2})(\d{2})")


def clean(s):
    return " ".join(s.split())


def get_year(e):
    for tag in ("published", "updated"):
        text = e.findtext("a:" + tag, "", NS)
        if re.match(r"\d{4}", text):
            return text[:4]
    m = ID_YEAR.search(e.findtext("a:id", "", NS))
    if m:
        yy = int(m.group(1))
        return str(1900 + yy if yy >= 91 else 2000 + yy)
    return ""


def fetch(query, start, size):
    params = urllib.parse.urlencode({
        "search_query": query,
        "start": start,
        "max_results": size,
        "sortBy": "submittedDate",
        "sortOrder": "descending",
    })
    url = "https://export.arxiv.org/api/query?" + params
    req = urllib.request.Request(url, headers={"User-Agent": "maethics-project"})
    for attempt in range(1, RETRIES + 1):
        try:
            with urllib.request.urlopen(req, timeout=60) as r:
                return ET.fromstring(r.read())
        except Exception as err:
            print(" Attempt", attempt, "failed:", err)
            time.sleep(DELAY * attempt)
    return None


def load_existing():
    rows = []
    dropped = 0
    if not OUT.exists():
        return rows
    with OUT.open(encoding="utf-8") as f:
        next(f, None)  # header
        for line in f:
            cols = line.rstrip("\n").split("\t")
            if len(cols) >= 2 and cols[0] and YEAR_AT_END.search(cols[1]):
                rows.append((cols[0], cols[1]))
            else:
                dropped += 1
    print("Rows without a year dropped (will be fetched again):", dropped)
    return rows


def build_jobs():
    jobs = []
    for cat in CATEGORIES:
        for label, a, b in ERAS:
            jobs.append((cat + " " + label,
                         "cat:" + cat + " AND submittedDate:[" + a + " TO " + b + "]",
                         PER_ERA))
    jobs.append((HISTORY_CAT + " all years", "cat:" + HISTORY_CAT, HISTORY_LIMIT))
    return jobs


def main():
    OUT.parent.mkdir(exist_ok=True)
    if OUT.exists():
        shutil.copy(OUT, BAK)
    rows = load_existing()
    seen = {title.lower() for title, _ in rows}
    print("Existing papers kept:", len(rows))
    added = 0
    no_year = 0

    for label, query, limit in build_jobs():
        print("Fetching", label, "...")
        for start in range(0, limit, PAGE_SIZE):
            size = min(PAGE_SIZE, limit - start)
            root = fetch(query, start, size)
            time.sleep(DELAY)
            if root is None:
                print(" Giving up on", label, "at", start)
                break
            entries = root.findall("a:entry", NS)
            for e in entries:
                title = clean(e.findtext("a:title", "", NS))
                if not title or title.lower() in seen:
                    continue
                year = get_year(e)
                if not year:
                    no_year += 1
                    if no_year == 1:
                        print(" No year found, entry has:", [c.tag.split("}")[-1] for c in e])
                    continue
                seen.add(title.lower())
                names = [clean(n.findtext("a:name", "", NS)) for n in e.findall("a:author", NS)]
                shown = ", ".join(names[:3]) + (" et al." if len(names) > 3 else "")
                rows.append((title, shown + ", " + year))
                added += 1
            if len(entries) < size:
                break

    print("Skipped for missing year:", no_year)
    if added == 0 and rows:
        print("Nothing new was added, keeping the old file.")
        return

    with TMP.open("w", encoding="utf-8") as f:
        f.write("title\tauthor\n")
        for title, author in rows:
            f.write(title + "\t" + author + "\n")
    os.replace(TMP, OUT)
    print("Saved", len(rows), "papers to", OUT, "(", added, "new )")

    decades = Counter(author[-4:-1] + "0s" for _, author in rows)
    for d in sorted(decades):
        print(" ", d, decades[d])


if __name__ == "__main__":
    main()