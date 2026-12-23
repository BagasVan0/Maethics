const TRIVIA = [
  "Euler’s identity, e^(iπ) + 1 = 0, ties together five constants: 0, 1, e, i and π.",
  "Riemann Hypothesis (1859): all non-trivial zeros of ζ(s) should lie on Re(s) = 1/2. Still unproven.",
  "Fermat’s Last Theorem was posed in 1637 and finally proved by Andrew Wiles (published 1995).",
  "Gödel (1931): any consistent, sufficiently strong formal system has true statements it can’t prove.",
  "Turing’s 1936 paper “On Computable Numbers” introduced what we now call the Turing machine.",
  "Shannon’s 1948 paper “A Mathematical Theory of Communication” founded information theory.",
  "The Cooley–Tukey FFT (1965) cut the cost of the Fourier transform from O(n²) to O(n log n).",
  "Grigori Perelman proved the Poincaré conjecture, then declined both the Fields Medal and the $1M prize.",
  "Euclid showed around 300 BC that there are infinitely many primes.",
  "Euler solved the Basel problem in 1734: 1 + 1/4 + 1/9 + … = π²/6.",
  "Cosine similarity, the score you see here, is the cosine of the angle between two vectors.",
  "“Algorithm” comes from al-Khwarizmi, a 9th-century mathematician from Persia.",
  "1729 is the smallest number that is a sum of two cubes in two ways: 1³ + 12³ = 9³ + 10³.",
  "The Four Color Theorem (1976) was the first major theorem proved with heavy computer help.",
  "Noether’s theorem (1918) links every continuous symmetry in physics to a conservation law.",
  "A Möbius strip has just one side and one edge.",
  "0.999… is not “almost” 1. It is exactly 1.",
  "Hilbert spaces, the setting of LSA’s projections, extend Euclidean geometry to infinite dimensions.",
  "Legend says young Gauss summed 1 to 100 in seconds by pairing numbers that add up to 101.",
  "The Fields Medal is awarded every four years to mathematicians under 40.",
  "The Collatz conjecture has been checked up to about 2^68 and is still unproven.",
  "Cantor showed in 1874 that the real numbers are uncountable: some infinities are bigger than others.",
  "Brahmagupta described rules for arithmetic with zero in 628 CE.",
  "Of the seven Millennium Prize Problems, only the Poincaré conjecture has been solved.",
  "A googol is 10^100, a word coined by nine-year-old Milton Sirotta in 1920.",
  "Mæthic’s mixes TF-IDF and LSA: exact words and hidden themes both count.",
  "There's only 3 absolute answer in Math: 1, 0, or infinity that isn't infinite.",
  "What did you expect? This is nerds area's; not some booty licker sites.",
  "The developer of this project is willingly trying to become like that one blue idol programmer.",
  "In 1832, 20-year-old Évariste Galois stayed up all night writing out group theory before a duel over a woman. He died the next morning."
];
const PROMPT_TEXT = "Click here for Akali’s feet pict";
const START_WITH_PROMPT = true;

const triviaBox = document.getElementById("trivia");
const triviaText = document.getElementById("triviaText");
let triviaIndex = -1;
let triviaTimer = null;

function setTriviaText(text, isBait) {
  triviaText.textContent = text;
  triviaBox.classList.toggle("bait", isBait);
  triviaBox.title = isBait ? "" : text + "  (click for another)";
  triviaBox.style.opacity = "1";
}

function nextTrivia(fade) {
  let i;
  do { i = Math.floor(Math.random() * TRIVIA.length); } while (i === triviaIndex && TRIVIA.length > 1);
  triviaIndex = i;
  if (fade) {
    triviaBox.style.opacity = "0";
    setTimeout(() => setTriviaText(TRIVIA[i], false), 300);
  } else {
    setTriviaText(TRIVIA[i], false);
  }
}

function startTriviaTimer() {
  clearInterval(triviaTimer);
  triviaTimer = setInterval(() => nextTrivia(true), 20000);
}

triviaBox.addEventListener("click", () => {
  nextTrivia(true);
  startTriviaTimer();
});

if (START_WITH_PROMPT) {
  setTriviaText(PROMPT_TEXT, true);
} else {
  nextTrivia(false);
  startTriviaTimer();
}