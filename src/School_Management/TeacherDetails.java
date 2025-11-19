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

public class TeacherDetails extends JFrame implements ActionListener {

    private JTextField tfName, tfUsername, tfEmail, tfFather, tfPhone, tfQualification, tfCity,
            tfExperience, tfAge, tfFavSubject, tfDob;
    private JPasswordField pfPassword;
    private JComboBox<String> cbGender, cbBlood;
    private JButton btnSubmit, btnBack, btnViewAll, btnLoadForUpdate, btnUpdate, btnAddSalary;

    private DefaultTableModel model;
    private JTable table;

    public TeacherDetails() {
        setTitle("Teacher Profile - Admin");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // ✅ Background
        getContentPane().setBackground(new Color(225, 235, 255));

        // ✅ Form Panel
        JPanel form = new JPanel(new GridLayout(9, 4, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Add / Update Teacher"));
        form.setBackground(new Color(235, 245, 255));
        form.setPreferredSize(new Dimension(1000, 250));

        // Fields
        tfName = new JTextField(); tfUsername = new JTextField(); pfPassword = new JPasswordField();
        tfEmail = new JTextField(); tfFather = new JTextField(); tfPhone = new JTextField();
        tfQualification = new JTextField(); tfCity = new JTextField(); tfExperience = new JTextField();
        tfAge = new JTextField(); tfFavSubject = new JTextField(); tfDob = new JTextField();
        cbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        cbBlood = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"});

        addField(form, "Name:", tfName);
        addField(form, "Username:", tfUsername);
        addField(form, "Password:", pfPassword);
        addField(form, "Email:", tfEmail);
        addField(form, "Father Name:", tfFather);
        addField(form, "Phone:", tfPhone);
        addField(form, "Qualification:", tfQualification);
        addField(form, "City:", tfCity);
        addField(form, "Experience:", tfExperience);
        addField(form, "Age:", tfAge);
        addField(form, "Fav Subject:", tfFavSubject);
        addField(form, "DOB (yyyy-MM-dd):", tfDob);
        addField(form, "Gender:", cbGender);
        addField(form, "Blood Group:", cbBlood);

        // ✅ Buttons
        btnSubmit = makeButton("Submit");
        btnUpdate = makeButton("Update Teacher");
        btnLoadForUpdate = makeButton("Load Selected");
        btnViewAll = makeButton("View Teachers");
        btnAddSalary = makeButton("Add Salary");
        btnBack = makeButton("Back");

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(225, 235, 255));
        btnPanel.add(btnSubmit); btnPanel.add(btnUpdate);
        btnPanel.add(btnLoadForUpdate); btnPanel.add(btnViewAll);
        btnPanel.add(btnAddSalary); btnPanel.add(btnBack);

        // ✅ Table
        model = new DefaultTableModel(
                new String[]{"ID", "Name", "Username", "Email", "Phone", "Qualification", "City", "Subject"}, 0);
        table = new JTable(model);
        decorateTable(table);

        JScrollPane scrollPane = new JScrollPane(table);

        add(form, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        // Action listeners
        btnSubmit.addActionListener(this);
        btnUpdate.addActionListener(this);
        btnViewAll.addActionListener(this);
        btnLoadForUpdate.addActionListener(this);
        btnAddSalary.addActionListener(this);
        btnBack.addActionListener(e -> dispose());
    }

    private void addField(JPanel panel, String text, JComponent comp) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lbl);
        panel.add(comp);
    }

    private JButton makeButton(String text) {
        JButton b = new JButton(text);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(70, 110, 200));
        b.setFocusPainted(false);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(6, 15, 6, 15));

        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(new Color(90, 140, 255)); }
            public void mouseExited(MouseEvent e) { b.setBackground(new Color(70, 110, 200)); }
        });

        return b;
    }

    private void decorateTable(JTable t) {
        t.setRowHeight(26);
        t.setFont(new Font("Arial", Font.PLAIN, 13));
        JTableHeader header = t.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(new Color(70, 110, 200));
        header.setForeground(Color.WHITE);
    }


    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == btnSubmit) submitTeacher();
            else if (e.getSource() == btnUpdate) updateTeacher();
            else if (e.getSource() == btnViewAll) loadAllTeachers();
            else if (e.getSource() == btnLoadForUpdate) loadSelectedForUpdate();
            else if (e.getSource() == btnAddSalary) {
                AddSalaryDialog dialog = new AddSalaryDialog(this);
                dialog.setVisible(true);
                loadAllTeachers();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    /* ✅✅✅ DATABASE METHODS (No Change in Logic) ✅✅✅ */

    private void submitTeacher() {
        String name = tfName.getText().trim();
        String username = tfUsername.getText().trim();
        String password = new String(pfPassword.getPassword()).trim();
        String email = tfEmail.getText().trim();
        String father = tfFather.getText().trim();
        String phone = tfPhone.getText().trim();
        String qual = tfQualification.getText().trim();
        String city = tfCity.getText().trim();
        int exp = parseIntOrZero(tfExperience.getText().trim());
        int age = parseIntOrZero(tfAge.getText().trim());
        String fav = tfFavSubject.getText().trim();
        String dob = tfDob.getText().trim();
        String gender = (String) cbGender.getSelectedItem();
        String blood = (String) cbBlood.getSelectedItem();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, Username and Password are required.");
            return;
        }

        try (Connection con = ConnectionClass.getConnection()) {

            PreparedStatement psCheck = con.prepareStatement("SELECT id FROM teacher WHERE username=?");
            psCheck.setString(1, username);
            ResultSet rs = psCheck.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Username already exists!");
                return;
            }

            String sql = "INSERT INTO teacher(name, username, password, email, father_name, phone, qualification, city, gender, blood_group, experience, fav_subject, dob, age) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name); ps.setString(2, username); ps.setString(3, password);
            ps.setString(4, email); ps.setString(5, father); ps.setString(6, phone);
            ps.setString(7, qual); ps.setString(8, city); ps.setString(9, gender);
            ps.setString(10, blood); ps.setInt(11, exp); ps.setString(12, fav);
            ps.setString(13, dob); ps.setInt(14, age);

            int affected = ps.executeUpdate();
            if (affected == 1) {
                ResultSet keys = ps.getGeneratedKeys();
                int teacherId = -1;
                if (keys.next()) teacherId = keys.getInt(1);

                if (teacherId != -1) {
                    PreparedStatement pf = con.prepareStatement("INSERT INTO faculty(teacher_id, username, password) VALUES(?,?,?)");
                    pf.setInt(1, teacherId); pf.setString(2, username); pf.setString(3, password);
                    pf.executeUpdate();
                }

                JOptionPane.showMessageDialog(this, "Teacher added successfully!");
                clearForm();
                loadAllTeachers();
            } else {
                JOptionPane.showMessageDialog(this, "Unable to add teacher.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void loadAllTeachers() {
        model.setRowCount(0);
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT id, name, username, email, phone, qualification, city, fav_subject FROM teacher");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(String.valueOf(rs.getInt("id")));
                row.add(rs.getString("name"));
                row.add(rs.getString("username"));
                row.add(rs.getString("email"));
                row.add(rs.getString("phone"));
                row.add(rs.getString("qualification"));
                row.add(rs.getString("city"));
                row.add(rs.getString("fav_subject"));
                model.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void loadSelectedForUpdate() {
        int sel = table.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select a teacher first.");
            return;
        }
        int id = Integer.parseInt((String) model.getValueAt(sel, 0));
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM teacher WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                tfName.setText(rs.getString("name"));
                tfUsername.setText(rs.getString("username"));
                pfPassword.setText(rs.getString("password"));
                tfEmail.setText(rs.getString("email"));
                tfFather.setText(rs.getString("father_name"));
                tfPhone.setText(rs.getString("phone"));
                tfQualification.setText(rs.getString("qualification"));
                tfCity.setText(rs.getString("city"));
                tfExperience.setText(rs.getString("experience"));
                tfFavSubject.setText(rs.getString("fav_subject"));
                tfDob.setText(rs.getString("dob"));
                tfAge.setText(String.valueOf(rs.getInt("age")));
                cbGender.setSelectedItem(rs.getString("gender"));
                cbBlood.setSelectedItem(rs.getString("blood_group"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void updateTeacher() {
        String name = tfName.getText().trim();
        String username = tfUsername.getText().trim();
        String password = new String(pfPassword.getPassword()).trim();
        String email = tfEmail.getText().trim();
        String father = tfFather.getText().trim();
        String phone = tfPhone.getText().trim();
        String qual = tfQualification.getText().trim();
        String city = tfCity.getText().trim();
        int exp = parseIntOrZero(tfExperience.getText().trim());
        int age = parseIntOrZero(tfAge.getText().trim());
        String fav = tfFavSubject.getText().trim();
        String dob = tfDob.getText().trim();
        String gender = (String) cbGender.getSelectedItem();
        String blood = (String) cbBlood.getSelectedItem();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Load a teacher to update.");
            return;
        }

        String sql = "UPDATE teacher SET name=?, password=?, email=?, father_name=?, phone=?, qualification=?, city=?, gender=?, blood_group=?, experience=?, fav_subject=?, dob=?, age=? WHERE username=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name); ps.setString(2, password); ps.setString(3, email); ps.setString(4, father);
            ps.setString(5, phone); ps.setString(6, qual); ps.setString(7, city); ps.setString(8, gender);
            ps.setString(9, blood); ps.setInt(10, exp); ps.setString(11, fav); ps.setString(12, dob);
            ps.setInt(13, age); ps.setString(14, username);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                PreparedStatement pf = con.prepareStatement("UPDATE faculty f JOIN teacher t ON f.teacher_id=t.id SET f.username=?, f.password=? WHERE t.username=?");
                pf.setString(1, username); pf.setString(2, password); pf.setString(3, username);
                pf.executeUpdate();
                JOptionPane.showMessageDialog(this, "Teacher updated successfully!");
                loadAllTeachers();
            } else {
                JOptionPane.showMessageDialog(this, "No changes saved.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void clearForm() {
        tfName.setText(""); tfUsername.setText(""); pfPassword.setText(""); tfEmail.setText("");
        tfFather.setText(""); tfPhone.setText(""); tfQualification.setText(""); tfCity.setText("");
        tfExperience.setText(""); tfAge.setText(""); tfFavSubject.setText(""); tfDob.setText("");
        cbGender.setSelectedIndex(0); cbBlood.setSelectedIndex(0);
    }

    private int parseIntOrZero(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }

    /* ✅ Salary Dialog with same logic + UI color */
    class AddSalaryDialog extends JDialog implements ActionListener {
        private JComboBox<String> cbTeacherUsername;
        private JTextField tfTeacherName, tfSalary;
        private JComboBox<String> cbStatus;
        private JButton btnAdd, btnBack;

        AddSalaryDialog(JFrame parent) {
            super(parent, "Add Salary", true);
            setSize(420, 220);
            setLocationRelativeTo(parent);
            setLayout(new GridLayout(5, 2, 8, 8));
            getContentPane().setBackground(new Color(230, 240, 255));

            cbTeacherUsername = new JComboBox<>();
            tfTeacherName = new JTextField(); tfTeacherName.setEditable(false);
            tfSalary = new JTextField();
            cbStatus = new JComboBox<>(new String[]{"Paid", "Pending"});

            add(new JLabel("Teacher Username:")); add(cbTeacherUsername);
            add(new JLabel("Teacher Name:")); add(tfTeacherName);
            add(new JLabel("Salary Amount:")); add(tfSalary);
            add(new JLabel("Status:")); add(cbStatus);

            btnAdd = makeButton("Add Salary");
            btnBack = makeButton("Back");
            add(btnAdd); add(btnBack);

            btnAdd.addActionListener(this);
            btnBack.addActionListener(e -> dispose());

            loadTeacherUsernames();

            cbTeacherUsername.addActionListener(ev -> {
                String u = (String) cbTeacherUsername.getSelectedItem();
                if (u != null) {
                    try (Connection con = ConnectionClass.getConnection();
                         PreparedStatement ps = con.prepareStatement("SELECT name FROM teacher WHERE username=?")) {
                        ps.setString(1, u);
                        ResultSet rs = ps.executeQuery();
                        if (rs.next()) tfTeacherName.setText(rs.getString("name"));
                    } catch (SQLException ex) { ex.printStackTrace(); }
                }
            });
        }

        private void loadTeacherUsernames() {
            cbTeacherUsername.removeAllItems();
            try (Connection con = ConnectionClass.getConnection();
                 PreparedStatement ps = con.prepareStatement("SELECT username FROM teacher");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) cbTeacherUsername.addItem(rs.getString("username"));
            } catch (SQLException ex) { ex.printStackTrace(); }
        }

      @Override
public void actionPerformed(ActionEvent e) {
    if (e.getSource() == btnAdd) {
        String username = (String) cbTeacherUsername.getSelectedItem();
        String salaryStr = tfSalary.getText().trim();
        String status = (String) cbStatus.getSelectedItem();

        if (username == null || username.isEmpty() || salaryStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select teacher and enter salary.");
            return;
        }

        double amt;
        try { 
            amt = Double.parseDouble(salaryStr); 
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid salary amount.");
            return;
        }

        try (Connection con = ConnectionClass.getConnection()) {

            int teacherId = -1;
            try (PreparedStatement ps = con.prepareStatement("SELECT id FROM teacher WHERE username=?")) {
                ps.setString(1, username);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) teacherId = rs.getInt("id");
            }

            if (teacherId == -1) {
                JOptionPane.showMessageDialog(this, "Teacher not found.");
                return;
            }

            // ✅ Updated SQL for SQL Server
            String sql = "INSERT INTO teacher_salary(teacher_id, salary_amount, salary_date, status) VALUES(?,?,CAST(GETDATE() AS DATE),?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, teacherId);
                ps.setDouble(2, amt);
                ps.setString(3, status);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Salary record added successfully!");
                dispose();
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }
}


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TeacherDetails().setVisible(true));
    }
}
}