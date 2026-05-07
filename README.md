# CampusConnect - Student Management Dashboard

A **Java RMI** based Student Management System with a modern web frontend. Built with MVC architecture, multithreading, and PostgreSQL (Neon DB).

![Java](https://img.shields.io/badge/Java-RMI-orange)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Neon_DB-blue)
![Architecture](https://img.shields.io/badge/Architecture-MVC-green)

---

## Features

- **Student Management** - Full CRUD operations (Add, View, Edit, Delete students)
- **CSV/Excel Bulk Upload** - Upload students and attendance from CSV files (drag & drop)
- **Attendance Tracking** - Mark and manage attendance with filtering by student/course
- **Notice Board** - Post, edit, and manage campus notices with categories
- **Admin Authentication** - Secure login with session management
- **Real-time Dashboard** - Statistics overview with student count, attendance, and notices
- **Search & Filter** - Search students and filter attendance records
- **Responsive UI** - Modern dark-themed dashboard that works on all devices

---

## Architecture

```
┌─────────────────┐     HTTP      ┌──────────────────┐     RMI      ┌─────────────────┐     JDBC     ┌──────────────┐
│   Frontend      │◄────────────►│  HTTP Bridge      │◄───────────►│   RMI Server    │◄───────────►│  PostgreSQL  │
│  (HTML/CSS/JS)  │  Port 8080   │  (Java HttpServer)│  Port 1099  │  (Java RMI)     │             │  (Neon DB)   │
└─────────────────┘              └──────────────────┘              └─────────────────┘             └──────────────┘
       VIEW                          CONTROLLER                       CONTROLLER                      MODEL
```

### MVC Pattern

| Layer | Technology | Description |
|-------|-----------|-------------|
| **Model** | Java POJOs + DAO + PostgreSQL | Data entities, database access with connection pooling |
| **View** | HTML5, CSS3, JavaScript | Responsive dark-themed dashboard UI |
| **Controller** | Java RMI + HTTP Bridge | Business logic via RMI services, REST API bridge |

### Key Technologies

- **Java RMI** - Remote Method Invocation for distributed computing
- **Multithreading** - Thread pool for concurrent database operations
- **Connection Pooling** - Custom BlockingQueue-based DB connection pool
- **PostgreSQL (Neon DB)** - Cloud-hosted database
- **com.sun.net.httpserver** - Lightweight HTTP server as REST bridge
- **Vanilla JS** - No framework dependencies for frontend

---

## Project Structure

```
java-rmi-project/
├── src/
│   ├── model/                    # Data layer
│   │   ├── Student.java         # Student entity (Serializable)
│   │   ├── Attendance.java      # Attendance entity
│   │   ├── Notice.java          # Notice entity
│   │   └── dao/                 # Data Access Objects
│   │       ├── DatabaseConnection.java  # Connection pool (Singleton)
│   │       ├── StudentDAO.java
│   │       ├── AttendanceDAO.java
│   │       ├── NoticeDAO.java
│   │       └── AdminDAO.java
│   ├── controller/rmi/          # RMI Services
│   │   ├── StudentService.java        # Remote interface
│   │   ├── StudentServiceImpl.java    # Implementation
│   │   ├── AttendanceService.java
│   │   ├── AttendanceServiceImpl.java
│   │   ├── NoticeService.java
│   │   ├── NoticeServiceImpl.java
│   │   ├── AuthService.java
│   │   └── AuthServiceImpl.java
│   ├── server/
│   │   └── RMIServer.java       # RMI server startup
│   ├── bridge/
│   │   └── HttpBridgeServer.java # HTTP-to-RMI bridge
│   └── util/
│       ├── ThreadPoolManager.java # Thread pool management
│       └── JsonUtil.java         # JSON serialization
├── web/                          # Frontend
│   ├── index.html               # Login page
│   ├── dashboard.html           # Main dashboard
│   ├── students.html            # Student management
│   ├── attendance.html          # Attendance tracking
│   ├── notices.html             # Notice board
│   ├── css/style.css            # Stylesheet
│   └── js/
│       ├── api.js               # API client
│       ├── app.js               # Core app logic
│       ├── students.js          # Student page logic
│       ├── attendance.js        # Attendance page logic
│       └── notices.js           # Notices page logic
├── sql/schema.sql               # Database schema
├── lib/postgresql-42.7.3.jar    # JDBC driver
├── compile.bat                  # Windows compile script
├── run-server.bat               # Start RMI server (Windows)
├── run-client.bat               # Start HTTP bridge (Windows)
├── compile.sh                   # Linux/Mac compile script
├── run-server.sh                # Start RMI server (Linux/Mac)
└── run-client.sh                # Start HTTP bridge (Linux/Mac)
```

---

## Prerequisites

- **Java JDK 8+** (JDK 11+ recommended)
- **Internet connection** (for Neon DB cloud database)

---

## How to Run

### Step 1: Compile

**Windows:**
```bash
compile.bat
```

**Linux/Mac:**
```bash
chmod +x compile.sh run-server.sh run-client.sh
./compile.sh
```

### Step 2: Start RMI Server (Terminal 1)

**Windows:**
```bash
run-server.bat
```

**Linux/Mac:**
```bash
./run-server.sh
```

You should see:
```
===========================================
   CampusConnect RMI Server is RUNNING
   Port: 1099
   Services: Student, Attendance,
             Notice, Auth
===========================================
```

### Step 3: Start HTTP Bridge (Terminal 2)

**Windows:**
```bash
run-client.bat
```

**Linux/Mac:**
```bash
./run-client.sh
```

You should see:
```
===========================================
   HTTP Bridge Server is RUNNING
   URL: http://localhost:8080
===========================================
```

### Step 4: Open in Browser

Navigate to: **http://localhost:8080**

### Default Login Credentials

| Username | Password |
|----------|----------|
| admin    | admin123 |

---

## Multithreading Implementation

1. **RMI Runtime Threading** - Each RMI call is handled in a separate thread
2. **ThreadPoolManager** - Custom thread pool (`2 * CPU cores` threads) for DAO operations
3. **Database Connection Pool** - `BlockingQueue<Connection>` for thread-safe DB access (5 connections)
4. **HTTP Server Executor** - Fixed thread pool (10 threads) for concurrent HTTP requests
5. **ConcurrentHashMap** - Thread-safe session management in AuthServiceImpl

---

## Database

The application uses **Neon DB** (cloud PostgreSQL). The schema is auto-created on first server startup.

### Tables
- `admins` - Admin user credentials
- `students` - Student records
- `attendance` - Attendance records (linked to students)
- `notices` - Notice board entries

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Admin login |
| POST | `/api/auth/logout` | Admin logout |
| GET | `/api/auth/validate` | Validate session |
| GET | `/api/students` | List all students |
| GET | `/api/students?search=query` | Search students |
| POST | `/api/students` | Add student |
| PUT | `/api/students` | Update student |
| DELETE | `/api/students/{id}` | Delete student |
| POST | `/api/students/upload` | Bulk import students from CSV |
| GET | `/api/attendance` | List attendance |
| GET | `/api/attendance?student={id}` | Filter by student |
| POST | `/api/attendance` | Mark attendance |
| POST | `/api/attendance/upload` | Bulk import attendance from CSV |
| DELETE | `/api/attendance/{id}` | Delete record |
| GET | `/api/notices` | List notices |
| POST | `/api/notices` | Post notice |
| PUT | `/api/notices` | Update notice |
| DELETE | `/api/notices/{id}` | Delete notice |
| GET | `/api/stats` | Dashboard statistics |

---

## CSV Bulk Upload

You can upload students and attendance records in bulk using CSV files.

### Student CSV Format
```csv
student_id,first_name,last_name,email,department,semester,phone
STU001,John,Doe,john@email.com,Computer Science,6,9876543210
STU002,Jane,Smith,jane@email.com,Information Technology,4,9876543211
```

### Attendance CSV Format
```csv
student_id,course_name,date,status
STU001,Data Structures,2025-05-07,PRESENT
STU002,Data Structures,2025-05-07,ABSENT
STU003,Operating Systems,2025-05-07,LATE
```

### How to Upload
1. Go to **Students** or **Attendance** page
2. Click **"Upload CSV"** button
3. Drag & drop your CSV file or click to browse
4. Click **"Upload & Import"**
5. The system will process and show how many records were imported

Sample CSV files are provided in the `samples/` folder.

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Compilation error | Ensure JDK 8+ is installed and `javac` is in PATH |
| Connection refused | Start RMI Server before HTTP Bridge |
| Database error | Check internet connection (Neon DB is cloud-hosted) |
| Port already in use | Kill existing Java processes or change port in source |

---

## Course Information

- **Subject:** Parallel and Distributed Computing
- **Topic:** Java RMI (Remote Method Invocation)
- **Semester:** 6th

---

## License

This project is for educational purposes.
