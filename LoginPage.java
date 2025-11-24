import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class LoginPage extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;

    public LoginPage() {
        Theme.applyNimbusLookAndFeel();
        setTitle("Smart Attendance System – Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Header
        JLabel header = new JLabel("Smart Attendance System", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(Theme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Form   JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.SURFACE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel roleLabel = new JLabel("Select Role:");
        roleCombo = new JComboBox<>(new String[] { "Admin", "Lecturer", "Student" });

        JLabel usernameLabel = new JLabel("Username / Email:");
        usernameField = new JTextField(15);

        JLabel passwordLabel = new JLabel("Password:");
        passwordField = new JPasswordField(15);

        JButton loginButton = Theme.primaryButton("Login");
        loginButton.setPreferredSize(new Dimension(100, 35));

        // Hover animation
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(Theme.PRIMARY_DARK);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(Theme.PRIMARY);
            }
        });

        // Layout placements
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(roleLabel, gbc);
        gbc.gridx = 1; formPanel.add(roleCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(usernameLabel, gbc);
        gbc.gridx = 1; formPanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(passwordLabel, gbc);
        gbc.gridx = 1; formPanel.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(loginButton, gbc);

        //Footer
        JLabel footer = new JLabel("© 2025 Brooks Institute of technology", SwingConstants.CENTER);
        footer.setForeground(Theme.SUBTEXT);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        //Combine layout
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(footer, BorderLayout.SOUTH);
        add(mainPanel);

        //Login logic
        loginButton.addActionListener(e -> performLogin());

        setVisible(true);
    }

    private void performLogin() {
        String role = (String) roleCombo.getSelectedItem();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all fields", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String query = "";
            if ("Admin".equals(role)) {
                query = "SELECT * FROM admin WHERE username = ? AND password = ?";
            } else if ("Lecturer".equals(role)) {
                query = "SELECT * FROM lecturers WHERE (email = ? OR name = ?) AND password = ?";
            } else if ("Student".equals(role)) {
                query = "SELECT * FROM students WHERE (email = ? OR name = ?) AND password = ?";
            }

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            if (!"Admin".equals(role)) {
                stmt.setString(2, username);
                stmt.setString(3, password);
            } else {
                stmt.setString(2, password);
            }

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();

                if ("Admin".equals(role)) {
                    System.out.println("✅ Redirecting to Admin Dashboard...");
                    new AdminDashboard().setVisible(true);
                } else if ("Lecturer".equals(role)) {
                    int lecturerId = rs.getInt("id");
                    System.out.println("✅ Redirecting to Lecturer Dashboard with ID: " + lecturerId);
                    new LecturerDashboard(lecturerId).setVisible(true);
                } else if ("Student".equals(role)) {
                    int studentId = rs.getInt("id");
                    System.out.println("✅ Redirecting to Student Dashboard with ID: " + studentId);
                    new AttendanceData(studentId).setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials! Please check your details.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Unexpected Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginPage::new);
    }
}
