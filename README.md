# CipherLab - InfoSec Project
Ciphers: Porta, Baconian, Four-Square, Trifid. Each tab has the theory (algorithm, limitations, attacks, countermeasures, real-life use), a live demo and an attack demo.

## Live site (GitHub Pages)
`index.html` + `ciphers.js` run entirely in the browser, so the site works on GitHub Pages.

## Java implementation
The cipher logic was written in Java first (`src/`): Porta.java, Baconian.java, FourSquare.java, Trifid.java, Util.java, plus a small web server in Main.java.
`ciphers.js` is a direct port of those classes and gives identical output.

Run the Java version locally (JDK 11+): `run.bat` on Windows or `./run.sh` on Mac/Linux, then open http://localhost:9090
(this uses `web/index.html`, which talks to the Java server).
