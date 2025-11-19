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

public class MarksDetails extends JFrame implements ActionListener {
    private JComboBox<String> classC, sectionC, subjectC, examC, usernameC;
    private JTextField studentNameF, marksF, totalF;
    private JButton addBtn, viewBtn, backBtn;
    private JTable table; 
    private DefaultTableModel model;
    private String mode; 

    public MarksDetails(String mode) {
        this.mode = mode;
        setTitle("Marks Details");
        setSize(950,600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // ✅ Background
        getContentPane().setBackground(new Color(225, 235, 255));

        // ✅ Top form panel
        JPanel top = new JPanel(new GridLayout(4,4,8,8));
        top.setBorder(BorderFactory.createTitledBorder("Add / View Marks"));
        top.setBackground(new Color(235, 245, 255));

        classC = new JComboBox<>(new String[] {"Nursery","Prep","1","2","3","4","5","6","7","8","9","10","11","12"});
        sectionC = new JComboBox<>(new String[] {"A","B","C","D"});
        subjectC = new JComboBox<>();
        loadSubjectsToCombo();
        examC = new JComboBox<>(new String[] {"First Term","Second Term","Third Term"});
        usernameC = new JComboBox<>();

        studentNameF = new JTextField();
        marksF = new JTextField(); 
        totalF = new JTextField();

        addField(top, "Class:", classC);
        addField(top, "Section:", sectionC);
        addField(top, "Subject:", subjectC);
        addField(top, "Exam Type:", examC);
        addField(top, "Student Username:", usernameC);
        addField(top, "Student Name:", studentNameF);
        addField(top, "Marks Obtained:", marksF);
        addField(top, "Total Marks:", totalF);

        // ✅ Styled buttons
        addBtn = makeButton("Add Marks");
        viewBtn = makeButton("View Marks");
        backBtn = makeButton("Back");

        JPanel btns = new JPanel();
        btns.setBackground(new Color(225, 235, 255));
        btns.add(addBtn);
        btns.add(viewBtn);
        btns.add(backBtn);

        // ✅ Table styling
        model = new DefaultTableModel(
                new String[] {"ID","Username","Name","Subject","Marks","Total","Exam"},0);
        table = new JTable(model);
        decorateTable(table);
        JScrollPane jsp = new JScrollPane(table);

        add(top, BorderLayout.NORTH);
        add(jsp, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        addBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        backBtn.addActionListener(e -> this.dispose());

        classC.addActionListener(e -> loadUsernames());
        sectionC.addActionListener(e -> loadUsernames());

        loadUsernames();
    }

    // ✅ Styled Table Header + Font
    private void decorateTable(JTable t){
        t.setRowHeight(26);
        t.setFont(new Font("Arial", Font.PLAIN, 13));
        JTableHeader header = t.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(new Color(70, 110, 200));
        header.setForeground(Color.WHITE);
    }

    // ✅ Form label helper
    private void addField(JPanel p, String text, JComponent comp){
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        p.add(lbl);
        p.add(comp);
    }

    // ✅ Styled Button Maker
    private JButton makeButton(String txt){
        JButton b = new JButton(txt);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(70,110,200));
        b.setFocusPainted(false);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(6,15,6,15));

        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ b.setBackground(new Color(90,140,255)); }
            public void mouseExited(MouseEvent e){ b.setBackground(new Color(70,110,200)); }
        });
        return b;
    }

    private void loadSubjectsToCombo(){
        subjectC.removeAllItems();
        String q = "SELECT subject_name FROM subject";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) subjectC.addItem(rs.getString("subject_name"));
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    private void loadUsernames() {
        usernameC.removeAllItems();
        String cls = (String) classC.getSelectedItem();
        String sec = (String) sectionC.getSelectedItem();
        String q = "SELECT username FROM student WHERE class_name=? AND section=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            ps.setString(1, cls);
            ps.setString(2, sec);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) usernameC.addItem(rs.getString("username"));
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) addMarks();
        else if (e.getSource() == viewBtn) loadMarks();
    }

    // ✅ SAME LOGIC – unchanged
    private void addMarks() {
        String cls = (String)classC.getSelectedItem();
        String sec = (String)sectionC.getSelectedItem();
        String username = (String)usernameC.getSelectedItem();
        String sname = studentNameF.getText().trim();
        String subj = (String)subjectC.getSelectedItem();
        String exam = (String)examC.getSelectedItem();
        int marks = parseIntOrZero(marksF.getText());
        int total = parseIntOrZero(totalF.getText());

        if (username==null || subj==null) { 
            JOptionPane.showMessageDialog(this, "Username and subject required."); 
            return; 
        }

        try (Connection con = ConnectionClass.getConnection()) {
            String sq = "SELECT student_id FROM student WHERE username=?";
            PreparedStatement ps1 = con.prepareStatement(sq);
            ps1.setString(1, username);
            ResultSet rs = ps1.executeQuery();
            if (!rs.next()) { 
                JOptionPane.showMessageDialog(this, "Student not found."); 
                return; 
            }
            int sid = rs.getInt("student_id");

            String sq2 = "SELECT subject_id FROM subject WHERE subject_name=?";
            PreparedStatement ps2 = con.prepareStatement(sq2);
            ps2.setString(1, subj);
            ResultSet rs2 = ps2.executeQuery();
            int subjId = -1;
            if (rs2.next()) subjId = rs2.getInt("subject_id");
            if (subjId == -1) {
                JOptionPane.showMessageDialog(this, "Subject not found in DB.");
                return;
            }

            String ins = "INSERT INTO marks (student_id, class_name, section, subject_id, exam_type, marks_obtained, total_marks) VALUES (?,?,?,?,?,?,?)";
            PreparedStatement pin = con.prepareStatement(ins);
            pin.setInt(1, sid);
            pin.setString(2, cls); pin.setString(3, sec);
            pin.setInt(4, subjId);
            pin.setString(5, exam);
            pin.setInt(6, marks); pin.setInt(7, total);
            pin.executeUpdate();
            JOptionPane.showMessageDialog(this, "Marks added.");
            loadMarks();
        } catch(SQLException ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage()); }
    }

    private void loadMarks() {
        model.setRowCount(0);
        String q = "SELECT m.marks_id, s.username, s.name, sub.subject_name, m.marks_obtained, m.total_marks, m.exam_type " +
                   "FROM marks m JOIN student s ON m.student_id=s.student_id JOIN subject sub ON m.subject_id=sub.subject_id";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vector<String> r = new Vector<>();
                r.add(String.valueOf(rs.getInt("marks_id")));
                r.add(rs.getString("username"));
                r.add(rs.getString("name"));
                r.add(rs.getString("subject_name"));
                r.add(String.valueOf(rs.getInt("marks_obtained")));
                r.add(String.valueOf(rs.getInt("total_marks")));
                r.add(rs.getString("exam_type"));
                model.addRow(r);
            }
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    private int parseIntOrZero(String s){ 
        try { return Integer.parseInt(s.trim()); } 
        catch(Exception ex){ return 0; } 
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MarksDetails md = new MarksDetails("admin");
            md.setVisible(true);
        });
    }
}
