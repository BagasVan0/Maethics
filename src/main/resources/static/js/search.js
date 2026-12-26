import { setView } from "./view.js";
import "./suggest.js";

const PAGE_SIZE = 10;

const input = document.getElementById("q");
const stats = document.getElementById("stats");
const results = document.getElementById("results");
const pager = document.getElementById("pager");
let currentQuery = "";
let lastHits = [];
let page = 1;
let totalPages = 1;

function linkScholar(title) {
  return "https://scholar.google.com/scholar?q=" + encodeURIComponent(title);
}

function renderPager() {
  pager.innerHTML = "";
  if (totalPages <= 1) return;

  function add(label, target, isCurrent) {
    const el = document.createElement(isCurrent ? "span" : "a");
    el.textContent = label;
    if (isCurrent) {
      el.className = "cur";
    } else {
      el.href = "#";
      el.addEventListener("click", (e) => {
        e.preventDefault();
        load(currentQuery, target);
        window.scrollTo(0, 0);
      });
    }
    pager.appendChild(el);
  }

  const first = Math.max(1, Math.min(page - 4, totalPages - 9));
  const last = Math.min(totalPages, first + 9);
  if (page > 1) add("Previous", page - 1, false);
  for (let p = first; p <= last; p++) add(String(p), p, p === page);
  if (page < totalPages) add("Next", page + 1, false);
}

async function load(q, p) {
  setView("result");
  results.innerHTML = "";
  pager.innerHTML = "";
  const start = performance.now();
  try {
    const res = await fetch("/search?q=" + encodeURIComponent(q) + "&page=" + p + "&size=" + PAGE_SIZE);
    if (!res.ok) throw new Error("HTTP " + res.status);
    const data = await res.json();
    lastHits = data.hits;
    page = data.page;
    totalPages = Math.max(1, Math.ceil(data.total / data.size));

    const sec = ((performance.now() - start) / 1000).toFixed(2);
    stats.textContent = (page > 1 ? "Page " + page + " of " : "") + data.total + " results (" + sec + " seconds)";

    if (data.total === 0) {
      const msg = document.createElement("div");
      msg.id = "blank";
      msg.textContent = "Your search - " + q + " - did not match any papers.";
      results.appendChild(msg);
      return;
    }

    for (const h of lastHits) {
      const item = document.createElement("div");
      item.className = "result-item";
      const a = document.createElement("a");
      a.href = linkScholar(h.title);
      a.target = "_blank";
      a.rel = "noopener";
      a.textContent = h.title;
      const author = document.createElement("div");
      author.className = "author";
      author.textContent = h.author;
      const score = document.createElement("div");
      score.className = "score";
      score.textContent = "Similarity score: " + h.score.toFixed(3);
      item.append(a, author, score);
      results.appendChild(item);
    }
    renderPager();
    if (window.MathJax && MathJax.typesetPromise) MathJax.typesetPromise([results]);
  } catch (err) {
    stats.textContent = "Failed to find: " + err.message;
  }
}

async function find() {
  const q = input.value.trim();
  if (!q) return;
  currentQuery = q;
  await load(q, 1);
}

document.getElementById("btn").addEventListener("click", find);
input.addEventListener("keydown", (e) => { if (e.key === "Enter") find(); });
document.getElementById("sigma").addEventListener("click", async () => {
  await find();
  if (lastHits.length > 0) window.open(linkScholar(lastHits[0].title), "_blank");
});