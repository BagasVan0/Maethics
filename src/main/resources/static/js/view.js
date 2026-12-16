export function setView(view) {
    document.body.classList.remove("home", "result");
    document.body.classList.add(view);
}