import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;
    private JComboBox<String> studentBox;
    private JButton loginButton;

    public LoginFrame() {
        setTitle("Login - Attendance System");
        setSize(450, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6,2,8,8));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        panel.add(new JLabel("Role:"));
        roleBox = new JComboBox<>(new String[]{"Admin","Lecturer","Student"});
        panel.add(roleBox);

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        // Dropdown for student names (only enabled when role = Student)
        panel.add(new JLabel("Select Student:"));
        studentBox = new JComboBox<>(AttendanceData.getStudents());
        studentBox.setEnabled(false);
        panel.add(studentBox);

        // Instructions / sample users
        JTextArea info = new JTextArea(
            "Admin: admin / admin123\n" +
            "Lecturer: lect1 / lect123\n" +
            "Students: use dropdown + password stud123"
        );
        info.setEditable(false);
        panel.add(info);
        panel.add(new JLabel());

        loginButton = new JButton("Login");
        panel.add(new JLabel());
        panel.add(loginButton);

        add(panel);

        // Enable student dropdown only when Student role is selected
        roleBox.addActionListener(e -> {
            String role = (String) roleBox.getSelectedItem();
            if ("Student".equals(role)) {
                studentBox.setEnabled(true);
                usernameField.setEnabled(false);
                usernameField.setText((String) studentBox.getSelectedItem());
            } else {
                studentBox.setEnabled(false);
                usernameField.setEnabled(true);
            }
        });

        // Update usernameField when student is selected
        studentBox.addActionListener(e -> {
            if (studentBox.isEnabled()) {
                usernameField.setText((String) studentBox.getSelectedItem());
            }
        });

        // Login button
        loginButton.addActionListener(e -> {
            String role = (String) roleBox.getSelectedItem();
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword()).trim();

            if ("Admin".equals(role) && "admin".equals(user) && "admin123".equals(pass)) {
                dispose();
                new AdminDashboard().setVisible(true);
            } else if ("Lecturer".equals(role) && "lect1".equals(user) && "lect123".equals(pass)) {
                dispose();
                new LecturerDashboard().setVisible(true);
            } else if ("Student".equals(role) && AttendanceData.isKnownStudent(user) && "stud123".equals(pass)) {
                dispose();
                new StudentDashboard(user).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Invalid credentials. Check role, username, and password.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
