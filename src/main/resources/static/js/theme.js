const toggleSwitch = document.getElementById("switch");
toggleSwitch.checked = document.body.classList.contains("dark");

function switchTheme(e) {
    const dark = e.target.checked;
    document.body.classList.toggle("dark", dark);
    try { localStorage.setItem("theme", dark ? "dark" : "light"); } catch (err) {}
}
toggleSwitch.addEventListener("change", switchTheme, false);