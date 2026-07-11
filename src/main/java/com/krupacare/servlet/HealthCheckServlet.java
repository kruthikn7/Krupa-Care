package com.krupacare.servlet;

import com.krupacare.util.DBUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * GET /health
 *
 * An unauthenticated diagnostic page that checks whether the app can
 * actually reach and use its database - deliberately NOT behind a login
 * check, since if the database is the problem, login itself may be
 * affected too. Exists purely to answer "why is registration/login
 * failing" without needing to dig through server logs, especially useful
 * right after a fresh deploy (Docker, Render, or otherwise).
 *
 * Shows: whether a connection succeeds, which expected tables exist vs.
 * are missing, and the exact exception message if something's wrong.
 * The DB host/port/database name are shown (useful to confirm you're
 * pointed at the service you think you are); the password is never shown.
 */
@WebServlet("/health")
public class HealthCheckServlet extends HttpServlet {

    private static final String[] EXPECTED_TABLES = {
            "users", "doctors", "ref_centers", "tests", "patients",
            "patient_tests", "bills", "bill_items"
    };

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'>");
        out.println("<title>Krupa Care - Health Check</title>");
        out.println("<style>");
        out.println("body{font-family:'Segoe UI',Arial,sans-serif;background:#111827;color:#F9FAFB;padding:30px;max-width:800px;margin:0 auto;}");
        out.println("h1{color:#60A5FA;} .ok{color:#34D399;font-weight:700;} .bad{color:#F87171;font-weight:700;}");
        out.println("table{width:100%;border-collapse:collapse;margin-top:14px;} td,th{padding:8px 10px;border-bottom:1px solid #374151;text-align:left;font-size:13px;}");
        out.println("th{color:#9CA3AF;text-transform:uppercase;font-size:11px;}");
        out.println("pre{background:#1F2937;padding:14px;border-radius:8px;overflow-x:auto;font-size:12px;color:#FCA5A5;white-space:pre-wrap;}");
        out.println("code{background:#1F2937;padding:2px 6px;border-radius:4px;}");
        out.println("</style></head><body>");
        out.println("<h1>Krupa Care - Health Check</h1>");

        out.println("<p>JDBC URL in use: <code>" + maskPassword(safeUrl()) + "</code></p>");

        Connection con = null;
        try {
            con = DBUtil.getConnection();
            out.println("<p>Database connection: <span class='ok'>SUCCESS</span></p>");

            List<String> found = new ArrayList<>();
            List<String> missing = new ArrayList<>();

            for (String table : EXPECTED_TABLES) {
                if (tableExists(con, table)) {
                    found.add(table);
                } else {
                    missing.add(table);
                }
            }

            out.println("<table><tr><th>Table</th><th>Status</th></tr>");
            for (String t : EXPECTED_TABLES) {
                boolean present = found.contains(t);
                out.println("<tr><td>" + t + "</td><td class='" + (present ? "ok" : "bad") + "'>"
                        + (present ? "FOUND" : "MISSING") + "</td></tr>");
            }
            out.println("</table>");

            if (!missing.isEmpty()) {
                out.println("<p style='margin-top:16px;'><span class='bad'>Some expected tables are missing.</span> "
                        + "This means the connection works, but <code>database/krupacare.sql</code> was never run "
                        + "against this database - either run it manually, or (if you're on Docker/Render with the "
                        + "provided init-script setup) the database's data volume/disk likely already had data on "
                        + "it from an earlier attempt, which causes MySQL to silently skip re-running the init "
                        + "script on later boots. Wiping that volume/disk and letting MySQL start completely fresh "
                        + "usually fixes it.</p>");
            } else {
                out.println("<p style='margin-top:16px;' class='ok'>All expected tables are present. The database itself looks healthy.</p>");
            }

        } catch (SQLException e) {
            out.println("<p>Database connection: <span class='bad'>FAILED</span></p>");
            out.println("<p>This is almost always one of:</p>");
            out.println("<ul>");
            out.println("<li>Wrong <code>DB_URL</code> / <code>DB_USER</code> / <code>DB_PASS</code> (check they "
                    + "match your actual MySQL service's hostname, username, and password exactly)</li>");
            out.println("<li>The database service isn't up yet (common right after a fresh deploy - MySQL can take "
                    + "30-60+ seconds to finish starting; try refreshing this page)</li>");
            out.println("<li>A firewall/network rule blocking the connection (e.g. wrong internal hostname on Render)</li>");
            out.println("</ul>");
            out.println("<p>Exact error from the driver:</p>");
            out.println("<pre>" + escapeHtml(e.toString()) + "</pre>");
        } finally {
            if (con != null) {
                try { con.close(); } catch (SQLException ignored) {}
            }
        }

        out.println("</body></html>");
    }

    private boolean tableExists(Connection con, String tableName) {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM " + tableName + " LIMIT 1")) {
            ps.executeQuery();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private String safeUrl() {
        String url = System.getenv("DB_URL");
        return url != null ? url : "jdbc:mysql://localhost:3306/krupacare?useSSL=false&serverTimezone=UTC (default - DB_URL env var not set)";
    }

    private String maskPassword(String url) {
        // JDBC URLs don't normally carry the password inline in this app's format,
        // but mask defensively in case a connection-string style with credentials is ever used.
        return url.replaceAll("(?i)password=[^&]*", "password=****");
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
