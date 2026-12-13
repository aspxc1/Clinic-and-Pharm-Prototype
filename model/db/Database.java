package model.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class Database {

    private static final String DB_URL = "jdbc:sqlite:clinic_pharmacy.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initialize() throws SQLException {
        try (Connection conn = getConnection()) {
            createTables(conn);
            seedData(conn);
        }
    }

    public static void createTables(Connection conn) throws SQLException {
        String[] ddlStatements = {
            """
            CREATE TABLE IF NOT EXISTS prescriptions (
                prescription_id TEXT PRIMARY KEY,
                diagnosis TEXT,
                med_id_list TEXT,
                status TEXT NOT NULL
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS patients (
                user_id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                email TEXT NOT NULL,
                password TEXT NOT NULL,
                phone_number TEXT,
                medical_records TEXT,
                date_of_birth TEXT,
                age INTEGER,
                prescription_id TEXT,
                FOREIGN KEY (prescription_id) REFERENCES prescriptions(prescription_id)
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS doctors (
                user_id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                email TEXT NOT NULL,
                password TEXT NOT NULL,
                phone_number TEXT,
                specialization TEXT,
                timetable TEXT
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS receptionists (
                user_id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                email TEXT NOT NULL,
                password TEXT NOT NULL,
                phone_number TEXT,
                desk_no INTEGER
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS pharmacists (
                user_id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                email TEXT NOT NULL,
                password TEXT NOT NULL,
                phone_number TEXT,
                licence_no TEXT
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS medicines (
                medicine_id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                quantity INTEGER NOT NULL,
                expiration_date TEXT NOT NULL,
                price REAL NOT NULL
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS appointments (
                appointment_id TEXT PRIMARY KEY,
                patient_id TEXT NOT NULL,
                doctor_id TEXT NOT NULL,
                date_time TEXT NOT NULL,
                status TEXT NOT NULL,
                fee REAL NOT NULL,
                FOREIGN KEY (patient_id) REFERENCES patients(user_id),
                FOREIGN KEY (doctor_id) REFERENCES doctors(user_id)
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS transactions (
                transaction_id TEXT PRIMARY KEY,
                prescription_id TEXT NOT NULL,
                total_price REAL NOT NULL,
                patient_id TEXT NOT NULL,
                pharmacist_id TEXT NOT NULL,
                date TEXT NOT NULL,
                FOREIGN KEY (prescription_id) REFERENCES prescriptions(prescription_id),
                FOREIGN KEY (patient_id) REFERENCES patients(user_id),
                FOREIGN KEY (pharmacist_id) REFERENCES pharmacists(user_id)
            );
            """,
            """
            CREATE TABLE IF NOT EXISTS queue (
                position INTEGER PRIMARY KEY,
                patient_id TEXT NOT NULL UNIQUE,
                FOREIGN KEY (patient_id) REFERENCES patients(user_id)
            );
            """
        };

        try (Statement stmt = conn.createStatement()) {
            for (String ddl : ddlStatements) {
                stmt.execute(ddl);
            }
        }
    }

    public static void seedData(Connection conn) throws SQLException {
        if (hasExistingRows(conn, "patients")) {
            return;
        }

        LocalDate d1 = LocalDate.now().plusDays(1);
        LocalDate d2 = LocalDate.now().plusDays(2);
        LocalDate d3 = LocalDate.now().plusDays(3);
        String ahmedSlots = String.join(",", d1 + "T09:00", d1 + "T11:00", d1 + "T14:00",
                d2 + "T09:00", d2 + "T10:00", d3 + "T13:00");
        String monaSlots = String.join(",", d1 + "T10:00", d1 + "T13:00", d1 + "T15:00",
                d2 + "T11:00", d3 + "T09:30", d3 + "T12:00");

        String[] seedStatements = {
            // Receptionists
            "INSERT OR IGNORE INTO receptionists (user_id, name, email, password, phone_number, desk_no) VALUES ('REC-001', 'sara', 'sara@clinic.com', 'pass123', '555-0101', 1);",

            // Doctors
            "INSERT OR IGNORE INTO doctors (user_id, name, email, password, phone_number, specialization, timetable) VALUES ('DOC-001', 'dr.ahmed', 'ahmed@clinic.com', 'pass123', '555-0201', 'General Medicine', '" + ahmedSlots + "');",
            "INSERT OR IGNORE INTO doctors (user_id, name, email, password, phone_number, specialization, timetable) VALUES ('DOC-002', 'dr.mona', 'mona@clinic.com', 'pass123', '555-0202', 'Pediatrics', '" + monaSlots + "');",

            // Pharmacists
            "INSERT OR IGNORE INTO pharmacists (user_id, name, email, password, phone_number, licence_no) VALUES ('PHM-001', 'omar', 'omar@pharmacy.com', 'pass123', '555-0301', 'LIC-90421');",

            // Medicines (includes normal stock, low stock, and soon-to-expire for testing)
            "INSERT OR IGNORE INTO medicines (medicine_id, name, quantity, expiration_date, price) VALUES ('MED-001', 'Paracetamol 500mg', 120, '2027-08-15', 5.50);",
            "INSERT OR IGNORE INTO medicines (medicine_id, name, quantity, expiration_date, price) VALUES ('MED-002', 'Amoxicillin 250mg', 45, '2027-03-01', 12.00);",
            "INSERT OR IGNORE INTO medicines (medicine_id, name, quantity, expiration_date, price) VALUES ('MED-003', 'Ibuprofen 400mg', 8, '2027-11-20', 7.25);",
            "INSERT OR IGNORE INTO medicines (medicine_id, name, quantity, expiration_date, price) VALUES ('MED-004', 'Cetirizine 10mg', 60, '2026-12-20', 6.00);",
            "INSERT OR IGNORE INTO medicines (medicine_id, name, quantity, expiration_date, price) VALUES ('MED-005', 'Salbutamol Inhaler', 20, '2027-06-30', 18.50);",

            // Prescriptions (inserted before patients due to patients.prescription_id FK)
            "INSERT OR IGNORE INTO prescriptions (prescription_id, diagnosis, med_id_list, status) VALUES ('PRE-001', 'Acute bronchitis', 'MED-001,MED-005', 'PENDING');",

            // Patients
            "INSERT OR IGNORE INTO patients (user_id, name, email, password, phone_number, medical_records, date_of_birth, age, prescription_id) VALUES ('PAT-001', 'ali', 'ali@example.com', 'pass123', '555-0401', 'No known allergies. Mild seasonal asthma.', '1998-04-12', 28, 'PRE-001');",
            "INSERT OR IGNORE INTO patients (user_id, name, email, password, phone_number, medical_records, date_of_birth, age, prescription_id) VALUES ('PAT-002', 'nour', 'nour@example.com', 'pass123', '555-0402', 'Penicillin allergy.', '2001-09-23', 25, NULL);",
            "INSERT OR IGNORE INTO patients (user_id, name, email, password, phone_number, medical_records, date_of_birth, age, prescription_id) VALUES ('PAT-003', 'karim', 'karim@example.com', 'pass123', '555-0403', 'Hypertension (controlled).', '1985-11-05', 41, NULL);",

            // Appointments
            "INSERT OR IGNORE INTO appointments (appointment_id, patient_id, doctor_id, date_time, status, fee) VALUES ('APT-001', 'PAT-001', 'DOC-001', '2026-12-02T10:00', 'ACCEPTED', 50.00);",
            "INSERT OR IGNORE INTO appointments (appointment_id, patient_id, doctor_id, date_time, status, fee) VALUES ('APT-002', 'PAT-002', 'DOC-002', '2026-12-02T11:30', 'PENDING', 60.00);",

            // Queue
            "INSERT OR IGNORE INTO queue (position, patient_id) VALUES (1, 'PAT-001');",
            "INSERT OR IGNORE INTO queue (position, patient_id) VALUES (2, 'PAT-002');"
        };

        try (Statement stmt = conn.createStatement()) {
            for (String sql : seedStatements) {
                stmt.execute(sql);
            }
        }
    }

    private static boolean hasExistingRows(Connection conn, String tableName) throws SQLException {
        String sql = "SELECT 1 FROM " + tableName + " LIMIT 1;";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }
}
