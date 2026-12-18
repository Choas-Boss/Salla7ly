package com.salla7ly.gui.ui;

import com.salla7ly.gui.api.*;
import com.salla7ly.gui.model.LoginResponse;
import com.salla7ly.gui.util.Validators;
import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private final JTextField emailField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JButton loginBtn = new JButton("تسجيل الدخول");
    private final JButton registerBtn = new JButton("إنشاء حساب");
    private final JLabel errorLabel = new JLabel(" ");

    public LoginPanel(MainFrame frame, ApiClient api) {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL;

        errorLabel.setForeground(Color.RED);

        c.gridy = 0; add(new JLabel("البريد الإلكتروني"), c);
        c.gridy = 1; add(emailField, c);
        c.gridy = 2; add(new JLabel("كلمة المرور"), c);
        c.gridy = 3; add(passwordField, c);
        c.gridy = 4; add(errorLabel, c);
        c.gridy = 5; add(loginBtn, c);
        c.gridy = 6; add(registerBtn, c);

        registerBtn.addActionListener(e -> frame.showScreen("register"));

        loginBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String pw = new String(passwordField.getPassword());

            if (!Validators.isValidEmail(email)) { errorLabel.setText("البريد غير صحيح"); return; }
            if (!Validators.isValidPassword(pw)) { errorLabel.setText("كلمة المرور 6 أحرف على الأقل"); return; }

            errorLabel.setText(" ");
            loginBtn.setEnabled(false);
            loginBtn.setText("جاري التحميل...");

            // SwingWorker: 
            new SwingWorker<LoginResponse, Void>() {
                @Override
                protected LoginResponse doInBackground() throws Exception {
                    return api.login(email, pw);
                }
                @Override
                protected void done() {
                    loginBtn.setEnabled(true);
                    loginBtn.setText("تسجيل الدخول");
                    try {
                        LoginResponse res = get();
                        TokenStore.set(res.getToken());
                        frame.showScreen("dashboard");
                    } catch (Exception ex) {
                        errorLabel.setText(ex.getCause() != null
                            ? ex.getCause().getMessage() : ex.getMessage());
                    }
                }
            }.execute();
        });
    }
}