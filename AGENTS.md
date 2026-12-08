# Project-wide coding instructions

Apply these rules to all code and documents in this repository: the Maven
modules (`core`, `desktop`, `backend`), the Android project (`android`), SQL
scripts and docs.

## Authorship

- This is a student's own coursework. Never credit Claude, any AI model or any
  AI tool anywhere.
- Do not add `Co-Authored-By`, "Generated with", "AI-assisted" or similar lines
  to commits, code, comments, README, docs, diagrams or `.http` files.
- Do not mention prompts, agents, plans or this file inside the delivered work.
- Do not commit `AGENTS.md`, `planas.txt` or other personal notes into the
  submission archive.

## Write like the student

- Identifiers (classes, fields, methods, DB columns) are English: camelCase in
  Java, snake_case in SQL with named constraints (`fk_`, `uk_`, `ck_`).
- Everything the user sees is Lithuanian: labels, buttons, dialogs, error
  messages, enum display names, README and docs.
- Docs and README are short, practical and in Lithuanian, in first person where
  a decision is explained (for example "Šiame projekte palikau…").
- Comments are rare, short and lowercase, with no space after `//`, placed above
  the block they describe: `//sync owner`, `//check free slot`, `//hash password`.
- No Javadoc, no decorative comment banners, no comments explaining obvious
  syntax.

## Simple enough to defend

- The student must be able to explain every class in about a minute. Prefer
  plain, boring code over clever code.
- Use plain JPA (`EntityManager`, JPQL), plain loops and `if` statements, small
  methods and clear names.
- One statement per line. Do not chain several setters on one line.
- Do not use Lombok, MapStruct, Retrofit, JWT, Spring Data repositories,
  reflection tricks or long stream chains.
- Do not add patterns, interfaces or layers that the task does not need.
- Reuse the working classes from the Lab3 baseline instead of reinventing them,
  but simplify them when they are harder to read than necessary.

## Readability and structure

- Keep methods focused on one task and classes focused on one responsibility.
- Separate UI handling, business logic and data access.
- Keep shared business rules and validation in one place (`core`), used by both
  the desktop app and the backend.
- Keep nesting shallow. Prefer guard clauses and early returns. Aim for no more
  than two nested control-flow levels in a method.
- Before nesting loops, check whether a map, set or precomputed lookup is
  clearer. Avoid scanning the same collection inside another loop.
- Extract genuinely repeated logic into named helpers; do not merge unrelated
  code just because it looks similar.

## Stack constraints

- JDK 21 (`C:\Users\Matas\.jdks\jdk-21.0.13.0.2+1`). The default `JAVA_HOME` is
  JDK 27, so set `JAVA_HOME` to JDK 21 before running Maven.
- Maven Wrapper, multi-module build, no JPMS `module-info.java`.
- JavaFX 21 for the desktop app (started through a separate `Launcher` class).
- Spring Boot 3.5.x for the backend, with DataSource/JPA auto-configuration
  excluded so it reuses `core`'s `Database` and DAOs, as in Lab3.
- Hibernate 6.6, MariaDB (XAMPP, port 3306), `hbm2ddl.auto=validate`. Every
  entity change must be added to `sql/02_schema.sql` and `persistence.xml`.
- Passwords are stored only as BCrypt hashes (`spring-security-crypto`).
- Android: the teacher's template style, `HttpURLConnection` + Gson +
  `Executor`/`Handler`, base URL `http://10.0.2.2:8080/`. Android Studio is
  installed in `C:\Program Files\Android\Android Studio`, the SDK is in
  `C:\Users\Matas\AppData\Local\Android\Sdk`.

## Workflow and verification

- Read the requirements and the Lab3 baseline before writing new code.
- Work in the phases from the plan. Build the affected modules after each phase
  and fix errors before continuing.
- Keep existing working functionality unless a change is requested.
- Never commit `database.properties`, `*.local.sql` or other local secrets.
- Report what changed, what was verified (with real command output) and what
  was not verified or is still missing. Do not claim something works without
  running it.
