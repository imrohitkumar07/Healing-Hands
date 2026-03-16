import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class InsertPatientExample {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/healing_hands"; // your database URL
        String user = "root"; // your MySQL username
        String password = "s112dmias"; // your MySQL password

        Scanner scanner = new Scanner(System.in);

        // Ask user for patient details
        System.out.print("Enter patient name: ");
        String name = scanner.nextLine();

        System.out.print("Enter patient age: ");
        String age = scanner.nextLine();

        System.out.print("Enter disease: ");
        String disease = scanner.nextLine();

        System.out.print("Enter symptoms: ");
        String symptoms = scanner.nextLine();

        System.out.print("Enter notes: ");
        String notes = scanner.nextLine();

        try {
            // Step 1: Connect to Database
            Connection conn = DriverManager.getConnection(url, user, password);

            // Step 2: Create SQL Insert Query
            String sql = "INSERT INTO patients (name, age, disease, symptoms, notes) VALUES (?, ?, ?, ?, ?)";

            // Step 3: Create PreparedStatement
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            // Step 4: Set the user input values
            stmt.setString(1, name);      // name
            stmt.setString(2, age);       // age
            stmt.setString(3, disease);   // disease
            stmt.setString(4, symptoms);  // symptoms
            stmt.setString(5, notes);     // notes

            // Step 5: Execute the insertion
            stmt.executeUpdate();

            System.out.println("Patient added successfully!");

            // Step 6: Close connection
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}
