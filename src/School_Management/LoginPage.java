
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package School_Management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginPage extends JFrame implements ActionListener {
    private JTextField userField;
    private JPasswordField passField;
    public JComboBox<String> roleCombo;
    private JButton loginBtn, exitBtn;

    JPanel cardPanel;     // cards screen
    JPanel loginPanel;    // existing login panel

    public LoginPage() {
        setTitle("School Management System");
        setSize(600,420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new CardLayout());  // switch cards

        cardPanel = createCardScreen();
        loginPanel = createLoginScreen();

        add(cardPanel, "cards");
        add(loginPanel, "login");
    }

    // ✅ First Screen with 3 Cards
    private JPanel createCardScreen() {
        JPanel main = new JPanel(null);
        main.setBackground(Color.WHITE);

        JLabel title = new JLabel("SCHOOL MANAGEMENT SYSTEM", SwingConstants.CENTER);
        title.setBounds(50, 20, 500, 40);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        main.add(title);

        // Admin
        JPanel adminCard = makeCard("ADMIN", new Color(135,206,250), new Color(70,130,180));
        adminCard.setBounds(60,120,150,150);
        adminCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                roleCombo.setSelectedItem("Admin");
                showLoginPanel();
            }
        });
        main.add(adminCard);

        // Faculty
        JPanel facultyCard = makeGradientCard("FACULTY",
                new Color(85,107,47),
                new Color(143,188,143)
        );
        facultyCard.setBounds(225,120,150,150);
        facultyCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                roleCombo.setSelectedItem("Faculty");
                showLoginPanel();
            }
        });
        main.add(facultyCard);

        // Student
        JPanel studentCard = makeGradientCard("STUDENT",
                new Color(128,0,128),
                new Color(186,85,211)
        );
        studentCard.setBounds(390,120,150,150);
        studentCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                roleCombo.setSelectedItem("User");
                showLoginPanel();
            }
        });
        main.add(studentCard);

        return main;
    }

    // ✅ Existing Login Form Screen
private JPanel createLoginScreen() {
    // ✅ Gradient background panel
    JPanel panel = new JPanel(new BorderLayout()) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, new Color(72, 61, 139), // Dark Slate Blue
                    getWidth(), getHeight(), new Color(123, 104, 238)); // Medium Slate Blue
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    };
    panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

    // ✅ Form panel with semi-transparent background
    JPanel form = new JPanel(new GridLayout(4, 2, 12, 12)) {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));
            g2.setColor(new Color(255, 255, 255));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
            super.paintComponent(g);
        }
    };
    form.setOpaque(false);
    form.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

    // ✅ Labels
    JLabel roleLbl = new JLabel("Role:");
    JLabel userLbl = new JLabel("Username:");
    JLabel passLbl = new JLabel("Password:");
    for (JLabel lbl : new JLabel[]{roleLbl, userLbl, passLbl}) {
        lbl.setForeground(new Color(25, 25, 112)); // Midnight Blue
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
    }

    form.add(roleLbl);
    roleCombo = new JComboBox<>(new String[]{"Admin", "Faculty", "User"});
    roleCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    roleCombo.setBackground(Color.WHITE);
    roleCombo.setForeground(Color.DARK_GRAY);
    form.add(roleCombo);

    form.add(userLbl);
    userField = new JTextField();
    userField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    form.add(userField);

    form.add(passLbl);
    passField = new JPasswordField();
    passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    form.add(passField);

    // ✅ Buttons with gradient and hover
    loginBtn = new JButton("Login");
    styleButton(loginBtn, new Color(60,179,113), new Color(34,139,34)); // Lime Green / Forest Green

    exitBtn = new JButton("Exit");
    styleButton(exitBtn, new Color(220,20,60), new Color(178,34,34)); // Crimson / Firebrick

    JPanel buttons = new JPanel();
    buttons.setOpaque(false);
    buttons.add(loginBtn);
    buttons.add(exitBtn);

    // Add panels
    panel.add(form, BorderLayout.CENTER);
    panel.add(buttons, BorderLayout.SOUTH);

    loginBtn.addActionListener(this);
    exitBtn.addActionListener(e -> System.exit(0));

    return panel;
}

// ✅ Helper function to style buttons
private void styleButton(JButton btn, Color base, Color hover) {
    btn.setBackground(base);
    btn.setForeground(Color.WHITE);
    btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
    btn.setFocusPainted(false);
    btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.WHITE, 2),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
    ));

    btn.addMouseListener(new MouseAdapter() {
        @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
        @Override public void mouseExited(MouseEvent e) { btn.setBackground(base); }
    });
}

    // ✅ Card switch helper
    private void showLoginPanel() {
        CardLayout cl = (CardLayout) getContentPane().getLayout();
        cl.show(getContentPane(), "login");
    }

    // ✅ Simple hover card
    private JPanel makeCard(String text, Color base, Color hover) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(base);
        card.setBorder(BorderFactory.createLineBorder(Color.BLACK,2));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        card.add(lbl);

        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { card.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e) { card.setBackground(base); }
        });

        return card;
    }

    // ✅ Gradient Card
    private JPanel makeGradientCard(String text, Color c1, Color c2) {
        return new GradientCard(text, c1, c2);
    }

    class GradientCard extends JPanel {
        Color c1, c2, h1, h2;
        boolean hover = false;
        String text;

        GradientCard(String txt, Color a, Color b) {
            text = txt; c1 = a; c2 = b;
            h1 = b; h2 = a;
            setPreferredSize(new Dimension(150,150));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            GradientPaint gp = hover ?
                    new GradientPaint(0,0,h1,150,150,h2) :
                    new GradientPaint(0,0,c1,150,150,c2);

            g2.setPaint(gp);
            g2.fillRect(0,0,getWidth(),getHeight());

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = (getHeight() + fm.getAscent()) / 2 - 10;
            g2.drawString(text, x, y);
        }
    }

    // ✅ Your original login logic (unchanged)
    @Override
    public void actionPerformed(ActionEvent e) {
        String role = (String) roleCombo.getSelectedItem();
        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        if(username.isEmpty() || password.isEmpty()){
            JOptionPane.showMessageDialog(this, "Username / Password cannot be empty");
            return;
        }

        try (Connection con = ConnectionClass.getConnection()) {
            if ("Admin".equals(role)) {
                String q = "SELECT * FROM admin WHERE username=? AND password=?";
                PreparedStatement ps = con.prepareStatement(q);
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    new AdminHome().setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Wrong username/password.");
                }
            } else if ("Faculty".equals(role)) {
                String q = "SELECT * FROM faculty WHERE username=? AND password=?";
                PreparedStatement ps = con.prepareStatement(q);
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    new FacultyHome(username).setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Wrong username/password.");
                }
            } else if ("User".equals(role)) {
                String q = "SELECT * FROM student WHERE username=? AND password=?";
                PreparedStatement ps = con.prepareStatement(q);
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int stuId = rs.getInt("student_id");
                    new StudentHome(stuId, username).setVisible(true);
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Wrong username/password.");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
    }
}
