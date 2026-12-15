[![mvn](https://github.com/eshabakhov/2048/actions/workflows/mvn.yml/badge.svg)](https://github.com/eshabakhov/2048/actions/workflows/mvn.yml)
[![Java](https://img.shields.io/badge/Java-21-blue.svg)](https://jdk.java.net/java-se-ri/21)
[![Qulice](https://img.shields.io/badge/Qulice-0.36.0-blue.svg)](pom.xml)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

**2048** is a browser game foundation built with Java, libGDX, and TeaVM
for future publication on Yandex Games. The current screen lets you move
an orange marker by clicking or tapping the board.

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
in the pull request.
