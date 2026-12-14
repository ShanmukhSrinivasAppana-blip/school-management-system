# School Management System (Enterprise Desktop Application)

An enterprise-grade **School Management System** desktop application developed in **Java 17**, **Java Swing & AWT**, and **MySQL 8** via pure JDBC. The application is built using a strict layered **MVC + DAO** architectural pattern, featuring high-DPI modern custom UI components, SHA-256 cryptographic salted authentication, transactional batch operations, printable fee receipts, and official academic report cards with print preview.

---

## 🏛️ Architecture Overview

The application follows a clean, decoupled layered design with no ORMs:

```
src/main/java/com/school/
  ├── Main.java                          # Application entry point (EDT bootstrap, Look-and-Feel)
  ├── config/
  │   ├── DBConfig.java                  # Loads db.properties (external or classpath fallback)
  │   └── DBConnection.java              # JDBC Connection manager, schema & seed initializer
  ├── model/                             # Domain Entities
  │   ├── Role.java                      # ENUM (ADMIN, TEACHER, STUDENT)
  │   ├── User.java                      # Authentication & account state
  │   ├── Student.java                   # Student directory entity
  │   ├── Faculty.java                   # Educator & staff entity
  │   ├── Subject.java                   # Class curriculum subject
  │   ├── Exam.java                      # Examination entity
  │   ├── Mark.java                      # Subject exam score with transient labels
  │   ├── FeeStructure.java              # Fee component schedule
  │   ├── FeePayment.java                # Financial transaction record
  │   ├── LeaveRequest.java              # Leave application and review tracking
  │   └── ReportCard.java                # Compiled academic transcript & rank model
  ├── dao/                               # Data Access Layer (Interfaces & JDBC Implementations)
  │   ├── UserDAO.java / UserDAOImpl.java
  │   ├── StudentDAO.java / StudentDAOImpl.java
  │   ├── FacultyDAO.java / FacultyDAOImpl.java
  │   ├── SubjectDAO.java / SubjectDAOImpl.java
  │   ├── ExamDAO.java / ExamDAOImpl.java
  │   ├── MarkDAO.java / MarkDAOImpl.java          # Batch transactional save
  │   ├── FeeDAO.java / FeeDAOImpl.java            # Transactional receipt generation
  │   └── LeaveDAO.java / LeaveDAOImpl.java        # Overlap detection queries
  ├── service/                           # Business Logic Layer
  │   ├── AuthService.java               # Authentication, 5-attempt lockout tracker
  │   ├── FeeService.java                # Payment validation & dues computation
  │   ├── ReportCardService.java         # Grading scale, rankings, transcript compiler
  │   └── LeaveService.java              # Overlap prevention & review workflow
  ├── ui/                                # Presentation Layer (Swing + AWT)
  │   ├── LoginFrame.java                # Login window with demo credentials chips & DB status
  │   ├── DashboardFrame.java            # Main window (sidebar navigation + CardLayout)
  │   ├── panels/
  │   │   ├── StudentPanel.java          # Student directory CRUD, search & class filtering
  │   │   ├── FacultyPanel.java          # Faculty directory CRUD & department management
  │   │   ├── ExamMarksPanel.java        # Inline editable gradebook with batch save
  │   │   ├── FeePanel.java              # Payments, pending dues, receipt generation
  │   │   ├── ReportCardPanel.java       # Report card generator, rankings & print preview
  │   │   └── LeavePanel.java            # Application form, approval review & history
  │   └── components/                    # Reusable Custom Modern Swing Components
  │       ├── UIConstants.java           # Design tokens: palette, typography, margins
  │       ├── ModernButton.java          # Rounded buttons with hover & press animations
  │       ├── ModernTextField.java       # Text input with placeholder & focus glow
  │       ├── ModernPasswordField.java   # Password input with placeholder & focus glow
  │       ├── ModernTable.java           # Table with alternating rows & styled headers
  │       ├── CardPanel.java             # Rounded card surface container
  │       ├── StatusCellRenderer.java    # Colored pill badges (APPROVED/PENDING/REJECTED/PASS/FAIL)
  │       ├── LoadingOverlay.java        # GlassPane async loading overlay
  │       └── PrintPreviewDialog.java    # Modal print preview with zoom & printer dispatch
  ├── util/                              # Utilities
  │   ├── PasswordUtil.java              # SHA-256 + 32-hex random salt hashing
  │   ├── Validator.java                 # Regex and business rule input validation
  │   ├── DateUtil.java                  # Date formatting, parsing, and arithmetic
  │   ├── SessionManager.java            # Singleton active session tracking
  │   ├── ReceiptPrinter.java            # java.awt.print.Printable fee receipt layout
  │   └── ReportCardPrinter.java         # java.awt.print.Printable report card layout
  └── exception/                         # Custom Exception Hierarchy
      ├── DataAccessException.java       # Wrapped SQLExceptions
      ├── ValidationException.java       # Input & business rule failures
      └── AuthException.java             # Authentication & lockout errors
src/main/resources/
  ├── db.properties                      # Active database connection settings
  ├── db.properties.example              # Configuration template
  ├── schema.sql                         # Complete MySQL 8 DDL with constraints & indexes
  └── seed.sql                           # Seed data (1 admin, 3 faculty, 10 students, exams, fees)
```

---

## 🚀 Key Features

### 1. Robust Security & Authentication
- **SHA-256 with Per-User Salt**: Password salts are generated using `java.security.SecureRandom` (16 bytes / 32 hex characters) and hashed using standard `java.security.MessageDigest`.
- **Constant-Time Verification**: Verification uses `MessageDigest.isEqual` to safeguard against timing side-channel attacks.
- **Lockout Mechanism**: Blocks brute-force attacks after 5 consecutive failed login attempts with a 60-second cooldown timer.
- **Role-Based Navigation**: UI options and tabs automatically adapt to the user's role (`ADMIN`, `TEACHER`, or `STUDENT`).

### 2. Live Dashboard & Statistics
- Real-time KPI summary cards: Total Students, Total Faculty, Pending Leave Applications, and Fees Collected This Month.
- Dynamic welcome banner reflecting the active user profile.
- Quick navigation shortcuts.

### 3. Student & Faculty Directory (CRUD)
- Search filter across name, roll number/employee code, email, and phone.
- Class-level filtering.
- Input validation on email format, phone numbers, unique identifiers, and date formats.
- Deletion safety with confirmation dialogs.

### 4. Examination Marks Entry
- Select Class → Exam → Subject.
- Direct inline editing of marks in an interactive table.
- Automatic score validation (0 to Maximum Marks).
- Real-time computation of Percentage, Pass/Fail status, Class Average, Top Score, and Pass Rate.
- **Batch Save Transaction**: Saves or updates all marks in a single atomic JDBC transaction (`setAutoCommit(false)`, `executeBatch()`, `commit()`, and `rollback()`).

### 5. Fee Management & Receipt Printing
- Fee structure configuration per class.
- Live calculation of Outstanding Dues and Total Paid to Date per student.
- Automatic formatted receipt generation (e.g. `RCP-YYYYMM-0001`).
- **Official Printable Receipt**: Built using `java.awt.print.Printable`, rendered with school crest, metadata, itemized breakdown, and signature lines.
- **Print Preview Dialog**: Zoom in/out, page preview, and direct printer dispatch.

### 6. Academic Report Cards & Rankings
- Aggregates subject marks, grand totals, and overall percentages.
- Configurable grading scale: A+ (≥90%), A (≥80%), B (≥70%), C (≥60%), D (≥50%), F (<50%).
- Automatic class rank computation comparing student totals within the class.
- Printable academic transcript with print preview.

### 7. Leave Application & Approval Workflow
- Students and Faculty submit leave applications with start date, end date, and reason.
- **Overlap Prevention**: Validates that no existing approved leave overlaps with the requested date range.
- Teacher & Admin review workflow: approve or reject with comments.
- Total approved leave days tracked per applicant.

### 8. Reliability & Threading
- **EDT Safety**: All database interactions run off the Event Dispatch Thread using `SwingWorker` with visual loading indicators.
- **DB-Down Resilience**: Startup automatically detects MySQL availability. If MySQL is offline, the user is offered a graceful option to launch in **Demo / In-Memory Mode** or retry after starting MySQL.

---

## 👥 Default User Credentials

| Role | Username | Password | Linked Entity / Notes |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin` | `Admin@123` | System Administrator (Full Access) |
| **TEACHER** | `teacher1` | `Teacher@123` | Dr. Robert Smith (Mathematics, EMP001) |
| **TEACHER** | `teacher2` | `Teacher@123` | Sarah Johnson (Science, EMP002) |
| **TEACHER** | `teacher3` | `Teacher@123` | Michael Brown (English, EMP003) |
| **STUDENT** | `student1` | `Student@123` | Alice Green (Class 10-A, R1001) |
| **STUDENT** | `student2` | `Student@123` | Bob White (Class 10-A, R1002) |
| **STUDENT** | `student3` | `Student@123` | Charlie Black (Class 10-A, R1003) |
| **STUDENT** | `student4` .. `student10` | `Student@123` | Diana Ross, Ethan Hunt, etc. |

*(The login screen also provides one-click "Demo fill" chips for Admin, Teacher, and Student).*

---

## 🛠️ Prerequisites

- **Java Development Kit (JDK)**: Java 17 or higher (`java -version`)
- **Apache Maven**: Version 3.8 or higher (`mvn -version`)
- **MySQL Server** (Optional for production; app includes automatic embedded demo mode): MySQL 8.0+

---

## 🗄️ Database Setup (MySQL 8)

### Option A: Using MySQL Server
1. Ensure your MySQL server is running on `localhost:3306`.
2. Create the database:
   ```sql
   CREATE DATABASE IF NOT EXISTS school_db;
   ```
3. Edit `src/main/resources/db.properties` (or place a `db.properties` in your execution directory):
   ```properties
   db.url=jdbc:mysql://localhost:3306/school_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.user=root
   db.password=YOUR_PASSWORD
   db.driver=com.mysql.cj.jdbc.Driver
   ```
4. When the application starts, `DBConnection.initializeDatabase()` automatically executes `schema.sql` and `seed.sql` if the tables are not yet present! Alternatively, you can run them manually:
   ```bash
   mysql -u root -p school_db < src/main/resources/schema.sql
   mysql -u root -p school_db < src/main/resources/seed.sql
   ```

### Option B: Instant In-Memory / Demo Mode
If MySQL is not installed or running, the application will detect this on startup and offer to start immediately using the built-in **In-Memory Database Engine** with complete seed data.

---

## 📦 How to Build and Run

### 1. Compile and Package Runnable Uber JAR
Run Maven from the project root:
```bash
mvn clean package
```
This produces the standalone runnable executable jar at:
`target/school-management-system-1.0.0.jar`

### 2. Run the Application
```bash
java -jar target/school-management-system-1.0.0.jar
```

---

## 🧪 Verification & Automated Tests

All 9 phases have dedicated automated test suites verifying every layer:
- `com.school.Phase1Test`: Database connection, schema & seed loading, PasswordUtil.
- `com.school.Phase2Test`: All DAO implementations (CRUD, queries, transactions).
- `com.school.Phase3Test`: AuthService, SessionManager, and 5-attempt lockout logic.
- `com.school.Phase4Test`: DashboardFrame and role-based navigation filtering.
- `com.school.Phase5Test`: StudentPanel and FacultyPanel UI instantiation and operations.
- `com.school.Phase6Test`: ExamMarksPanel and inline gradebook editing.
- `com.school.Phase7Test`: FeePanel, payment transaction, and ReceiptPrinter.
- `com.school.Phase8Test`: ReportCardService, ranking algorithm, and ReportCardPrinter.
- `com.school.Phase9Test`: LeaveService, overlap detection, and LeavePanel workflow.

To run all tests:
```bash
mvn test
```

---

## 🖼️ Application Preview

```
+---------------------------------------------------------------------------------+
| 🎓 SCHOOLDESK  |  Dashboard Overview                    [ADMIN] admin  [Log Out]|
+---------------------------------------------------------------------------------+
|  MAIN MENU     |  +-----------------------------------------------------------+ |
| 📊 Overview    |  | Welcome back, admin!                                      | |
| 👨‍🎓 Students    |  +-----------------------------------------------------------+ |
| 👩‍🏫 Faculty     |  | [10 STUDENTS]  [3 FACULTY]  [2 PENDING LEAVES]  [$75,000] | |
| 📝 Exam Marks  |  +-----------------------------------------------------------+ |
| 💳 Fee Mgmt    |  | QUICK WORKFLOWS:                                          | |
| 📜 Report Card |  | [👨‍🎓 Students]  [📝 Record Marks]  [💳 Fees]  [📅 Leaves]   | |
| 📅 Leaves      |  +-----------------------------------------------------------+ |
+---------------------------------------------------------------------------------+
```
*(Screenshots can be captured during active execution).*
