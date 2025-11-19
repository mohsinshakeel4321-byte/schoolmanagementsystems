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

public class FeeDetails extends JFrame implements ActionListener {
    private JComboBox<String> classC, sectionC, usernameC, statusC;
    private JTextField stuNameF, totalFeeF;
    private JButton addFeeBtn, viewFeeBtn, backBtn;
    private DefaultTableModel model;
    private JTable table;

    public FeeDetails(String mode) {
        setTitle("Fee Details");
        setSize(900,500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));
        getContentPane().setBackground(new Color(35,39,42)); // Dark background

        // ---------- Top Panels (Student Info + Fee Info) ----------
        JPanel infoPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createTitledBorder("Fee Entry"));

        classC = new JComboBox<>(new String[]{"Nursery","Prep","1","2","3","4","5","6","7","8","9","10","11","12"});
        sectionC = new JComboBox<>(new String[]{"A","B","C","D"});
        usernameC = new JComboBox<>();
        stuNameF = new JTextField(); stuNameF.setEditable(false);
        totalFeeF = new JTextField();
        statusC = new JComboBox<>(new String[]{"Due","Paid","Pending"});

        styleComboBox(classC); styleComboBox(sectionC); styleComboBox(usernameC); styleComboBox(statusC);
        styleTextField(stuNameF); styleTextField(totalFeeF);

        infoPanel.add(new JLabel("Class:")); infoPanel.add(classC);
        infoPanel.add(new JLabel("Section:")); infoPanel.add(sectionC);
        infoPanel.add(new JLabel("Username:")); infoPanel.add(usernameC);
        infoPanel.add(new JLabel("Name:")); infoPanel.add(stuNameF);

        JPanel feePanel = new JPanel(new GridLayout(1, 4, 10, 10));
        feePanel.setBackground(Color.WHITE);
        feePanel.setBorder(BorderFactory.createTitledBorder("Fee Details"));
        feePanel.add(new JLabel("Total Fee:")); feePanel.add(totalFeeF);
        feePanel.add(new JLabel("Status:")); feePanel.add(statusC);

        JPanel topPanel = new JPanel(new BorderLayout(5,5));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(infoPanel, BorderLayout.NORTH);
        topPanel.add(feePanel, BorderLayout.SOUTH);

        // ---------- Table ----------
        model = new DefaultTableModel(new String[]{"ID","Username","Name","Class","Section","Amount","Status"},0);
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

        // ---------- Buttons ----------
        addFeeBtn = new JButton("Add Fee"); styleButton(addFeeBtn, new Color(46,204,113));
        viewFeeBtn = new JButton("View Fees"); styleButton(viewFeeBtn, new Color(52,152,219));
        backBtn = new JButton("Back"); styleButton(backBtn, new Color(231,76,60));

        JPanel btns = new JPanel();
        btns.setBackground(new Color(44,47,51));
        btns.add(addFeeBtn); 
        btns.add(viewFeeBtn); 
        btns.add(backBtn);

        // ---------- Add panels ----------
        add(topPanel, BorderLayout.NORTH);
        add(jsp, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        // ---------- Listeners ----------
        addFeeBtn.addActionListener(this);
        viewFeeBtn.addActionListener(this);
        backBtn.addActionListener(e -> dispose());

        classC.addActionListener(e -> loadUsernames());
        sectionC.addActionListener(e -> loadUsernames());
        usernameC.addActionListener(e -> fillStudentName());

        loadUsernames(); // initial load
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

    private void loadUsernames() {
        usernameC.removeAllItems();
        String cls = (String)classC.getSelectedItem();
        String sec = (String)sectionC.getSelectedItem();
        try (Connection con = ConnectionClass.getConnection()) {
            String q = "SELECT username, name FROM student WHERE class_name=? AND section=?";
            PreparedStatement ps = con.prepareStatement(q);
            ps.setString(1, cls);
            ps.setString(2, sec);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) usernameC.addItem(rs.getString("username"));
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    private void fillStudentName() {
        String username = (String)usernameC.getSelectedItem();
        if(username == null) { stuNameF.setText(""); return; }
        try (Connection con = ConnectionClass.getConnection()) {
            String q = "SELECT name FROM student WHERE username=?";
            PreparedStatement ps = con.prepareStatement(q);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if(rs.next()) stuNameF.setText(rs.getString("name"));
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == addFeeBtn) addFee();
        else if(e.getSource() == viewFeeBtn) loadFees();
    }

    private void addFee() {
        String username = (String)usernameC.getSelectedItem();
        String cls = (String)classC.getSelectedItem();
        String sec = (String)sectionC.getSelectedItem();
        double amount = parseDoubleOrZero(totalFeeF.getText());
        String status = (String)statusC.getSelectedItem();

        if(username == null){ JOptionPane.showMessageDialog(this,"Select student username."); return; }

        try(Connection con = ConnectionClass.getConnection()) {
            String sq = "SELECT student_id FROM student WHERE username=?";
            PreparedStatement ps = con.prepareStatement(sq);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if(!rs.next()){ JOptionPane.showMessageDialog(this,"Student not found."); return; }
            int sid = rs.getInt("student_id");

            String ins = "INSERT INTO fee (student_id, amount, status, class_name, section) VALUES (?,?,?,?,?)";
            PreparedStatement pin = con.prepareStatement(ins);
            pin.setInt(1,sid);
            pin.setDouble(2,amount);
            pin.setString(3,status);
            pin.setString(4,cls);
            pin.setString(5,sec);
            pin.executeUpdate();
            JOptionPane.showMessageDialog(this,"Fee added.");
            loadFees();
        } catch(SQLException ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this,"DB error: "+ex.getMessage()); }
    }

    private void loadFees() {
        model.setRowCount(0);
        String q = "SELECT f.fee_id, s.username, s.name, f.class_name, f.section, f.amount, f.status " +
                   "FROM fee f JOIN student s ON f.student_id=s.student_id";
        try(Connection con = ConnectionClass.getConnection();
            PreparedStatement ps = con.prepareStatement(q);
            ResultSet rs = ps.executeQuery()) {
            while(rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(String.valueOf(rs.getInt("fee_id")));
                row.add(rs.getString("username"));
                row.add(rs.getString("name"));
                row.add(rs.getString("class_name"));
                row.add(rs.getString("section"));
                row.add(String.valueOf(rs.getDouble("amount")));
                row.add(rs.getString("status"));
                model.addRow(row);
            }
        } catch(SQLException ex){ ex.printStackTrace(); }
    }

    private double parseDoubleOrZero(String s){ try{return Double.parseDouble(s.trim());} catch(Exception ex){return 0;} }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FeeDetails fd = new FeeDetails("admin");
            fd.setVisible(true);
            fd.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        });
    }
}
