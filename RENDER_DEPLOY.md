# Deploying Krupa Care to Render

A quick, important caveat first: this guide was written without the ability
to actually test-deploy against Render's live infrastructure (no network
access in the environment that built this project). Everything below is
based on Render's documented, standard behavior for Docker-based services,
but if a field name or button has moved since this was written, the manual
path (Option B) will still get you there - Render's dashboard concepts
(Private Service, Web Service, environment variables, health checks)
change far less often than exact Blueprint YAML field names.

Render doesn't offer managed MySQL, so this deploys **two services**:
one private service running MySQL, one public web service running the app.
They talk to each other over Render's internal network, the same way
`db` and `web` talk to each other in `docker-compose.yml` locally.

---

## Before you start

1. Push this project to a GitHub (or GitLab) repository - Render deploys
   from a connected repo, not a direct zip upload.
2. Create a free Render account at render.com and connect your GitHub account.

---

## Option A - One-click Blueprint (try this first)

1. In the Render dashboard: **New +** → **Blueprint**.
2. Pick the repo you pushed this project to. Render will detect `render.yaml`
   at the repo root automatically.
3. Render shows you the two services it's about to create
   (`krupacare-db` and `krupacare-web`) - click **Apply**.
4. Wait for both to finish building (the db image builds fast; the web
   image takes a few minutes since Maven has to download dependencies
   the first time).
5. Once `krupacare-web` shows **Live**, open its URL (shown at the top of
   its page, something like `https://krupacare-web.onrender.com`) and log
   in with `admin` / `admin123`.

If Render's Blueprint parser rejects `render.yaml` with a schema error,
skip to Option B - it does the exact same thing by hand.

---

## Option B - Manual setup through the dashboard

### Step 1: Create the database as a Private Service
1. **New +** → **Private Service**.
2. Connect your repo. For "Language/Runtime", choose **Docker**.
3. Set **Dockerfile Path** to `db/Dockerfile` and **Docker Build Context**
   to `.` (the repo root) - this matters because the Dockerfile needs to
   reach `database/krupacare.sql`, which lives outside the `db/` folder.
4. Name it `krupacare-db`.
5. Add a **Disk** (Render calls it that in the service's Disks tab) mounted
   at `/var/lib/mysql`, at least 1 GB, so your data survives restarts.
6. Add environment variables:
   - `MYSQL_ROOT_PASSWORD` - set this to any password you choose (write it
     down, you'll need it in Step 2)
   - `MYSQL_DATABASE` - set to `krupacare`
7. Create the service and wait for it to build and start.

### Step 2: Create the app as a Web Service
1. **New +** → **Web Service**.
2. Connect the same repo. Runtime: **Docker**.
3. **Dockerfile Path**: `Dockerfile` (the one at repo root). **Docker Build
   Context**: `.`
4. Name it `krupacare-web`.
5. Add environment variables:
   - `DB_URL` = `jdbc:mysql://krupacare-db:3306/krupacare?useSSL=false&serverTimezone=UTC`
     (use whatever you named the private service in Step 1 in place of
     `krupacare-db` if you called it something else - Render private
     services are reachable by other services in the same project using
     the service's name as the hostname)
   - `DB_USER` = `root`
   - `DB_PASS` = the exact same password you set for `MYSQL_ROOT_PASSWORD`
     in Step 1
6. Set **Health Check Path** to `/login.jsp`.
7. Create the service. Render builds the Docker image (Maven compiles the
   WAR inside the build, same as running it locally) and starts it.
8. Once it says **Live**, open the service's URL and log in with
   `admin` / `admin123`.

---

## The app now self-heals its own database schema

Two of the most common deployment failures used to require manual
intervention. Neither one does anymore:

- **The database not being ready yet when the app starts.** On startup,
  the app now retries its database connection automatically (up to 15
  attempts, spaced 4 seconds apart) in a background thread, so a slow-to-
  boot MySQL service no longer causes a permanent failure - it just takes
  a little longer to become usable.
- **The schema never getting loaded.** The app carries its own copy of
  `krupacare.sql` (as `schema.sql`, bundled into the WAR) and checks for
  the `users` table on every startup. If it's missing - whether this is a
  genuinely fresh database, or an earlier deploy left the disk in a
  half-initialized state - the app runs the schema itself over the same
  JDBC connection it already uses for everything else. Every statement in
  that script is safe to run more than once (`CREATE TABLE IF NOT EXISTS`,
  and each statement is executed individually so one harmless "already
  exists" error can't stop the rest from running).

In short: as long as `DB_URL`/`DB_USER`/`DB_PASS` point at a real,
reachable MySQL instance, the app guarantees its own schema exists. You
should no longer need to manually wipe a disk or re-run the SQL script by
hand after a deploy.

You can watch this happen in the **Logs** tab of your web service on
Render right after a deploy - look for lines starting with
`[KrupaCare DatabaseInitializer]`.

---

## Diagnosing anything that still looks wrong

Visit **`https://<your-web-service-url>/health`** - an unauthenticated
diagnostic page that reports, live:
- Whether the app can actually connect to the database right now
- Which expected tables exist vs. are missing
- The exact underlying database error, if there is one

If `/health` ever shows tables as missing despite the self-healing
described above, it means the database itself isn't reachable at all yet
(check the log lines mentioned above) rather than a schema problem - the
two most likely causes at that point are a genuinely wrong `DB_URL`/
`DB_USER`/`DB_PASS`, or the database service not being started at all.

## Things that commonly go wrong

- **Free-tier limits.** Render's free tier historically doesn't include
  persistent disks or private services on all plan tiers - if you don't
  see a Disk option, or the private service type isn't available on your
  plan, you may need a paid Starter plan for the database service
  specifically. Check Render's current pricing page for what your account
  supports.
- **Wrong DB_URL hostname.** The hostname in `DB_URL` must exactly match
  whatever you named the private service in Render, not `localhost` and
  not `db` (that name is only meaningful inside `docker-compose.yml` for
  local use).
- **Cold starts on free tier.** Free web services on Render spin down after
  inactivity and take 30-60 seconds to wake back up on the next request -
  this is normal Render behavior, not a bug in the app.

---

## Running it locally (unchanged)

Both of these still work exactly as before - Render doesn't change your
local workflow:

- **Docker Compose:** `docker compose up --build`, then
  `http://localhost:8080/`
- **Eclipse + Tomcat:** see `README.md`

