# CliniPharm Manager

**Clinic and Pharmacy Management System** — CSE242 / CSE232 Advanced Software Engineering, Fall 2026
Ain Shams University, Faculty of Engineering, Computer Engineering and Software Systems Program.

CliniPharm Manager is a JavaFX desktop prototype that connects a clinic and a pharmacy in one system. Doctors write prescriptions, pharmacists dispense them, receptionists run appointments and the waiting queue, and patients book and follow their visits.

## Live demo / web prototype

> 🔗 **Web prototype (vibe-coded):** `PUT-THE-LINK-HERE`

## Features

| Role | What they can do |
|------|------------------|
| **Patient** | Sign up and log in, book appointments, view past visits and upcoming appointments, schedule follow-ups, open the FAQ menu |
| **Doctor** | View the dashboard and patient details, search patients by name or ID, add diagnoses to the medical history, create prescriptions, manage appointments |
| **Pharmacist** | Check patient medical records, manage prescriptions, dispense medications, check and update medicine supply |
| **Receptionist** | Add and view patients, view available doctors, create, reschedule and cancel appointments, manage the queue (add, remove, reorder), send appointment reminders |

## Tech stack

- Java 21
- JavaFX 21.0.5 (FXML screens + CSS)
- SQLite (`sqlite-jdbc`), the database file is created automatically on first run
- Maven

## How to run

1. Install **JDK 21** and **Maven**.
2. Clone the repository and open it:
   ```bash
   git clone https://github.com/aspxc1/Clinic-and-Pharm-Prototype.git
   cd Clinic-and-Pharm-Prototype
   ```
3. Run the app:
   ```bash
   mvn javafx:run
   ```
   Or open the project in IntelliJ IDEA and run `controllers.Main`.

The SQLite file `clinic_pharmacy.db` is created in the project folder the first time the app starts (it is ignored by Git).

## Repository structure

```
.
├── controllers/        JavaFX controllers (one per screen) + Main / Launcher / Session
├── model/              Domain classes (Patient, Doctor, Appointment, Prescription, ...)
│   ├── dao/            Data access objects (SQLite)
│   └── db/             Database setup and seed data
├── screens/            FXML screens
├── styles/             CSS
├── docs/
│   ├── CliniPharm_Project_Document.docx    Full project document
│   ├── CliniPharm_Presentation.pptx        Presentation
│   └── diagrams/                           All UML / analysis diagrams (see below)
└── pom.xml
```

## Documentation

- 📄 [Project document (Word)](docs/CliniPharm_Project_Document.docx)
- 📊 [Presentation (PowerPoint)](docs/CliniPharm_Presentation.pptx)

### Diagrams

| Folder | Content |
|--------|---------|
| [`docs/diagrams/01-use-case`](docs/diagrams/01-use-case) | Use case diagrams for Doctor, Patient, Pharmacist, Receptionist |
| [`docs/diagrams/02-swimlane`](docs/diagrams/02-swimlane) | Swimlane diagram for each use case |
| [`docs/diagrams/03-collaboration`](docs/diagrams/03-collaboration) | Collaboration (interaction) diagrams for each use case |
| [`docs/diagrams/04-crc-cards`](docs/diagrams/04-crc-cards) | CRC cards, first and second iteration |
| [`docs/diagrams/05-design-models`](docs/diagrams/05-design-models) | Class, client-object relation, component, state and architecture diagrams |

Preview of the main design models:

![Architecture](docs/diagrams/05-design-models/56-Arch.png)

![Class Diagram](docs/diagrams/05-design-models/52-Class-Diagram.png)

## Known limitations (prototype)

- Passwords are stored as plain text in the database. A real deployment must hash them.
- The SMS reminder service is a stub and does not send real messages.

## Team

Computer Engineering and Software Systems Program, Ain Shams University — CSE242 term project, Fall 2026.
Team members are listed on the cover page of the [project document](docs/CliniPharm_Project_Document.docx).
