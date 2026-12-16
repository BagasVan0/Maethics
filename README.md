# Mæthic's

So, basically this is a small search engine for math papers that I built with Java Spring Boot. It ranks arXiv paper titles and authors using TF-IDF and cosine similarity, and includes LSA (latent semantic analysis) so related terms like "eigenvalue" and "spectrum" can find each other. Since this is for my portfolio, I chose to write all the search math from scratch without relying on any ML libraries.

## Yappers

I guess this is my portfolio for math-related stuff. My original idea was to build something around Hilbert space, but well, I ended up creating this search engine instead. It's not that far off though: papers become vectors, similarity is an inner product, and LSA is an orthogonal projection onto about 100 "theme" axes. So, please bear with what it is for now.

It searches the titles and authors of about 4,400 (updated into ~12k) arXiv math papers. No abstracts yet, so the LSA part is fairly modest.

**Run it:** you need Java 17+. Then `./mvnw spring-boot:run` and open http://localhost:8080. The data is already in `data/papers.tsv`, and `scripts/fetch_papers.py` refreshes it.

I'm going to develop this project slowly, though I honestly have no idea when. One thing's for sure: I'll keep updating it until it's ready to go live online, so stay tuned until it's perfect (at least in my eyes lol). By the way, here's how it looks:

![Demo light mode](screenshots/demo_light.gif)
![Demo dark mode](screenshots/demo_dark.gif)

## Thanks

- Thank you to arXiv for use of its open access interoperability.
- And special thanks to [firestackyt](https://github.com/firestackyt/Dark-Light-Mode-Switch) for letting me use his resources for the light/dark mode toggle bar. All credit and copyright go to him.

