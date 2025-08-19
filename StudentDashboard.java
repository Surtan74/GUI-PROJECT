import java.awt.*;
import javax.swing.*;

public class StudentDashboard extends JFrame {
    private final String studentName;
    private final JLabel statusLabel = new JLabel("", SwingConstants.CENTER);

    public StudentDashboard(String studentName) {
        this.studentName = studentName;
        setTitle("Student Dashboard - " + studentName);
        setSize(420, 240);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel welcome = new JLabel("Welcome, " + studentName, SwingConstants.CENTER);
        welcome.setFont(welcome.getFont().deriveFont(14f));

        JButton refresh = new JButton("Refresh Status");
        JButton logout  = new JButton("Logout");

        refresh.addActionListener(e -> refresh());
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel bottom = new JPanel();
        bottom.add(refresh);
        bottom.add(logout);

        add(welcome, BorderLayout.NORTH);
        add(statusLabel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    private void refresh() {
        String s = AttendanceData.getAttendance(studentName);
        statusLabel.setText("Today's status: " + s);
    }
}
