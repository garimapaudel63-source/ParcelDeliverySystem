package view;

import controller.AuthController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.ParcelRepository;

public class LoginFrame extends JFrame {
    private final AuthController authController;
    private final ParcelRepository repository;

    public LoginFrame(AuthController authController, ParcelRepository repository) {
        this.authController = authController;
        this.repository = repository;
        initUi();
    }

    private void initUi() {
        setTitle("Staff Dispatch Portal — Login");
        setSize(460, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BG_LIGHT);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UiTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER_GRAY),
            BorderFactory.createEmptyBorder(28, 32, 28, 32)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JLabel title = new JLabel("Staff Dispatch Portal", SwingConstants.CENTER);
        title.setFont(UiTheme.TITLE_FONT);
        title.setForeground(UiTheme.NAVY);
        gbc.gridy = 0;
        card.add(title, gbc);

        JLabel hint = new JLabel("Demo: dispatch.hub@parcel.np / admin123", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        gbc.gridy = 1;
        card.add(hint, gbc);

        gbc.gridy = 2;
        card.add(new JLabel("Staff ID / Email"), gbc);

        JTextField emailField = new JTextField("dispatch.hub@parcel.np");
        emailField.setPreferredSize(new Dimension(280, 34));
        gbc.gridy = 3;
        card.add(emailField, gbc);

        gbc.gridy = 4;
        card.add(new JLabel("Password"), gbc);

        JPasswordField passwordField = new JPasswordField("admin123");
        passwordField.setPreferredSize(new Dimension(280, 34));
        gbc.gridy = 5;
        card.add(passwordField, gbc);

        JButton loginBtn = new JButton("Sign In");
        loginBtn.setBackground(UiTheme.ACCENT_ORANGE);
        loginBtn.setForeground(Color.BLACK);
        loginBtn.setFocusPainted(false);
        loginBtn.setPreferredSize(new Dimension(280, 38));
        gbc.gridy = 6;
        gbc.insets = new Insets(14, 0, 6, 0);
        card.add(loginBtn, gbc);

        JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setForeground(UiTheme.DANGER_RED);
        gbc.gridy = 7;
        gbc.insets = new Insets(4, 0, 0, 0);
        card.add(statusLabel, gbc);

        loginBtn.addActionListener(e -> {
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());
            if (authController.authenticate(email, password)) {
                ParcelFrame mainFrame = new ParcelFrame(repository, email.trim());
                mainFrame.setVisible(true);
                dispose();
            } else {
                statusLabel.setText("Invalid staff credentials. Try dispatch.hub@parcel.np");
            }
        });

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UiTheme.BG_LIGHT);
        wrapper.add(card);
        add(wrapper, BorderLayout.CENTER);
    }
}
