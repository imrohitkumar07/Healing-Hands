import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;





// Login Credentials
class Credentials {
    public static boolean authenticate(String username, String password) {
        return username.equals("admin") && password.equals("admin123");
    }
}

// Patient Class
class Patient {
    String name, age, disease, symptoms, notes;
    public Patient(String name, String age, String disease, String symptoms, String notes) {
        this.name = name;
        this.age = age;
        this.disease = disease;
        this.symptoms = symptoms;
        this.notes = notes;
    }
}



// Main Application Class
public class HealingHands {
    private static ArrayList<Patient> patientList = new ArrayList<>();

    public static void main(String[] args) {
        // Try to load patients from database; if DB is unavailable, start with empty list
        try {
            patientList = DatabaseManager.fetchPatients();
        } catch (Exception e) {
            System.out.println("Warning: Could not connect to database. Starting with empty patient list.");
            System.out.println("Error: " + e.getMessage());
        }
        showLoginPage();
    }

    // Login Page
    public static void showLoginPage() {
        JFrame loginFrame = new JFrame("Healing Hands - Login");
        loginFrame.setSize(400, 300);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLayout(new GridBagLayout());
        loginFrame.getContentPane().setBackground(new Color(70, 130, 180));
    
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
    
        JLabel titleLabel = new JLabel("Healing Hands Login", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        loginFrame.add(titleLabel, gbc);
    
        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField(15);
        userLabel.setForeground(Color.WHITE);
        gbc.gridy = 1; gbc.gridwidth = 1;
        loginFrame.add(userLabel, gbc);
        gbc.gridx = 1;
        loginFrame.add(userField, gbc);
    
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField(15);
        passLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 2;
        loginFrame.add(passLabel, gbc);
        gbc.gridx = 1;
        loginFrame.add(passField, gbc);
    
        JButton loginButton = createButton("Login");
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        loginFrame.add(loginButton, gbc);
    
        loginButton.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());
            if (Credentials.authenticate(username, password)) {
                loginFrame.dispose();
                showMainMenu();
            } else {
                JOptionPane.showMessageDialog(loginFrame, "Invalid Credentials!");
            }
        });
    
        loginFrame.setVisible(true);
    }
    

    // Main Menu
    public static void showMainMenu() {
        JFrame mainFrame = new JFrame("Healing Hands - Main Menu");
        mainFrame.setSize(600, 500);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setLayout(new GridLayout(5, 1));
        mainFrame.getContentPane().setBackground(new Color(70, 130, 180));

        JLabel titleLabel = new JLabel("Healing Hands - Dashboard", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        mainFrame.add(titleLabel);

        JButton patientButton = createButton("Patient Management");
        JButton appointmentButton = createButton("Appointment Scheduling");
        JButton billingButton = createButton("Billing & Invoices");
        JButton medicineButton = createButton("Symptoms & Medicine");
        medicineButton.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> {
                SymptomsAndMedicineSection symptomsPage = new SymptomsAndMedicineSection();
                symptomsPage.setVisible(true);
            });
        });
        
       
        

        mainFrame.add(patientButton);
        mainFrame.add(appointmentButton);
        mainFrame.add(billingButton);
        mainFrame.add(medicineButton);

        // 👉 Important: Add actions to buttons
        patientButton.addActionListener(e -> showPatientManagement(mainFrame));
        appointmentButton.addActionListener(e -> showAppointmentScheduling(mainFrame));
        billingButton.addActionListener(e -> showBilling(mainFrame));

        mainFrame.setVisible(true);
    }

    // Patient Management
    public static void showPatientManagement(JFrame parentFrame) {
        JFrame patientFrame = new JFrame("Patient Management");
        patientFrame.setSize(500, 400);
        patientFrame.setLayout(new BorderLayout());
        patientFrame.getContentPane().setBackground(new Color(70, 130, 180));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> patientListDisplay = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(patientListDisplay);
        patientFrame.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(70, 130, 180));

        JButton addButton = createButton("Add Patient");
        JButton deleteButton = createButton("Delete Selected");
        JButton backButton = createButton("Back");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);
        patientFrame.add(buttonPanel, BorderLayout.SOUTH);

        for (Patient p : patientList) {
            listModel.addElement(p.name + " | Age: " + p.age + " | Disease: " + p.disease);
        }

        addButton.addActionListener(e -> {
            JTextField nameField = new JTextField();
            JTextField ageField = new JTextField();
            JTextField diseaseField = new JTextField();
            JTextField symptomsField = new JTextField();
            JTextField notesField = new JTextField();

            JPanel panel = new JPanel(new GridLayout(5, 2));
            panel.add(new JLabel("Name:")); panel.add(nameField);
            panel.add(new JLabel("Age:")); panel.add(ageField);
            panel.add(new JLabel("Disease:")); panel.add(diseaseField);
            panel.add(new JLabel("Symptoms:")); panel.add(symptomsField);
            panel.add(new JLabel("Notes:")); panel.add(notesField);

            int result = JOptionPane.showConfirmDialog(null, panel, "Enter Patient Details", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                Patient newPatient = new Patient(nameField.getText(), ageField.getText(), diseaseField.getText(), symptomsField.getText(), notesField.getText());
                patientList.add(newPatient);
                listModel.addElement(newPatient.name + " | Age: " + newPatient.age + " | Disease: " + newPatient.disease);
                DatabaseManager.savePatient(newPatient); // save to database
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedIndex = patientListDisplay.getSelectedIndex();
            if (selectedIndex != -1) {
                String selectedValue = patientListDisplay.getSelectedValue();
                if (selectedValue != null) {
                    String patientName = selectedValue.split("\\|")[0].trim();
                    DatabaseManager.deletePatientByName(patientName); // delete from database
                }
                patientList.remove(selectedIndex);
                listModel.remove(selectedIndex);
            }
        });

        backButton.addActionListener(e -> {
            patientFrame.dispose();
            parentFrame.setVisible(true);
        });

        patientFrame.setVisible(true);
    }

    // Appointment Scheduling
    public static void showAppointmentScheduling(JFrame parentFrame) {
        JFrame appointmentFrame = new JFrame("Appointment Scheduling");
        appointmentFrame.setSize(500, 400);
        appointmentFrame.setLayout(new BorderLayout());
        appointmentFrame.getContentPane().setBackground(new Color(70, 130, 180));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> appointmentListDisplay = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(appointmentListDisplay);
        appointmentFrame.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(70, 130, 180));

        JButton addButton = createButton("Add Appointment");
        JButton backButton = createButton("Back");

        buttonPanel.add(addButton);
        buttonPanel.add(backButton);
        appointmentFrame.add(buttonPanel, BorderLayout.SOUTH);

        ArrayList<Appointment> appointmentList = DatabaseManager.fetchAppointments();
        for (Appointment a : appointmentList) {
            listModel.addElement(a.patientName + " with Dr. " + a.doctorName + " on " + a.date + " at " + a.time);
        }

        addButton.addActionListener(e -> {
            JTextField patientField = new JTextField();
            JTextField doctorField = new JTextField();
            JTextField dateField = new JTextField();
            JTextField timeField = new JTextField();
            JTextField notesField = new JTextField();

            JPanel panel = new JPanel(new GridLayout(5, 2));
            panel.add(new JLabel("Patient Name:")); panel.add(patientField);
            panel.add(new JLabel("Doctor Name:")); panel.add(doctorField);
            panel.add(new JLabel("Date (YYYY-MM-DD):")); panel.add(dateField);
            panel.add(new JLabel("Time (HH:MM:SS):")); panel.add(timeField);
            panel.add(new JLabel("Notes:")); panel.add(notesField);

            int result = JOptionPane.showConfirmDialog(null, panel, "Enter Appointment Details", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                Appointment newAppointment = new Appointment(
                    patientField.getText(),
                    doctorField.getText(),
                    dateField.getText(),
                    timeField.getText(),
                    notesField.getText()
                );
                DatabaseManager.saveAppointment(newAppointment);
                listModel.addElement(newAppointment.patientName + " with Dr. " + newAppointment.doctorName + " on " + newAppointment.date + " at " + newAppointment.time);
            }
        });

        backButton.addActionListener(e -> {
            appointmentFrame.dispose();
            parentFrame.setVisible(true);
        });

        appointmentFrame.setVisible(true);
    }

    // Billing & Invoices
    public static void showBilling(JFrame parentFrame) {
        JFrame billingFrame = new JFrame("Billing & Invoices");
        billingFrame.setSize(550, 450);
        billingFrame.setLayout(new BorderLayout());
        billingFrame.getContentPane().setBackground(new Color(70, 130, 180));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> invoiceList = new JList<>(listModel);
        invoiceList.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(invoiceList);
        billingFrame.add(scrollPane, BorderLayout.CENTER);

        JLabel totalLabel = new JLabel("Total: $0.00", JLabel.CENTER);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalLabel.setForeground(Color.WHITE);
        totalLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(70, 130, 180));
        bottomPanel.add(totalLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(70, 130, 180));

        JButton addButton = createButton("Add Invoice");
        JButton deleteButton = createButton("Delete Selected");
        JButton backButton = createButton("Back");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        billingFrame.add(bottomPanel, BorderLayout.SOUTH);

        final double[] totalAmount = {0.0};

        addButton.addActionListener(e -> {
            JTextField patientField = new JTextField();
            JTextField serviceField = new JTextField();
            JTextField amountField = new JTextField();

            JPanel panel = new JPanel(new GridLayout(3, 2));
            panel.add(new JLabel("Patient Name:")); panel.add(patientField);
            panel.add(new JLabel("Service:")); panel.add(serviceField);
            panel.add(new JLabel("Amount ($):")); panel.add(amountField);

            int result = JOptionPane.showConfirmDialog(null, panel, "New Invoice", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                try {
                    double amount = Double.parseDouble(amountField.getText().trim());
                    String entry = patientField.getText() + " | " + serviceField.getText() + " | $" + String.format("%.2f", amount);
                    listModel.addElement(entry);
                    totalAmount[0] += amount;
                    totalLabel.setText("Total: $" + String.format("%.2f", totalAmount[0]));
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(billingFrame, "Invalid amount. Please enter a number.");
                }
            }
        });

        deleteButton.addActionListener(e -> {
            int selectedIndex = invoiceList.getSelectedIndex();
            if (selectedIndex != -1) {
                String selected = listModel.getElementAt(selectedIndex);
                // Extract amount from the entry
                try {
                    String amountStr = selected.substring(selected.lastIndexOf("$") + 1).trim();
                    double amount = Double.parseDouble(amountStr);
                    totalAmount[0] -= amount;
                    totalLabel.setText("Total: $" + String.format("%.2f", totalAmount[0]));
                } catch (Exception ex) { /* ignore parse errors */ }
                listModel.remove(selectedIndex);
            }
        });

        backButton.addActionListener(e -> {
            billingFrame.dispose();
            parentFrame.setVisible(true);
        });

        billingFrame.setVisible(true);
    }

    // Custom Button Creator
    private static JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBackground(new Color(30, 144, 255)); // Dodger Blue
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        return button;
    }
}
