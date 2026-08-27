# Secure Examination Paper Lifecycle Using Cryptography and Secret Sharing

**Course:** Cryptography and Network Security — 22CSE71 (Team 12)  
**Team Members:** Trivia Creda Veigas, Winona Lobo, Shripad Wadekar, Mithil Kharvi

---

## Architecture Overview

This project implements an end-to-end secure examination paper lifecycle, preventing unauthorized pre-examination access through combined security primitives:

- **AES-256-GCM:** Authenticated symmetric encryption for encrypted question paper storage.
- **Shamir's Secret Sharing ($k, n$):** Key splitting so no single administrator holds the complete secret.
- **Time-Controlled Release Window:** Backend-enforced examination schedule validation.
- **Geofenced Access Control:** Server-side geographic region validation for reconstruction.
- **Role-Based Access Control (RBAC):** Backend privilege management (`ADMIN`, `FACULTY`, `EXAM_CONTROLLER`).
- **Audit Logging:** Tamper-evident logging of all security events without leaking secrets.

---

## Directory Layout

```text
c:\pblprojectsecureexamination\
├── backend/            # Spring Boot 3 Java 17/21 application
│   ├── pom.xml
│   └── src/
├── frontend/           # Vite + React + TypeScript + Tailwind CSS UI
│   ├── package.json
│   └── src/
├── docker-compose.yml  # PostgreSQL service configuration
└── README.md
```

---

## Getting Started

### 1. Database Setup
```bash
docker-compose up -d
```

### 2. Backend Setup
```bash
cd backend
mvn spring-boot:run
```
*(Backend runs on `http://localhost:8080`)*

### 3. Frontend Setup
```bash
cd frontend
npm install
npm run dev
```
*(Frontend runs on `http://localhost:5173`)*
