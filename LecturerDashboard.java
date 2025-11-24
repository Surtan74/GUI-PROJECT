import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class LecturerDashboard extends JFrame {
    private final int lecturerId;
    private final JTabbedPane tabbedPane;
    private JComboBox<String> studentDropdown, statusDropdown;
    private JTable attendanceTable;

    public LecturerDashboard(int lecturerId) {
        this.lecturerId = lecturerId;

        Theme.applyNimbusLookAndFeel();
        setTitle("Lecturer Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // === SIDEBAR ===
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.PRIMARY);
        sidebar.setPreferredSize(new Dimension(180, getHeight()));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        sidebar.add(createSidebarItem("", "Mark Attendance", 0));
        sidebar.add(createSidebarItem("", "View Attendance", 1));
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(createSidebarItem("🚪", "Logout", -1));

        // === TABBED CONTENT ===
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Mark Attendance", createMarkAttendancePanel());
        tabbedPane.addTab("View Attendance", createViewAttendancePanel());

        add(sidebar, BorderLayout.WEST);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel createSidebarItem(String icon, String text, int tabIndex) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        item.setMaximumSize(new Dimension(180, 50));
        item.setBackground(Theme.PRIMARY);

        JLabel label = new JLabel(icon + "  " + text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        item.add(label);

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                item.setBackground(Theme.ACCENT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                item.setBackground(Theme.PRIMARY);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (tabIndex >= 0) {
                    tabbedPane.setSelectedIndex(tabIndex);
                } else {
                    dispose();
                    new LoginPage().setVisible(true);
                }
            }
        });

        return item;
    }

    private JPanel createMarkAttendancePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Mark Student Attendance");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        panel.add(new JLabel("Select Student:"), gbc);
        gbc.gridx = 1;
        studentDropdown = new JComboBox<>();
        panel.add(studentDropdown, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        statusDropdown = new JComboBox<>(new String[]{"Present", "Absent"});
        panel.add(statusDropdown, gbc);

        gbc.gridy++;
        gbc.gridx = 1;
        JButton markButton = Theme.primaryButton("Mark Attendance");
        markButton.addActionListener(e -> markAttendance());
        panel.add(markButton, gbc);

        // Load students into dropdown
        loadStudents();

        return panel;
    }

    private JPanel createViewAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel("Attendance Records", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(title, BorderLayout.NORTH);

        // Table
        String[] cols = {"Student Name", "Date", "Status"};
        attendanceTable = new JTable(new DefaultTableModel(cols, 0));
        attendanceTable.setRowHeight(26);
        attendanceTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        Theme.zebraStripe(attendanceTable);
        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshBtn = Theme.secondaryButton(" Refresh Records");
        refreshBtn.addActionListener(e -> loadAttendanceRecords());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Theme.SURFACE);
        bottom.add(refreshBtn);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void loadStudents() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT id, name FROM students ORDER BY name";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            studentDropdown.removeAllItems();

            boolean found = false;
            while (rs.next()) {
                found = true;
                studentDropdown.addItem(rs.getInt("id") + " - " + rs.getString("name"));
            }

            if (!found) {
                studentDropdown.addItem("No students found");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage());
        }
    }

    private void markAttendance() {
        String selected = (String) studentDropdown.getSelectedItem();
        if (selected == null || selected.startsWith("No")) {
            JOptionPane.showMessageDialog(this, "No student selected.");
            return;
        }

        int studentId = Integer.parseInt(selected.split(" - ")[0]);
        String status = (String) statusDropdown.getSelectedItem();
        LocalDate date = LocalDate.now();

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO attendance (student_id, lecturer_id, date, status) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, studentId);
            stmt.setInt(2, lecturerId);
            stmt.setString(3, date.toString());
            stmt.setString(4, status);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Attendance marked successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error marking attendance: " + e.getMessage());
        }
    }

    private void loadAttendanceRecords() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT s.name AS student_name, a.date, a.status " +
                         "FROM attendance a " +
                         "JOIN students s ON a.student_id = s.id " +
                         "WHERE a.lecturer_id = ? " +
                         "ORDER BY a.date DESC";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, lecturerId);
            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = (DefaultTableModel) attendanceTable.getModel();
            model.setRowCount(0);
            boolean hasRows = false;

            while (rs.next()) {
                hasRows = true;
                model.addRow(new Object[]{
                    rs.getString("student_name"),
                    rs.getString("date"),
                    rs.getString("status")
                });
            }

            if (!hasRows) {
                JOptionPane.showMessageDialog(this, "No attendance records found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading attendance records: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LecturerDashboard(1).setVisible(true));
    }
}
