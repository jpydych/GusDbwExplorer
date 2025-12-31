# GUS DBW (Dziedzinowe Bazy Wiedzy) Explorer

A lightweight tool to navigate and extract data from the GUS databases.

## Hints:
- Double-click on variable names to explore actual data series.
- The app fetches all data pages automatically, so it can take a while (e.g. for real estate prices provided for every powiat).
- Table columns support numeric sorting (click the header).
- Decimals (.0) are hidden only if the entire series consists of integers.
- API keys are saved in ~/.gusdbw.properties for future use.
- Data fetching is throttled (200 ms delay) to avoid 429 errors.

## Usage:
- If you want to build it by yourself: ./gradlew run
- If you want to just use it, you can download a precompiled jpackage installer (from the Releases tab) and use it as a normal app (only for Linux for this moment).
- You can also run the precompiled JAR, using your own JRE (>=17 is required).

## API Keys:                                                                                                                                                                        
While the application can be used without an API key, GUS imposes stricter (around 5x lower) rate limits on anonymous requests.
To avoid '429 Too Many Requests' errors during active usage, it is highly recommended to obtain an API key by filling out the form
at https://api.stat.gov.pl/Home/DBWApi (however, you should wait patiently, because in my case the key arrived by e-mail after ~12 hours).
Once received, enter it into the app once, and it will be remembered automatically.

If you want to read the API documentation by yourself (or experiment with it using the Swagger UI), look here:
https://api-dbw.stat.gov.pl/apidocs/index.html

## Packaging & Installers:
To generate native installers, use the following Gradle tasks. Note that `jpackage` requires the build to run on the target operating system:

- **Linux (Debian/Ubuntu)**: Run `./gradlew packageDeb` to create a `.deb` installer.
- **Windows**: Run `gradlew.bat packageExe` on a Windows machine (requires WiX Toolset) to create an `.exe`.
- **Portable Image**: Run `./gradlew packageApp` to create a simple directory with an executable (no installation required).

All output files will be found in `build/dist/`.

## Licensing:
The code is licensed under the MIT license, see the LICENSE file.
Made by Jan Pydych, with assistance from Gemini CLI.
