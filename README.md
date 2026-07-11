# Krupa Care - Diagnostic Lab Management System (v2)

A Servlet + JSP + JDBC (DAO pattern) web application restructured to follow
the workflow of a real commercial Lab Information System (modelled on the
Ayuslab screens you shared), with a dark glassmorphism UI, a new color
system, and a glass logo with a spinning 3D background on the login page.
It's now a standard Maven project, deployable locally via Eclipse, via
Docker Compose, or hosted on Render.

---

## 1. What changed in this version

**Build & deployment**
- Converted to a standard **Maven** project (`pom.xml`, `src/main/java`,
  `src/main/webapp`) - no more manual "create a Dynamic Web Project and
  copy files in" step in Eclipse, and no more manually downloading the
  MySQL connector jar; both are declared as Maven dependencies now.
- `Dockerfile` rebuilt around `mvn package` instead of raw `javac`.
- Added `render.yaml` + `db/Dockerfile` + `RENDER_DEPLOY.md` for hosting
  on Render (as two services: a private MySQL service and a public web
  service, since Render doesn't offer managed MySQL).
- **The app now self-heals its own database schema on startup**
  (`DatabaseInitializer`, a `ServletContextListener`): it retries the
  database connection automatically if it isn't ready yet, and if the
  `users` table doesn't exist, it runs its own bundled copy of the schema
  (`src/main/resources/schema.sql`) over JDBC - no manual SQL script
  running, no wiping disks after a bad deploy. Every statement in that
  script is safe to run more than once.
- Added an unauthenticated **`/health`** endpoint that reports live
  database connectivity and exactly which tables exist, for fast
  diagnosis if something still looks wrong.

**Branding & visual design**
- Renamed to **Krupa Care**, package `com.krupacare`, database `krupacare`.
- New color system applied throughout: `primary #111827`, `secondary #6B7280`,
  `tertiary #2563EB`, `neutral #F9FAFB`, `surface #FFFFFF`, `onPrimary #FFFFFF`.
- A custom glassmorphic logo (a cross made of four gradient triangles with a
  translucent frosted panel and a test-tube icon in the center) rendered as
  inline SVG - used in the navbar and on the login/register screens.
- The login/register pages now have a **CSS 3D cube spinning continuously**
  in the background (pure CSS `transform-style: preserve-3d` + keyframe
  animation, no external 3D library needed), plus an orbiting ring for extra
  depth. Cards keep the frosted-glass look (`backdrop-filter: blur(...)`).

**Feature set reworked to match the reference product's structure**

| Nav item | What it does now |
|---|---|
| **Workspace** | Stat cards (today's revenue, orders today, total patients, total due) + a recent-orders table with Paid/Due badges, printed status, and a Details link - like the Ayuslab dashboard. |
| **Patients** | Multi-field search (name, patient no, mobile, email), CSV export, and separate "New Order" vs "Register Patient" actions. |
| **New Order** | Full two-section form: Patient Details (initial, name, gender, mobile with +91, email, age in years/months/days, address) and Test Order Details (registration type, referred-by doctor via a searchable type-ahead, reference center, lab no, insurance, a searchable multi-test picker with a live running total and a value/result box per test, provisional diagnosis, notes, remark, order date, emergency/medico-legal-case checkboxes, home/office collection). |
| **Register Patient** | The lighter "patient only, no tests yet" form. |
| **Reports** | Lab-order-level listing (date, printed status, patient, reg/lab no, the tests ordered) with Show/Print actions, filterable by patient no, lab no, mobile, and category. |
| **Bills** | A searchable ledger of every order (patient/mobile, patient no, bill no, lab no, status) with Paid/Due badges. |
| **Statistics ▾** | **Day Closing Summary**, **Bill Due Report**, **Receipts**, and **Revenue by Date Range** (pick a from-month/year and to-month/year and see total + category-wise revenue for that span) are all fully functional against your data. |
| **Settings ▾** | **Report Master** (add/edit/delete tests grouped by category, create new categories on the fly) and **Lab Test Price Lists** (bulk-edit every price in one form) are fully functional. Doctor and reference-center management screens were removed to keep the menu focused - those two lists still populate the "Referred by" and "Reference center" pickers on the New Order form from their seed data in `krupacare.sql`; add more there directly if needed. |

**A note on scope.** The reference screens you shared belong to a mature,
long-running commercial product with 40+ modules (WhatsApp integration, barcode
printing, corporate billing, insurance adjudication, outsourced lab
integrations, and so on). Rebuilding all of that isn't realistic here, so
I focused on making the *core clinical + billing workflow* (register a
patient → order tests → generate a bill → track it in reports/statistics →
manage your test catalog and pricing) work end-to-end and look the part,
while keeping every menu item from the reference visible so the navigation
feels complete. Anything not wired to real data says so plainly instead of
silently doing nothing.

---

## 2. Project structure

This is now a standard Maven web application - `pom.xml` at the root,
Java sources under `src/main/java`, and everything web-facing (JSPs, CSS,
`web.xml`) under `src/main/webapp`, exactly where Maven, Eclipse's m2e, and
`mvn package` all expect to find them.

```
KrupaCare/
├── pom.xml                          <- Maven build file (dependencies, WAR packaging)
├── Dockerfile                       <- builds the WAR with Maven, runs it on Tomcat 9
├── docker-compose.yml               <- runs the app + MySQL together locally, one command
├── render.yaml                      <- Render Blueprint (see RENDER_DEPLOY.md)
├── db/Dockerfile                    <- MySQL image with the schema baked in, for Render
├── RENDER_DEPLOY.md                 <- step-by-step Render hosting guide
├── .dockerignore / .gitignore
├── database/
│   └── krupacare.sql              <- reference copy; run manually if you ever need to
└── src/main/
    ├── resources/
    │   └── schema.sql              <- same schema, bundled into the WAR for self-initialization
    ├── java/com/krupacare/
    │   ├── model/        User, Doctor, RefCenter, TestType, Patient, PatientTest, Bill, BillItem
    │   ├── dao/           interfaces
    │   ├── dao/impl/       JDBC implementations
    │   ├── util/          DBUtil (connection), DatabaseInitializer (self-healing schema
    │   │                    setup on startup), PasswordUtil (hashing)
    │   └── servlet/        Register, Login, Logout, Dashboard, Patient, ReportMaster,
    │                        PriceList, Bill, Bills, Report, Statistics, HealthCheck
    └── webapp/
        ├── css/style.css                <- new color system + glass + 3D spin
        ├── login.jsp / register.jsp      <- glass logo + spinning 3D cube + show-password eye icon
        ├── navbar.jsp                    <- glass logo + Statistics/Settings dropdowns
        ├── stat_revenue_range.jsp        <- Revenue by Date Range (month-to-month)
        ├── dashboard.jsp                 <- Workspace: stats + recent orders
        ├── add_patient.jsp               <- New Order (full form)
        ├── register_patient.jsp          <- Register Patient (light form)
        ├── patient_list.jsp / patient_history.jsp
        ├── report_master.jsp / price_lists.jsp
        ├── reports.jsp / bills.jsp
        ├── stat_day_closing.jsp / stat_due_report.jsp / stat_receipts.jsp
        ├── bill_view.jsp                 <- printable order/invoice
        └── WEB-INF/web.xml
```

---

## 3. Fastest way to run it - Docker (one command)

If you have **Docker Desktop** installed, this is by far the easiest path -
it builds the app and starts MySQL together, with no Eclipse, no manually
downloading a JDBC driver, and no Tomcat install.

```bash
cd KrupaCare
docker compose up --build
```

Then open **http://localhost:8080/** and log in with `admin` / `admin123`.

What happens under the hood:
- A `mysql:8.0` container starts and automatically runs `database/krupacare.sql`
  on first boot (via Docker's `docker-entrypoint-initdb.d` convention).
- A second container builds the WAR with Maven (which resolves the servlet
  API and downloads the MySQL Connector/J driver from Maven Central) and
  runs it on Tomcat 9, serving on port 8080. The very first build takes a
  few minutes while Maven downloads dependencies; after that they're
  cached and rebuilds are much faster.
- The two containers are wired together automatically (`DBUtil.java` reads
  `DB_URL`/`DB_USER`/`DB_PASS` from environment variables that
  `docker-compose.yml` sets, so nothing needs editing).

To stop it: `Ctrl+C`, then `docker compose down` (add `-v` if you also want
to wipe the database volume and start fresh next time).

If `docker compose` isn't recognized, your Docker Desktop is older and uses
the standalone `docker-compose` command instead - same usage either way.

---

## 4. Setup steps (Eclipse + Tomcat + MySQL)

Use this path instead of Docker if you want to actively edit/debug the code
in an IDE, or don't have Docker installed. Because this is now a Maven
project, there's no more manual "create a Dynamic Web Project and copy
files in" step, and no more manually downloading the MySQL connector jar -
Maven (via `pom.xml`) handles both automatically.

### Step 1 - Create an empty database (schema loads itself)
In MySQL Workbench or the CLI, just create an empty database:
```sql
CREATE DATABASE krupacare;
```
That's it - you don't need to run `database/krupacare.sql` by hand. The
app creates all the tables, seed doctors/tests/reference centers, and the
default login the first time it starts up against this empty database
(see `DatabaseInitializer` in "What changed in this version" above). The
default login it creates is:
```
username: admin
password: admin123
```
(If you'd rather load the schema yourself ahead of time - for example to
inspect it before running the app - `database/krupacare.sql` is still
there and works exactly as before; the app will simply see the tables
already exist and skip its own initialization.)

### Step 2 - Import the project into Eclipse
1. Make sure you're using **Eclipse IDE for Enterprise Java and Web
   Developers** (it bundles m2e and the m2e-wtp connector, which is what
   lets Eclipse treat a Maven `war` project as a runnable web app).
2. File → Import → Maven → **Existing Maven Projects**.
3. Browse to the `KrupaCare` folder (the one with `pom.xml` in it) and
   finish the import.
4. Eclipse will download the dependencies listed in `pom.xml` (the servlet
   API and the MySQL connector) automatically the first time - watch the
   little progress indicator in the bottom-right corner.
5. Right-click the project → Properties → Project Facets, and confirm
   **Dynamic Web Module** is checked (m2e-wtp sets this up for you; if it's
   somehow missing, check it manually and set the runtime to Tomcat 9).

### Step 3 - Register Tomcat 9 (if you haven't already)
Window → Preferences → Server → Runtime Environments → Add → **Apache
Tomcat v9.0** → point it at wherever you've installed/extracted Tomcat 9.

### Step 4 - Update DB credentials (only needed for this path, not Docker)
Edit `src/main/java/com/krupacare/util/DBUtil.java`:
```java
private static final String DEFAULT_DB_URL  = "jdbc:mysql://localhost:3306/krupacare?useSSL=false&serverTimezone=UTC";
private static final String DEFAULT_DB_USER = "root";
private static final String DEFAULT_DB_PASS = "root";   // <-- change this
```
(These are only used as fallbacks when the `DB_URL`/`DB_USER`/`DB_PASS`
environment variables aren't set - which is the normal case for Eclipse,
and exactly why Docker/Render don't need this step.)

### Step 5 - Run
Right-click the project → Run As → Run on Server → pick your Tomcat 9 →
Finish. Log in with `admin` / `admin123`, or register a new staff account.

### Alternative: build a WAR and deploy it by hand
If you'd rather not use m2e-wtp, you can build the WAR from a terminal and
drop it straight into a standalone Tomcat install:
```
mvn clean package
```
This produces `target/krupacare.war`. Copy it into your Tomcat's
`webapps/` folder (rename it to `ROOT.war` if you want the app at
`http://localhost:8080/` instead of `http://localhost:8080/krupacare/`),
then start Tomcat normally (`bin/startup.sh` or `bin/startup.bat`). Since
this path doesn't go through Eclipse's environment, make sure
`DBUtil.java`'s defaults are correct before running `mvn clean package`.

---

## 5. Hosting it on Render

See **`RENDER_DEPLOY.md`** for the full walkthrough (it deploys the app as
a Docker web service alongside a MySQL private service, since Render
doesn't offer managed MySQL). Short version: push this repo to GitHub,
then in Render either use **New + → Blueprint** (reads `render.yaml`
automatically) or follow the manual dashboard steps in that file.

---

## 6. Patient number generation

Each patient gets an auto-generated `patient_no` right after the row is
inserted, in the format `YYMM` + a zero-padded sequence (e.g. `26070059`),
matching the look of the reference product's patient numbers. It's assigned
in `PatientDAOImpl.addPatient()` immediately after the insert, once the
auto-increment ID is known.

## 7. Ideas to extend further

- Bring back small admin screens for Referring Doctors / Reference Centers
  if you outgrow editing them directly in the database.
- Role-based access (ADMIN vs STAFF) - the `role` column on `users` is
  already there.
- Barcode generation for patient/sample labels.
- Export reports to Excel/PDF, or email/SMS the invoice to the patient.
