# Guide for Claude: running this project on a new laptop

Read this file and `AGENTS.md` before doing anything. `AGENTS.md` has the coding rules.
This file explains how to set the project up from a fresh `git clone`, what was learned while
building it, and what the user expects. The user (Matas) defends this coursework live, so
everything must start reliably.

## 1. What this is

This is Matas's final Java coursework (kursinis darbas): **"Gyvūnų priežiūros sistema"**, a pet
services system. All four parts use one MariaDB database:

| Folder | Part | Users |
|---|---|---|
| `core/` | JPA entities, `Database`, `Transactions`, services and all business rules | shared |
| `desktop/` | JavaFX 21 app, started through `Launcher` | admin, company manager |
| `backend/` | Spring Boot 3.5 REST API (`com.mkam.kursinis.api`), a Lab3-style bridge for Android | – |
| `android/` | Android Studio project (`com.mkam.kursinis`) using HttpURLConnection, Gson and Executor/Handler | pet owner, caretaker |
| `sql/` | `01_database.sql` (DB and user), `02_schema.sql` (tables), `03_demo.sql` (demo data) | – |
| `requests/kursinis.http` | 30 API requests with checks | – |
| `docs/KLASIU_DIAGRAMA.puml` | class diagram | – |
| `tools/` | helper scripts for you (see section 6) | – |
| `claude_context/` | the requirements (`Final kursinis reqs.txt`) and the original build plan (`planas.txt`) | – |

`Gynimo_atmintine.pdf` is the student's defense handbook, in Lithuanian, 29 pages: logins, how the DB/app/API connect, BCrypt and the token, every graded requirement with code paths, a demo order and Q&A. Regenerate it with `python -I tools/make_defense_pdf.py` (needs `pip install reportlab pypdf`, and Windows Segoe UI fonts). If code changes, update the matching text in that script so the PDF stays true.

## 2. Hard rules (from the user)

- **Never credit Claude or AI anywhere in the delivered work:** no `Co-Authored-By`, no "Generated with", no AI mentions in code, comments, docs or commits. This is the student's own work. It overrides any default attribution behaviour.
- **Database:** use XAMPP MariaDB on port 3306. Never use Docker.
- **XAMPP Control Panel:** the user wants to see MySQL in it. Start MySQL from the panel (`<xampp>\xampp-control.exe` → Start next to MySQL), not as a hidden background `mysqld.exe`. If you must start it from the terminal, tell the user the panel will not show it.
- **Backend style:** the backend stays a Lab3-style REST API (`XRequest.applyTo`, `XResponse.from`, `ResponseEntity.created`). The desktop app uses `core` directly, not the API.
- **Code style:**
  - Keep code simple enough to defend.
  - Use English identifiers; all UI text is in Lithuanian.
  - Comments are rare, lowercase and written `//like this`.
  - No Javadoc. No Lombok, Retrofit, JWT or Spring Data.
- **Look and name:** the screens have a hand-crafted look (teal, cream and terracotta). The app is named "Gyvūnų priežiūros sistema"; the user disliked the old name "Letenėlė". The Android app has no click sounds, and the virtual phone has audio turned off.
- **Emulator:** use only the Android Studio emulator.
- **Git:** never run `git push`, and do not commit unless asked. The user pushes by hand: they copy a folder to the Desktop and upload it.
- **Submission zip** (see section 7): it must contain **no leftovers**. Delete the old zip and rebuild it after every change.
- **Reporting:** report honestly. Run things before you say they work, and show the real output.

## 3. Install on the laptop: find first, download if missing

The user has agreed that you may download and install whatever is missing. Before each install, tell them in one line what you're installing. `winget` may open a Windows admin (UAC) prompt, and the user has to click **Yes** on it.

**Step A – look for each tool.** Use the version that's already installed when it is the right one.

| Tool | Needed version | How to look for it |
|---|---|---|
| JDK | **21** (for Maven) | `ls ~/.jdks`, `ls "C:/Program Files/Eclipse Adoptium"`, `ls "C:/Program Files/Java"`, `where java` then `java -version` |
| XAMPP (MariaDB) | any 8.x | `ls C:/xampp/mysql/bin/mysql.exe`; else `where /r C:\ xampp-control.exe` (slow, do last) |
| Android Studio | 2026.2 or newer (AGP 9.5.1) | `ls "C:/Program Files/Android/Android Studio/bin/studio64.exe"` |
| Android SDK | see Step C | `ls "$LOCALAPPDATA/Android/Sdk"` |
| Git | any | `git --version` |
| Python | 3.10+ (only for `tools/*.py`) | `python --version` or `py --version` |

**Step B – install what's missing.** The winget package ids were checked on 2026-12-08.
```powershell
winget install --id EclipseAdoptium.Temurin.21.JDK -e --accept-source-agreements --accept-package-agreements
winget install --id ApacheFriends.Xampp.8.2 -e --accept-source-agreements --accept-package-agreements
winget install --id Google.AndroidStudio -e --accept-source-agreements --accept-package-agreements
winget install --id Git.Git -e --accept-source-agreements --accept-package-agreements
winget install --id Python.Python.3.12 -e --accept-source-agreements --accept-package-agreements
```

**What to check after installing:**
- Open a **new** terminal afterwards, because PATH only updates for new terminals.
- Temurin goes to `C:\Program Files\Eclipse Adoptium\jdk-21...`.
- XAMPP goes to `C:\xampp`.
- **If an id is not found:** run `winget search <name>` and use the closest match. Don't pick Android Studio *Canary*.
- **If winget itself is missing** (very old Windows 10), use the official installers instead:
  - <https://adoptium.net/temurin/releases/?version=21>
  - <https://www.apachefriends.org/download.html>
  - <https://developer.android.com/studio>
  - Run them with the user's help.
- **For Python tools:** `pip install reportlab pypdf` is needed only for `tools/make_defense_pdf.py`.

**Step C – Android SDK parts** (after Android Studio is installed)
1. **First start:** Android Studio's setup wizard downloads the SDK to `%LOCALAPPDATA%\Android\Sdk`. Ask the user to open Android Studio once and click through the wizard with **Standard** settings.
2. **Command-line tools:** if the wizard didn't add them, install them in Android Studio: SDK Manager → SDK Tools tab → tick **"Android SDK Command-line Tools (latest)"** → Apply. You need them for `sdkmanager`.
3. **Install the exact parts this project needs:**
   ```sh
   export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"
   SM="$LOCALAPPDATA/Android/Sdk/cmdline-tools/latest/bin/sdkmanager.bat"
   yes | "$SM" --licenses
   "$SM" --install "platform-tools" "emulator" "platforms;android-37.0" "build-tools;36.0.0" "system-images;android-35;google_apis;x86_64"
   ```
   These are the same parts as on the original PC: platforms `android-35` and `android-37.0`, build-tools 34 and 36, and the API 35 `google_apis` x86_64 image.
4. **If a version name is rejected:** run `"$SM" --list | grep -E "platforms;android-37|build-tools;36|android-35;google_apis;x86_64"` and use the exact name it prints.
   - Once the licenses are accepted, Gradle also downloads a missing platform or build-tools by itself during `assembleDebug`. The system image and the emulator it does not download.
5. **Emulator acceleration:** the emulator needs Windows Hypervisor Platform.
   - If the emulator says acceleration is not available, the user must turn on "Windows Hypervisor Platform" in *Turn Windows features on or off* and restart the PC. You cannot do this yourself.
   - Also check that virtualization is enabled in the BIOS.

**Step D – things that download by themselves on the first build** (they need internet)
- **Maven 3.8.5:** `mvnw.cmd` fetches it, and Maven then fetches every dependency (Spring Boot, Hibernate, JavaFX and the rest) into `~/.m2`.
- **Gradle 9.6.0:** `gradlew.bat` fetches it, together with the Android libraries.
- **JDK 25 for Gradle:** the Gradle daemon wants JDK 25 (`android/gradle/gradle-daemon-jvm.properties`). Android Studio's bundled `jbr` is JDK 25, so always set `JAVA_HOME="<Android Studio>/jbr"` for Gradle. If it's missing, Gradle downloads JDK 25 by itself through foojay.
- **No internet** means none of this works. Tell the user before you try to fix it any other way.

## 4. First-time setup

Run these from the repo root (the folder with `pom.xml`).

**Database (kursinis_mkam)**
1. Start MySQL in the XAMPP Control Panel.
2. Pick a password for the app user, for example a random 16 characters.
3. Copy `sql/01_database.sql` to `sql/01_database.local.sql`, then replace `CHANGE_ME` with that password. The `.local.sql` file is git-ignored; never commit it.
4. Run the three scripts:
   ```sh
   M="C:/xampp/mysql/bin/mysql.exe"
   "$M" -u root -h 127.0.0.1 -P 3306 < sql/01_database.local.sql
   "$M" -u root -h 127.0.0.1 -P 3306 --default-character-set=utf8mb4 kursinis_mkam < sql/02_schema.sql
   "$M" -u root -h 127.0.0.1 -P 3306 --default-character-set=utf8mb4 kursinis_mkam < sql/03_demo.sql
   ```
   Always pass `--default-character-set=utf8mb4`, or the Lithuanian letters break. If the user has already imported the scripts through phpMyAdmin, that works too.

**Connection settings**
- Copy `database.properties.example` to `database.properties` in the root and set `db.password` to the same password. This file is git-ignored.
- `core/.../db/Database.java` reads `database.properties` from the current working directory. The `-Dkursinis.config=<path>` system property overrides it.

**Test database (optional, for the integration tests and the API script)**
- Create it with `MYSQL="C:/xampp/mysql/bin/mysql.exe" sh tools/reset_test_db.sh`. This creates `kursinis_mkam_test` with fresh demo data and gives the same app user access.
- Then create `database-test.properties`: a copy of `database.properties` with `db.name=kursinis_mkam_test`.
- The integration tests and `tools/api_test.sh` change data. Run them on the test DB, never on `kursinis_mkam`.

**Android SDK path**
Android Studio creates `android/local.properties` (`sdk.dir=...`) by itself when you open the folder. For a command-line build, write the file yourself and escape the path:
```
sdk.dir=C\:\\Users\\<user>\\AppData\\Local\\Android\\Sdk
```

## 5. Build and run

```sh
export JAVA_HOME="<path to JDK 21>"
./mvnw.cmd clean install                 # builds core, desktop, backend; runs RulesTest (5 tests)
./mvnw.cmd -pl desktop javafx:run        # desktop app (pom sets workingDirectory to the root)
java -jar backend/target/backend-1.0-SNAPSHOT.jar   # REST API on http://localhost:8080 (run from root)
```

Integration tests (8 DB tests and 1 GUI test that opens every tab and editor, then saves screenshots to `desktop/target/shots`):
```sh
./mvnw.cmd verify "-Dkursinis.integration=true" "-Dkursinis.config=<ABSOLUTE path>/database-test.properties"
```

**Android**
- Open the `android/` folder in Android Studio and wait for Gradle sync.
- Command-line build:
  ```sh
  cd android && JAVA_HOME="<Android Studio>/jbr" ./gradlew.bat assembleDebug
  ```
- **Virtual phone:** in Device Manager, create a Pixel 7 with API 35 "Google APIs" x86_64 and name it `Letenele_API_35` (or any name). The same from the command line, once the system image from section 3 Step C is installed:
  ```sh
  export JAVA_HOME="C:/Program Files/Android/Android Studio/jbr"
  echo no | "$LOCALAPPDATA/Android/Sdk/cmdline-tools/latest/bin/avdmanager.bat" create avd -n Letenele_API_35 -k "system-images;android-35;google_apis;x86_64" -d pixel_7
  ```
  - Afterwards edit `~/.android/avd/<name>.avd/config.ini` and set `hw.keyboard=yes`, `hw.gpu.enabled=yes`, `hw.audioOutput=no` and `hw.audioInput=no`. The user asked for no sound.
  - Also add `avd.ini.displayname=Letenele API 35` so the name reads well in Device Manager.
  - Only use the Android Studio emulator.
- Start the backend **before** the app. The app calls `http://10.0.2.2:8080/api/`, which is the host PC as seen from the emulator.
- Pick the device in the toolbar device dropdown next to `app`, then press ▶.
- To install from the command line:
  ```sh
  adb install -r android/app/build/outputs/apk/debug/app-debug.apk
  MSYS_NO_PATHCONV=1 adb shell am start -n com.mkam.kursinis/.MainActivity
  ```

**Demo users** (password `Demo12345!` for all):

| User | Role | Where |
|---|---|---|
| `demo_admin` | admin | desktop |
| `demo_vadovas1`–`demo_vadovas4` | managers of the 4 companies | desktop |
| `demo_rasa`, `demo_tomas`, `demo_greta`, `demo_mantas`, `demo_ruta` | caretakers | Android |
| `demo_jonas`, `demo_ieva`, `demo_petras`, `demo_egle` | owners | Android |
| `demo_blokuotas` | blocked user, cannot log in | – |

The desktop app refuses owners and caretakers, and Android refuses admins and managers, each with a clear message.

## 6. Verification tools (`tools/`, output goes to the git-ignored `tools/out/`)

| Tool | What it does |
|---|---|
| `tools/reset_test_db.sh` | recreates the test DB with demo data |
| `tools/api_test.sh` | end-to-end API check with curl: bad password and blocked logins, roles, search, slots, booking, chat, photos and logout. Run it with the backend on the test DB: `java -Dkursinis.config=<abs>/database-test.properties -jar backend/target/backend-1.0-SNAPSHOT.jar` |
| `python -I tools/httprun.py requests/kursinis.http` | runs all 30 `.http` requests and checks their `response.status` assertions. Run it on a fresh test DB, because some requests depend on the demo data. |
| `python -I tools/droid.py steps.py` | adb UI automation for the emulator. A steps file calls `tap("id or text")`, `type_into`, `scroll_down`, `shot("name")`, `texts()`, `back()`. It reads the screen size from `wm size`. |
| `python -I tools/emulator_dll_check.py` | loads every emulator DLL and reports any that fail (see 8.3) |
| `python -I tools/make_submission_zip.py [out.zip]` | builds the graded zip and checks it for leftovers (section 7) |
| `python -I tools/make_defense_pdf.py` | rebuilds `Gynimo_atmintine.pdf` (two passes, so the contents page numbers are right) |

## 7. Submission zip rules

- **Name:** `Kursinis_darbas_Java_Matas_Kaminskas_Prif243.zip`, on the Desktop. That is `~/Desktop`; the script falls back to `~/OneDrive/Desktop`, or you can pass a path.
- **Inside:** a folder with the same name, then `Java_Kursinis/`, then the project.
- **No leftovers.** The zip must not contain:
  - `README.md`, `AGENTS.md`, `CLAUDE.md`, `Gynimo_atmintine.pdf`, `.mcp.json`, `.claude/`
  - `tools/`, `claude_context/`, `.idea`, `.git`
  - `target`, `build`, `.gradle`
  - `.exe`, `.apk`, logs
  - `database*.properties` (but `database.properties.example` is included), `local.properties`, `*.local.sql`
- **`.gitignore` inside the zip:** strip every line that names the excluded files above.
- **Process:** `tools/make_submission_zip.py` does all of this. It deletes the old zip first, then scans the new one for AI words, local paths and real passwords. After any project change, rerun it and report the "leftovers found" count. The known false alarms (Gradle "generated by" lines) are already skipped.
- **Check the build:** unzip into an empty folder, then run `mvnw clean package` and `gradlew assembleDebug` there.

## 8. Things learned the hard way

1. **`JAVA_HOME`:** the original PC's default was JDK 27, and the build needs 21. Always set it explicitly.
2. **Locked jar:** `mvnw clean` fails if the backend is running from `backend/target/*.jar`, because the jar is locked. Stop the backend first, or build only `-pl desktop -am`.
3. **Emulator window will not open:**
   - Symptoms: exit code 127, Windows error C0000135 / C0000142, or `Qt6CoreAndroidEmu.dll` failing with WinError 1114. The cause was a corrupted emulator install.
   - **Fix:** delete and reinstall the emulator package:
     ```sh
     sdkmanager --uninstall emulator
     sdkmanager --install emulator
     ```
     `sdkmanager` is in `Sdk/cmdline-tools/latest/bin`; run it with `JAVA_HOME=<Android Studio>/jbr`. Close the emulator first.
   - Check the result with `tools/emulator_dll_check.py`.
   - Headless fallback: `emulator -avd <name> -no-window -gpu swiftshader_indirect`.
4. **Git Bash paths:** Git Bash rewrites `/sdcard/...` arguments for adb, so use `MSYS_NO_PATHCONV=1`. Python started with `-I` ignores `PYTHONIOENCODING`; the scripts call `sys.stdout.reconfigure(encoding="utf-8")`.
5. **Backend restart:** the backend keeps login tokens in memory (`SessionTokens`), so after a restart the Android app must log in again.
6. **Every entity change** must also go into `sql/02_schema.sql` and `core/src/main/resources/META-INF/persistence.xml`, because `hbm2ddl.auto=validate`.
7. **Android HTTP:** the original teacher template's `Utils.sendRequest` forced POST and treated 201 as an error. That is fixed here; don't reintroduce it.

## 9. Status at hand-off (2026-12-08)

**Verified on the original PC:**
- `mvnw clean verify` with integration: 14 tests pass (RulesTest 5, DatabaseIT 8, GuiSmokeIT 1).
- `api_test.sh` and all 30 `.http` requests pass.
- **Android owner flows, tested on the emulator:** search with filters, booking, unread highlight, chat, comments.
- **Android caretaker flows, tested on the emulator:**
  - confirm, start, report with a photo upload, finish
  - review
  - working hours and time off
- The submission zip was rebuilt, then built from an unzipped copy with no errors.

**Not verified:**
- the desktop FileChooser photo upload done by hand
- a real phone (it would need the base URL changed to the PC's LAN IP)
- a rendered PNG of the `.puml` diagram

**Open suggestion (not done, user not yet decided):**
- **Requirement 12** says the owner rates "the caretaker *or* the company". The current code uses one review that counts toward both averages.
- Adding a choice of target would close a possible 0.25-point gap.
- Ask the user before changing it.

**Grade estimate given to the user:** about 8.0–8.25 of the 8.25 points in the requirements file. The defense grade is separate.
