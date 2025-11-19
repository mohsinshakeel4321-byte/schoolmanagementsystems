/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package School_Management;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class ClassDetails extends JFrame implements ActionListener {
    private JComboBox<String> classNameC, sectionC;
    private JTextField strengthF, enrolledF;
    private JButton addClassBtn, updateClassBtn, viewBtn, backBtn;
    private JTable table;
    private DefaultTableModel model;

    public ClassDetails() {
        setTitle("Class Details - Admin");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(35,39,42));

        // ---------- Top panel for form ----------
        JPanel top = new JPanel(new GridLayout(2, 4, 6, 6));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createTitledBorder("Class Information"));

        classNameC = new JComboBox<>(new String[]{"Nursery","Prep","1","2","3","4","5","6","7","8","9","10","11","12"});
        sectionC = new JComboBox<>(new String[]{"A","B","C","D"});
        strengthF = new JTextField();
        enrolledF = new JTextField();

        styleComboBox(classNameC); styleComboBox(sectionC);
        styleTextField(strengthF); styleTextField(enrolledF);

        top.add(new JLabel("Class Name:")); top.add(classNameC);
        top.add(new JLabel("Section:")); top.add(sectionC);
        top.add(new JLabel("Student Strength:")); top.add(strengthF);
        top.add(new JLabel("Enrolled Students:")); top.add(enrolledF);

        // ---------- Buttons panel ----------
        addClassBtn = new JButton("Add Class"); styleButton(addClassBtn, new Color(46,204,113));
        updateClassBtn = new JButton("Update Class"); styleButton(updateClassBtn, new Color(52,152,219));
        viewBtn = new JButton("View Classes"); styleButton(viewBtn, new Color(155,89,182));
        backBtn = new JButton("Back"); styleButton(backBtn, new Color(231,76,60));

        JPanel btns = new JPanel();
        btns.setBackground(new Color(44,47,51));
        btns.add(addClassBtn); btns.add(updateClassBtn); btns.add(viewBtn); btns.add(backBtn);

        // ---------- Table ----------
        model = new DefaultTableModel(new String[]{"ID","Class","Section","Strength","Enrolled"},0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setBackground(new Color(60,63,65));
        table.setForeground(Color.WHITE);
        table.setGridColor(Color.GRAY);
        table.setRowHeight(28);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(41,128,185));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane jsp = new JScrollPane(table);

        // ---------- Add panels ----------
        add(top, BorderLayout.NORTH);
        add(jsp, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        // ---------- Action listeners ----------
        addClassBtn.addActionListener(this);
        updateClassBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        backBtn.addActionListener(e -> dispose());
    }

    private void styleComboBox(JComboBox<String> cb) {
        cb.setBackground(new Color(245,245,245));
        cb.setForeground(Color.BLACK);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private void styleTextField(JTextField tf) {
        tf.setBackground(new Color(245,245,245));
        tf.setForeground(Color.BLACK);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }

    private void styleButton(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == addClassBtn) addClass();
            else if (e.getSource() == updateClassBtn) updateClass();
            else if (e.getSource() == viewBtn) loadClasses();
        } catch(SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void addClass() throws SQLException {
        String cls = (String) classNameC.getSelectedItem();
        String sec = (String) sectionC.getSelectedItem();
        int st = parseIntOrZero(strengthF.getText());
        int en = parseIntOrZero(enrolledF.getText());

        String sql = "INSERT INTO classes (class_name, section, student_strength, enrolled_student) VALUES (?,?,?,?)";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cls);
            ps.setString(2, sec);
            ps.setInt(3, st);
            ps.setInt(4, en);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Class added successfully.");
            loadClasses();
        }
    }

    private void loadClasses() throws SQLException {
        model.setRowCount(0);
        String q = "SELECT * FROM classes";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(String.valueOf(rs.getInt("class_id")));
                row.add(rs.getString("class_name"));
                row.add(rs.getString("section"));
                row.add(String.valueOf(rs.getInt("student_strength")));
                row.add(String.valueOf(rs.getInt("enrolled_student")));
                model.addRow(row);
            }
        }
    }

    private void updateClass() throws SQLException {
        int sel = table.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select a class to update.");
            return;
        }

        int id = Integer.parseInt((String) model.getValueAt(sel, 0));
        String cls = (String) classNameC.getSelectedItem();
        String sec = (String) sectionC.getSelectedItem();
        int st = parseIntOrZero(strengthF.getText());
        int en = parseIntOrZero(enrolledF.getText());

        String upd = "UPDATE classes SET class_name=?, section=?, student_strength=?, enrolled_student=? WHERE class_id=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(upd)) {

            ps.setString(1, cls);
            ps.setString(2, sec);
            ps.setInt(3, st);
            ps.setInt(4, en);
            ps.setInt(5, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Class updated successfully.");
            loadClasses();
        }
    }

    private int parseIntOrZero(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch(Exception ex) {
            return 0;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ClassDetails cd = new ClassDetails();
            cd.setVisible(true);
        });
    }
}
