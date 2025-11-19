/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package School_Management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminHome extends JFrame {

    private JButton teacherBtn, studentBtn, classBtn, subjectBtn, marksBtn, feeBtn, resultBtn, logoutBtn;

    public AdminHome() {
        setTitle("Admin Home - School Management System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ---------- Main panel with gradient ----------
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(0, 180, 255),
                        getWidth(), getHeight(), new Color(0, 102, 204));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(30, 30, 30, 30);

        // ---------- Top welcome label ----------
        JLabel welcomeLbl = new JLabel("Welcome, Admin!");
        welcomeLbl.setFont(new Font("Segoe UI", Font.BOLD, 36));
        welcomeLbl.setForeground(Color.WHITE);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 4; c.insets = new Insets(50, 0, 50, 0);
        mainPanel.add(welcomeLbl, c);
        c.gridwidth = 1; c.insets = new Insets(25,25,25,25);

        // ---------- Buttons ----------
        teacherBtn = createButton("Teacher Profile", new Color(255, 140, 0));
        studentBtn = createButton("Student Profile", new Color(46, 204, 113));
        classBtn = createButton("Class Details", new Color(52, 152, 219));
        subjectBtn = createButton("Subject Details", new Color(155, 89, 182));
        marksBtn = createButton("Marks Details", new Color(241, 196, 15));
        feeBtn = createButton("Fee Details", new Color(230, 126, 34));
        resultBtn = createButton("Result", new Color(231, 76, 60));
        logoutBtn = createButton("Logout", new Color(192, 57, 43));

        // ---------- Add buttons to grid ----------
        JButton[][] buttons = {
                {teacherBtn, studentBtn, classBtn, subjectBtn},
                {marksBtn, feeBtn, resultBtn, logoutBtn}
        };

        for (int i = 0; i < buttons.length; i++) {
            c.gridy = i + 1;
            for (int j = 0; j < buttons[i].length; j++) {
                c.gridx = j;
                mainPanel.add(buttons[i][j], c);
            }
        }

        add(mainPanel);

        // ---------- Actions ----------
        teacherBtn.addActionListener(e -> openMaximized(new TeacherDetails()));
        studentBtn.addActionListener(e -> openMaximized(new StudentModule()));
        classBtn.addActionListener(e -> openMaximized(new ClassDetails()));
        subjectBtn.addActionListener(e -> openMaximized(new SubjectDetails()));
        marksBtn.addActionListener(e -> openMaximized(new MarksDetails("admin")));
        feeBtn.addActionListener(e -> openMaximized(new FeeDetails("admin")));
        resultBtn.addActionListener(e -> openMaximized(new ResultDetails("admin")));
        logoutBtn.addActionListener(e -> {
            new LoginPage().setVisible(true);
            this.dispose();
        });
    }

    // ---------- Helper to create styled button ----------
    private JButton createButton(String text, Color baseColor) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(220, 80));
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setForeground(Color.WHITE);
        button.setBackground(baseColor);
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(baseColor.darker());
                button.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 3));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
                button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
            }
        });

        // Rounded padding
        button.setBorder(BorderFactory.createCompoundBorder(
                button.getBorder(),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        return button;
    }

    private void openMaximized(JFrame frame) {
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminHome().setVisible(true));
    }
}
