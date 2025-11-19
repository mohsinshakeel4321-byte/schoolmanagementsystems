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
import java.io.*;
import java.util.Vector;

public class ResultDetails extends JFrame implements ActionListener {
    private JComboBox<String> classC, sectionC, usernameC;
    private JButton showBtn, printBtn, backBtn;
    private JTable table; 
    private DefaultTableModel model;
    private String mode;

    public ResultDetails(String mode) {
        this.mode = mode;
        setTitle("Result Viewer");
        setSize(900,600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));
        getContentPane().setBackground(new Color(35,39,42)); // Dark background

        // ---------- Top Panel ----------
        JPanel top = new JPanel();
        top.setBackground(Color.WHITE); // White top panel
        top.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        classC = new JComboBox<>(new String[] {"Nursery","Prep","1","2","3","4","5","6","7","8","9","10","11","12"});
        sectionC = new JComboBox<>(new String[] {"A","B","C","D"});
        usernameC = new JComboBox<>();

        styleComboBox(classC);
        styleComboBox(sectionC);
        styleComboBox(usernameC);

        showBtn = new JButton("Show"); styleButton(showBtn, new Color(52,152,219));
        printBtn = new JButton("Print (TXT)"); styleButton(printBtn, new Color(46,204,113));
        backBtn = new JButton("Back"); styleButton(backBtn, new Color(231,76,60));

        top.add(new JLabel("Class:")); top.add(classC);
        top.add(new JLabel("Section:")); top.add(sectionC);
        top.add(new JLabel("Student Username:")); top.add(usernameC);
        top.add(showBtn); top.add(printBtn); top.add(backBtn);

        // ---------- Table ----------
        model = new DefaultTableModel(new String[] {"Subject","Total Marks","Obtained","Exam Type","Percentage"},0);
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

        add(top, BorderLayout.NORTH);
        add(jsp, BorderLayout.CENTER);

        showBtn.addActionListener(this);
        printBtn.addActionListener(this);
        backBtn.addActionListener(e -> this.dispose());

        // Load usernames automatically when class or section changes
        classC.addActionListener(e -> loadUsernames());
        sectionC.addActionListener(e -> loadUsernames());

        loadUsernames(); // initial load
    }

    private void styleComboBox(JComboBox<String> cb) {
        cb.setBackground(new Color(60,63,65));
        cb.setForeground(Color.WHITE);
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean isSelected,boolean cellHasFocus){
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list,value,index,isSelected,cellHasFocus);
                if (isSelected) lbl.setBackground(new Color(52,152,219));
                return lbl;
            }
        });
    }

    private void styleButton(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private void loadUsernames() {
        usernameC.removeAllItems();
        String cls = (String)classC.getSelectedItem();
        String sec = (String)sectionC.getSelectedItem();
        try (Connection con = ConnectionClass.getConnection()) {
            String q = "SELECT username FROM student WHERE class_name=? AND section=?";
            PreparedStatement ps = con.prepareStatement(q);
            ps.setString(1, cls);
            ps.setString(2, sec);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                usernameC.addItem(rs.getString("username"));
            }
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == showBtn) showResult();
        else if (e.getSource() == printBtn) printResult();
    }

    private void showResult() {
        model.setRowCount(0);
        String username = (String)usernameC.getSelectedItem();
        if (username == null || username.isEmpty()) { 
            JOptionPane.showMessageDialog(this, "Select student username."); 
            return; 
        }
        String q = "SELECT sub.subject_name, m.total_marks, m.marks_obtained, m.exam_type " +
                   "FROM marks m JOIN student s ON m.student_id=s.student_id " +
                   "JOIN subject sub ON m.subject_id=sub.subject_id WHERE s.username=?";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            int totalAll = 0, obtainAll = 0;
            while (rs.next()) {
                int tot = rs.getInt("total_marks");
                int obt = rs.getInt("marks_obtained");
                double perc = tot == 0 ? 0.0 : (100.0 * obt / tot);
                Vector<String> r = new Vector<>();
                r.add(rs.getString("subject_name"));
                r.add(String.valueOf(tot));
                r.add(String.valueOf(obt));
                r.add(rs.getString("exam_type"));
                r.add(String.format("%.2f", perc));
                model.addRow(r);
                totalAll += tot; obtainAll += obt;
            }
            if (model.getRowCount() == 0) JOptionPane.showMessageDialog(this, "No results found for this student.");
            else {
                double overall = totalAll == 0 ? 0 : (100.0 * obtainAll / totalAll);
                JOptionPane.showMessageDialog(this, "Overall Percentage: " + String.format("%.2f", overall) + "%");
            }
        } catch(SQLException ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this, "DB error: "+ex.getMessage()); }
    }

    private void printResult() {
        if (model.getRowCount() == 0) { JOptionPane.showMessageDialog(this, "No data to print. Click Show first."); return; }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("result.txt"));
        int rv = chooser.showSaveDialog(this);
        if (rv != JFileChooser.APPROVE_OPTION) return;
        File f = chooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(f))) {
            pw.println("Result Export");
            pw.println("=================================");
            for (int i=0;i<model.getRowCount();i++){
                pw.println("Subject: " + model.getValueAt(i,0));
                pw.println("Total: " + model.getValueAt(i,1) + " Obtained: " + model.getValueAt(i,2) + " Exam: " + model.getValueAt(i,3) + " %: " + model.getValueAt(i,4));
                pw.println("---------------------------------");
            }
            JOptionPane.showMessageDialog(this, "Saved to " + f.getAbsolutePath());
        } catch (IOException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "File write error: "+ex.getMessage()); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ResultDetails rd = new ResultDetails("admin");
            rd.setVisible(true);
            rd.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        });
    }
}
