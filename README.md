2048 is a browser game foundation using Java, libGDX, and TeaVM.
Click or tap the board to move the marker.

Install JDK 21 and run `./mvnw verify` (`mvnw.cmd verify` on Windows).
Extract `browser/target/2048.zip`, run `python3 -m http.server 8000` in that
directory, and open <http://localhost:8000>.

## How to contribute

Fork the repository, make your changes, and submit a pull request.
Run `./mvnw verify` first to execute tests, Qulice, and archive checks.
Use `./mvnw test` to run tests while developing.
