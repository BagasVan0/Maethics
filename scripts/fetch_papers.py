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
ERAS = [
    ("1990s", "199101010000", "199912312359"),
    ("2000s", "200001010000", "200912312359"),
    ("2010s", "201001010000", "201912312359"),
]
TARGET = 20000
STEP = 150
MAX_OFFSET = 900
PER_ERA = 150            
HISTORY_CAT = "math.HO"  
HISTORY_LIMIT = 1500
PAGE_SIZE = 500
DELAY = 3                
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
        next(f, None)  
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
    for start in range(STEP, MAX_OFFSET, STEP):
        for cat in CATEGORIES:
            for label, a, b in ERAS:
                query = "cat:" + cat + " AND submittedDate:[" + a + " TO " + b + "]"
                jobs.append((cat + " " + label + " @" + str(start), query, start))
    return jobs


def main():
    OUT.parent.mkdir(exist_ok=True)
    if OUT.exists():
        shutil.copy(OUT, BAK)
    rows = load_existing()
    seen = {title.lower() for title, _ in rows}
    print("Existing papers kept:", len(rows))
    added = 0

    for label, query, start in build_jobs():
        if len(rows) >= TARGET:
            break
        print("Fetching", label, "... total:", len(rows))
        root = fetch(query, start, STEP)
        time.sleep(DELAY)
        if root is None:
            continue
        for e in root.findall("a:entry", NS):
            if len(rows) >= TARGET:
                break
            title = clean(e.findtext("a:title", "", NS))
            year = get_year(e)
            if not title or not year or title.lower() in seen:
                continue
            seen.add(title.lower())
            names = [clean(n.findtext("a:name", "", NS)) for n in e.findall("a:author", NS)]
            shown = ", ".join(names[:3]) + (" et al." if len(names) > 3 else "")
            rows.append((title, shown + ", " + year))
            added += 1

    if added == 0:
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