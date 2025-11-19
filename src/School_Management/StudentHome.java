package School_Management;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;

public class StudentHome extends JFrame {

    private final int studentId;
    private final String username;

    // Buttons
    private JButton btnProfile, btnTeacherProfile, btnMarks, btnFee, btnResult, btnLogout;

    // CardLayout
    private CardLayout cardLayout;
    private JPanel cardPanel;

    // Profile fields
    private JTextField tfUsername, tfName, tfRoll, tfEmail, tfFather, tfPhone, tfClass, tfSection, tfGender, tfBlood, tfCity, tfAge, tfDob;
    private JButton btnUpdateStudentProfile;

    // Teacher panel
    private JTable tblTeachers;
    private DefaultTableModel modelTeachers;

    // Marks panel
    private JTable tblMarks;
    private DefaultTableModel modelMarks;

    // Fee panel
    private JTable tblFee;
    private DefaultTableModel modelFee;

    // Result panel
    private JTable tblResult;
    private DefaultTableModel modelResult;
    private JTextField tfResClass, tfResSection, tfResUsername;
    private JButton btnShowResult, btnPrintResult;

    public StudentHome(int studentId, String username) {
        this.studentId = studentId;
        this.username = username;

        setTitle("Student Portal - " + username);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ---------- Top Menu ----------
        JPanel top = new JPanel();
        top.setBackground(new Color(44, 47, 51));

        btnProfile = new JButton("Student Profile");
        btnTeacherProfile = new JButton("Teacher Profile");
        btnMarks = new JButton("Marks Details");
        btnFee = new JButton("Fee Details");
        btnResult = new JButton("Result");
        btnLogout = new JButton("Logout");

        JButton[] topButtons = {btnProfile, btnTeacherProfile, btnMarks, btnFee, btnResult};
        for (JButton b : topButtons) {
            b.setBackground(new Color(52, 152, 219));
            b.setForeground(Color.WHITE);
        }
        btnLogout.setBackground(new Color(231, 76, 60));
        btnLogout.setForeground(Color.WHITE);

        top.add(btnProfile);
        top.add(btnTeacherProfile);
        top.add(btnMarks);
        top.add(btnFee);
        top.add(btnResult);
        top.add(btnLogout);

        add(top, BorderLayout.NORTH);

        // ---------- Card Panel ----------
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setBackground(new Color(35, 39, 42));
        add(cardPanel, BorderLayout.CENTER);

        cardPanel.add(profilePanel(), "profile");
        cardPanel.add(teacherPanel(), "teacher");
        cardPanel.add(marksPanel(), "marks");
        cardPanel.add(feePanel(), "fee");
        cardPanel.add(resultPanel(), "result");

        // ---------- Button Actions ----------
        btnProfile.addActionListener(e -> {
            loadStudentProfile();
            cardLayout.show(cardPanel, "profile");
        });

        btnTeacherProfile.addActionListener(e -> {
            loadTeacherProfile();
            cardLayout.show(cardPanel, "teacher");
        });

        btnMarks.addActionListener(e -> {
            loadMarks();
            cardLayout.show(cardPanel, "marks");
        });

        btnFee.addActionListener(e -> {
            loadFee();
            cardLayout.show(cardPanel, "fee");
        });

        btnResult.addActionListener(e -> {
            loadResultHeader();
            cardLayout.show(cardPanel, "result");
        });

        btnLogout.addActionListener(e -> {
            new LoginPage().setVisible(true);
            dispose();
        });

        // Start on Profile
        loadStudentProfile();
        cardLayout.show(cardPanel, "profile");
    }

    // ----------------- PROFILE PANEL -----------------
    private JPanel profilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 39, 42));

        JPanel form = new JPanel(new GridLayout(7, 4, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.setBackground(new Color(35, 39, 42));

        tfUsername = new JTextField(); tfUsername.setEditable(false);
        tfName = new JTextField();
        tfRoll = new JTextField(); tfRoll.setEditable(false);
        tfEmail = new JTextField();
        tfFather = new JTextField();
        tfPhone = new JTextField();
        tfClass = new JTextField(); tfClass.setEditable(false);
        tfSection = new JTextField(); tfSection.setEditable(false);
        tfGender = new JTextField();
        tfBlood = new JTextField();
        tfCity = new JTextField();
        tfAge = new JTextField();
        tfDob = new JTextField();

        JTextField[] fields = {tfUsername, tfName, tfRoll, tfEmail, tfFather, tfPhone, tfClass, tfSection, tfGender, tfBlood, tfCity, tfAge, tfDob};
        for (JTextField f : fields) {
            f.setBackground(new Color(60, 63, 65));
            f.setForeground(Color.WHITE);
            f.setCaretColor(Color.WHITE);
        }

        String[] labels = {"Username:", "Name:", "Roll No:", "Email:", "Father Name:", "Phone:", "Class:", "Section:",
                "Gender:", "Blood:", "City:", "Age:", "DOB (yyyy-MM-dd):"};
        for (int i = 0; i < labels.length; i++) {
            JLabel lbl = new JLabel(labels[i]);
            lbl.setForeground(Color.WHITE);
            form.add(lbl);
            form.add(fields[i]);
        }

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(35, 39, 42));
        btnUpdateStudentProfile = new JButton("Update Student");
        btnUpdateStudentProfile.setBackground(new Color(46, 204, 113));
        btnUpdateStudentProfile.setForeground(Color.WHITE);

        JButton btnBack = new JButton("Back");
        btnBack.setBackground(new Color(52, 152, 219));
        btnBack.setForeground(Color.WHITE);

        btnPanel.add(btnUpdateStudentProfile);
        btnPanel.add(btnBack);

        panel.add(form, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        btnUpdateStudentProfile.addActionListener(e -> updateStudentProfile());
        btnBack.addActionListener(e -> cardLayout.show(cardPanel, "profile"));

        return panel;
    }

    private void loadStudentProfile() {
        String query = "SELECT * FROM student WHERE student_id=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                tfUsername.setText(rs.getString("username"));
                tfName.setText(rs.getString("name"));
                tfRoll.setText(rs.getString("roll_no"));
                tfEmail.setText(rs.getString("email"));
                tfFather.setText(rs.getString("father_name"));
                tfPhone.setText(rs.getString("phone_no"));
                tfClass.setText(rs.getString("class_name") != null ? rs.getString("class_name") : "N/A");
                tfSection.setText(rs.getString("section") != null ? rs.getString("section") : "N/A");
                tfGender.setText(rs.getString("gender") != null ? rs.getString("gender") : "N/A");
                tfBlood.setText(rs.getString("blood_group") != null ? rs.getString("blood_group") : "N/A");
                tfCity.setText(rs.getString("city") != null ? rs.getString("city") : "N/A");
                tfAge.setText(rs.getString("age") != null ? rs.getString("age") : "N/A");
                tfDob.setText(rs.getDate("dob") != null ? rs.getDate("dob").toString() : "N/A");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void updateStudentProfile() {
        String query = "UPDATE student SET name=?, email=?, father_name=?, phone_no=?, gender=?, blood_group=?, city=?, age=?, dob=? WHERE student_id=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, tfName.getText());
            ps.setString(2, tfEmail.getText());
            ps.setString(3, tfFather.getText());
            ps.setString(4, tfPhone.getText());
            ps.setString(5, tfGender.getText());
            ps.setString(6, tfBlood.getText());
            ps.setString(7, tfCity.getText());
            ps.setString(8, tfAge.getText());
            ps.setString(9, tfDob.getText());
            ps.setInt(10, studentId);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Profile Updated Successfully");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ----------------- TEACHER PANEL -----------------
    private JPanel teacherPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 39, 42));

        modelTeachers = new DefaultTableModel(new String[]{"Name","Username","Email","Phone","Subject"},0){
            @Override
            public boolean isCellEditable(int row, int column){ return false; }
        };
        tblTeachers = new JTable(modelTeachers);
        tblTeachers.setBackground(new Color(60, 63, 65));
        tblTeachers.setForeground(Color.WHITE);
        tblTeachers.setGridColor(Color.GRAY);

        JTableHeader header = tblTeachers.getTableHeader();
        header.setBackground(new Color(41, 128, 185));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));

        panel.add(new JScrollPane(tblTeachers), BorderLayout.CENTER);

        JButton back = new JButton("Back");
        back.setBackground(new Color(52, 152, 219));
        back.setForeground(Color.WHITE);
        back.addActionListener(e -> cardLayout.show(cardPanel, "profile"));

        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(35, 39, 42));
        bottom.add(back);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void loadTeacherProfile() {
        modelTeachers.setRowCount(0);
        String query = "SELECT name, username, email, phone, fav_subject FROM teacher";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modelTeachers.addRow(new Object[]{
                        rs.getString("name"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("fav_subject")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ----------------- MARKS PANEL -----------------
    private JPanel marksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 39, 42));

        modelMarks = new DefaultTableModel(new String[]{"Subject","Marks","Total","Exam"},0){
            @Override
            public boolean isCellEditable(int row,int column){ return false; }
        };
        tblMarks = new JTable(modelMarks);
        tblMarks.setBackground(new Color(60, 63, 65));
        tblMarks.setForeground(Color.WHITE);
        tblMarks.setGridColor(Color.GRAY);

        JTableHeader header = tblMarks.getTableHeader();
        header.setBackground(new Color(41, 128, 185));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));

        panel.add(new JScrollPane(tblMarks), BorderLayout.CENTER);

        JButton back = new JButton("Back");
        back.setBackground(new Color(52, 152, 219));
        back.setForeground(Color.WHITE);
        back.addActionListener(e -> cardLayout.show(cardPanel, "profile"));

        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(35, 39, 42));
        bottom.add(back);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void loadMarks() {
        modelMarks.setRowCount(0);
        String query = "SELECT subj.subject_name, m.marks_obtained, m.total_marks, m.exam_type " +
                "FROM marks m JOIN subject subj ON m.subject_id=subj.subject_id WHERE m.student_id=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelMarks.addRow(new Object[]{
                        rs.getString("subject_name"),
                        rs.getInt("marks_obtained"),
                        rs.getInt("total_marks"),
                        rs.getString("exam_type")
                });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    // ----------------- FEE PANEL -----------------
    private JPanel feePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 39, 42));

        modelFee = new DefaultTableModel(new String[]{"Fee ID","Year","Amount","Status"},0){
            @Override
            public boolean isCellEditable(int row,int column){ return false; }
        };
        tblFee = new JTable(modelFee);
        tblFee.setBackground(new Color(60, 63, 65));
        tblFee.setForeground(Color.WHITE);
        tblFee.setGridColor(Color.GRAY);

        JTableHeader header = tblFee.getTableHeader();
        header.setBackground(new Color(41, 128, 185));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));

        panel.add(new JScrollPane(tblFee), BorderLayout.CENTER);

        JButton back = new JButton("Back");
        back.setBackground(new Color(52, 152, 219));
        back.setForeground(Color.WHITE);
        back.addActionListener(e -> cardLayout.show(cardPanel, "profile"));

        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(35, 39, 42));
        bottom.add(back);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void loadFee() {
        modelFee.setRowCount(0);
        String query = "SELECT fee_id, fee_year, amount, status FROM fee WHERE student_id=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelFee.addRow(new Object[]{
                        rs.getInt("fee_id"),
                        rs.getString("fee_year") != null ? rs.getString("fee_year") : "N/A",
                        rs.getDouble("amount"),
                        rs.getString("status") != null ? rs.getString("status") : "N/A"
                });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    // ----------------- RESULT PANEL -----------------
    private JPanel resultPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 39, 42));

        JPanel top = new JPanel();
        top.setBackground(new Color(35, 39, 42));

        tfResClass = new JTextField(6); tfResClass.setEditable(false);
        tfResSection = new JTextField(6); tfResSection.setEditable(false);
        tfResUsername = new JTextField(10); tfResUsername.setEditable(false);

        JTextField[] resFields = {tfResClass, tfResSection, tfResUsername};
        for (JTextField f : resFields) {
            f.setBackground(new Color(60, 63, 65));
            f.setForeground(Color.WHITE);
            f.setCaretColor(Color.WHITE);
        }

        JLabel lblClass = new JLabel("Class:"); lblClass.setForeground(Color.WHITE);
        JLabel lblSection = new JLabel("Section:"); lblSection.setForeground(Color.WHITE);
        JLabel lblUsername = new JLabel("Username:"); lblUsername.setForeground(Color.WHITE);

        top.add(lblClass); top.add(tfResClass);
        top.add(lblSection); top.add(tfResSection);
        top.add(lblUsername); top.add(tfResUsername);

        btnShowResult = new JButton("Show"); btnShowResult.setBackground(new Color(52, 152, 219)); btnShowResult.setForeground(Color.WHITE);
        btnPrintResult = new JButton("Print"); btnPrintResult.setBackground(new Color(46, 204, 113)); btnPrintResult.setForeground(Color.WHITE);
        JButton back = new JButton("Back"); back.setBackground(new Color(231, 76, 60)); back.setForeground(Color.WHITE);

        top.add(btnShowResult); top.add(btnPrintResult); top.add(back);

        modelResult = new DefaultTableModel(new String[]{"Subject","Obtained","Total","Exam"},0){
            @Override
            public boolean isCellEditable(int row,int column){ return false; }
        };
        tblResult = new JTable(modelResult);
        tblResult.setBackground(new Color(60, 63, 65));
        tblResult.setForeground(Color.WHITE);
        tblResult.setGridColor(Color.GRAY);

        JTableHeader header = tblResult.getTableHeader();
        header.setBackground(new Color(41, 128, 185));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblResult), BorderLayout.CENTER);

        btnShowResult.addActionListener(e -> showResult());
        btnPrintResult.addActionListener(e -> printResult());
        back.addActionListener(e -> cardLayout.show(cardPanel, "profile"));

        return panel;
    }

    private void loadResultHeader() {
        String query = "SELECT username, class_name, section FROM student WHERE student_id=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                tfResUsername.setText(rs.getString("username"));
                tfResClass.setText(rs.getString("class_name") != null ? rs.getString("class_name") : "N/A");
                tfResSection.setText(rs.getString("section") != null ? rs.getString("section") : "N/A");
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        modelResult.setRowCount(0);
    }

    private void showResult() {
        modelResult.setRowCount(0);
        String query = "SELECT subj.subject_name, m.marks_obtained, m.total_marks, m.exam_type " +
                "FROM marks m JOIN subject subj ON m.subject_id=subj.subject_id WHERE m.student_id=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelResult.addRow(new Object[]{
                        rs.getString("subject_name"),
                        rs.getInt("marks_obtained"),
                        rs.getInt("total_marks"),
                        rs.getString("exam_type")
                });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void printResult() {
        if (modelResult.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No result to print.");
            return;
        }

        String file = "result_" + username + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("Result of: " + username);
            pw.println("----------------------------------");
            for (int r = 0; r < modelResult.getRowCount(); ++r) {
                pw.println(
                        modelResult.getValueAt(r,0) + "  " +
                        modelResult.getValueAt(r,1) + "/" +
                        modelResult.getValueAt(r,2) + "  (" +
                        modelResult.getValueAt(r,3) + ")"
                );
            }
            JOptionPane.showMessageDialog(this, "Result saved: " + file);
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentHome(1, "student01").setVisible(true));
    }
}
