import javax.swing.*;
import java.awt.event.*;

public class LecturerDashboard extends JFrame {
    public LecturerDashboard() {
        setTitle("Lecturer Dashboard");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        add(new JLabel("Welcome Lecturer!", SwingConstants.CENTER), "North");
        add(logoutBtn, "South");
    }
}
