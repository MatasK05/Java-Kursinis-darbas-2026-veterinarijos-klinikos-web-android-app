# Gyvūnų priežiūros sistema

Matas Kaminskas, PRIf-24/3. Kursinis darbas.

Sistema jungia gyvūnų savininkus su paslaugų teikėjais: kirpyklomis, veterinarijos klinikomis, auklėmis, vedžiotojais ir dresuotojais. Ją sudaro trys dalys, kurios naudoja tą pačią MariaDB duomenų bazę:

- **Darbalaukio programa (JavaFX)** – administratoriui ir įmonės vadovui.
- **REST API (Spring Boot)** – tiltas tarp Android programėlės ir duomenų bazės, toks pat kaip LAB3.
- **Android programėlė** – gyvūnų savininkui ir prižiūrėtojui.

Bendros taisyklės (validavimas, teisės, laisvi laikai, įvertinimai) yra `core` modulyje. Jį naudoja ir darbalaukio programa, ir API, todėl ta pati taisyklė niekur neparašyta du kartus.

## Projekto dalys

| Aplankas | Kas jame |
|---|---|
| `core/` | JPA esybės, `Database`, `Transactions`, validavimas, servisai (rezervacijos, kalendorius, paieška, pokalbiai, atsiliepimai, komentarai) |
| `desktop/` | JavaFX langai: prisijungimas, skirtukai, redagavimo formos, pokalbis, vykdymo žurnalas, grafikas |
| `backend/` | Spring Boot valdikliai ir JSON klasės (`...Request.applyTo`, `...Response.from`, kaip LAB3) |
| `android/` | Android Studio projektas (dėstytojos šablonas: `HttpURLConnection` + Gson + `Executor`/`Handler`) |
| `sql/` | DB paskyra, lentelės ir demonstraciniai duomenys |
| `requests/kursinis.http` | API užklausų pavyzdžiai su patikrinimais |
| `docs/KLASIU_DIAGRAMA.puml` | klasių diagrama |

## Reikia

- JDK 21 (Maven ir JavaFX atskirai diegti nereikia, naudojamas `mvnw.cmd`).
- XAMPP su MariaDB („MySQL“), prievadas 3306.
- Android Studio ir emuliatorius (Android 11 / API 30 ar naujesnis).

## 1. Duomenų bazė

1. XAMPP paleiskite **MySQL** ir **Apache** (Apache reikia tik phpMyAdmin).
2. Nukopijuokite `sql/01_database.sql` į `sql/01_database.local.sql` ir pakeiskite `CHANGE_ME` į savo slaptažodį.
3. phpMyAdmin per **Import** importuokite `01_database.local.sql`.
4. Pasirinkite bazę **kursinis_mkam** ir importuokite `02_schema.sql`, po to `03_demo.sql`.

Demo importas skirtas tuščiai bazei – antrą kartą jis nieko nepakeis. Programos lentelių nekuria (`hbm2ddl.auto=validate`), todėl kiekvienas esybės pakeitimas turi būti ir `02_schema.sql`.

## 2. Prisijungimo nustatymai

Nukopijuokite `database.properties.example` į `database.properties` šalia `pom.xml`:

```properties
db.host=localhost
db.port=3306
db.name=kursinis_mkam
db.user=kursinis_app
db.password=TAS_PATS_SLAPTAZODIS_KAIP_SQL_KOPIJOJE
```

## 3. Paleidimas

Terminale, aplanke su `pom.xml`:

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd -pl desktop javafx:run
java -jar backend\target\backend-1.0-SNAPSHOT.jar
```

Pirma komanda sukompiliuoja visus modulius ir paleidžia testus. Antra atveria darbalaukio programą, trečia paleidžia API adresu `http://localhost:8080`.

**Android:** Android Studio atverkite aplanką `android`, paleiskite emuliatorių ir spauskite ▶. Programėlė kreipiasi į `http://10.0.2.2:8080/api/` – emuliatoriuje tai yra kompiuteris, kuriame veikia API. Todėl prieš tai turi būti paleistas backend.

## Demonstraciniai naudotojai

Visų slaptažodis: `Demo12345!`

| Naudotojas | Rolė | Kur jungtis | Pastaba |
|---|---|---|---|
| `demo_admin` | Administratorius | darbalaukis | mato ir valdo viską |
| `demo_vadovas1` … `demo_vadovas4` | Įmonės vadovas | darbalaukis | „Laiminga letena“, „Sveikas snukutis“, „Letenų akademija“, „Auklė Rūta“ |
| `demo_rasa`, `demo_tomas` | Prižiūrėtojas | Android | „Laiminga letena“ |
| `demo_greta`, `demo_mantas`, `demo_ruta` | Prižiūrėtojas | Android | kitos įmonės |
| `demo_jonas`, `demo_ieva`, `demo_petras`, `demo_egle` | Gyvūno savininkas | Android | Vilnius, Kaunas, Klaipėda |
| `demo_blokuotas` | Gyvūno savininkas | – | užblokuotas, prisijungti negali |

Darbalaukis įleidžia tik administratorių ir vadovą, Android – tik savininką ir prižiūrėtoją. Kiti gauna aiškų pranešimą, kur jungtis.

## Kur ką rasti (reikalavimai)

| Reikalavimas | Kur |
|---|---|
| Prisijungimas, BCrypt | `AuthService`, `Passwords`; API grąžina žetoną, Android jį siunčia `Authorization` antraštėje |
| Rolės ir matomumas | `AccessRules` – vadovas mato tik savo įmonę, savininkas tik savo gyvūnus ir rezervacijas |
| Administratoriaus CRUD | darbalaukio skirtukas „Visi duomenys“ – visos 17 lentelių |
| Paieška: 10 filtrų ir 4 rikiavimai | `ServiceSearch`, `GET /api/services/search`, Android „Paslaugų paieška“ |
| Paslaugos, „neaktyvi“ vietoj trynimo | `CompanyService`, `DataStore.delete`, skirtukas „Paslaugos“ |
| Kalendorius: darbo laikas, pertraukos, atostogos, gyvūnų skaičius | `AvailabilityService`, skirtukas „Kalendorius“, langas „Darbo grafikas“, Android „Darbo grafikas“ |
| Rezervacijų būsenos | `ReservationStatus.canChangeTo`, `ReservationService.changeStatus` |
| Pokalbis, neperskaitytos paryškintos | `MessageService`, darbalaukio „Pokalbis“, Android pokalbis (geltonos žinutės ir kortelės) |
| Vykdymo žurnalas, nuotraukos, incidentai | `ReportService`, darbalaukio „Vykdymo ataskaita“ (FileChooser), Android nuotraukų pasirinkimas |
| Atsiliepimai 1–5 | `ReviewService`, `RatingService` (vidurkis tik iš aktyvių) |
| Rekursyvūs komentarai | `CommentService.tree`, darbalaukio `TreeView`, Android atitraukti atsakymai |

## Testai

```powershell
.\mvnw.cmd clean verify
```

Paleidžia taisyklių testus (`RulesTest`). Testai su tikra DB ir JavaFX langais (`DatabaseIT`, `GuiSmokeIT`) paleidžiami tik nurodžius atskirą testinę bazę, kad nesugadintų tikrų duomenų:

```powershell
.\mvnw.cmd verify "-Dkursinis.integration=true" "-Dkursinis.config=database-test.properties"
```

## Jei nepasileidžia

| Problema | Sprendimas |
|---|---|
| Java versijos klaida | `.\mvnw.cmd -version` turi rodyti Java 21. Patikrinkite `JAVA_HOME`. |
| Neprisijungia prie DB | Ar veikia MySQL, ar teisingas prievadas, naudotojas ir slaptažodis `database.properties`. |
| Schema validation klaida | Bazėje trūksta lentelių – importuokite `sql/02_schema.sql`. |
| Android rodo „Nepavyko prisijungti prie serverio“ | Paleiskite backend ir patikrinkite, ar veikia `http://localhost:8080/api/services/search` (turi grąžinti 401). |
| Emuliatorius iškart užsidaro (langas neatsidaro) | Android Studio → SDK Manager → SDK Tools: nuimkite **Android Emulator**, spauskite Apply, tada vėl uždėkite ir Apply (įdiegiamas iš naujo). |

Šiame projekte žetonus API laiko atmintyje, todėl po backend perkrovimo Android programėlėje reikia prisijungti iš naujo. JWT nenaudojau, nes kursiniam darbui to užtenka ir taip paprasčiau paaiškinti.
