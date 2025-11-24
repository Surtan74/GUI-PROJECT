import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class AttendanceData extends JFrame {
    private int studentId;
    private JTable attendanceTable;

    public AttendanceData(int studentId) {
        this.studentId = studentId;
        setupUI();
        loadAttendanceData();
    }

    public AttendanceData() {
        setupUI();
    }

    private void setupUI() {
        setTitle("Attendance Records");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);

        // --- Header ---
        JPanel header = Theme.header("Your Attendance Records");
        add(header, BorderLayout.NORTH);

        // --- Table setup ---
        String[] columns = {"Date", "Status", "Lecturer"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        attendanceTable = new JTable(model);
        attendanceTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        attendanceTable.setRowHeight(28);
        attendanceTable.setFillsViewportHeight(true);
        attendanceTable.setSelectionBackground(Theme.PRIMARY);
        attendanceTable.setSelectionForeground(Color.WHITE);

        // Apply zebra striping
        Theme.zebraStripe(attendanceTable);

        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        add(scrollPane, BorderLayout.CENTER);

        // --- Bottom bar ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(Theme.SURFACE);

        JButton logoutButton = Theme.dangerButton("Logout");
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginPage().setVisible(true);
        });

        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadAttendanceData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT a.date, a.status, l.name AS lecturer_name " +
                           "FROM attendance a " +
                           "JOIN lecturers l ON a.lecturer_id = l.id " +
                           "WHERE a.student_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = (DefaultTableModel) attendanceTable.getModel();
            model.setRowCount(0);

            boolean hasRecords = false;

            while (rs.next()) {
                hasRecords = true;
                model.addRow(new Object[]{
                        rs.getString("date"),
                        rs.getString("status"),
                        rs.getString("lecturer_name")
                });
            }

            if (!hasRecords) {
                JOptionPane.showMessageDialog(this, "No attendance records found.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading attendance data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        Theme.applyNimbusLookAndFeel();
        SwingUtilities.invokeLater(() -> new AttendanceData(1).setVisible(true));
    }
}
