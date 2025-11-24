import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class StudentDashboard extends JFrame {
    private JTextArea attendanceArea;
    private int studentId;

    public StudentDashboard(int studentId) {
        this.studentId = studentId;

        setTitle("Student Dashboard");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        attendanceArea = new JTextArea();
        attendanceArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(attendanceArea);

        JButton refreshButton = new JButton("Refresh Attendance");
        refreshButton.addActionListener(e -> loadAttendanceRecords());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
        loadAttendanceRecords(); // auto-load on startup
    }

    private void loadAttendanceRecords() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT a.date, a.status, l.name AS lecturer_name " +
                           "FROM attendance a " +
                           "JOIN lecturers l ON a.lecturer_id = l.id " +
                           "WHERE a.student_id = ? " +
                           "ORDER BY a.date DESC";

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            StringBuilder sb = new StringBuilder();
            sb.append("Date\t\tStatus\t\tLecturer\n");
            sb.append("------------------------------------------------\n");

            while (rs.next()) {
                sb.append(rs.getString("date")).append("\t\t")
                  .append(rs.getString("status")).append("\t\t")
                  .append(rs.getString("lecturer_name")).append("\n");
            }

            attendanceArea.setText(sb.toString());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading attendance: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentDashboard(1)); // Example studentId = 1
    }
}
