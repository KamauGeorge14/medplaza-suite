# MedPlaza Suite 🏥

A full-stack **Hospital Management System** built with tools:

- **Backend:** Spring Boot 3 · Java 17 · MySQL 8 · JPA/Hibernate · Spring Security + JWT
- **Frontend:** JavaFX 17 · Maven

## Project Structure

```
medplaza-suite/
├── src/                    # Spring Boot backend (REST API on :8080)
├── pom.xml                 # Backend Maven config
└── frontend/               # JavaFX desktop client
    ├── src/
    └── pom.xml
```

## Running Locally

### Prerequisites
- Java 17+
- MySQL 8.0
- Apache Maven 3.9+

### 1. Start Backend
```bash
cd medplaza-suite
mvn spring-boot:run
# API runs at http://localhost:8080
```

### 2. Start Frontend (new terminal)
```bash
cd medplaza-suite/frontend
mvn clean javafx:run
```

## Default Credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@medplaza.com | Admin@123 |
| Doctor | doctor@medplaza.com | Doctor@123 |
| Receptionist | receptionist@medplaza.com | Recept@123 |

## Features
- Patient registration & management
- Appointment scheduling
- Doctor consultation (diagnosis, drug prescriptions, invoicing)
- Pharmacy queue management
- Invoice & billing (auto-generated on consultation)
- Role-based access (Admin / Doctor / Receptionist)
- Staff management
- Analytics & reports dashboard
