/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package School_Management;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class SubjectDetails extends JFrame implements ActionListener {
    private JTextField codeF, nameF;
    private JButton addBtn, viewBtn, backBtn;
    private JTable table; 
    private DefaultTableModel model;

    public SubjectDetails() {
        setTitle("Subject Details");
        setSize(800,550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ✅ COLORS
        Color bg = new Color(35, 39, 42);
        Color panel = new Color(44, 47, 51);
        Color accent = new Color(52, 152, 219);
        Color btnColor = new Color(46, 204, 113);
        Color tableHeader = new Color(41, 128, 185);

        getContentPane().setBackground(bg);

        // ✅ Header Panel
        JPanel header = new JPanel();
        header.setBackground(panel);
        JLabel title = new JLabel("Subject Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title);

        // ✅ Input Panel
        JPanel top = new JPanel(new GridLayout(2,2,8,8));
        top.setBackground(panel);
        top.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        JLabel lbl1 = new JLabel("Subject Code:");
        JLabel lbl2 = new JLabel("Subject Name:");
        lbl1.setForeground(Color.WHITE);
        lbl2.setForeground(Color.WHITE);
        lbl1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl2.setFont(new Font("Segoe UI", Font.BOLD, 14));

        codeF = new JTextField();
        nameF = new JTextField();
        codeF.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nameF.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        top.add(lbl1); top.add(codeF);
        top.add(lbl2); top.add(nameF);

        // ✅ Buttons
        addBtn = styledButton("Add Subject", btnColor);
        viewBtn = styledButton("View Subjects", accent);
        backBtn = styledButton("Back", new Color(231, 76, 60));

        JPanel btns = new JPanel();
        btns.setBackground(bg);
        btns.add(addBtn); btns.add(viewBtn); btns.add(backBtn);

        // ✅ Table
        model = new DefaultTableModel(new String[] {"ID","Code","Name"},0);
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.setBackground(Color.WHITE);

        // ✅ Table Header Styling
        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 15));
        th.setBackground(tableHeader);
        th.setForeground(Color.WHITE);

        // ✅ Center table text
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for(int i=0;i<3;i++) table.getColumnModel().getColumn(i).setCellRenderer(center);

        JScrollPane jsp = new JScrollPane(table);

        add(header, BorderLayout.NORTH);
        add(top, BorderLayout.WEST);
        add(jsp, BorderLayout.CENTER);
        add(btns, BorderLayout.SOUTH);

        addBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        backBtn.addActionListener(e -> this.dispose());
    }

    private JButton styledButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        b.setPreferredSize(new Dimension(140,35));

        // ✅ Hover Effect
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { b.setBackground(color.darker()); }
            public void mouseExited(java.awt.event.MouseEvent evt) { b.setBackground(color); }
        });

        return b;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) addSubject();
        if (e.getSource() == viewBtn) loadSubjects();
    }

    private void addSubject() {
        String code = codeF.getText().trim();
        String name = nameF.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Subject name required");
            return;
        }
        String sql = "INSERT INTO subject (subject_code, subject_name) VALUES (?,?)";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, name);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Subject added.");
            loadSubjects();
        } catch(SQLException ex){ 
            JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage());
        }
    }

    private void loadSubjects() {
        model.setRowCount(0);
        String q = "SELECT * FROM subject";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vector<String> r = new Vector<>();
                r.add(String.valueOf(rs.getInt("subject_id")));
                r.add(rs.getString("subject_code"));
                r.add(rs.getString("subject_name"));
                model.addRow(r);
            }
        } catch(SQLException ex){ 
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SubjectDetails().setVisible(true));
    }
}
