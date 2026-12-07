# CareConnect — NGO Volunteer Management System

**CareConnect** is a full-stack, enterprise-grade Java web application designed for non-profit organizations (NGOs) to manage volunteer registrations, community outreach initiatives, volunteer enrollments, and administrative oversight.

Developed for academic demonstration and real-world compliance, CareConnect strictly adheres to all four academic development phases combining **Java 21**, **Spring Boot 3.5.6**, **Java Servlets (Jakarta EE)**, **JSP (JavaServer Pages)**, **HttpSession**, **MySQL**, and modern responsive CSS/JavaScript.

---

## 📋 Academic Four-Phase Compliance Matrix

| Academic Phase | Core Requirements | CareConnect Implementation Details |
| :--- | :--- | :--- |
| **Phase 1: Core Setup & Entity Design** | `User` entity, constructors, getters/setters, basic Java string validation, password masking | [`User.java`](file:///E:/MCA/NGO_volunteer/src/main/java/com/ngo/volunteer/model/User.java): Encapsulates volunteer attributes (`userId`, `name`, `username`, `email`, `password`), validation methods (`hasValidName()`, `hasValidUsername()`, `hasValidEmail()`, `hasValidPassword()`, `validate()`), and safe string representations (`displayUser()`, `toString()`). |
| **Phase 2: Structured Programming & Reliability** | Package structure, `UserOperations` interface, service layer, custom exceptions, BCrypt hashing | [`UserOperations.java`](file:///E:/MCA/NGO_volunteer/src/main/java/com/ngo/volunteer/service/UserOperations.java), [`UserService.java`](file:///E:/MCA/NGO_volunteer/src/main/java/com/ngo/volunteer/service/UserService.java), [`InvalidInputException.java`](file:///E:/MCA/NGO_volunteer/src/main/java/com/ngo/volunteer/exception/InvalidInputException.java). Enforces business validation, prevents duplicates, hashes passwords with BCrypt, and supports seamless migration of legacy plaintext passwords. |
| **Phase 3: Web Client & Interactivity** | HTML5, CSS design system, responsive layout, JavaScript validation, JSON communication | [`index.html`](file:///E:/MCA/NGO_volunteer/src/main/resources/static/index.html), [`style.css`](file:///E:/MCA/NGO_volunteer/src/main/resources/static/style.css), [`script.js`](file:///E:/MCA/NGO_volunteer/src/main/resources/static/script.js). Features the signature CareConnect warm palette, real-time client validation, loading states, error indicators, and live JSON display of user data. |
| **Phase 4: Server Integration & Security** | Servlets, MySQL queries, HttpSession tracking, protected JSP dashboard, session invalidation, WAR packaging | Servlets registered in [`ServletConfiguration.java`](file:///E:/MCA/NGO_volunteer/src/main/java/com/ngo/volunteer/config/ServletConfiguration.java), [`DashboardServlet.java`](file:///E:/MCA/NGO_volunteer/src/main/java/com/ngo/volunteer/servlet/DashboardServlet.java), [`dashboard.jsp`](file:///E:/MCA/NGO_volunteer/src/main/webapp/WEB-INF/jsp/dashboard.jsp), [`LogoutServlet.java`](file:///E:/MCA/NGO_volunteer/src/main/java/com/ngo/volunteer/servlet/LogoutServlet.java). Server-side authorization, cache-control headers, XSS escaping, and Tomcat WAR deployment. |

---

## 🌟 Key Features

1. **Unified CareConnect Design System**:
   - Reusable CSS custom properties (`:root` variables) for typography, colors, shadows, and radii.
   - Elegant warm slate brand identity (`#5a4f47`), warm sand canvas (`#f5f3ef`), and natural green accents (`#2e6945`).
   - Fully responsive on desktop, tablet, and mobile devices.
2. **Volunteer Experience**:
   - **Authentication**: Sign up with server-checked validation and sign in with either username or email.
   - **Protected Dashboard**: Personalized greeting with logged-in name, active enrollment counts, and status indicators.
   - **Community Causes**: Four realistic volunteer activities:
     - 🍲 **Food Distribution** (Community Support)
     - 📚 **Teaching Children** (Education)
     - 🐾 **Animal Care** (Animal Welfare)
     - 🌳 **Community Clean-up** (Environment)
   - **Enrollment Management**: Real-time join and cancellation backed by MySQL.
   - **Profile Management**: Update name, username, and email in MySQL with live dashboard reflection.
3. **Administrator Control Center**:
   - Protected `/admin/login` and `/admin/dashboard` requiring `isAdmin` server-side session attributes.
   - Live search across registered volunteers by name, username, or email.
   - In-place modal editing of volunteer details.
   - Confirmation-guarded deletion of volunteers with cascade removal of enrollments.
   - Full audit table of all activity registrations across the NGO.

---

## 🛠️ Technology Stack

- **Language**: Java 21 (LTS)
- **Framework**: Spring Boot 3.5.6 (Starter Web, Starter JDBC, Spring Security Crypto, Starter Test)
- **Build Tool**: Apache Maven 3.9+
- **Database**: MySQL 8.0+
- **Server-Side Rendering**: Java Servlets (Jakarta EE 10), JavaServer Pages (JSP), Embedded Apache Tomcat
- **Security**: BCrypt Password Hashing (`BCryptPasswordEncoder`), HTTP Session Tracking, Cache-Control Headers, HTML Entity Escaping
- **Frontend**: HTML5, Vanilla JavaScript (Fetch API, Async/Await), CSS3 (Custom Properties & Flexbox/Grid)

---

## 🗄️ Database Setup & Configuration

### 1. Import Schema & Seed Data
Open MySQL Workbench, phpMyAdmin, or your MySQL CLI and execute the included [`database_setup.sql`](file:///E:/MCA/NGO_volunteer/database_setup.sql):

```bash
mysql -u root -p < database_setup.sql
```

The script safely creates:
- `ngo_db` database
- `users` table (volunteers)
- `admins` table (administrators)
- `activities` table (predefined causes)
- `activity_registrations` table (enrollments with foreign keys)
- Safe idempotent seed data for activities, default admin, and a sample volunteer.

### 2. Configure Database Credentials
Edit [`src/main/resources/application.properties`](file:///E:/MCA/NGO_volunteer/src/main/resources/application.properties) or supply environment variables:

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/ngo_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:root}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

You can also pass credentials at runtime without editing files:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.datasource.username=root --spring.datasource.password=your_password"
```

---

## 🚀 Running the Application

### Option A: Standard Development Mode (Recommended)
From the project root folder:
```bash
mvn spring-boot:run
```
Once started, access the portals in your browser:
- **Volunteer Portal**: [http://localhost:8080/](http://localhost:8080/)
- **Administrator Portal**: [http://localhost:8080/admin-login.html](http://localhost:8080/admin-login.html)

### Option B: Standalone WAR Execution
Build and execute the packaged WAR directly with Java 21:
```bash
mvn clean package
java -jar target/ngo-volunteer-1.0.0.war
```

### Option C: External Apache Tomcat Deployment
Copy `target/ngo-volunteer-1.0.0.war` to your external Tomcat `webapps/` folder:
- Application URL: `http://localhost:8080/ngo-volunteer-1.0.0/`

### Option D: Console Demo (Phase 1 & 2 Viva Demonstration)
Run the standalone console verification program:
```bash
java -cp target/classes app.Main
```

---

## 🧪 Automated Testing

CareConnect includes 18 automated JUnit 5 tests covering all models, service operations, BCrypt encryption, duplicate constraints, and administrator authorization.

Run all tests via Maven:
```bash
mvn test
```

### Test Suite Summary:
- `UserValidationTest`: 6 tests validating entity fields, email regex, password strength, and password masking.
- `UserServiceTest`: 6 tests verifying registration, duplicate email/username rejection, BCrypt authentication, and legacy plaintext password upgrade.
- `ActivityServiceTest`: 4 tests verifying the 4 sample activities, empty-database fallbacks, duplicate enrollment prevention, and registration.
- `AdminServiceTest`: 2 tests verifying admin authentication and credential validation.

---

## 🔐 Pre-Seeded Default Accounts

| Role | Username / Identifier | Password | Access Portal |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` (or `admin@careconnect.org`) | `Admin@123CareConnect` | `/admin-login.html` |
| **Sample Volunteer** | `aman_v` (or `aman@careconnect.org`) | `Volunteer@123` | `/index.html` |

*Note: You can also register any new volunteer account directly from the home page.*

---

## 🐛 Summary of Important Bugs Fixed

1. **Login Validation Identifier Bug**:
   - *Problem*: `index.html` labeled the login field as "Username or Email", but `script.js` ran `validEmail()` check unconditionally, blocking any user attempting to log in with their valid username.
   - *Fix*: Updated `script.js` and `UserController.java` to support both username and email logins seamlessly.
2. **Dashboard Design Inconsistency**:
   - *Problem*: `dashboard.jsp` had disjointed inline styles, harsh green headers, and inconsistent borders that clashed with the primary CareConnect login page branding.
   - *Fix*: Redesigned `dashboard.jsp` using the CareConnect design tokens (`--primary: #5a4f47`, background shapes, warm card styling, badges, input wrappers, and matching footer).
3. **Empty Activities State**:
   - *Problem*: If the database was unseeded, the activities section was completely blank.
   - *Fix*: Implemented a fallback mechanism in `ActivityService` that gracefully provides the 4 specified causes while preserving real database-backed enrollments.
4. **Missing Test Dependencies & Suite**:
   - *Problem*: `pom.xml` lacked test dependencies and `src/test/java` was absent, leaving Phase 1 and 2 unverified by automated build tools.
   - *Fix*: Added `spring-boot-starter-test` and 18 unit tests that run during `mvn test`.
5. **Rogue Class File in Source Tree**:
   - *Problem*: A compiled `UserService.class` existed inside `src/main/java/com/ngo/volunteer/service/`.
   - *Fix*: Removed the stray binary file and added `.gitignore` to prevent compiled classes from polluting the source directory.
6. **Hardcoded Database Password**:
   - *Problem*: Real database passwords were committed in source configuration.
   - *Fix*: Parameterized `application.properties` with environment variable fallbacks (`${DB_PASSWORD:root}`).

---

## 📁 Project Structure

```text
E:\MCA\NGO_volunteer\
├── database_setup.sql                 # MySQL schema creation and idempotent seed data
├── pom.xml                            # Maven project object model and dependencies
├── README.md                          # Comprehensive documentation and setup instructions
├── .gitignore                         # Git exclusion rules for clean version control
├── src\
│   ├── main\
│   │   ├── java\
│   │   │   ├── app\
│   │   │   │   └── Main.java          # Phase 1 & 2 standalone console viva demonstration
│   │   │   └── com\ngo\volunteer\
│   │   │       ├── NgoVolunteerApplication.java  # Spring Boot & Servlet Initializer
│   │   │       ├── config\
│   │   │       │   └── ServletConfiguration.java # Servlet bean registration mappings
│   │   │       ├── controller\
│   │   │       │   └── UserController.java       # REST API endpoints (/api/users/*)
│   │   │       ├── exception\
│   │   │       │   ├── GlobalExceptionHandler.java
│   │   │       │   └── InvalidInputException.java
│   │   │       ├── model\
│   │   │       │   ├── Activity.java
│   │   │       │   ├── ActivityRegistration.java
│   │   │       │   ├── Admin.java
│   │   │       │   └── User.java
│   │   │       ├── repository\
│   │   │       │   ├── ActivityRepository.java
│   │   │       │   ├── AdminRepository.java
│   │   │       │   └── UserRepository.java
│   │   │       ├── service\
│   │   │       │   ├── ActivityService.java
│   │   │       │   ├── AdminService.java
│   │   │       │   ├── UserOperations.java
│   │   │       │   └── UserService.java
│   │   │       └── servlet\
│   │   │           ├── AdminDashboardServlet.java
│   │   │           ├── AdminLoginServlet.java
│   │   │           ├── AdminLogoutServlet.java
│   │   │           ├── AdminVolunteerServlet.java
│   │   │           ├── DashboardServlet.java
│   │   │           ├── LoginServlet.java
│   │   │           ├── LogoutServlet.java
│   │   │           ├── RegisterServlet.java
│   │   │           ├── VolunteerActivityServlet.java
│   │   │           └── VolunteerProfileServlet.java
│   │   ├── resources\
│   │   │   ├── application.properties # Spring Boot & DataSource configuration
│   │   │   └── static\
│   │   │       ├── admin-login.html   # Administrator sign-in portal
│   │   │       ├── index.html         # Volunteer portal (Sign In & Sign Up)
│   │   │       ├── script.js          # Client-side validation & fetch integration
│   │   │       └── style.css          # Unified CareConnect CSS design system
│   │   └── webapp\
│   │       └── WEB-INF\
│   │           └── jsp\
│   │               ├── admin-dashboard.jsp # Protected Administrator Dashboard
│   │               └── dashboard.jsp       # Protected Volunteer Dashboard
│   └── test\
│       └── java\com\ngo\volunteer\
│           ├── model\
│           │   └── UserValidationTest.java  # Phase 1 unit tests
│           └── service\
│               ├── ActivityServiceTest.java # Phase 4 activity tests
│               ├── AdminServiceTest.java    # Admin security tests
│               └── UserServiceTest.java     # Phase 2 service & BCrypt tests
```
