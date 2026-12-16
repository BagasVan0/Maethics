import { setView } from "./view.js";

const input = document.getElementById("q");

const color = ["#3369e8", "#d50f25", "#eeb211", "#3369e8", "#009925", "#d50f25"];
const logo = document.getElementById("logo");
const text = logo.textContent;
logo.textContent = "";
[...text].forEach((c, i) => {
  const w = color[i % color.length];
  const s = document.createElement("span");
  s.textContent = c;
  s.style.backgroundImage = "linear-gradient(180deg, color-mix(in srgb, " + w + " 55%, white) 0%, " + w + " 55%, color-mix(in srgb, " + w + " 70%, black) 100%)";
  logo.appendChild(s);
});
logo.addEventListener("click", () => {
  setView("home");
  input.value = "";
  input.focus();
});