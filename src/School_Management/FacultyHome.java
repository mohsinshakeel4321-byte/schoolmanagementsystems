/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package School_Management;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class FacultyHome extends JFrame implements ActionListener {

    private final String facultyUsername;
    private int teacherId;
    private String teacherName;

    // Navigation
    private final JButton btnTeacherProfile = new JButton("Teacher Profile");
    private final JButton btnStudentProfile = new JButton("Student Profile");
    private final JButton btnMarks = new JButton("Marks Details");
    private final JButton btnSalary = new JButton("Salary Details");
    private final JButton btnResult = new JButton("Result");
    private final JButton btnLogout = new JButton("Logout");

    // Card layout
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    // Teacher profile components
    private JTextField t_username, t_name, t_email, t_father, t_phone, t_qualification, t_city,
            t_gender, t_age, t_dob, t_experience, t_favsubject;
    private JButton t_btnUpdate, t_btnBack;

    // Student profile components
    private DefaultTableModel modelStudents;
    private JTable tblStudents;
    private JButton s_btnBack;

    // Salary
    private DefaultTableModel modelSalary;
    private JTable tblSalary;

    public FacultyHome(String facultyUsername) {
        this.facultyUsername = facultyUsername;
        setTitle("Faculty Portal - " + facultyUsername);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(new Color(235, 240, 255));

        // ✅ Top Navigation Bar
        JPanel top = new JPanel();
        top.setBackground(new Color(40, 70, 140));

        styleNavButton(btnTeacherProfile);
        styleNavButton(btnStudentProfile);
        styleNavButton(btnMarks);
        styleNavButton(btnSalary);
        styleNavButton(btnResult);
        styleNavButton(btnLogout);

        top.add(btnTeacherProfile);
        top.add(btnStudentProfile);
        top.add(btnMarks);
        top.add(btnSalary);
        top.add(btnResult);
        top.add(btnLogout);
        add(top, BorderLayout.NORTH);

        cardPanel.add(buildTeacherCard(), "teacher");
        cardPanel.add(buildStudentCard(), "student");
        cardPanel.add(buildMarksCard(), "marks");
        cardPanel.add(buildSalaryCard(), "salary");
        cardPanel.add(buildResultCard(), "result");
        add(cardPanel, BorderLayout.CENTER);

        loadLoggedInTeacher();

        btnTeacherProfile.addActionListener(e -> { loadTeacherProfile(); cardLayout.show(cardPanel, "teacher"); });
        btnStudentProfile.addActionListener(e -> { loadStudentsList(); cardLayout.show(cardPanel, "student"); });
        btnMarks.addActionListener(e -> new MarksDetails("faculty").setVisible(true));
        btnSalary.addActionListener(e -> { loadSalary(); cardLayout.show(cardPanel, "salary"); });
        btnResult.addActionListener(e -> new ResultDetails("faculty").setVisible(true));
        btnLogout.addActionListener(e -> { new LoginPage().setVisible(true); this.dispose(); });

        loadTeacherProfile();
        cardLayout.show(cardPanel, "teacher");
    }

    private void styleNavButton(JButton b) {
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(70, 110, 200));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        b.setFont(new Font("Arial", Font.BOLD, 13));

        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setBackground(new Color(90, 140, 255));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setBackground(new Color(70, 110, 200));
            }
        });
    }

    private JPanel buildTeacherCard() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(230, 240, 255));

        JPanel form = new JPanel(new GridLayout(6, 4, 8, 8));
        form.setBackground(new Color(230, 240, 255));
        form.setBorder(BorderFactory.createTitledBorder("Teacher Profile"));

        t_username = new JTextField(); t_username.setEditable(false);
        t_name = new JTextField(); t_email = new JTextField(); t_father = new JTextField();
        t_phone = new JTextField(); t_qualification = new JTextField(); t_city = new JTextField();
        t_gender = new JTextField(); t_age = new JTextField(); t_dob = new JTextField();
        t_experience = new JTextField(); t_favsubject = new JTextField();

        addField(form, "Username:", t_username);
        addField(form, "Name:", t_name);
        addField(form, "Email:", t_email);
        addField(form, "Father Name:", t_father);
        addField(form, "Phone:", t_phone);
        addField(form, "Qualification:", t_qualification);
        addField(form, "City:", t_city);
        addField(form, "Gender:", t_gender);
        addField(form, "Age:", t_age);
        addField(form, "DOB (yyyy-MM-dd):", t_dob);
        addField(form, "Experience:", t_experience);
        addField(form, "Fav Subject:", t_favsubject);

        JPanel btns = new JPanel();
        btns.setBackground(new Color(230, 240, 255));

        t_btnUpdate = new JButton("Update");
        t_btnBack = new JButton("Back");
        styleNavButton(t_btnUpdate);
        styleNavButton(t_btnBack);

        btns.add(t_btnUpdate);
        btns.add(t_btnBack);

        p.add(form, BorderLayout.CENTER);
        p.add(btns, BorderLayout.SOUTH);

        t_btnUpdate.addActionListener(e -> updateTeacherProfile());
        t_btnBack.addActionListener(e -> cardLayout.show(cardPanel, "teacher"));

        return p;
    }

    private void addField(JPanel panel, String name, JTextField field) {
        JLabel lbl = new JLabel(name);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lbl);
        panel.add(field);
    }

    private JPanel buildStudentCard() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(230, 245, 255));

        modelStudents = new DefaultTableModel(
                new String[]{"ID","Username","Name","Roll","Class","Section","Email","Father","Phone","Gender","Blood","City","Age","DOB"}, 0);
        tblStudents = new JTable(modelStudents);

        decorateTable(tblStudents);
        p.add(new JScrollPane(tblStudents), BorderLayout.CENTER);

        s_btnBack = new JButton("Back");
        styleNavButton(s_btnBack);
        s_btnBack.addActionListener(e -> cardLayout.show(cardPanel, "teacher"));

        JPanel south = new JPanel();
        south.setBackground(new Color(230, 245, 255));
        south.add(s_btnBack);

        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildSalaryCard() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(240, 245, 255));

        modelSalary = new DefaultTableModel(
                new String[]{"ID","Username","Name","Amount","Status","Created At"}, 0);

        tblSalary = new JTable(modelSalary);
        decorateTable(tblSalary);

        p.add(new JScrollPane(tblSalary), BorderLayout.CENTER);

        JButton back = new JButton("Back");
        styleNavButton(back);
        back.addActionListener(e -> cardLayout.show(cardPanel, "teacher"));

        JPanel south = new JPanel();
        south.setBackground(new Color(240, 245, 255));
        south.add(back);
        p.add(south, BorderLayout.SOUTH);

        return p;
    }

    private void decorateTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(new Color(70, 110, 200));
        header.setForeground(Color.WHITE);
    }

    private boolean loadLoggedInTeacher() {
        String q = "SELECT id, name FROM teacher WHERE username = ?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            ps.setString(1, facultyUsername);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    teacherId = rs.getInt("id");
                    teacherName = rs.getString("name");
                    return true;
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        return false;
    }

    private void loadTeacherProfile() {
        String q = "SELECT username, name, email, father_name, phone, qualification, city, gender, experience, fav_subject, dob, age FROM teacher WHERE id = ?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    t_username.setText(rs.getString("username"));
                    t_name.setText(rs.getString("name"));
                    t_email.setText(rs.getString("email"));
                    t_father.setText(rs.getString("father_name"));
                    t_phone.setText(rs.getString("phone"));
                    t_qualification.setText(rs.getString("qualification"));
                    t_city.setText(rs.getString("city"));
                    t_gender.setText(rs.getString("gender"));
                    t_experience.setText(String.valueOf(rs.getInt("experience")));
                    t_favsubject.setText(rs.getString("fav_subject"));
                    Date d = rs.getDate("dob");
                    t_dob.setText(d == null ? "" : d.toString());
                    t_age.setText(String.valueOf(rs.getInt("age")));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateTeacherProfile() {
        String up = "UPDATE teacher SET name=?, email=?, father_name=?, phone=?, qualification=?, city=?, gender=?, age=?, dob=?, experience=?, fav_subject=? WHERE id=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(up)) {

            ps.setString(1, t_name.getText());
            ps.setString(2, t_email.getText());
            ps.setString(3, t_father.getText());
            ps.setString(4, t_phone.getText());
            ps.setString(5, t_qualification.getText());
            ps.setString(6, t_city.getText());
            ps.setString(7, t_gender.getText());
            ps.setInt(8, Integer.parseInt(t_age.getText()));
            ps.setString(9, t_dob.getText());
            ps.setInt(10, Integer.parseInt(t_experience.getText()));
            ps.setString(11, t_favsubject.getText());
            ps.setInt(12, teacherId);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Profile Updated Successfully");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void loadStudentsList() {
        modelStudents.setRowCount(0);
        String q = "SELECT * FROM student";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(String.valueOf(rs.getInt("student_id")));
                row.add(rs.getString("username"));
                row.add(rs.getString("name"));
                row.add(rs.getString("roll_no"));
                row.add(rs.getString("class_name"));
                row.add(rs.getString("section"));
                row.add(rs.getString("email"));
                row.add(rs.getString("father_name"));
                row.add(rs.getString("phone_no"));
                row.add(rs.getString("gender"));
                row.add(rs.getString("blood_group"));
                row.add(rs.getString("city"));
                row.add(String.valueOf(rs.getInt("age")));
                row.add(rs.getString("dob"));
                modelStudents.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void loadSalary() {
        modelSalary.setRowCount(0);
        String q = "SELECT ts.id, t.username, t.name, ts.salary_amount, ts.status, ts.salary_date " +
                "FROM teacher_salary ts JOIN teacher t ON t.id = ts.teacher_id WHERE t.username = ?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            ps.setString(1, facultyUsername);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Vector<String> r = new Vector<>();
                    r.add(String.valueOf(rs.getInt("id")));
                    r.add(rs.getString("username"));
                    r.add(rs.getString("name"));
                    r.add(String.valueOf(rs.getDouble("salary_amount")));
                    r.add(rs.getString("status"));
                    r.add(rs.getString("salary_date"));
                    modelSalary.addRow(r);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private JPanel buildMarksCard() { return new JPanel(); }
    private JPanel buildResultCard() { return new JPanel(); }

    @Override
    public void actionPerformed(ActionEvent e) {}
}
