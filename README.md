[![mvn](https://github.com/eshabakhov/2048/actions/workflows/mvn.yml/badge.svg)](https://github.com/eshabakhov/2048/actions/workflows/mvn.yml)
[![Java](https://img.shields.io/badge/Java-21-blue.svg)](https://jdk.java.net/java-se-ri/21)
[![Qulice](https://img.shields.io/badge/Qulice-0.36.0-blue.svg)](pom.xml)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

**2048** is a browser game foundation built with Java, libGDX, and TeaVM
for future publication on Yandex Games. Move tiles with arrow keys, WASD,
or swipes on the board.

Progress and the best score are saved locally in the browser after each move
and restart. Reloading restores the board, scores, and victory state. Restarting
keeps the best score. Missing, invalid, or unsupported saves start a fresh game;
if browser storage is unavailable or full, play can continue without saving.

Tiles slide into place, merged tiles pulse, and the new tile then grows into view.
Movement commands received during an animation are ignored. Restart takes effect
immediately. Switching tabs or resizing finishes the visual transition while
preserving the completed move and its saved score.

The Yandex Games SDK selects the Russian or English interface automatically.
Local loopback and private-network servers work without the SDK.

Install JDK 21, then build and verify the game:

```sh
./mvnw verify
```

On Windows, use `mvnw.cmd verify`. Extract `browser/target/2048.zip`,
open a terminal in the extracted directory, and start a static server:

```sh
python3 -m http.server 8000
```

Open <http://localhost:8000> to play.

## How to contribute

Fork the repository and create a branch for your changes. Run the tests
while developing:

```sh
./mvnw test
```

Before submitting a pull request, run `./mvnw verify` to execute tests,
Qulice, and archive checks. Describe the change and how you tested it
in the pull request. With Node.js 24, also run the browser boundary tests:

```sh
node browser/src/test/js/platform.test.cjs
node browser/src/test/js/raster.test.cjs
```
