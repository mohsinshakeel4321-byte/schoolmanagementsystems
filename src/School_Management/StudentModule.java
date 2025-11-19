package School_Management;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class StudentModule extends JFrame implements ActionListener {

    private JTextField nameF, usernameF, emailF, fatherF, phoneF, cityF, ageF, rollF, dobF;
    private JPasswordField passF;
    private JComboBox<String> classF, sectionF, genderF, bloodF;
    private JButton addBtn, updateBtn, viewBtn, deleteBtn, clearBtn, backBtn;
    private JTable table;
    private DefaultTableModel model;

    public StudentModule() {
        setTitle("Student Module - Admin");
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // --- Theme colors (Light Modern Theme) ---
        Color bg = Color.WHITE;
        Color panelBg = new Color(245, 250, 255);
        Color accent = new Color(64, 154, 255);       // bright sky blue
        Color buttonColor = new Color(24, 144, 255);  // button blue
        Color dangerColor = new Color(235, 87, 87);   // red
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 13);

        getContentPane().setBackground(bg);
        setLayout(new BorderLayout(12, 12));

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(bg);
        header.setBorder(new EmptyBorder(12, 18, 0, 18));
        JLabel title = new JLabel("Student Module", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(accent);
        header.add(title, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // --- Left form panel ---
        JPanel leftWrap = new JPanel(new BorderLayout());
        leftWrap.setBackground(bg);
        leftWrap.setBorder(new EmptyBorder(0, 18, 18, 0));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(panelBg);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                new EmptyBorder(16, 16, 16, 16)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTHWEST;

        // Fields
        nameF = new JTextField();
        fatherF = new JTextField();
        usernameF = new JTextField();
        passF = new JPasswordField();
        emailF = new JTextField();
        phoneF = new JTextField();
        classF = new JComboBox<>(new String[]{"Nursery","Prep","1","2","3","4","5","6","7","8","9","10","11","12"});
        sectionF = new JComboBox<>(new String[]{"A","B"});
        genderF = new JComboBox<>(new String[]{"Male","Female","Other"});
        bloodF = new JComboBox<>(new String[]{"A+","A-","B+","B-","AB+","AB-","O+","O-"});
        cityF = new JTextField();
        ageF = new JTextField();
        rollF = new JTextField();
        dobF = new JTextField();

        // Helper to add label+field
        int row = 0;
        gc.weightx = 0.3;
        addFormRow(formCard, gc, row++, "Name:", nameF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Father Name:", fatherF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Username:", usernameF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Password:", passF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Email:", emailF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Phone:", phoneF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Class:", classF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Section:", sectionF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Gender:", genderF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Blood Group:", bloodF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "City:", cityF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Age:", ageF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "Roll No:", rollF, labelFont, fieldFont);
        addFormRow(formCard, gc, row++, "DOB (yyyy-MM-dd):", dobF, labelFont, fieldFont);

        // Buttons (under form)
        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        formButtons.setBackground(panelBg);

        addBtn = new JButton("Add");
        updateBtn = new JButton("Update");
        viewBtn = new JButton("Refresh");
        deleteBtn = new JButton("Delete");
        clearBtn = new JButton("Clear");
        backBtn = new JButton("Back");

        styleButton(addBtn, buttonColor);
        styleButton(updateBtn, accent.darker());
        styleButton(viewBtn, new Color(90, 200, 250));
        styleButton(deleteBtn, dangerColor);
        styleButton(clearBtn, new Color(120, 120, 120));
        styleButton(backBtn, new Color(120,120,120));

        formButtons.add(addBtn);
        formButtons.add(updateBtn);
        formButtons.add(viewBtn);
        formButtons.add(deleteBtn);
        formButtons.add(clearBtn);
        formButtons.add(backBtn);

        leftWrap.add(formCard, BorderLayout.CENTER);
        leftWrap.add(formButtons, BorderLayout.SOUTH);

        // --- Right table panel ---
        JPanel rightWrap = new JPanel(new BorderLayout(8,8));
        rightWrap.setBackground(bg);
        rightWrap.setBorder(new EmptyBorder(0, 0, 18, 18));

        model = new DefaultTableModel(new String[]{
                "ID","Name","Username","Password","Email","Father","Phone","Class","Section",
                "Gender","Blood","City","Age","Roll","DOB"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(fieldFont);
        table.setFillsViewportHeight(true);

        // Header style
        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 14));
        th.setBackground(accent);
        th.setForeground(Color.WHITE);

        // Center align all columns
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(230,230,230)));
        rightWrap.add(scroll, BorderLayout.CENTER);

        // Add left and right to main content
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftWrap, rightWrap);
        split.setDividerLocation(420);
        split.setResizeWeight(0);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        // --- Action listeners ---
        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        clearBtn.addActionListener(e -> clearForm());
        backBtn.addActionListener(e -> dispose());

        // Double click row to load into form for editing
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    loadSelectedRowToForm();
                }
            }
        });

        // load table initially
        loadStudents();
    }

    // --- UI helpers ---
    private void addFormRow(JPanel container, GridBagConstraints gc, int row,
                            String labelText, JComponent field,
                            Font labelFont, Font fieldFont) {
        gc.gridy = row;
        gc.gridx = 0;
        gc.weightx = 0.32;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(labelFont);
        lbl.setForeground(new Color(50, 50, 50));
        container.add(lbl, gc);

        gc.gridx = 1;
        gc.weightx = 0.68;
        field.setFont(fieldFont);
        if (field instanceof JComboBox) ((JComboBox<?>) field).setBackground(Color.WHITE);
        container.add(field, gc);
    }

    private void styleButton(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(100, 34));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(bg.darker()); }
            public void mouseExited(MouseEvent e) { b.setBackground(bg); }
        });
    }

    // --- Action handling ---
    @Override
    public void actionPerformed(ActionEvent e) {
        Object s = e.getSource();
        try {
            if (s == addBtn) addStudent();
            else if (s == viewBtn) loadStudents();
            else if (s == updateBtn) updateStudent();
            else if (s == deleteBtn) deleteStudent();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // ------------------ DATABASE METHODS ------------------

    private void addStudent() {
        String name = nameF.getText().trim();
        String username = usernameF.getText().trim();
        String password = new String(passF.getPassword()).trim();
        String email = emailF.getText().trim();
        String father = fatherF.getText().trim();
        String phone = phoneF.getText().trim();
        String cls = (String) classF.getSelectedItem();
        String sec = (String) sectionF.getSelectedItem();
        String gender = (String) genderF.getSelectedItem();
        String blood = (String) bloodF.getSelectedItem();
        String city = cityF.getText().trim();
        int age = parseIntOrZero(ageF.getText().trim());
        String roll = rollF.getText().trim();
        String dob = dobF.getText().trim();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, Username and Password are required.");
            return;
        }

        String checkQ = "SELECT student_id FROM student WHERE username=?";
        String insertQ = "INSERT INTO student (name, username, password, email, father_name, phone_no, class_name, section, gender, blood_group, city, age, roll_no, dob) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement psCheck = con.prepareStatement(checkQ)) {

            psCheck.setString(1, username);
            ResultSet rs = psCheck.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Username already exists.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(insertQ, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setString(2, username);
                ps.setString(3, password);
                ps.setString(4, email);
                ps.setString(5, father);
                ps.setString(6, phone);
                ps.setString(7, cls);
                ps.setString(8, sec);
                ps.setString(9, gender);
                ps.setString(10, blood);
                ps.setString(11, city);
                ps.setInt(12, age);
                ps.setString(13, roll);
                ps.setString(14, dob);

                int aff = ps.executeUpdate();
                if (aff == 1) {
                    // create login record in student_login (if exists)
                    ResultSet keys = ps.getGeneratedKeys();
                    if (keys.next()) {
                        int sid = keys.getInt(1);
                        try (PreparedStatement sl = con.prepareStatement("INSERT INTO student_login(student_id, username, password) VALUES(?,?,?)")) {
                            sl.setInt(1, sid);
                            sl.setString(2, username);
                            sl.setString(3, password);
                            sl.executeUpdate();
                        } catch (SQLException ex) {
                            // ignore if table not present, but print stack for debugging
                            System.err.println("student_login insert error: " + ex.getMessage());
                        }
                    }

                    JOptionPane.showMessageDialog(this, "Student added successfully.");
                    clearForm();
                    loadStudents();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add student.");
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void loadStudents() {
        model.setRowCount(0);
        String q = "SELECT * FROM student";
        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(q);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Vector<String> row = new Vector<>();
                row.add(String.valueOf(rs.getInt("student_id")));
                row.add(rs.getString("name"));
                row.add(rs.getString("username"));
                row.add("*****"); // mask the password in table
                row.add(rs.getString("email"));
                row.add(rs.getString("father_name"));
                row.add(rs.getString("phone_no"));
                row.add(rs.getString("class_name"));
                row.add(rs.getString("section"));
                row.add(rs.getString("gender"));
                row.add(rs.getString("blood_group"));
                row.add(rs.getString("city"));
                row.add(String.valueOf(rs.getInt("age")));
                row.add(rs.getString("roll_no"));
                row.add(rs.getString("dob"));
                model.addRow(row);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void updateStudent() {
        int sel = table.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select a student from the table (double-click row or select then click Update).");
            return;
        }

        int sid = Integer.parseInt((String) model.getValueAt(sel, 0));

        String name = nameF.getText().trim();
        String username = usernameF.getText().trim();
        String password = new String(passF.getPassword()).trim();
        String email = emailF.getText().trim();
        String father = fatherF.getText().trim();
        String phone = phoneF.getText().trim();
        String cls = (String) classF.getSelectedItem();
        String sec = (String) sectionF.getSelectedItem();
        String gender = (String) genderF.getSelectedItem();
        String blood = (String) bloodF.getSelectedItem();
        String city = cityF.getText().trim();
        int age = parseIntOrZero(ageF.getText().trim());
        String roll = rollF.getText().trim();
        String dob = dobF.getText().trim();

        String upd = "UPDATE student SET name=?, username=?, password=?, email=?, father_name=?, phone_no=?, class_name=?, section=?, gender=?, blood_group=?, city=?, age=?, roll_no=?, dob=? WHERE student_id=?";

        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement(upd)) {

            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, email);
            ps.setString(5, father);
            ps.setString(6, phone);
            ps.setString(7, cls);
            ps.setString(8, sec);
            ps.setString(9, gender);
            ps.setString(10, blood);
            ps.setString(11, city);
            ps.setInt(12, age);
            ps.setString(13, roll);
            ps.setString(14, dob);
            ps.setInt(15, sid);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                // also update student_login if present
                try (PreparedStatement slu = con.prepareStatement("UPDATE student_login SET username=?, password=? WHERE student_id=?")) {
                    slu.setString(1, username);
                    slu.setString(2, password);
                    slu.setInt(3, sid);
                    slu.executeUpdate();
                } catch (SQLException ex) {
                    // ignore if table missing
                }

                JOptionPane.showMessageDialog(this, "Student updated successfully.");
                loadStudents();
            } else {
                JOptionPane.showMessageDialog(this, "No changes saved.");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void deleteStudent() {
        int sel = table.getSelectedRow();
        if (sel == -1) {
            JOptionPane.showMessageDialog(this, "Select the student row you want to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete selected student?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int sid = Integer.parseInt((String) model.getValueAt(sel, 0));
        String uname = (String) model.getValueAt(sel, 2);

        String del1 = "DELETE FROM student WHERE student_id=?";
        String del2 = "DELETE FROM student_login WHERE username=?";

        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement p1 = con.prepareStatement(del1);
             PreparedStatement p2 = con.prepareStatement(del2)) {

            p1.setInt(1, sid);
            int r = p1.executeUpdate();

            // remove login entry if exists
            p2.setString(1, uname);
            p2.executeUpdate();

            if (r > 0) {
                JOptionPane.showMessageDialog(this, "Student deleted.");
                loadStudents();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Delete failed.");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void loadSelectedRowToForm() {
        int sel = table.getSelectedRow();
        if (sel == -1) return;
        String sid = (String) model.getValueAt(sel, 0);

        try (Connection con = ConnectionClass.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM student WHERE student_id=?")) {
            ps.setInt(1, Integer.parseInt(sid));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nameF.setText(rs.getString("name"));
                usernameF.setText(rs.getString("username"));
                passF.setText(rs.getString("password"));
                emailF.setText(rs.getString("email"));
                fatherF.setText(rs.getString("father_name"));
                phoneF.setText(rs.getString("phone_no"));
                classF.setSelectedItem(rs.getString("class_name"));
                sectionF.setSelectedItem(rs.getString("section"));
                genderF.setSelectedItem(rs.getString("gender"));
                bloodF.setSelectedItem(rs.getString("blood_group"));
                cityF.setText(rs.getString("city"));
                ageF.setText(String.valueOf(rs.getInt("age")));
                rollF.setText(rs.getString("roll_no"));
                dobF.setText(rs.getString("dob"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    // ------------------ Utilities ------------------

    private int parseIntOrZero(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception ex) { return 0; }
    }

    private void clearForm() {
        nameF.setText("");
        fatherF.setText("");
        usernameF.setText("");
        passF.setText("");
        emailF.setText("");
        phoneF.setText("");
        classF.setSelectedIndex(0);
        sectionF.setSelectedIndex(0);
        genderF.setSelectedIndex(0);
        bloodF.setSelectedIndex(0);
        cityF.setText("");
        ageF.setText("");
        rollF.setText("");
        dobF.setText("");
    }

    // ------------------ main ------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentModule sm = new StudentModule();
            sm.setVisible(true);
        });
    }
}
