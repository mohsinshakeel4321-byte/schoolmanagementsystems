/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package School_Management;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LogoutWindow extends JFrame implements ActionListener {

    JButton logoutBtn, cancelBtn;

    public LogoutWindow() {
        setTitle("Logout");
        setSize(300, 150);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(52, 73, 94)); // Dark blue background

        JLabel lbl = new JLabel("Do you want to logout?");
        lbl.setBounds(50, 20, 200, 30);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        add(lbl);

        logoutBtn = new JButton("Yes");
        logoutBtn.setBounds(50, 70, 80, 30);
        logoutBtn.setBackground(new Color(231, 76, 60)); // Red button
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutBtn.addActionListener(this);
        add(logoutBtn);

        cancelBtn = new JButton("No");
        cancelBtn.setBounds(150, 70, 80, 30);
        cancelBtn.setBackground(new Color(46, 204, 113)); // Green button
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelBtn.addActionListener(this);
        add(cancelBtn);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if(ae.getSource() == logoutBtn) {
            JOptionPane.showMessageDialog(this, "You have been logged out.");
            System.exit(0); // close entire application
        } else if(ae.getSource() == cancelBtn) {
            this.dispose(); // close only this window
        }
    }

    public static void main(String[] args) {
        new LogoutWindow();
    }
}
