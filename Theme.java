import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

public final class Theme {
    // === Color Palette ===
    public static final Color PRIMARY = new Color(0x2563EB); // vivid blue
    public static final Color PRIMARY_DARK = new Color(0x1E40AF);
    public static final Color ACCENT = new Color(0x10B981); // emerald
    public static final Color BACKGROUND = new Color(0xF8FAFC); // soft gray
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(0x1F2937);
    public static final Color SUBTEXT = new Color(0x6B7280);
    public static final Color DANGER = new Color(0xEF4444);

    private Theme() {}

    // === Apply Nimbus LAF with Custom Tweaks ===
    public static void applyNimbusLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        UIManager.put("control", BACKGROUND);
        UIManager.put("nimbusBase", PRIMARY_DARK);
        UIManager.put("nimbusBlueGrey", new Color(0xE5E7EB));
        UIManager.put("nimbusLightBackground", SURFACE);
        UIManager.put("text", TEXT);
    }

    // === Button Factory Methods ===
    private static JButton styledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setOpaque(true);
        b.setBorderPainted(false);

        // Rounded + Hover effect
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);

        Color original = bg;
        Color hover = bg.equals(PRIMARY) ? PRIMARY_DARK :
                      bg.equals(ACCENT) ? new Color(0x059669) :
                      bg.equals(DANGER) ? new Color(0xDC2626) : bg.darker();

        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(hover);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(original);
            }
        });

        return b;
    }

    public static JButton primaryButton(String text) { return styledButton(text, PRIMARY); }
    public static JButton secondaryButton(String text) { return styledButton(text, ACCENT); }
    public static JButton dangerButton(String text) { return styledButton(text, DANGER); }

    // === Header Panel ===
    public static JPanel header(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY);
        panel.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel label = new JLabel(title);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));

        panel.add(label, BorderLayout.WEST);
        return panel;
    }

    // === Section Title (used inside screens) ===
    public static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(TEXT);
        l.setBorder(new EmptyBorder(5, 10, 5, 10));
        return l;
    }

    // Zebra Stripes for Tables
    public static void zebraStripe(JTable table) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF1F5F9));
                }
                return c;
            }
        };
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
    }
}
