import java.sql.*;
import java.util.ArrayList;

public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/healing_hands";
    private static final String USER = "root";
    private static final String PASSWORD = "s112dmias";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Save a patient
    public static void savePatient(Patient patient) {
        try (Connection conn = connect()) {
            String sql = "INSERT INTO patients (name, age, disease, symptoms, notes) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, patient.name);
            pstmt.setString(2, patient.age);
            pstmt.setString(3, patient.disease);
            pstmt.setString(4, patient.symptoms);
            pstmt.setString(5, patient.notes);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Delete a patient by name
    public static void deletePatientByName(String name) {
        try (Connection conn = connect()) {
            String sql = "DELETE FROM patients WHERE name = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Fetch all patients
    public static ArrayList<Patient> fetchPatients() {
        ArrayList<Patient> patients = new ArrayList<>();
        try (Connection conn = connect()) {
            String sql = "SELECT * FROM patients";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                patients.add(new Patient(
                    rs.getString("name"),
                    rs.getString("age"),
                    rs.getString("disease"),
                    rs.getString("symptoms"),
                    rs.getString("notes")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }

    // Save an appointment
    public static void saveAppointment(Appointment appointment) {
        try (Connection conn = connect()) {
            String sql = "INSERT INTO appointments (patient_name, doctor_name, appointment_date, appointment_time, notes) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, appointment.patientName);
            pstmt.setString(2, appointment.doctorName);
            pstmt.setString(3, appointment.date);
            pstmt.setString(4, appointment.time);
            pstmt.setString(5, appointment.notes);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Fetch all appointments
    public static ArrayList<Appointment> fetchAppointments() {
        ArrayList<Appointment> appointments = new ArrayList<>();
        try (Connection conn = connect()) {
            String sql = "SELECT * FROM appointments";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                appointments.add(new Appointment(
                    rs.getString("patient_name"),
                    rs.getString("doctor_name"),
                    rs.getString("appointment_date"),
                    rs.getString("appointment_time"),
                    rs.getString("notes")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }
}
