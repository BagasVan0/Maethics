const input = document.getElementById("q");

const box = document.createElement("ul");
box.id = "suggest";
box.hidden = true;
document.body.appendChild(box);

let items = [];
let active = -1;
let timer;
let version = 0;

function close() {
    clearTimeout(timer);
    version++;
    box.hidden = true;
    items = [];
    active = -1;
}

function highlight() {
    [...box.children].forEach((li, i) => li.classList.toggle("active", i === active));
}

function show(words) {
    items = words;
    active = -1;
    box.innerHTML = "";
    for (const word of words) {
        const li = document.createElement("li");
        li.textContent = word;
        li.addEventListener("mousedown", (e) => {
            e.preventDefault();
            input.value = word;
            document.getElementById("btn").click();
            close();
        });
        box.appendChild(li);
    }
    const r = input.getBoundingClientRect();
    box.style.left = r.left + window.scrollX + "px";
    box.style.top = r.bottom + window.scrollY + "px";
    box.style.width = r.width + "px";
    box.hidden = words.length === 0;
}

input.addEventListener("input", () => {
    close();
    const q = input.value;
    const v = version;
    timer = setTimeout(async () => {
        try {
            const res = await fetch("/suggest?q=" + encodeURIComponent(q));
            if (!res.ok) return;
            const words = await res.json();
            if (v === version) show(words);
        } catch {}
    }, 150);
});

input.addEventListener("keydown", (e) => {
    if (e.key === "Enter") {
        if (!box.hidden && active >= 0) input.value = items[active];
        close();
    } else if (e.key === "Escape") {
        close();
    } else if (!box.hidden && (e.key === "ArrowDown" || e.key === "ArrowUp")) {
        e.preventDefault();
        const step = e.key === "ArrowDown" ? 1 : -1;
        active = (active + step + items.length) % items.length;
        highlight();
    }
});

input.addEventListener("blur", close);
window.addEventListener("resize", close);