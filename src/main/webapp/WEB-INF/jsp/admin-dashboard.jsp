<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.ngo.volunteer.model.User" %>
<%@ page import="com.ngo.volunteer.model.ActivityRegistration" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>

<%!
    // Escape text before displaying it in HTML.
    private String escapeHtml(String value) {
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
%>

<%
    // Prevent browser caching of sensitive administrator information.
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    // Protect the administrator dashboard.
    if (session == null || !Boolean.TRUE.equals(session.getAttribute("isAdmin"))) {
        response.sendRedirect(request.getContextPath() + "/admin-login.html?unauthorized=true");
        return;
    }

    String adminName = (String) request.getAttribute("adminName");
    String adminUsername = (String) request.getAttribute("adminUsername");
    String adminEmail = (String) request.getAttribute("adminEmail");

    if (adminName == null) {
        adminName = (String) session.getAttribute("adminName");
    }

    if (adminUsername == null) {
        adminUsername = (String) session.getAttribute("adminUsername");
    }

    if (adminEmail == null) {
        adminEmail = (String) session.getAttribute("adminEmail");
    }

    if (adminName == null) {
        adminName = "Administrator";
    }

    @SuppressWarnings("unchecked")
    Map<String, Integer> stats =
            (Map<String, Integer>) request.getAttribute("stats");

    int totalVolunteers =
            (stats != null && stats.get("totalVolunteers") != null)
                    ? stats.get("totalVolunteers") : 0;

    int totalActivities =
            (stats != null && stats.get("totalActivities") != null)
                    ? stats.get("totalActivities") : 0;

    int totalRegistrations =
            (stats != null && stats.get("totalRegistrations") != null)
                    ? stats.get("totalRegistrations") : 0;

    @SuppressWarnings("unchecked")
    List<User> volunteers =
            (List<User>) request.getAttribute("volunteers");

    @SuppressWarnings("unchecked")
    List<ActivityRegistration> registrations =
            (List<ActivityRegistration>) request.getAttribute("registrations");
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Admin Control Panel | CareConnect</title>

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/style.css">

    <link rel="stylesheet"
          href="<%= request.getContextPath() %>/admin-dashboard.css">
</head>

<body>

    <div class="background-shape shape-one"></div>
    <div class="background-shape shape-two"></div>

    <div class="admin-wrapper">

        <!-- HEADER -->
        <header class="site-header">
            <div class="logo">
                <span class="logo-icon">🛡️</span>
                <div>
                    <h1>CareConnect</h1>
                    <p>Administrator Control Center</p>
                </div>
            </div>

            <div class="admin-header-actions"
                 style="display:flex;align-items:center;gap:12px;flex-wrap:wrap;">

                <div class="header-tag"
                     style="background:var(--accent-green-light);
                            color:var(--accent-green-text);
                            border-color:var(--accent-green-border);">
                    <span>●</span>
                    Admin:
                    <strong><%= escapeHtml(adminName) %></strong>
                </div>

                <button type="button"
                        id="adminLogoutBtn"
                        class="logout-button"
                        title="Sign out of Admin Panel">
                    Log Out
                </button>
            </div>
        </header>

        <!-- ALERT MESSAGE -->
        <div id="adminAlertMsg"
             class="admin-alert"
             role="status"
             aria-live="polite"
             style="display:none;">
        </div>

        <!-- NAVIGATION -->
        <nav class="admin-nav" aria-label="Admin Navigation Tabs">

            <button type="button"
                    class="admin-tab-btn active"
                    data-tab="tabOverview">
                📊 Overview &amp; Metrics
            </button>

            <button type="button"
                    class="admin-tab-btn"
                    data-tab="tabVolunteers">
                👥 Volunteer Directory
                (<span id="vCountBadge"><%= totalVolunteers %></span>)
            </button>

            <button type="button"
                    class="admin-tab-btn"
                    data-tab="tabRegistrations">
                📝 Activity Enrollments
                (<span id="rCountBadge"><%= totalRegistrations %></span>)
            </button>

        </nav>

        <!-- =====================================================
             TAB 1: OVERVIEW
             ===================================================== -->
        <section id="tabOverview" class="tab-panel active">

            <div class="stats-grid">

                <div class="stat-card-admin">
                    <div class="stat-icon">👥</div>

                    <div class="stat-info">
                        <div class="num" id="statVolunteers">
                            <%= totalVolunteers %>
                        </div>
                        <div class="lbl">Registered Volunteers</div>
                    </div>
                </div>

                <div class="stat-card-admin"
                     style="border-left-color:var(--accent-blue);">

                    <div class="stat-icon"
                         style="background:var(--accent-blue-light);
                                color:var(--accent-blue);">
                        🎯
                    </div>

                    <div class="stat-info">
                        <div class="num"
                             style="color:var(--accent-blue);">
                            <%= totalActivities %>
                        </div>
                        <div class="lbl">Available Initiatives</div>
                    </div>
                </div>

                <div class="stat-card-admin"
                     style="border-left-color:var(--accent-gold);">

                    <div class="stat-icon"
                         style="background:var(--accent-gold-light);
                                color:var(--accent-gold);">
                        📋
                    </div>

                    <div class="stat-info">
                        <div class="num"
                             id="statRegistrations"
                             style="color:var(--accent-gold);">
                            <%= totalRegistrations %>
                        </div>
                        <div class="lbl">Total Cause Signups</div>
                    </div>
                </div>

            </div>

            <div class="content-card">
                <p class="eyebrow">ADMINISTRATION OVERVIEW</p>

                <h2 style="font-size:22px;color:var(--text-primary);margin-bottom:8px;">
                    CareConnect NGO Operations
                </h2>

                <p style="color:var(--text-muted);line-height:1.6;font-size:13px;">
                    Welcome to the central administrative management console.
                    Manage volunteer records, review activity enrollments, and
                    monitor statistics retrieved from the MySQL database.
                </p>

                <div style="margin-top:18px;">
                    <button type="button"
                            class="primary-button"
                            style="width:auto;padding:0 24px;"
                            onclick="switchAdminTab('tabVolunteers')">
                        Manage Volunteers &rarr;
                    </button>
                </div>
            </div>

        </section>

        <!-- =====================================================
             TAB 2: VOLUNTEER DIRECTORY
             ===================================================== -->
        <section id="tabVolunteers" class="tab-panel">

            <div class="content-card">

                <div class="toolbar">
                    <div>
                        <p class="eyebrow">VOLUNTEER MANAGEMENT</p>

                        <h2 style="font-size:20px;color:var(--text-primary);">
                            Volunteer Directory
                        </h2>

                        <p style="font-size:13px;color:var(--text-muted);">
                            Search, edit, and manage volunteer records.
                        </p>
                    </div>

                    <div class="search-box">
                        <span>🔍</span>

                        <input type="text"
                               id="volunteerSearchInput"
                               placeholder="Search by name, username, or email..."
                               autocomplete="off">
                    </div>
                </div>

                <div style="overflow-x:auto;">
                    <table class="data-table" id="volunteersTable">

                        <thead>
                            <tr>
                                <th style="width:80px;">ID</th>
                                <th>Full Name</th>
                                <th>Username</th>
                                <th>Email Address</th>
                                <th style="width:150px;text-align:center;">
                                    Actions
                                </th>
                            </tr>
                        </thead>

                        <tbody id="volunteersTableBody">

                        <% if (volunteers != null && !volunteers.isEmpty()) {
                               for (User v : volunteers) { %>

                            <tr id="volunteer-row-<%= v.getUserId() %>">

                                <td>
                                    <strong>#<%= v.getUserId() %></strong>
                                </td>

                                <td class="col-name">
                                    <%= escapeHtml(v.getName()) %>
                                </td>

                                <td class="col-username">
                                    @<%= escapeHtml(v.getUsername()) %>
                                </td>

                                <td class="col-email">
                                    <%= escapeHtml(v.getEmail()) %>
                                </td>

                                <td style="text-align:center;">

                                    <button type="button"
                                            class="btn-action-edit"
                                            data-action="edit"
                                            data-id="<%= v.getUserId() %>"
                                            data-name="<%= escapeHtml(v.getName()) %>"
                                            data-username="<%= escapeHtml(v.getUsername()) %>"
                                            data-email="<%= escapeHtml(v.getEmail()) %>">
                                        Edit
                                    </button>

                                    <button type="button"
                                            class="btn-action-del"
                                            data-action="delete"
                                            data-id="<%= v.getUserId() %>"
                                            data-name="<%= escapeHtml(v.getName()) %>">
                                        Delete
                                    </button>

                                </td>
                            </tr>

                        <%     }
                           } else { %>

                            <tr id="noVolunteersRow">
                                <td colspan="5"
                                    style="text-align:center;padding:30px;color:var(--text-muted);">
                                    No registered volunteers found in the database.
                                </td>
                            </tr>

                        <% } %>

                        </tbody>
                    </table>
                </div>
            </div>
        </section>

        <!-- =====================================================
             TAB 3: ACTIVITY ENROLLMENTS
             ===================================================== -->
        <section id="tabRegistrations" class="tab-panel">

            <div class="content-card">

                <div class="toolbar">
                    <div>
                        <p class="eyebrow">ENROLLMENT AUDIT</p>

                        <h2 style="font-size:20px;color:var(--text-primary);">
                            All Community Signups
                        </h2>

                        <p style="font-size:13px;color:var(--text-muted);">
                            Volunteer activity enrollments stored in MySQL.
                        </p>
                    </div>
                </div>

                <div style="overflow-x:auto;">
                    <table class="data-table">

                        <thead>
                            <tr>
                                <th>Reg ID</th>
                                <th>Volunteer Name</th>
                                <th>Volunteer Email</th>
                                <th>Activity Title</th>
                                <th>Category</th>
                                <th>Schedule</th>
                                <th>Enrolled Date</th>
                            </tr>
                        </thead>

                        <tbody>

                        <% if (registrations != null && !registrations.isEmpty()) {
                               for (ActivityRegistration ar : registrations) { %>

                            <tr>
                                <td>
                                    <strong>#<%= ar.getRegistrationId() %></strong>
                                </td>

                                <td>
                                    <%= escapeHtml(ar.getVolunteerName()) %>
                                </td>

                                <td>
                                    <%= escapeHtml(ar.getVolunteerEmail()) %>
                                </td>

                                <!-- Icon removed to prevent question marks -->
                                <td>
                                    <strong>
                                        <%= escapeHtml(ar.getActivityTitle()) %>
                                    </strong>
                                </td>

                                <td>
                                    <span class="stat-badge">
                                        <%= escapeHtml(ar.getActivityCategory()) %>
                                    </span>
                                </td>

                                <td>
                                    <%= escapeHtml(ar.getActivityScheduleDate()) %>
                                </td>

                                <td>
                                    <%= ar.getRegisteredAt() != null
                                            ? escapeHtml(ar.getRegisteredAt().toString().length() >= 16
                                                ? ar.getRegisteredAt().toString().substring(0, 16)
                                                : ar.getRegisteredAt().toString())
                                            : "-" %>
                                </td>
                            </tr>

                        <%     }
                           } else { %>

                            <tr>
                                <td colspan="7"
                                    style="text-align:center;padding:30px;color:var(--text-muted);">
                                    No volunteer activity registrations recorded yet.
                                </td>
                            </tr>

                        <% } %>

                        </tbody>
                    </table>
                </div>
            </div>
        </section>

        <!-- FOOTER -->
        <footer>
            <p>&copy; 2026 CareConnect NGO. All rights reserved.</p>
            <span>Authorized Administrator Control Center</span>
        </footer>

    </div>

    <!-- =========================================================
         EDIT VOLUNTEER MODAL
         ========================================================= -->
    <div id="editVolunteerModal"
         class="modal-overlay"
         role="dialog"
         aria-modal="true"
         aria-labelledby="editModalTitle">

        <div class="modal-box">

            <h3 id="editModalTitle">Edit Volunteer Details</h3>

            <form id="editVolunteerForm">
                <input type="hidden" id="editUserId">

                <div class="input-group">
                    <label for="editFullName">Full Name</label>

                    <div class="input-wrapper">
                        <span>👤</span>
                        <input type="text"
                               id="editFullName"
                               required
                               minlength="3"
                               autocomplete="name">
                    </div>
                </div>

                <div class="input-group">
                    <label for="editUsername">Username</label>

                    <div class="input-wrapper">
                        <span>@</span>
                        <input type="text"
                               id="editUsername"
                               required
                               minlength="3"
                               autocomplete="username">
                    </div>
                </div>

                <div class="input-group">
                    <label for="editEmail">Email Address</label>

                    <div class="input-wrapper">
                        <span>✉️</span>
                        <input type="email"
                               id="editEmail"
                               required
                               autocomplete="email">
                    </div>
                </div>

                <div class="modal-buttons">
                    <button type="button"
                            class="btn-sec"
                            id="cancelEditBtn">
                        Cancel
                    </button>

                    <button type="submit"
                            id="saveVolunteerBtn"
                            class="btn-prim">
                        Save Changes
                    </button>
                </div>
            </form>
        </div>
    </div>

    <!-- =========================================================
         DELETE CONFIRMATION MODAL
         ========================================================= -->
    <div id="deleteConfirmModal"
         class="modal-overlay"
         role="dialog"
         aria-modal="true"
         aria-labelledby="deleteModalTitle">

        <div class="modal-box">

            <h3 id="deleteModalTitle"
                style="color:var(--status-danger);">
                Confirm Volunteer Deletion
            </h3>

            <p style="color:var(--text-body);margin:12px 0 20px;line-height:1.5;font-size:13px;">
                Are you sure you want to delete volunteer
                <strong id="deleteVolunteerName"></strong>
                (ID: #<span id="deleteVolunteerId"></span>)?

                <br><br>

                <span style="color:var(--text-muted);">
                    This action will permanently delete their account and
                    associated activity enrollments from the database.
                </span>
            </p>

            <div class="modal-buttons">
                <button type="button"
                        class="btn-sec"
                        id="cancelDeleteBtn">
                    Cancel
                </button>

                <button type="button"
                        id="confirmDeleteBtn"
                        class="btn-prim"
                        style="background:var(--status-danger);">
                    Yes, Delete Volunteer
                </button>
            </div>

        </div>
    </div>

    <script>
        "use strict";

        const CONTEXT_PATH = "<%= request.getContextPath() %>";

        // -----------------------------------------------------
        // TAB SWITCHING
        // -----------------------------------------------------
        function switchAdminTab(tabId) {
            document.querySelectorAll(".admin-tab-btn").forEach(function(btn) {
                btn.classList.toggle(
                    "active",
                    btn.getAttribute("data-tab") === tabId
                );
            });

            document.querySelectorAll(".tab-panel").forEach(function(panel) {
                panel.classList.toggle("active", panel.id === tabId);
            });
        }

        document.querySelectorAll(".admin-tab-btn").forEach(function(btn) {
            btn.addEventListener("click", function() {
                const target = this.getAttribute("data-tab");

                if (target) {
                    switchAdminTab(target);
                }
            });
        });

        // -----------------------------------------------------
        // ALERT BANNER
        // -----------------------------------------------------
        let alertTimeout = null;

        function showAdminAlert(message, isSuccess = true) {
            const el = document.getElementById("adminAlertMsg");

            if (alertTimeout) {
                clearTimeout(alertTimeout);
            }

            el.textContent = message;
            el.className = isSuccess
                ? "admin-alert alert-ok"
                : "admin-alert alert-err";

            // Make the alert visible even after a previous alert hid it.
            el.style.display = "block";

            el.scrollIntoView({
                behavior: "smooth",
                block: "nearest"
            });

            alertTimeout = setTimeout(function() {
                el.style.display = "none";
            }, 6000);
        }

        // -----------------------------------------------------
        // SAFE HTML ESCAPING FOR DYNAMIC TABLE CONTENT
        // -----------------------------------------------------
        function escapeText(value) {
            if (value === null || value === undefined) {
                return "";
            }

            return String(value)
                .replace(/&/g, "&amp;")
                .replace(/</g, "&lt;")
                .replace(/>/g, "&gt;")
                .replace(/"/g, "&quot;")
                .replace(/'/g, "&#39;");
        }

        // -----------------------------------------------------
        // VOLUNTEER SEARCH
        // -----------------------------------------------------
        let searchTimeout = null;
        let latestSearchId = 0;

        const searchInput = document.getElementById("volunteerSearchInput");

        searchInput.addEventListener("input", function() {
            clearTimeout(searchTimeout);

            searchTimeout = setTimeout(function() {
                searchVolunteers();
            }, 300);
        });

        async function searchVolunteers() {
            const query = searchInput.value.trim();
            const searchId = ++latestSearchId;

            try {
                const response = await fetch(
                    CONTEXT_PATH + "/admin/volunteers?search=" +
                    encodeURIComponent(query),
                    {
                        headers: {
                            "Accept": "application/json"
                        }
                    }
                );

                if (!response.ok) {
                    throw new Error("Search request failed.");
                }

                const data = await response.json();

                // Ignore older responses if a newer search has started.
                if (searchId !== latestSearchId) {
                    return;
                }

                if (data.success) {
                    renderVolunteersTable(data.volunteers);
                } else {
                    showAdminAlert(
                        data.message || "Unable to search volunteers.",
                        false
                    );
                }
            } catch (error) {
                console.error("Volunteer search error:", error);

                if (searchId === latestSearchId) {
                    showAdminAlert(
                        "Unable to load volunteers. Please try again.",
                        false
                    );
                }
            }
        }

        // -----------------------------------------------------
        // RENDER SEARCH RESULTS
        // -----------------------------------------------------
        function renderVolunteersTable(volunteers) {
            const tbody = document.getElementById("volunteersTableBody");

            if (!Array.isArray(volunteers) || volunteers.length === 0) {
                tbody.innerHTML =
                    '<tr id="noVolunteersRow">' +
                    '<td colspan="5" style="text-align:center;padding:25px;' +
                    'color:var(--text-muted);">' +
                    'No matching volunteers found.' +
                    '</td></tr>';

                return;
            }

            let rows = "";

            volunteers.forEach(function(volunteer) {
                const id = Number(volunteer.userId);

                if (!Number.isSafeInteger(id) || id < 0) {
                    return;
                }

                const name = escapeText(volunteer.name);
                const username = escapeText(volunteer.username);
                const email = escapeText(volunteer.email);

                rows +=
                    '<tr id="volunteer-row-' + id + '">' +
                        '<td><strong>#' + id + '</strong></td>' +
                        '<td class="col-name">' + name + '</td>' +
                        '<td class="col-username">@' + username + '</td>' +
                        '<td class="col-email">' + email + '</td>' +
                        '<td style="text-align:center;">' +

                            '<button type="button" ' +
                                'class="btn-action-edit" ' +
                                'data-action="edit" ' +
                                'data-id="' + id + '" ' +
                                'data-name="' + name + '" ' +
                                'data-username="' + username + '" ' +
                                'data-email="' + email + '">' +
                                'Edit' +
                            '</button> ' +

                            '<button type="button" ' +
                                'class="btn-action-del" ' +
                                'data-action="delete" ' +
                                'data-id="' + id + '" ' +
                                'data-name="' + name + '">' +
                                'Delete' +
                            '</button>' +

                        '</td>' +
                    '</tr>';
            });

            tbody.innerHTML = rows ||
                '<tr><td colspan="5" style="text-align:center;padding:25px;">' +
                'No matching volunteers found.' +
                '</td></tr>';
        }

        // -----------------------------------------------------
        // EDIT AND DELETE BUTTONS
        // Event delegation works for both original and searched rows.
        // -----------------------------------------------------
        const volunteersTableBody =
            document.getElementById("volunteersTableBody");

        volunteersTableBody.addEventListener("click", function(event) {
            const button = event.target.closest("button[data-action]");

            if (!button || !volunteersTableBody.contains(button)) {
                return;
            }

            const action = button.dataset.action;
            const userId = Number(button.dataset.id);
            const name = button.dataset.name || "";

            if (!Number.isSafeInteger(userId) || userId < 0) {
                showAdminAlert("Invalid volunteer ID.", false);
                return;
            }

            if (action === "edit") {
                openEditModal(
                    userId,
                    name,
                    button.dataset.username || "",
                    button.dataset.email || ""
                );
            } else if (action === "delete") {
                confirmDeleteVolunteer(userId, name);
            }
        });

        // -----------------------------------------------------
        // EDIT VOLUNTEER MODAL
        // -----------------------------------------------------
        function openEditModal(userId, name, username, email) {
            document.getElementById("editUserId").value = userId;
            document.getElementById("editFullName").value = name;
            document.getElementById("editUsername").value = username;
            document.getElementById("editEmail").value = email;

            document.getElementById("editVolunteerModal").style.display = "flex";
        }

        function closeEditModal() {
            document.getElementById("editVolunteerModal").style.display = "none";
        }

        document.getElementById("cancelEditBtn").addEventListener("click", function() {
            closeEditModal();
        });

        document.getElementById("editVolunteerForm").addEventListener(
            "submit",
            async function(event) {
                event.preventDefault();

                const userId = Number(
                    document.getElementById("editUserId").value
                );

                const name =
                    document.getElementById("editFullName").value.trim();

                const username =
                    document.getElementById("editUsername").value.trim();

                const email =
                    document.getElementById("editEmail").value.trim();

                const saveButton =
                    document.getElementById("saveVolunteerBtn");

                if (!Number.isSafeInteger(userId) || userId < 0) {
                    alert("Invalid volunteer ID.");
                    return;
                }

                if (name.length < 3) {
                    alert("Full name must contain at least 3 characters.");
                    return;
                }

                if (username.length < 3) {
                    alert("Username must contain at least 3 characters.");
                    return;
                }

                if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
                    alert("Please enter a valid email address.");
                    return;
                }

                saveButton.disabled = true;
                saveButton.textContent = "Saving...";

                try {
                    const response = await fetch(
                        CONTEXT_PATH + "/admin/volunteers",
                        {
                            method: "POST",
                            headers: {
                                "Content-Type": "application/json",
                                "Accept": "application/json"
                            },
                            body: JSON.stringify({
                                action: "update",
                                userId: userId,
                                name: name,
                                username: username,
                                email: email
                            })
                        }
                    );

                    const result = await response.json();

                    if (response.ok && result.success) {
                        closeEditModal();

                        showAdminAlert(
                            "Volunteer #" + userId +
                            " updated successfully!",
                            true
                        );

                        // Update the displayed row without a page reload.
                        const row = document.getElementById(
                            "volunteer-row-" + userId
                        );

                        if (row) {
                            const nameCell = row.querySelector(".col-name");
                            const usernameCell =
                                row.querySelector(".col-username");
                            const emailCell = row.querySelector(".col-email");

                            if (nameCell) {
                                nameCell.textContent = name;
                            }

                            if (usernameCell) {
                                usernameCell.textContent = "@" + username;
                            }

                            if (emailCell) {
                                emailCell.textContent = email;
                            }

                            // Update the button data so editing again uses
                            // the latest values.
                            const editButton =
                                row.querySelector('[data-action="edit"]');

                            const deleteButton =
                                row.querySelector('[data-action="delete"]');

                            if (editButton) {
                                editButton.dataset.name = name;
                                editButton.dataset.username = username;
                                editButton.dataset.email = email;
                            }

                            if (deleteButton) {
                                deleteButton.dataset.name = name;
                            }
                        }
                    } else {
                        alert(
                            result.message ||
                            "Failed to update volunteer."
                        );
                    }
                } catch (error) {
                    console.error("Update volunteer error:", error);
                    alert("Server communication error. Please try again.");
                } finally {
                    saveButton.disabled = false;
                    saveButton.textContent = "Save Changes";
                }
            }
        );

        // -----------------------------------------------------
        // DELETE VOLUNTEER MODAL
        // -----------------------------------------------------
        let targetDeleteId = null;

        function confirmDeleteVolunteer(userId, name) {
            targetDeleteId = userId;

            document.getElementById("deleteVolunteerId").textContent = userId;
            document.getElementById("deleteVolunteerName").textContent = name;

            document.getElementById("deleteConfirmModal").style.display = "flex";
        }

        function closeDeleteModal() {
            document.getElementById("deleteConfirmModal").style.display = "none";
            targetDeleteId = null;
        }

        document.getElementById("cancelDeleteBtn").addEventListener("click", function() {
            closeDeleteModal();
        });

        document.getElementById("confirmDeleteBtn").addEventListener(
            "click",
            executeDeleteVolunteer
        );

        async function executeDeleteVolunteer() {
            if (targetDeleteId === null) {
                return;
            }

            const userId = targetDeleteId;
            const deleteButton =
                document.getElementById("confirmDeleteBtn");

            deleteButton.disabled = true;
            deleteButton.textContent = "Deleting...";

            try {
                const response = await fetch(
                    CONTEXT_PATH + "/admin/volunteers",
                    {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/json",
                            "Accept": "application/json"
                        },
                        body: JSON.stringify({
                            action: "delete",
                            userId: userId
                        })
                    }
                );

                const result = await response.json();

                if (response.ok && result.success) {
                    closeDeleteModal();

                    showAdminAlert(
                        "Volunteer #" + userId +
                        " deleted successfully.",
                        true
                    );

                    const row = document.getElementById(
                        "volunteer-row-" + userId
                    );

                    if (row) {
                        row.remove();
                    }

                    // Update visible counts.
                    const countBadge =
                        document.getElementById("vCountBadge");

                    const statVolunteers =
                        document.getElementById("statVolunteers");

                    if (countBadge) {
                        const count = parseInt(countBadge.textContent, 10);

                        if (!isNaN(count) && count > 0) {
                            countBadge.textContent = count - 1;
                        }
                    }

                    if (statVolunteers) {
                        const count = parseInt(
                            statVolunteers.textContent,
                            10
                        );

                        if (!isNaN(count) && count > 0) {
                            statVolunteers.textContent = count - 1;
                        }
                    }

                    // Show an empty-state row when the last visible row is removed.
                    if (!document.querySelector(
                        "#volunteersTableBody tr[id^='volunteer-row-']"
                    )) {
                        document.getElementById(
                            "volunteersTableBody"
                        ).innerHTML =
                            '<tr><td colspan="5" ' +
                            'style="text-align:center;padding:25px;' +
                            'color:var(--text-muted);">' +
                            'No registered volunteers found.' +
                            '</td></tr>';
                    }
                } else {
                    alert(
                        result.message ||
                        "Failed to delete volunteer."
                    );
                }
            } catch (error) {
                console.error("Delete volunteer error:", error);
                alert("Server communication error. Please try again.");
            } finally {
                deleteButton.disabled = false;
                deleteButton.textContent = "Yes, Delete Volunteer";
            }
        }

        // -----------------------------------------------------
        // CLOSE MODALS WHEN CLICKING THEIR BACKDROP
        // -----------------------------------------------------
        document.querySelectorAll(".modal-overlay").forEach(function(modal) {
            modal.addEventListener("click", function(event) {
                if (event.target !== modal) {
                    return;
                }

                if (modal.id === "editVolunteerModal") {
                    closeEditModal();
                }

                if (modal.id === "deleteConfirmModal") {
                    closeDeleteModal();
                }
            });
        });

        // -----------------------------------------------------
        // ADMIN LOGOUT
        // -----------------------------------------------------
        document.getElementById("adminLogoutBtn").addEventListener(
            "click",
            async function() {
                const confirmed = confirm(
                    "Are you sure you want to sign out of the Admin Control Center?"
                );

                if (!confirmed) {
                    return;
                }

                const logoutButton = this;
                logoutButton.disabled = true;
                logoutButton.textContent = "Signing Out...";

                try {
                    await fetch(CONTEXT_PATH + "/admin/logout", {
                        method: "POST",
                        headers: {
                            "Accept": "application/json"
                        }
                    });
                } catch (error) {
                    console.error("Logout request error:", error);
                } finally {
                    window.location.replace(
                        CONTEXT_PATH + "/admin-login.html?loggedOut=true"
                    );
                }
            }
        );
    </script>

</body>
</html>
