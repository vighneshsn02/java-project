package com.musicapp.ui;

import com.musicapp.model.UserDatasheet;
import com.musicapp.service.EmailJsService;
import com.musicapp.service.PlaylistManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;

/**
 * Minimalist Login screen with EmailJS confirmation email support.
 */
public class LoginFrame extends JFrame {
    private static final Color BG = new Color(248, 249, 250);
    private static final Color SURFACE = Color.WHITE;
    private static final Color BORDER = new Color(229, 231, 235);
    private static final Color TEXT_PRIMARY = new Color(17, 24, 39);
    private static final Color TEXT_SECONDARY = new Color(107, 114, 128);
    private static final Color ACCENT = new Color(79, 70, 229);
    private static final Color SUCCESS = new Color(22, 163, 74);
    private static final Color WARNING = new Color(180, 83, 9);

    private static final Font FONT_BRAND = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 11);
    private static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);

    private final PlaylistManager manager;
    private final EmailJsService emailService;

    private JTextField nameField;
    private JTextField emailField;
    private JComboBox<String> tierCombo;
    private JLabel statusLabel;
    private JButton signInBtn;

    public LoginFrame(PlaylistManager manager) {
        this.manager = manager;
        this.emailService = new EmailJsService();

        setTitle("echo. — Sign In");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 560));
        setSize(560, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new GridBagLayout());

        add(buildLoginCard());
        prefillFromDatasheet();
    }

    private JPanel buildLoginCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SURFACE);
        card.setPreferredSize(new Dimension(420, 470));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(28, 30, 24, 30)
        ));

        JLabel brand = new JLabel("echo.");
        brand.setFont(FONT_BRAND);
        brand.setForeground(ACCENT);
        brand.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to your minimalist playlist history");
        subtitle.setFont(FONT_SUBTITLE);
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        card.add(brand);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(22));

        nameField = createField();
        emailField = createField();
        tierCombo = new JComboBox<>(new String[]{"Free", "Student", "Premium"});
        tierCombo.setFont(FONT_BODY);
        tierCombo.setBackground(SURFACE);
        tierCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tierCombo.setAlignmentX(LEFT_ALIGNMENT);

        addLabeledField(card, "FULL NAME", nameField);
        card.add(Box.createVerticalStrut(12));
        addLabeledField(card, "EMAIL ADDRESS", emailField);
        card.add(Box.createVerticalStrut(12));
        addLabeledField(card, "SUBSCRIPTION TIER", tierCombo);
        card.add(Box.createVerticalStrut(20));

        signInBtn = createPrimaryButton("Sign In");
        signInBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        signInBtn.setAlignmentX(LEFT_ALIGNMENT);
        signInBtn.addActionListener(e -> handleSignIn());

        card.add(signInBtn);
        card.add(Box.createVerticalStrut(12));

        JPanel footerRow = new JPanel(new BorderLayout());
        footerRow.setOpaque(false);
        footerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        footerRow.setAlignmentX(LEFT_ALIGNMENT);

        JButton emailJsBtn = createGhostButton("EmailJS Settings");
        emailJsBtn.addActionListener(e -> openEmailJsSettings());

        JButton skipBtn = createGhostButton("Continue to Player →");
        skipBtn.addActionListener(e -> enterPlayer());

        footerRow.add(emailJsBtn, BorderLayout.WEST);
        footerRow.add(skipBtn, BorderLayout.EAST);
        card.add(footerRow);

        card.add(Box.createVerticalStrut(10));
        statusLabel = new JLabel();
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(TEXT_SECONDARY);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        setStatusText(emailService.isConfigured()
                ? "EmailJS ready. Enter your details to receive a confirmation email."
                : "Tip: Configure EmailJS Settings to send live confirmation emails.", TEXT_SECONDARY);
        card.add(statusLabel);

        return card;
    }

    private void addLabeledField(JPanel parent, String title, java.awt.Component field) {
        JLabel label = new JLabel(title);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_SECONDARY);
        label.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(label);
        parent.add(Box.createVerticalStrut(4));
        parent.add(field);
    }

    private void prefillFromDatasheet() {
        UserDatasheet ds = manager.getUserDatasheet();
        nameField.setText(ds.getFullName());
        emailField.setText(ds.getEmail());
        tierCombo.setSelectedItem(ds.getSubscriptionTier());
    }

    private void syncDatasheetFromInputs() {
        UserDatasheet ds = manager.getUserDatasheet();
        ds.setFullName(nameField.getText().trim());
        ds.setEmail(emailField.getText().trim());
        ds.setSubscriptionTier((String) tierCombo.getSelectedItem());
        try {
            manager.saveDatasheet();
        } catch (IOException ignored) {
            // Non-fatal
        }
    }

    private void handleSignIn() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        if (name.isEmpty() || !email.contains("@")) {
            setStatusText("Please enter a valid name and email address.", WARNING);
            return;
        }
        syncDatasheetFromInputs();

        if (!emailService.isConfigured()) {
            enterPlayer();
            return;
        }

        signInBtn.setEnabled(false);
        setStatusText("Signing in and sending email via EmailJS...", TEXT_SECONDARY);

        UserDatasheet user = manager.getUserDatasheet();
        Thread worker = new Thread(() -> {
            EmailJsService.SendResult result = emailService.sendLoginEmail(user);
            SwingUtilities.invokeLater(() -> {
                signInBtn.setEnabled(true);
                if (result.isSuccess()) {
                    enterPlayer();
                } else {
                    setStatusText(result.getMessage(), WARNING);
                }
            });
        }, "emailjs-sender");
        worker.setDaemon(true);
        worker.start();
    }

    private void enterPlayer() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        if (!name.isEmpty() && !email.isEmpty()) {
            syncDatasheetFromInputs();
        }
        MinimalistPlayerFrame playerFrame = new MinimalistPlayerFrame(manager);
        playerFrame.setVisible(true);
        dispose();
    }

    private void openEmailJsSettings() {
        JDialog dialog = new JDialog(this, "EmailJS Configuration", true);
        dialog.setSize(430, 320);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(SURFACE);
        dialog.setLayout(new BorderLayout(0, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(SURFACE);
        form.setBorder(new EmptyBorder(16, 18, 8, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField serviceField = createField();
        serviceField.setText(emailService.getServiceId());
        JTextField templateField = createField();
        templateField.setText(emailService.getTemplateId());
        JTextField publicField = createField();
        publicField.setText(emailService.getPublicKey());
        JTextField privateField = createField();
        privateField.setText(emailService.getPrivateKey());

        addDialogRow(form, gbc, 0, "Service ID", serviceField);
        addDialogRow(form, gbc, 1, "Template ID", templateField);
        addDialogRow(form, gbc, 2, "Public Key", publicField);
        addDialogRow(form, gbc, 3, "Private Key (opt)", privateField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        actions.setBackground(SURFACE);
        actions.setBorder(new EmptyBorder(0, 18, 10, 18));
        JButton cancelBtn = createGhostButton("Cancel");
        JButton saveBtn = createPrimaryButton("Save Settings");

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            try {
                emailService.saveConfig(
                        serviceField.getText(),
                        templateField.getText(),
                        publicField.getText(),
                        privateField.getText()
                );
                setStatusText("EmailJS settings saved to " + emailService.getConfigPath(), SUCCESS);
                dialog.dispose();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(dialog, "Failed to save EmailJS settings: " + ex.getMessage());
            }
        });

        actions.add(cancelBtn);
        actions.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void setStatusText(String text, Color color) {
        statusLabel.setForeground(color);
        String escaped = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        statusLabel.setText("<html><div style='width:350px;'>" + escaped + "</div></html>");
    }

    private void addDialogRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextField field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.34;
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_SECONDARY);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.66;
        panel.add(field, gbc);
    }

    private JTextField createField() {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(SURFACE);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 10, 7, 10)
        ));
        return field;
    }

    private JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY);
        btn.setForeground(Color.WHITE);
        btn.setBackground(ACCENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 14, 9, 14));
        return btn;
    }

    private JButton createGhostButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_SMALL);
        btn.setForeground(TEXT_SECONDARY);
        btn.setBackground(SURFACE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(4, 6, 4, 6));
        return btn;
    }
}
