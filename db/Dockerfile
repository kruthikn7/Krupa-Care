# =========================================================
# Krupa Care - Database image (for Render)
#
# Render doesn't support docker-compose's volume-mount trick for
# auto-loading an init script, so this bakes krupacare.sql directly
# into the image at the same /docker-entrypoint-initdb.d/ path the
# official MySQL image scans on first startup - same effect, different
# mechanism. Build context for this Dockerfile must be the project
# root (see render.yaml's dockerContext), since it needs database/.
# =========================================================
FROM mysql:8.0
COPY database/krupacare.sql /docker-entrypoint-initdb.d/init.sql
