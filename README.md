
# Smart Campus Complaint & Issue Management System

**LNCT – HCL Training Mini Hackathon (17–18 Dec 2026) · Problem Statement 1**

Students register complaints about campus problems (broken equipment, Wi-Fi, washrooms, electricity, water…).
Administrators view every complaint, assign it to maintenance staff, update its status and watch resolution statistics.

## Tech stack (as mandated)

| Layer | Technology |
|-------|-----------|
| Language | Java 17+ (Core Java, OOP, Collections, Exception Handling) |
| Framework | Spring Boot 3.3 – Spring Core (IoC / DI), `@Component`, `@Service`, `@Repository`, `@Autowired` |
| REST | `@RestController`, `@GetMapping`, `@PostMapping`, `@PutMapping` |
| Database | MySQL + Spring Data JPA / Hibernate |
| Security | Spring Security (BCrypt passwords, HTTP Basic, role based: `STUDENT`, `ADMIN`) |
| Frontend | React (Vite) – plain `fetch`, no extra UI libraries |
| Testing | Postman collection included |
| Version control | GitHub |

## Folder structure

```
smart-campus-complaint-system/
├── backend/      Spring Boot application (Maven)
│   └── src/main/java/com/lnct/campus/{config,controller,dto,entity,exception,repository,service}
├── frontend/     React application (Vite)
├── database/     schema.sql  (MySQL schema + seed categories)
└── postman/      Postman collection
```

## Features implemented

- Student registration and login (BCrypt hashed passwords, role based access)
- Submit complaints with **category, description, location** (+ title)
- **Unique complaint ID** generated automatically (`CMP-2026-00001`)
- **Admin dashboard** listing all complaints (filter by status)
- **Assign complaints to maintenance staff** (assigning a pending complaint moves it to *In Progress*)
- Update status: **Pending → In Progress → Resolved** (with remarks; resolved complaints are locked)
- Students **track status** of their complaints, or look one up by complaint ID, with a progress tracker
- **Statistics**: total, pending / in-progress / resolved counts, resolution rate %, average resolution time, complaints per category, workload per staff
- Admin can add maintenance staff and categories

## Prerequisites

- JDK 17 or newer
- Maven 3.8+
- MySQL 8 (running on `localhost:3306`)
- Node.js 18+ and npm

## Setup & run

### 1. Database
The app creates the database and tables automatically (`createDatabaseIfNotExist=true`, `ddl-auto=update`).
Optionally create them manually: `mysql -u root -p < database/schema.sql`

### 2. Backend
Edit your MySQL credentials in `backend/src/main/resources/application.properties`
(or set env vars `DB_USERNAME` and `DB_PASSWORD`), then:

```bash
cd backend
mvn spring-boot:run
```
Backend runs at **http://localhost:8080**. On first start it seeds the admin account, 6 categories and 5 sample staff.

| Role | Email | Password |
|------|-------|----------|
| Admin | `admin@lnct.ac.in` | `Admin@123` |
| Student | register from the UI | – |

### 3. Frontend
```bash
cd frontend
npm install
npm run dev
```
Open **http://localhost:5173** (the dev server proxies `/api` to the backend).

## REST API

Authentication: **HTTP Basic** (`Authorization: Basic base64(email:password)`). Public endpoints are marked 🌐.

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/students/register` 🌐 | public | Register a student |
| POST | `/api/auth/login` 🌐 | public | Validate credentials, returns profile + role |
| GET | `/api/categories` 🌐 | public | List categories |
| POST | `/api/categories` | admin | Add category |
| POST | `/api/complaints` | student | Submit complaint (returns generated complaint ID) |
| GET | `/api/complaints?status=` | any | Admin: all complaints · Student: own complaints |
| GET | `/api/complaints/{id}` | any | One complaint by numeric id **or** complaint ID (`CMP-2026-00001`) |
| PUT | `/api/complaints/{id}/status` | admin | Body `{"status":"IN_PROGRESS\|RESOLVED\|PENDING","remarks":"…"}` |
| PUT | `/api/complaints/{id}/assign` | admin | Body `{"staffId":1}` |
| GET | `/api/complaints/dashboard` | admin | Totals and resolution statistics |
| GET | `/api/staff` | admin | List staff |
| POST | `/api/staff` | admin | Add staff |

### Example
```bash
curl -X POST http://localhost:8080/api/students/register -H "Content-Type: application/json" \
  -d '{"name":"Aarav Sharma","email":"aarav@lnct.ac.in","rollNumber":"0201CS221001","phone":"9876500001","department":"CSE","password":"Student@123"}'

curl -u aarav@lnct.ac.in:Student@123 -X POST http://localhost:8080/api/complaints -H "Content-Type: application/json" \
  -d '{"title":"Projector not working","categoryId":1,"location":"Block A, Room 204","description":"Does not switch on"}'
```

Errors are returned as JSON: `{ "status": 400, "error": "Bad Request", "message": "…", "fieldErrors": {…} }`.

## Testing with Postman
Import `postman/Smart-Campus-Complaints.postman_collection.json` and run the folders in order (1 → 3).
Variables (base URL, credentials, captured IDs) are stored in the collection and filled in by test scripts.

## Database schema

`student(id, name, email, roll_number, phone, department, password, role, created_at)`
`category(id, name, description)`
`staff(id, name, phone, specialization)`
`complaint(id, complaint_id, title, description, location, category_id → category, student_id → student, staff_id → staff, status, remarks, created_at, updated_at, resolved_at)`

The `student` table also holds the single `ADMIN` account (role column).
