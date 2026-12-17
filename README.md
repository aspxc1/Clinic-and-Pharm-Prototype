<div align="center">

# 🏥 CliniPharm Manager

### Clinic & Pharmacy Management System

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21.0.5-1B6AC6?style=for-the-badge&logo=java&logoColor=white)](https://openjfx.io/)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)](https://maven.apache.org/)
[![SQLite](https://img.shields.io/badge/SQLite-Database-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://www.sqlite.org/)
[![Course](https://img.shields.io/badge/CSE242-Ain_Shams_University-06524B?style=for-the-badge)](https://eng.asu.edu.eg/)

**One system that connects a clinic and a pharmacy.**
Doctors diagnose and prescribe, pharmacists dispense and track stock, receptionists run the appointments and the waiting queue, and patients book and follow their own visits, all through a JavaFX desktop app with four role-based portals.

[🛠️ Diagramming Tool](#%EF%B8%8F-diagramming-tool) · [✨ Features](#-features) · [🖼️ Screenshots](#%EF%B8%8F-screenshots) · [📐 Diagrams](#-analysis--design-diagrams) · [🚀 Run it](#-getting-started) · [👥 Team](#-team)

</div>

---

## 🛠️ Diagramming Tool

To draw the analysis and design diagrams of this project (use case, swimlane, collaboration, class and the other UML diagrams), the team built its own web-based diagramming tool with vibe coding, similar in spirit to Lucidchart. It was used for the design work behind the diagrams in [`docs/diagrams`](docs/diagrams).

<div align="center">

[![Open the Diagramming Tool](https://img.shields.io/badge/▶_Open_Diagramming_Tool-Live-06524B?style=for-the-badge&logo=googlechrome&logoColor=white)](https://v0-lutidv2.vercel.app/)

</div>

## 📚 Project Resources

| Resource | Link |
|---|---|
| 📄 Full project document (SRS, analysis, design, estimation) | [`docs/CliniPharm_Project_Document.docx`](docs/CliniPharm_Project_Document.docx) |
| 📊 Presentation | [`docs/CliniPharm_Presentation.pptx`](docs/CliniPharm_Presentation.pptx) |
| 📐 All UML and analysis diagrams (56 images) | [`docs/diagrams/`](docs/diagrams) |
| 🖼️ Prototype screenshots | [`docs/screenshots/`](docs/screenshots) |

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Features](#-features)
- [Screenshots](#%EF%B8%8F-screenshots)
- [Role Capabilities](#-role-capabilities)
- [Analysis & Design Diagrams](#-analysis--design-diagrams)
- [System Architecture](#%EF%B8%8F-system-architecture)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Demo Accounts](#-demo-accounts)
- [Tech Stack](#%EF%B8%8F-tech-stack)
- [Known Limitations](#%EF%B8%8F-known-limitations)
- [Academic Context](#-academic-context)
- [Team](#-team)

---

## 🔍 Overview

Small clinics usually run their appointments on one tool and their pharmacy on another, so a prescription written by the doctor has to be re-entered or carried on paper to the pharmacist. **CliniPharm Manager** removes that gap. A prescription created in the clinic shows up directly in the pharmacy, where it is checked against stock and dispensed, and the patient can see the whole journey from their own portal.

| Highlight | Description |
|---|---|
| 🔐 **Role-based portals** | Patient, Doctor, Pharmacist and Receptionist each get their own dashboard and permissions |
| 📅 **Smart appointment booking** | Pick a specialization, a doctor, then a free time slot from the doctor's timetable |
| 🧾 **Doctor → Pharmacist prescriptions** | A prescription created by a doctor appears instantly in the pharmacist's queue |
| 💊 **Inventory control** | Live stock, low-stock status and expiry warnings for every medicine |
| 🚶 **Waiting queue** | The receptionist enqueues, calls the next patient and reorders the queue |
| 💾 **Zero-setup database** | SQLite is created and seeded with demo data on first launch |

---

## ✨ Features

### 🧑‍🤝‍🧑 Patient
- Sign up with name, email, date of birth, password and optional allergies / medical history
- Book an appointment in three steps: specialization → doctor → available time slot
- Dashboard with the **next appointment**, **waiting queue position** and **current prescription**
- View upcoming and past visits, and cancel an appointment

### 🩺 Doctor
- See **pending requests** and **accepted appointments**, then accept or reject each request
- Search a patient by ID or name and read the full medical history
- Add diagnosis notes to the patient's medical history
- Create a prescription by choosing the medicines (multi-select)

### 💊 Pharmacist
- Dashboard with pending prescriptions, expiry warnings (30 days) and inventory size
- Review a pending prescription, add medicines to a cart, then **complete and dispense** it or **reject** it
- Check medicine supply by name or ID, list all medicines and view expiry warnings
- Recent transactions list with totals

### 🛎️ Receptionist
- See the **waiting queue** and the **next patient**
- Add a registered patient to the queue
- **Call next** (dequeue) and **change the order** of the queue

---

## 🖼️ Screenshots

> Real screenshots of the JavaFX prototype. Log in with the [demo accounts](#-demo-accounts) to see the same data.

### 🔑 Authentication

<table>
<tr>
<td align="center" width="50%"><img src="docs/screenshots/01-login.png" alt="Login screen"/><br/><b>Login</b><br/><sub>Pick a role, then sign in with name or email</sub></td>
<td align="center" width="50%"><img src="docs/screenshots/02-patient-signup.png" alt="Patient sign up"/><br/><b>Patient Sign Up</b><br/><sub>Create an account in under a minute</sub></td>
</tr>
</table>

### 🧑‍🤝‍🧑 Patient Portal

<table>
<tr>
<td align="center" width="50%"><img src="docs/screenshots/03-patient-dashboard.png" alt="Patient dashboard"/><br/><b>Dashboard</b><br/><sub>Next appointment, queue and prescription</sub></td>
<td align="center" width="50%"><img src="docs/screenshots/05-patient-appointments.png" alt="My appointments"/><br/><b>My Appointments</b><br/><sub>Upcoming, past, and cancel</sub></td>
</tr>
</table>

### 🩺 Doctor Portal

<table>
<tr>
<td align="center" width="50%"><img src="docs/screenshots/06-doctor-dashboard.png" alt="Doctor dashboard"/><br/><b>Manage Appointments</b><br/><sub>Accept or reject pending requests</sub></td>
<td align="center" width="50%"><img src="docs/screenshots/07-doctor-clinical.png" alt="Diagnosis and prescription"/><br/><b>Diagnosis &amp; Prescription</b><br/><sub>Medical history, diagnosis and prescriptions</sub></td>
</tr>
</table>

### 🛎️ Receptionist Portal

<table>
<tr>
<td align="center"><img src="docs/screenshots/08-receptionist-dashboard.png" alt="Queue management"/><br/><b>Queue Management</b><br/><sub>Enqueue, call next and reorder</sub></td>
</tr>
</table>

### 💊 Pharmacist Portal

<table>
<tr>
<td align="center" width="33%"><img src="docs/screenshots/09-pharmacist-dashboard.png" alt="Pharmacy dashboard"/><br/><b>Pharmacy Dashboard</b><br/><sub>Pending prescriptions and expiry warnings</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/10-dispense-medication.png" alt="Dispense medication"/><br/><b>Dispense Medication</b><br/><sub>Cart, dispense or reject</sub></td>
<td align="center" width="33%"><img src="docs/screenshots/11-medicine-supply.png" alt="Medicine supply"/><br/><b>Medicine Supply</b><br/><sub>Stock, price and expiry status</sub></td>
</tr>
</table>

---

## 👥 Role Capabilities

| Capability | 🧑‍🤝‍🧑 Patient | 🩺 Doctor | 💊 Pharmacist | 🛎️ Receptionist |
|---|:---:|:---:|:---:|:---:|
| Sign up / log in | ✅ | ✅ | ✅ | ✅ |
| Book an appointment | ✅ | — | — | — |
| Cancel an appointment | ✅ | — | — | — |
| Accept / reject appointment requests | — | ✅ | — | — |
| View patient medical history | — | ✅ | ✅ | — |
| Add diagnosis | — | ✅ | — | — |
| Create prescription | — | ✅ | — | — |
| Dispense / reject prescription | — | — | ✅ | — |
| Check medicine stock and expiry | — | — | ✅ | — |
| Manage the waiting queue | — | — | — | ✅ |

---

## 📐 Analysis & Design Diagrams

The project follows a full analysis-and-design process. Every diagram is in [`docs/diagrams`](docs/diagrams) and explained in the [project document](docs/CliniPharm_Project_Document.docx).

| Folder | Content | Count |
|---|---|:---:|
| [`01-use-case`](docs/diagrams/01-use-case) | Use case diagrams per role | 4 |
| [`02-swimlane`](docs/diagrams/02-swimlane) | Swimlane diagram for each use case | 22 |
| [`03-collaboration`](docs/diagrams/03-collaboration) | Collaboration (interaction) diagrams | 23 |
| [`04-crc-cards`](docs/diagrams/04-crc-cards) | CRC cards, first and second iteration | 2 |
| [`05-design-models`](docs/diagrams/05-design-models) | Class, client-object relation, component, state and architecture diagrams | 5 |

### 🎭 Use Case Diagrams

<table>
<tr>
<td align="center" width="50%"><img src="docs/diagrams/01-use-case/49-Use-Case-Diagrams_Patient-UseCase.png" alt="Patient use cases"/><br/><b>Patient</b></td>
<td align="center" width="50%"><img src="docs/diagrams/01-use-case/51-Use-Case-Diagrams_Doctor-UseCase.png" alt="Doctor use cases"/><br/><b>Doctor</b></td>
</tr>
<tr>
<td align="center" width="50%"><img src="docs/diagrams/01-use-case/50-Use-Case-Diagrams_Pharmacist-UseCase.png" alt="Pharmacist use cases"/><br/><b>Pharmacist</b></td>
<td align="center" width="50%"><img src="docs/diagrams/01-use-case/48-Use-Case-Diagrams_Receptionist-UseCase.png" alt="Receptionist use cases"/><br/><b>Receptionist</b></td>
</tr>
</table>

### 🧩 Design Models

<details open>
<summary><b>Class Diagram</b></summary>
<br/>
<div align="center">

![Class Diagram](docs/diagrams/05-design-models/52-Class-Diagram.png)

</div>
</details>

<details>
<summary><b>Component Diagram</b></summary>
<br/>
<div align="center">

![Component Diagram](docs/diagrams/05-design-models/54-Component-Diagram.png)

</div>
</details>

<details>
<summary><b>State Diagram</b></summary>
<br/>
<div align="center">

![State Diagram](docs/diagrams/05-design-models/55-State-Diagram.png)

</div>
</details>

<details>
<summary><b>Client-Object Relation Diagram</b></summary>
<br/>
<div align="center">

![Client Object Relation Diagram](docs/diagrams/05-design-models/53-Client-Object-Relation-Diagram.png)

</div>
</details>

<details>
<summary><b>CRC Cards (first and second iteration)</b></summary>
<br/>
<div align="center">

![CRC first iteration](docs/diagrams/04-crc-cards/01-CRC-and-Class_CRC-First-Iteration.png)

![CRC second iteration](docs/diagrams/04-crc-cards/02-CRC-and-Class_CRC-Second-Iteration.png)

</div>
</details>

---

## 🏗️ System Architecture

<div align="center">

![Architecture](docs/diagrams/05-design-models/56-Arch.png)

</div>

The code is organized in layers:

| Layer | Package | Responsibility |
|---|---|---|
| **View** | `screens/`, `styles/` | FXML screens and CSS |
| **Controller** | `controllers/` | One controller per screen, plus `Main`, `Launcher` and `Session` |
| **Model** | `model/` | Domain classes: `User` → `Patient`, `Doctor`, `Pharmacist`, `Receptionist`, plus `Appointment`, `Prescription`, `Medicine`, `Queue`, `Transaction`, `SMSService` |
| **Data access** | `model/dao/`, `model/db/` | One DAO per entity and the SQLite setup with seed data |

**OOP concepts used:** inheritance (`User` as the abstract base of all roles and the shared login), encapsulation, polymorphism on `login()`, and the DAO pattern to keep SQL out of the domain classes.

---

## 📁 Project Structure

```
Clinic-and-Pharm-Prototype/
│
├── pom.xml                         # Maven build configuration
│
├── controllers/                    # JavaFX controllers
│   ├── Main.java · Launcher.java · Session.java
│   ├── LoginController.java · PatientSignUpController.java
│   ├── Patient*Controller.java     # Dashboard, Book, Appointments
│   ├── Doctor*Controller.java      # Dashboard, Clinical
│   ├── Pharmacist*Controller.java  # Dashboard, Dispense, Supply
│   └── ReceptionistController.java
│
├── model/                          # Domain classes
│   ├── User, Patient, Doctor, Pharmacist, Receptionist
│   ├── Appointment, Prescription, Medicine, Queue, Transaction
│   ├── SMSService
│   ├── dao/                        # PatientDAO, DoctorDAO, AppointmentDAO, ...
│   └── db/Database.java            # Schema + demo seed data
│
├── screens/                        # FXML screens (11)
├── styles/                         # style.css · patient.css
│
└── docs/
    ├── CliniPharm_Project_Document.docx
    ├── CliniPharm_Presentation.pptx
    ├── screenshots/                # Prototype screenshots
    └── diagrams/                   # UML and analysis diagrams
        ├── 01-use-case/
        ├── 02-swimlane/
        ├── 03-collaboration/
        ├── 04-crc-cards/
        └── 05-design-models/
```

---

## 🚀 Getting Started

### Prerequisites

| Tool | Version | Link |
|---|---|---|
| Java JDK | 21 | [Download](https://adoptium.net/) |
| Apache Maven | 3.6+ | [Download](https://maven.apache.org/download.cgi) |

### Required Packages

Managed automatically by Maven via [`pom.xml`](pom.xml) (or add manually if not using Maven):

- `org.openjfx:javafx-controls:21.0.5` — JavaFX UI controls
- `org.openjfx:javafx-fxml:21.0.5` — FXML screen loader
- `org.xerial:sqlite-jdbc:3.46.1.3` — SQLite JDBC driver
- `org.openjfx:javafx-maven-plugin:0.0.8` — Maven plugin for `mvn javafx:run`

```bash
java -version     # Expected: 21.x
mvn -version      # Expected: Apache Maven 3.x
```

### 1. Clone the repository

```bash
git clone https://github.com/aspxc1/Clinic-and-Pharm-Prototype.git
cd Clinic-and-Pharm-Prototype
```

### 2. Run

```bash
mvn javafx:run
```

Or open the folder in **IntelliJ IDEA** as a Maven project and run `controllers.Launcher`.

> **Note:** On first launch the app creates `clinic_pharmacy.db` in the project folder and fills it with the demo data below. The file is ignored by Git. Delete it to reset the data.

---

## 🔑 Demo Accounts

Choose the role on the login screen, then sign in with the **name or email** and the password. All demo accounts use the password `pass123`.

| Role | Name | Email |
|---|---|---|
| 🧑‍🤝‍🧑 Patient | `ali` | `ali@example.com` |
| 🧑‍🤝‍🧑 Patient | `nour` | `nour@example.com` |
| 🧑‍🤝‍🧑 Patient | `karim` | `karim@example.com` |
| 🩺 Doctor (General Medicine) | `dr.ahmed` | `ahmed@clinic.com` |
| 🩺 Doctor (Pediatrics) | `dr.mona` | `mona@clinic.com` |
| 💊 Pharmacist | `omar` | `omar@pharmacy.com` |
| 🛎️ Receptionist | `sara` | `sara@clinic.com` |

### Demo medicines (initial stock)

| ID | Medicine | Stock | Note |
|---|---|:---:|---|
| MED-001 | Paracetamol 500mg | 120 | Normal stock |
| MED-002 | Amoxicillin 250mg | 45 | Normal stock |
| MED-003 | Ibuprofen 400mg | 8 | ⚠️ Low stock |
| MED-004 | Cetirizine 10mg | 60 | ⚠️ Expires soon |
| MED-005 | Salbutamol Inhaler | 20 | Normal stock |

The seed data also includes one pending prescription (`PRE-001`, acute bronchitis, for patient `ali`) and two patients in the waiting queue, so every screen has something to show.

---

## 🛠️ Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Core application language |
| JavaFX | 21.0.5 | Desktop GUI framework |
| FXML + CSS | — | Declarative UI layout and styling |
| SQLite (`sqlite-jdbc`) | 3.46.1.3 | Embedded database |
| Apache Maven | 3.x | Build and dependency management |
| UML | — | Analysis and design modeling |

---

## ⚠️ Known Limitations

This is an academic prototype. For a real deployment these must be addressed:

- Passwords are stored as plain text in the database and should be hashed.
- `SMSService` is a stub. Appointment reminders are not sent as real SMS messages.

---

## 🎓 Academic Context

> **CSE242 / CSE232: Advanced Software Engineering, Fall 2026**
> Computer Engineering and Software Systems Program
> Faculty of Engineering, Ain Shams University

---

## 👥 Team

| # | Name | Student ID |
|:-:|---|---|
| 1 | Aaser Mohamed Moustafa ElZanaty | 25P0184 |
| 2 | Aly Mohamed Mohamed | 25P0115 |
| 3 | Badr Ehab Abdelkader | 25P0194 |
| 4 | Youssef Mohamed Hossam Dorgham | 25P0208 |
| 5 | Yousef Abdullah Mahmoud | 25P0436 |
| 6 | Ahmed Ramy Abd Elwahab | 25P0187 |
| 7 | Hadi Mohamed Farouq | 25P0162 |
| 8 | Baraa Khaled Abdelaziz | 25P0104 |
| 9 | Omar Hesham Mahmoud Berary | 25P0034 |

---

<div align="center">

Made with ☕ and late nights · **Ain Shams University · CSE242**

</div>
