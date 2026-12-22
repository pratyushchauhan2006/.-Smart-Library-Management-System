package com.smartlibrary.gui;

import com.smartlibrary.exception.LibraryException;
import com.smartlibrary.model.Admin;
import com.smartlibrary.model.Student;
import com.smartlibrary.model.User;
import com.smartlibrary.service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

/**
 * Login page GUI with role selection (Admin / Student) and demo credentials.
 */
public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService();

    private JRadioButton adminRadio;
    private JRadioButton studentRadio;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        setTitle("Smart Library Management System - Login");
        setSize(900, 560);
        setMinimumSize(new Dimension(820, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(createBrandPanel());
        root.add(createLoginFormPanel());
        setContentPane(root);
    }

    private JPanel createBrandPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.NAVY_DARK);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(44, 38, 38, 38));

        JLabel badge = new JLabel("COLLEGE OOP PROJECT");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(new Color(147, 197, 253));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("<html>Smart Library<br>Management System</html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Theme.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("<html>A clean desktop library system built with Java Swing, JDBC, and SQLite.</html>");
        desc.setFont(Theme.FONT_BODY);
        desc.setForeground(new Color(203, 213, 225));
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel demoBox = new JPanel();
        demoBox.setBackground(Theme.NAVY_PRIMARY);
        demoBox.setLayout(new BoxLayout(demoBox, BoxLayout.Y_AXIS));
        demoBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(59, 130, 246), 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        demoBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));

        JLabel demoTitle = new JLabel("Demo Login Credentials");
        demoTitle.setFont(Theme.FONT_BODY_BOLD);
        demoTitle.setForeground(Theme.WHITE);

        JLabel adminCred = new JLabel("Admin:  admin / admin123");
        adminCred.setFont(Theme.FONT_SMALL);
        adminCred.setForeground(new Color(226, 232, 240));

        JLabel studentCred = new JLabel("Student:  student / student123");
        studentCred.setFont(Theme.FONT_SMALL);
        studentCred.setForeground(new Color(226, 232, 240));

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        quickBtns.setOpaque(false);
        quickBtns.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton fillAdminBtn = Theme.createSecondaryButton("Fill Admin");
        fillAdminBtn.setFont(Theme.FONT_SMALL);
        fillAdminBtn.addActionListener(e -> {
            adminRadio.setSelected(true);
            usernameField.setText("admin");
            passwordField.setText("admin123");
        });

        JButton fillStudentBtn = Theme.createSecondaryButton("Fill Student");
        fillStudentBtn.setFont(Theme.FONT_SMALL);
        fillStudentBtn.addActionListener(e -> {
            studentRadio.setSelected(true);
            usernameField.setText("student");
            passwordField.setText("student123");
        });

        quickBtns.add(fillAdminBtn);
        quickBtns.add(fillStudentBtn);

        demoBox.add(demoTitle);
        demoBox.add(Box.createVerticalStrut(8));
        demoBox.add(adminCred);
        demoBox.add(Box.createVerticalStrut(4));
        demoBox.add(studentCred);
        demoBox.add(Box.createVerticalStrut(12));
        demoBox.add(quickBtns);

        panel.add(badge);
        panel.add(Box.createVerticalStrut(12));
        panel.add(title);
        panel.add(Box.createVerticalStrut(14));
        panel.add(desc);
        panel.add(Box.createVerticalGlue());
        panel.add(demoBox);

        return panel;
    }

    private JPanel createLoginFormPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(Theme.WHITE);
        wrapper.setBorder(BorderFactory.createEmptyBorder(40, 44, 40, 44));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);

        JLabel heading = new JLabel("Sign In");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(Theme.NAVY_DARK);
        gbc.gridy = 0;
        wrapper.add(heading, gbc);

        JLabel sub = new JLabel("Select your role and enter your credentials");
        sub.setFont(Theme.FONT_BODY);
        sub.setForeground(Theme.TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        wrapper.add(sub, gbc);

        // Role selector
        JLabel roleLabel = new JLabel("Login As");
        roleLabel.setFont(Theme.FONT_BODY_BOLD);
        roleLabel.setForeground(Theme.TEXT_DARK);
        gbc.gridy = 2;
        gbc.insets = new Insets(6, 0, 4, 0);
        wrapper.add(roleLabel, gbc);

        adminRadio = new JRadioButton("Admin", true);
        studentRadio = new JRadioButton("Student");
        adminRadio.setFont(Theme.FONT_BODY);
        studentRadio.setFont(Theme.FONT_BODY);
        adminRadio.setBackground(Theme.WHITE);
        studentRadio.setBackground(Theme.WHITE);
        adminRadio.setForeground(Theme.TEXT_DARK);
        studentRadio.setForeground(Theme.TEXT_DARK);

        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(adminRadio);
        roleGroup.add(studentRadio);

        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        rolePanel.setBackground(Theme.WHITE);
        rolePanel.add(adminRadio);
        rolePanel.add(studentRadio);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 10, 0);
        wrapper.add(rolePanel, gbc);

        // Username
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(Theme.FONT_BODY_BOLD);
        userLabel.setForeground(Theme.TEXT_DARK);
        gbc.gridy = 4;
        gbc.insets = new Insets(6, 0, 4, 0);
        wrapper.add(userLabel, gbc);

        usernameField = Theme.createTextField();
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        wrapper.add(usernameField, gbc);

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(Theme.FONT_BODY_BOLD);
        passLabel.setForeground(Theme.TEXT_DARK);
        gbc.gridy = 6;
        gbc.insets = new Insets(6, 0, 4, 0);
        wrapper.add(passLabel, gbc);

        passwordField = Theme.createPasswordField();
        passwordField.addActionListener(e -> performLogin());
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 20, 0);
        wrapper.add(passwordField, gbc);

        JButton loginBtn = Theme.createPrimaryButton("Login to Dashboard");
        loginBtn.setPreferredSize(new Dimension(200, 42));
        loginBtn.addActionListener(e -> performLogin());
        gbc.gridy = 8;
        gbc.insets = new Insets(6, 0, 0, 0);
        wrapper.add(loginBtn, gbc);

        getRootPane().setDefaultButton(loginBtn);
        return wrapper;
    }

    private void performLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        String role = adminRadio.isSelected() ? "ADMIN" : "STUDENT";

        try {
            User user = authService.login(username, password, role);
            dispose();
            if (user instanceof Admin) {
                new AdminDashboardFrame((Admin) user).setVisible(true);
            } else if (user instanceof Student) {
                new StudentDashboardFrame((Student) user).setVisible(true);
            }
        } catch (LibraryException ex) {
            Theme.showError(this, ex.getMessage());
        }
    }
}
