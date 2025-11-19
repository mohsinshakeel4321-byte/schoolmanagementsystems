package School_Management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AdminSalary extends JFrame implements ActionListener {

    private JComboBox<String> teacherUserC;
    private JTextField teacherNameF, teacherIdF, amountF, dateF;
    private JComboBox<String> statusC;
    private JButton addBtn, updateBtn, backBtn;

    public AdminSalary() {
        setTitle("Manage Salary - Admin");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(new Color(230, 240, 255));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setOpaque(false);

        JLabel[] labels = {
            new JLabel("Teacher Username:"),
            new JLabel("Teacher ID:"),
            new JLabel("Teacher Name:"),
            new JLabel("Salary Amount:"),
            new JLabel("Salary Date (YYYY-MM-DD):"),
            new JLabel("Status:")
        };

        for (JLabel lbl : labels) {
            lbl.setForeground(new Color(25, 25, 112));
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        }

        teacherUserC = new JComboBox<>();
        loadTeacherUsernames();
        teacherUserC.setBackground(Color.WHITE);
        teacherUserC.setForeground(Color.DARK_GRAY);

        teacherIdF = new JTextField(); teacherIdF.setEditable(false);
        teacherIdF.setBackground(new Color(240, 248, 255)); teacherIdF.setForeground(Color.BLUE);

        teacherNameF = new JTextField(); teacherNameF.setEditable(false);
        teacherNameF.setBackground(new Color(240, 248, 255)); teacherNameF.setForeground(Color.BLUE);

        amountF = new JTextField();
        amountF.setBackground(Color.WHITE); amountF.setForeground(Color.BLACK);

        dateF = new JTextField("2025-01-01");
        dateF.setBackground(Color.WHITE); dateF.setForeground(Color.BLACK);

        statusC = new JComboBox<>(new String[]{"Pending", "Paid"});
        statusC.setBackground(Color.WHITE); statusC.setForeground(Color.DARK_GRAY);

        formPanel.add(labels[0]); formPanel.add(teacherUserC);
        formPanel.add(labels[1]); formPanel.add(teacherIdF);
        formPanel.add(labels[2]); formPanel.add(teacherNameF);
        formPanel.add(labels[3]); formPanel.add(amountF);
        formPanel.add(labels[4]); formPanel.add(dateF);
        formPanel.add(labels[5]); formPanel.add(statusC);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(); buttonPanel.setOpaque(false);
        addBtn = new JButton("Add Salary"); updateBtn = new JButton("Update Salary"); backBtn = new JButton("Back");
        styleButton(addBtn, new Color(60,179,113), new Color(34,139,34));
        styleButton(updateBtn, new Color(70,130,180), new Color(25,25,112));
        styleButton(backBtn, new Color(220,20,60), new Color(178,34,34));

        buttonPanel.add(addBtn); buttonPanel.add(updateBtn); buttonPanel.add(backBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        backBtn.addActionListener(e -> this.dispose());
        teacherUserC.addActionListener(e -> loadTeacherData());
    }

    private void styleButton(JButton btn, Color base, Color hover) {
        btn.setBackground(base); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false); btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(base); }
        });
    }

    private void loadTeacherUsernames() {
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT username FROM teacher");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) teacherUserC.addItem(rs.getString("username"));

        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void loadTeacherData() {
        String username = (String) teacherUserC.getSelectedItem();
        if (username == null) return;

        try (Connection con = ConnectionClass.getConnection()) {

            PreparedStatement ps = con.prepareStatement("SELECT id, name FROM teacher WHERE username=?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                teacherIdF.setText(String.valueOf(rs.getInt("id")));
                teacherNameF.setText(rs.getString("name"));
            }

            // SQL Server compatible query to get latest salary
            PreparedStatement ps2 = con.prepareStatement(
                "SELECT TOP 1 salary_amount, salary_date, status FROM teacher_salary WHERE teacher_id=? ORDER BY id DESC"
            );
            ps2.setInt(1, Integer.parseInt(teacherIdF.getText()));
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) {
                amountF.setText(String.valueOf(rs2.getDouble("salary_amount")));
                dateF.setText(rs2.getString("salary_date"));
                statusC.setSelectedItem(rs2.getString("status"));
            } else {
                amountF.setText(""); dateF.setText("2025-01-01"); statusC.setSelectedIndex(0);
            }

        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int teacherId = Integer.parseInt(teacherIdF.getText());
        double salary = Double.parseDouble(amountF.getText().trim());
        String date = dateF.getText().trim();
        String status = (String) statusC.getSelectedItem();

        try (Connection con = ConnectionClass.getConnection()) {

            if (e.getSource() == addBtn) {
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO teacher_salary (teacher_id, salary_amount, salary_date, status) VALUES (?,?,?,?)"
                );
                ps.setInt(1, teacherId);
                ps.setDouble(2, salary);
                ps.setString(3, date); // Use date as string
                ps.setString(4, status);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Salary Added Successfully.");
            }

            if (e.getSource() == updateBtn) {
                int salaryId = -1;
                PreparedStatement ps1 = con.prepareStatement(
                    "SELECT TOP 1 id FROM teacher_salary WHERE teacher_id=? ORDER BY id DESC"
                );
                ps1.setInt(1, teacherId);
                ResultSet rs1 = ps1.executeQuery();
                if (rs1.next()) salaryId = rs1.getInt("id");

                if (salaryId != -1) {
                    PreparedStatement ps2 = con.prepareStatement(
                        "UPDATE teacher_salary SET salary_amount=?, salary_date=?, status=? WHERE id=?"
                    );
                    ps2.setDouble(1, salary);
                    ps2.setString(2, date);
                    ps2.setString(3, status);
                    ps2.setInt(4, salaryId);
                    ps2.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Salary Updated Successfully.");
                } else {
                    JOptionPane.showMessageDialog(this, "No salary record found to update.");
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminSalary().setVisible(true));
    }
}
