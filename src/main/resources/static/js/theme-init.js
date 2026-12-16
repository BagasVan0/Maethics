(function () {
    var t = null;
    try { t = localStorage.getItem("theme"); } catch (e) {}
    if (t === null && window.matchMedia) {
        t = window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
    }
    if (t === "dark") document.body.classList.add("dark");
})();