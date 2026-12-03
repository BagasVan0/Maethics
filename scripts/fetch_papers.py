import time
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path

NS = {"a": "http://www.w3.org/2005/Atom"}
CATEGORIES = ["math.NT", "math.PR", "math.CO", "math.AG",
              "math.LO", "math.DS", "math.FA", "math.AP"]
PER_CATEGORY = 600
OUT = Path("data/papers.tsv")

def clean(s):
    return " ".join(s.split())

def fetch(cat):
    params = urllib.parse.urlencode({
        "search_query": "cat:" + cat,
        "start": 0,
        "max_results": PER_CATEGORY,
        "sortBy": "submittedDate",
        "sortOrder": "descending",
    })
    url = "https://export.arxiv.org/api/query?" + params
    req = urllib.request.Request(url, headers={"User-Agent": "maethics-project"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return ET.fromstring(r.read())

def main():
    OUT.parent.mkdir(exist_ok=True)
    seen = set()
    rows = []
    for cat in CATEGORIES:
        print("Fetching", cat, "...")
        try:
            root = fetch(cat)
        except Exception as err:
            print(" Failed:", err)
            continue
        for e in root.findall("a:entry", NS):
            title = clean(e.findtext("a:title", "", NS))
            if not title or title in seen:
                continue
            seen.add(title)
            names = [clean(n.findtext("a:name", "", NS)) for n in e.findall("a:author", NS)]
            shown = ", ".join(names[:3]) + (" et al." if len(names) > 3 else "")
            year = e.findtext("a:published", "", NS)[:4]
            rows.append((title, shown + ", " + year))
        time.sleep(3)

    with OUT.open("w", encoding="utf-8") as f:
        f.write("title\tauthor\n")
        for title, author in rows:
            f.write(title + "\t" + author + "\n")
    print("Saved", len(rows), "papers to", OUT)

if __name__ == "__main__":
    main()