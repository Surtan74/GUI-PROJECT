import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class AdminDashboard extends JFrame {
    private JTextField lecturerNameField, lecturerEmailField, lecturerPasswordField;
    private JTextField studentNameField, studentEmailField, studentPasswordField;

    public AdminDashboard() {
        // 🪄 Apply theme and modern Nimbus tweaks
        Theme.applyNimbusLookAndFeel();

        setTitle("Stanford Attendance System — Admin Dashboard");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 🔹 Header
        JPanel topPanel = Theme.header("👑 Admin Dashboard");
        JButton logoutButton = Theme.dangerButton("Logout");
        logoutButton.addActionListener(e -> logout());
        topPanel.add(logoutButton, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 🔹 Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabs.add("➕ Add Lecturer", createLecturerPanel());
        tabs.add("➕ Add Student", createStudentPanel());
        add(tabs, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createLecturerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lecturerNameField = new JTextField(20);
        lecturerEmailField = new JTextField(20);
        lecturerPasswordField = new JTextField(20);
        JButton addLecturerBtn = Theme.primaryButton("Add Lecturer");

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Lecturer Name:"), gbc);
        gbc.gridx = 1; panel.add(lecturerNameField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Lecturer Email:"), gbc);
        gbc.gridx = 1; panel.add(lecturerEmailField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(lecturerPasswordField, gbc);

        gbc.gridx = 1; gbc.gridy++;
        panel.add(addLecturerBtn, gbc);

        addLecturerBtn.addActionListener(e -> addLecturer());
        return panel;
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        studentNameField = new JTextField(20);
        studentEmailField = new JTextField(20);
        studentPasswordField = new JTextField(20);
        JButton addStudentBtn = Theme.secondaryButton("Add Student");

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Student Name:"), gbc);
        gbc.gridx = 1; panel.add(studentNameField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Student Email:"), gbc);
        gbc.gridx = 1; panel.add(studentEmailField, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(studentPasswordField, gbc);

        gbc.gridx = 1; gbc.gridy++;
        panel.add(addStudentBtn, gbc);

        addStudentBtn.addActionListener(e -> addStudent());
        return panel;
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to log out?",
            "Logout Confirmation",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginPage();
        }
    }

    private void addLecturer() {
        String name = lecturerNameField.getText().trim();
        String email = lecturerEmailField.getText().trim();
        String password = lecturerPasswordField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all lecturer fields.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO lecturers (name, email, password) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, password);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Lecturer added successfully!");
            lecturerNameField.setText("");
            lecturerEmailField.setText("");
            lecturerPasswordField.setText("");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding lecturer: " + ex.getMessage());
        }
    }

    private void addStudent() {
        String name = studentNameField.getText().trim();
        String email = studentEmailField.getText().trim();
        String password = studentPasswordField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all student fields.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO students (name, email, password) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, password);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Student added successfully!");
            studentNameField.setText("");
            studentEmailField.setText("");
            studentPasswordField.setText("");
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding student: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AdminDashboard::new);
    }
}
