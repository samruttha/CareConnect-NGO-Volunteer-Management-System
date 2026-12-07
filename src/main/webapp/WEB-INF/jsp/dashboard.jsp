
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.ngo.volunteer.model.Activity" %>
<%@ page import="com.ngo.volunteer.model.ActivityRegistration" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Set" %>
<%@ page import="java.util.HashSet" %>
<%@ page import="java.util.ArrayList" %>

<%!
public String escapeHtml(String value) {
    if (value == null) {
        return "";
    }

    return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
}

public String getActivityEmoji(String icon, String title) {
    if (icon != null
            && !icon.trim().isEmpty()
            && !icon.contains("?")
            && !icon.contains("\uFFFD")) {
        return icon;
    }

    String text = title == null ? "" : title.toLowerCase();

    if (text.contains("food") || text.contains("meal")
            || text.contains("distribution")) {
        return "🍱";
    }

    if (text.contains("teach") || text.contains("education")
            || text.contains("child")) {
        return "📚";
    }

    if (text.contains("animal") || text.contains("pet")
            || text.contains("wildlife")) {
        return "🐾";
    }

    if (text.contains("clean") || text.contains("environment")
            || text.contains("green")) {
        return "🌱";
    }

    if (text.contains("health") || text.contains("medical")) {
        return "🩺";
    }

    if (text.contains("community") || text.contains("support")) {
        return "🤝";
    }

    return "💚";
}

public String findActivityLocation(List<Activity> activities, int id) {
    if (activities == null) {
        return "";
    }

    for (Activity activity : activities) {
        if (activity != null && activity.getActivityId() == id) {
            return activity.getLocation() == null
                    ? ""
                    : activity.getLocation();
        }
    }

    return "";
}
%>

<%
response.setCharacterEncoding("UTF-8");

response.setHeader(
        "Cache-Control",
        "no-cache, no-store, must-revalidate, private"
);
response.setHeader("Pragma", "no-cache");
response.setDateHeader("Expires", 0);

if (session.getAttribute("loggedInUserId") == null) {
    response.sendRedirect(
            request.getContextPath() + "/index.html?loginRequired=true"
    );
    return;
}

String userName =
        (String) session.getAttribute("loggedInUserName");

String userUsername =
        (String) session.getAttribute("loggedInUsername");

String userEmail =
        (String) session.getAttribute("loggedInUserEmail");

if (userName == null || userName.trim().isEmpty()) {
    userName = (String) request.getAttribute("userName");
}

if (userUsername == null) {
    userUsername = (String) request.getAttribute("userUsername");
}

if (userEmail == null) {
    userEmail = (String) request.getAttribute("userEmail");
}

if (userName == null || userName.trim().isEmpty()) {
    userName = "Volunteer";
}

if (userUsername == null) {
    userUsername = "";
}

if (userEmail == null) {
    userEmail = "";
}

List<Activity> activities =
        (List<Activity>) request.getAttribute("activities");

List<ActivityRegistration> registrations =
        (List<ActivityRegistration>) request.getAttribute("registrations");

if (activities == null) {
    activities = new ArrayList<Activity>();
}

if (registrations == null) {
    registrations = new ArrayList<ActivityRegistration>();
}

Set<Integer> registeredActivityIds = new HashSet<Integer>();

for (ActivityRegistration registration : registrations) {
    if (registration != null) {
        registeredActivityIds.add(registration.getActivityId());
    }
}

int registrationCount = registeredActivityIds.size();
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <meta http-equiv="Cache-Control" content="no-cache, no-store, must-revalidate">
    <meta http-equiv="Pragma" content="no-cache">
    <meta http-equiv="Expires" content="0">

    <title>CareConnect | Volunteer Dashboard</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/style.css">

    <style>
        :root {
            --cream: #FFF7CD;
            --peach: #FDC3A1;
            --coral: #FB9B8F;
            --pink: #F57799;
            --brown: #4b4038;
            --muted: #786d65;
            --border: #f0dfd3;
            --white: #ffffff;
            --green: #447b55;
            --red: #b94a48;
        }

        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            color: var(--brown);
            background: #fffaf3;
            font-family: "Creato Display", Arial, Helvetica, sans-serif;
        }

        button, input {
            font: inherit;
        }

        button {
            cursor: pointer;
        }

        button:disabled {
            opacity: 0.7;
            cursor: not-allowed;
        }

        .topbar {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 15px;
            flex-wrap: wrap;
            padding: 17px 5%;
            background: var(--cream);
            border-bottom: 1px solid var(--border);
        }

        .brand {
            color: var(--brown);
            font-size: 25px;
            font-weight: 800;
            text-decoration: none;
        }

        .brand span {
            color: var(--pink);
        }

        .topbar-right {
            display: flex;
            align-items: center;
            gap: 14px;
            flex-wrap: wrap;
        }

        .logout-button {
            border: 0;
            border-radius: 22px;
            padding: 10px 19px;
            color: var(--white);
            background: var(--brown);
            font-weight: 700;
        }

        .logout-button:hover {
            background: #66554a;
        }

        .hero {
            padding: 38px 5%;
            background: linear-gradient(120deg, var(--peach), var(--coral));
        }

        .hero-inner {
            max-width: 1200px;
            margin: auto;
        }

        .hero h1 {
            margin: 0 0 10px;
            font-size: clamp(27px, 4vw, 39px);
        }

        .hero p {
            max-width: 700px;
            margin: 0;
            line-height: 1.7;
        }

        .page-container {
            width: 90%;
            max-width: 1200px;
            margin: 28px auto 50px;
        }

        .stats-grid {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 18px;
            margin-bottom: 28px;
        }

        .stat-card {
            padding: 22px;
            background: var(--white);
            border: 1px solid var(--border);
            border-radius: 17px;
            box-shadow: 0 8px 24px rgba(75, 64, 56, 0.08);
        }

        .stat-label {
            color: var(--muted);
            font-size: 14px;
        }

        .stat-number {
            margin-top: 8px;
            font-size: 30px;
            font-weight: 800;
        }

        .tab-bar {
            display: flex;
            flex-wrap: wrap;
            gap: 9px;
            margin-bottom: 24px;
            padding: 7px;
            border-radius: 15px;
            background: var(--cream);
        }

        .tab-button {
            border: 0;
            border-radius: 10px;
            padding: 12px 17px;
            background: transparent;
            color: var(--brown);
            font-weight: 700;
        }

        .tab-button:hover {
            background: var(--peach);
        }

        .tab-button.active {
            background: var(--white);
            box-shadow: 0 3px 10px rgba(75, 64, 56, 0.08);
        }

        .dashboard-section {
            display: none;
        }

        .dashboard-section.active {
            display: block;
        }

        .section-heading {
            margin: 0 0 8px;
            font-size: 25px;
        }

        .section-description {
            margin: 0 0 22px;
            color: var(--muted);
            line-height: 1.6;
        }

        .activity-grid {
            display: grid;
            grid-template-columns: repeat(2, minmax(0, 1fr));
            gap: 20px;
        }

        .activity-card {
            display: flex;
            flex-direction: column;
            min-width: 0;
            padding: 22px;
            background: var(--white);
            border: 1px solid var(--border);
            border-radius: 18px;
            box-shadow: 0 8px 24px rgba(75, 64, 56, 0.08);
        }

        .activity-icon {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 55px;
            height: 55px;
            margin-bottom: 14px;
            border-radius: 16px;
            background: var(--cream);
            font-size: 27px;
        }

        .activity-card h3 {
            margin: 0 0 10px;
            overflow-wrap: anywhere;
        }

        .activity-category {
            align-self: flex-start;
            margin-bottom: 12px;
            padding: 6px 11px;
            border-radius: 20px;
            background: #fff0e5;
            font-size: 12px;
            font-weight: 700;
        }

        .activity-description {
            color: var(--muted);
            line-height: 1.6;
        }

        .activity-meta {
            font-size: 14px;
            line-height: 1.5;
            overflow-wrap: anywhere;
        }

        .activity-actions {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
            margin-top: auto;
            padding-top: 16px;
        }

        .btn-register,
        .btn-cancel,
        .btn-save {
            border: 0;
            border-radius: 22px;
            padding: 11px 16px;
            font-weight: 700;
        }

        .btn-register,
        .btn-save {
            background: var(--pink);
            color: var(--white);
        }

        .btn-register:hover,
        .btn-save:hover {
            background: #e75e84;
        }

        .btn-registered {
            background: #e5eee5;
            color: #356843;
            cursor: default;
        }

        .btn-cancel {
            background: #fff0ed;
            color: var(--brown);
            border: 1px solid var(--coral);
        }

        .btn-cancel:hover {
            background: var(--peach);
        }

        .table-wrap {
            overflow-x: auto;
            background: var(--white);
            border: 1px solid var(--border);
            border-radius: 16px;
            box-shadow: 0 8px 24px rgba(75, 64, 56, 0.08);
        }

        table {
            width: 100%;
            min-width: 760px;
            border-collapse: collapse;
        }

        th, td {
            padding: 14px 16px;
            text-align: left;
            border-bottom: 1px solid #f2e7df;
            vertical-align: middle;
        }

        th {
            background: var(--cream);
            font-size: 13px;
        }

        td {
            font-size: 14px;
            overflow-wrap: anywhere;
        }

        tbody tr:last-child td {
            border-bottom: 0;
        }

        .empty-state {
            padding: 30px 20px;
            text-align: center;
            background: var(--white);
            border: 1px dashed var(--peach);
            border-radius: 16px;
            color: var(--muted);
            line-height: 1.7;
        }

        .empty-state h3 {
            color: var(--brown);
        }

        .profile-card {
            max-width: 650px;
            padding: 26px;
            background: var(--white);
            border: 1px solid var(--border);
            border-radius: 18px;
            box-shadow: 0 8px 24px rgba(75, 64, 56, 0.08);
        }

        .form-group {
            margin-bottom: 18px;
        }

        .form-group label {
            display: block;
            margin-bottom: 7px;
            font-weight: 700;
        }

        .form-group input {
            width: 100%;
            padding: 12px 13px;
            color: var(--brown);
            border: 1px solid #e5d7ce;
            border-radius: 10px;
            background: #fffdf9;
        }

        .form-group input:focus {
            outline: 2px solid var(--peach);
            border-color: var(--coral);
        }

        .alert {
            display: none;
            margin-bottom: 18px;
            padding: 13px 16px;
            border-radius: 10px;
            line-height: 1.5;
        }

        .alert.success {
            display: block;
            background: #e8f4e8;
            color: #2e6538;
        }

        .alert.error {
            display: block;
            background: #fff0ed;
            color: #a33d36;
        }

        .site-footer {
            padding: 23px 5%;
            text-align: center;
            background: var(--cream);
            font-size: 13px;
        }

        @media (max-width: 760px) {
            .stats-grid,
            .activity-grid {
                grid-template-columns: 1fr;
            }

            .page-container {
                width: 92%;
            }

            .tab-button {
                flex: 1 1 auto;
            }

            .hero {
                padding: 30px 5%;
            }
        }
    </style>
</head>

<body>

<header class="topbar">
    <a class="brand" href="<%= request.getContextPath() %>/">
        Care<span>Connect</span>
    </a>

    <div class="topbar-right">
        <span>
            Welcome, <strong><%= escapeHtml(userName) %></strong>
        </span>

        <button type="button"
                class="logout-button"
                id="logoutButton">
            Logout
        </button>
    </div>
</header>

<section class="hero">
    <div class="hero-inner">
        <h1>Your Volunteer Dashboard</h1>
        <p>
            Make a difference in your community. Explore volunteer activities,
            manage your enrollments, and keep your profile up to date.
        </p>
    </div>
</section>

<main class="page-container">

    <div id="pageAlert"
         class="alert"
         role="status"
         aria-live="polite"></div>

    <div class="stats-grid">
        <div class="stat-card">
            <div class="stat-label">Available Activities</div>
            <div class="stat-number"><%= activities.size() %></div>
        </div>

        <div class="stat-card">
            <div class="stat-label">My Enrollments</div>
            <div class="stat-number" id="enrollmentCount"><%= registrationCount %></div>
        </div>

        <div class="stat-card">
            <div class="stat-label">Volunteer Account</div>
            <div class="stat-number">Active</div>
        </div>
    </div>

    <nav class="tab-bar" aria-label="Dashboard sections">
        <button type="button"
                class="tab-button active"
                data-target="overviewSection">
            Overview
        </button>

        <button type="button"
                class="tab-button"
                data-target="activitiesSection">
            Volunteer Activities
        </button>

        <button type="button"
                class="tab-button"
                data-target="enrollmentsSection">
            My Enrollments
        </button>

        <button type="button"
                class="tab-button"
                data-target="profileSection">
            My Profile
        </button>
    </nav>

    <!-- OVERVIEW -->
    <section id="overviewSection" class="dashboard-section active">
        <h2 class="section-heading">Welcome to CareConnect</h2>

        <p class="section-description">
            Thank you for volunteering. Explore opportunities and join an activity
            that interests you.
        </p>

        <div class="activity-grid">
            <article class="activity-card">
                <div class="activity-icon">📚</div>
                <h3>Explore Activities</h3>

                <p class="activity-description">
                    Discover opportunities to support people, animals, and your community.
                </p>

                <div class="activity-actions">
                    <button type="button"
                            class="btn-register"
                            data-open-section="activitiesSection">
                        Browse Activities
                    </button>
                </div>
            </article>

            <article class="activity-card">
                <div class="activity-icon">✅</div>
                <h3>Manage Enrollments</h3>

                <p class="activity-description">
                    View your enrolled activities or cancel an enrollment if your plans change.
                </p>

                <div class="activity-actions">
                    <button type="button"
                            class="btn-register"
                            data-open-section="enrollmentsSection">
                        View Enrollments
                    </button>
                </div>
            </article>
        </div>
    </section>

    <!-- ACTIVITIES -->
    <section id="activitiesSection" class="dashboard-section">
        <h2 class="section-heading">Volunteer Activities</h2>

        <p class="section-description">
            Choose an activity and join us in making a positive difference.
        </p>

        <% if (activities.isEmpty()) { %>

        <div class="empty-state">
            <h3>No activities available</h3>
            <p>Please check again later for volunteer opportunities.</p>
        </div>

        <% } else { %>

        <div class="activity-grid" id="activityGrid">

            <% for (Activity act : activities) {
                if (act == null) {
                    continue;
                }

                boolean isRegistered =
                        registeredActivityIds.contains(act.getActivityId());

                String emoji =
                        getActivityEmoji(act.getIcon(), act.getTitle());
            %>

            <article class="activity-card">

                <span class="activity-id" hidden><%= act.getActivityId() %></span>

                <div class="activity-icon"><%= escapeHtml(emoji) %></div>

                <h3><%= escapeHtml(act.getTitle()) %></h3>

                <span class="activity-category">
                    <%= escapeHtml(act.getCategory()) %>
                </span>

                <p class="activity-description">
                    <%= escapeHtml(act.getDescription()) %>
                </p>

                <p class="activity-meta">
                    <strong>Location:</strong>
                    <span class="activity-location"><%= escapeHtml(act.getLocation()) %></span>
                </p>

                <p class="activity-meta">
                    <strong>Schedule:</strong>
                    <span class="activity-schedule"><%= escapeHtml(
                        act.getScheduleDate() == null
                                ? "To be announced"
                                : act.getScheduleDate().toString()
                    ) %></span>
                </p>

                <div class="activity-actions">
                    <% if (isRegistered) { %>

                    <button type="button"
                            class="btn-register btn-registered"
                            disabled>
                        ✓ Already Enrolled
                    </button>

                    <button type="button"
                            class="btn-cancel"
                            data-action="cancel">
                        Cancel Enrollment
                    </button>

                    <% } else { %>

                    <button type="button"
                            class="btn-register"
                            data-action="register">
                        Join Activity →
                    </button>

                    <% } %>
                </div>
            </article>

            <% } %>

        </div>

        <% } %>
    </section>

    <!-- ENROLLMENTS -->
    <section id="enrollmentsSection" class="dashboard-section">
        <h2 class="section-heading">My Enrollments</h2>

        <p class="section-description">
            These are the activities you have joined.
        </p>

        <div id="emptyEnrollments" class="empty-state">
            <h3>No enrollments yet</h3>

            <p>
                You have not joined any activities.
                Browse the activities to get started.
            </p>

            <button type="button"
                    class="btn-register"
                    data-open-section="activitiesSection">
                Browse Activities
            </button>
        </div>

        <div id="enrollmentsTableWrap" class="table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>Activity</th>
                        <th>Category</th>
                        <th>Location</th>
                        <th>Schedule</th>
                        <th>Enrolled On</th>
                        <th>Action</th>
                    </tr>
                </thead>

                <tbody id="enrollmentsTableBody">

                    <% for (ActivityRegistration r : registrations) {
                        if (r == null) {
                            continue;
                        }

                        String emoji = getActivityEmoji(
                                r.getActivityIcon(),
                                r.getActivityTitle()
                        );

                        String location = findActivityLocation(
                                activities,
                                r.getActivityId()
                        );
                    %>

                    <tr>
                        <td>
                            <span><%= escapeHtml(emoji) %></span>
                            <strong><%= escapeHtml(r.getActivityTitle()) %></strong>

                            <span class="registration-activity-id" hidden><%= r.getActivityId() %></span>
                        </td>

                        <td>
                            <%= escapeHtml(r.getActivityCategory()) %>
                        </td>

                        <td>
                            <%= escapeHtml(
                                location.isEmpty()
                                        ? "Not specified"
                                        : location
                            ) %>
                        </td>

                        <td>
                            <%= escapeHtml(
                                r.getActivityScheduleDate() == null
                                        ? "To be announced"
                                        : r.getActivityScheduleDate().toString()
                            ) %>
                        </td>

                        <td>
                            <%= escapeHtml(
                                r.getRegisteredAt() == null
                                        ? "-"
                                        : r.getRegisteredAt().toString()
                            ) %>
                        </td>

                        <td>
                            <button type="button"
                                    class="btn-cancel"
                                    data-action="cancel">
                                Cancel Enrollment
                            </button>
                        </td>
                    </tr>

                    <% } %>

                </tbody>
            </table>
        </div>
    </section>

    <!-- PROFILE -->
    <section id="profileSection" class="dashboard-section">
        <h2 class="section-heading">My Profile</h2>

        <p class="section-description">
            Update your volunteer account information.
        </p>

        <div class="profile-card">
            <form id="profileForm">

                <div class="form-group">
                    <label for="profileName">Full Name</label>

                    <input type="text"
                           id="profileName"
                           name="name"
                           required
                           maxlength="100">

                    <span id="initialName" hidden><%= escapeHtml(userName) %></span>
                </div>

                <div class="form-group">
                    <label for="profileUsername">Username</label>

                    <input type="text"
                           id="profileUsername"
                           name="username"
                           required
                           maxlength="50">

                    <span id="initialUsername" hidden><%= escapeHtml(userUsername) %></span>
                </div>

                <div class="form-group">
                    <label for="profileEmail">Email</label>

                    <input type="email"
                           id="profileEmail"
                           name="email"
                           required
                           maxlength="150">

                    <span id="initialEmail" hidden><%= escapeHtml(userEmail) %></span>
                </div>

                <button type="submit"
                        class="btn-save"
                        id="saveProfileButton">
                    Save Changes
                </button>

            </form>
        </div>
    </section>

</main>

<footer class="site-footer">
    CareConnect NGO Volunteer Management System
</footer>

<script>
"use strict";

const contextPath = "<%= request.getContextPath() %>";
const ACTIVITY_URL = contextPath + "/volunteer/activities";
const PROFILE_URL = contextPath + "/volunteer/profile";
const LOGOUT_URL = contextPath + "/phase4/logout";

const pageAlert = document.getElementById("pageAlert");

/*
 * If the browser restores this protected page from its back-forward
 * cache, reload it. The JSP checks the session before displaying it.
 */
window.addEventListener("pageshow", function(event) {
    if (event.persisted) {
        window.location.reload();
    }
});

function showAlert(message, type) {
    pageAlert.textContent = message;
    pageAlert.className = "alert " + type;

    window.scrollTo({
        top: 0,
        behavior: "smooth"
    });
}

function hideAlert() {
    pageAlert.textContent = "";
    pageAlert.className = "alert";
}

function showSection(sectionId) {
    const target = document.getElementById(sectionId);

    if (!target) {
        return;
    }

    document.querySelectorAll(".dashboard-section").forEach(function(section) {
        section.classList.toggle("active", section.id === sectionId);
    });

    document.querySelectorAll(".tab-button").forEach(function(button) {
        button.classList.toggle(
            "active",
            button.dataset.target === sectionId
        );
    });

    hideAlert();
}

document.querySelectorAll(".tab-button").forEach(function(button) {
    button.addEventListener("click", function() {
        showSection(button.dataset.target);
    });
});

document.querySelectorAll("[data-open-section]").forEach(function(button) {
    button.addEventListener("click", function() {
        showSection(button.dataset.openSection);
    });
});

async function readJsonResponse(response) {
    const contentType = response.headers.get("content-type") || "";

    if (!contentType.toLowerCase().includes("application/json")) {
        throw new Error(
            "Unexpected server response. Please log in again or check the server."
        );
    }

    const data = await response.json();

    if (!response.ok) {
        throw new Error(
            data.message || "The request could not be completed."
        );
    }

    return data;
}

function findActivityCard(activityId) {
    const cards = document.querySelectorAll(
        "#activityGrid .activity-card"
    );

    for (const card of cards) {
        const idElement = card.querySelector(".activity-id");

        if (idElement &&
            idElement.textContent.trim() === String(activityId)) {
            return card;
        }
    }

    return null;
}

function findEnrollmentRow(activityId) {
    const rows = document.querySelectorAll(
        "#enrollmentsTableBody tr"
    );

    for (const row of rows) {
        const idElement = row.querySelector(
            ".registration-activity-id"
        );

        if (idElement &&
            idElement.textContent.trim() === String(activityId)) {
            return row;
        }
    }

    return null;
}

function updateEnrollmentDisplay() {
    const body = document.getElementById("enrollmentsTableBody");
    const count = body.querySelectorAll("tr").length;

    document.getElementById("enrollmentCount").textContent = count;

    document.getElementById("emptyEnrollments").style.display =
        count === 0 ? "block" : "none";

    document.getElementById("enrollmentsTableWrap").style.display =
        count === 0 ? "none" : "block";
}

function createCell(row, value) {
    const cell = document.createElement("td");
    cell.textContent = value || "";
    row.appendChild(cell);
    return cell;
}

function addEnrollmentRow(activityId, card) {
    if (findEnrollmentRow(activityId) || !card) {
        return false;
    }

    const titleElement = card.querySelector("h3");
    const categoryElement = card.querySelector(".activity-category");
    const iconElement = card.querySelector(".activity-icon");
    const locationElement = card.querySelector(".activity-location");
    const scheduleElement = card.querySelector(".activity-schedule");

    const row = document.createElement("tr");

    const titleCell = createCell(
        row,
        (iconElement ? iconElement.textContent.trim() + " " : "") +
        (titleElement ? titleElement.textContent.trim() : "")
    );

    const idSpan = document.createElement("span");
    idSpan.className = "registration-activity-id";
    idSpan.hidden = true;
    idSpan.textContent = String(activityId);
    titleCell.appendChild(idSpan);

    createCell(
        row,
        categoryElement ? categoryElement.textContent.trim() : ""
    );

    createCell(
        row,
        locationElement ? locationElement.textContent.trim() : "Not specified"
    );

    createCell(
        row,
        scheduleElement ? scheduleElement.textContent.trim() : "To be announced"
    );

    createCell(row, new Date().toLocaleString());

    const actionCell = document.createElement("td");
    const cancelButton = document.createElement("button");

    cancelButton.type = "button";
    cancelButton.className = "btn-cancel";
    cancelButton.dataset.action = "cancel";
    cancelButton.textContent = "Cancel Enrollment";

    actionCell.appendChild(cancelButton);
    row.appendChild(actionCell);

    document.getElementById("enrollmentsTableBody").appendChild(row);

    return true;
}

function updateActivityButtons(card, registered) {
    if (!card) {
        return;
    }

    const actions = card.querySelector(".activity-actions");

    if (!actions) {
        return;
    }

    actions.replaceChildren();

    if (registered) {
        const enrolledButton = document.createElement("button");

        enrolledButton.type = "button";
        enrolledButton.className = "btn-register btn-registered";
        enrolledButton.disabled = true;
        enrolledButton.textContent = "✓ Already Enrolled";

        const cancelButton = document.createElement("button");

        cancelButton.type = "button";
        cancelButton.className = "btn-cancel";
        cancelButton.dataset.action = "cancel";
        cancelButton.textContent = "Cancel Enrollment";

        actions.appendChild(enrolledButton);
        actions.appendChild(cancelButton);
    } else {
        const joinButton = document.createElement("button");

        joinButton.type = "button";
        joinButton.className = "btn-register";
        joinButton.dataset.action = "register";
        joinButton.textContent = "Join Activity →";

        actions.appendChild(joinButton);
    }
}

async function handleActivityAction(action, activityId, button) {
    hideAlert();

    if (button) {
        button.disabled = true;
    }

    try {
        const response = await fetch(ACTIVITY_URL, {
            method: "POST",
            credentials: "same-origin",
            headers: {
                "Content-Type": "application/json",
                "Accept": "application/json"
            },
            body: JSON.stringify({
                action: action,
                activityId: Number(activityId)
            })
        });

        const result = await readJsonResponse(response);

        if (result.success !== true) {
            throw new Error(
                result.message || "The activity request failed."
            );
        }

        const card = findActivityCard(activityId);

        if (action === "register") {
            addEnrollmentRow(activityId, card);
            updateActivityButtons(card, true);
            updateEnrollmentDisplay();

            showAlert(
                result.message || "You joined the activity successfully.",
                "success"
            );
        } else if (action === "cancel") {
            const row = findEnrollmentRow(activityId);

            if (row) {
                row.remove();
            }

            updateActivityButtons(card, false);
            updateEnrollmentDisplay();

            showAlert(
                result.message || "Your enrollment has been cancelled.",
                "success"
            );
        } else {
            throw new Error("Unknown activity action.");
        }
    } catch (error) {
        showAlert(
            error.message || "Unable to process your request.",
            "error"
        );

        if (button) {
            button.disabled = false;
        }
    }
}

/*
 * Delegated handler supports both original and dynamically created buttons.
 */
document.addEventListener("click", function(event) {
    const button = event.target.closest("button[data-action]");

    if (!button || button.disabled) {
        return;
    }

    let activityId = null;

    const card = button.closest(".activity-card");

    if (card) {
        const idElement = card.querySelector(".activity-id");

        if (idElement) {
            activityId = idElement.textContent.trim();
        }
    }

    if (!activityId) {
        const row = button.closest("tr");

        if (row) {
            const idElement = row.querySelector(
                ".registration-activity-id"
            );

            if (idElement) {
                activityId = idElement.textContent.trim();
            }
        }
    }

    if (!activityId) {
        showAlert(
            "Could not identify this activity. Please refresh the page.",
            "error"
        );
        return;
    }

    handleActivityAction(
        button.dataset.action,
        activityId,
        button
    );
});

// =====================================================
// PROFILE
// =====================================================
document.getElementById("profileName").value =
    document.getElementById("initialName").textContent.trim();

document.getElementById("profileUsername").value =
    document.getElementById("initialUsername").textContent.trim();

document.getElementById("profileEmail").value =
    document.getElementById("initialEmail").textContent.trim();

document.getElementById("profileForm").addEventListener(
    "submit",
    async function(event) {
        event.preventDefault();
        hideAlert();

        const button = document.getElementById("saveProfileButton");

        const name =
            document.getElementById("profileName").value.trim();

        const username =
            document.getElementById("profileUsername").value.trim();

        const email =
            document.getElementById("profileEmail").value.trim();

        if (!name || !username || !email) {
            showAlert("Please complete all profile fields.", "error");
            return;
        }

        button.disabled = true;
        button.textContent = "Saving...";

        try {
            const response = await fetch(PROFILE_URL, {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({
                    name: name,
                    username: username,
                    email: email
                })
            });

            const result = await readJsonResponse(response);

            if (result.success !== true) {
                throw new Error(
                    result.message || "Could not update your profile."
                );
            }

            document.getElementById("profileName").value =
                result.name || name;

            document.getElementById("profileUsername").value =
                result.username || username;

            document.getElementById("profileEmail").value =
                result.email || email;

            showAlert(
                result.message || "Profile updated successfully.",
                "success"
            );
        } catch (error) {
            showAlert(
                error.message || "Unable to update your profile.",
                "error"
            );
        } finally {
            button.disabled = false;
            button.textContent = "Save Changes";
        }
    }
);

// =====================================================
// LOGOUT AND SESSION INVALIDATION
// =====================================================
document.getElementById("logoutButton").addEventListener(
    "click",
    async function() {
        if (!window.confirm("Are you sure you want to log out?")) {
            return;
        }

        const button = this;

        button.disabled = true;
        button.textContent = "Logging out...";

        try {
            const response = await fetch(LOGOUT_URL, {
                method: "POST",
                credentials: "same-origin",
                headers: {
                    "Accept": "application/json"
                },
                cache: "no-store"
            });

            const result = await readJsonResponse(response);

            if (result.success !== true) {
                throw new Error(
                    result.message || "Logout failed. Please try again."
                );
            }

            /*
             * Replace the dashboard entry with the login page.
             * The login page's pageshow handler clears both fields.
             */
            window.location.replace(
                contextPath + "/index.html?loggedOut=true"
            );

        } catch (error) {
            button.disabled = false;
            button.textContent = "Logout";

            showAlert(
                error.message || "Unable to log out.",
                "error"
            );
        }
    }
);

// Initialize enrollment display on page load.
updateEnrollmentDisplay();
</script>

</body>
</html>
