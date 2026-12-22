// ui/RegisterPanel.java
package com.salla7ly.gui.ui;

import com.salla7ly.gui.api.ApiClient;
import com.salla7ly.gui.model.RegisterRequest;
import com.salla7ly.gui.util.*;
import javax.swing.*;
import java.awt.*;

public class RegisterPanel extends JPanel {
    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JPasswordField passField = new JPasswordField(20);
    private final JPasswordField confirmField = new JPasswordField(20);
    private final JLabel msgLabel = new JLabel(" ");
    private final JButton submitBtn = new JButton("إنشاء الحساب");
    private final JButton backBtn = new JButton("رجوع لتسجيل الدخول");

    public RegisterPanel(MainFrame frame, ApiClient api) {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        row = addRow("الاسم بالكامل", nameField, c, row);
        row = addRow("البريد الإلكتروني", emailField, c, row);
        row = addRow("رقم الهاتف", phoneField, c, row);
        row = addRow("كلمة المرور", passField, c, row);
        row = addRow("تأكيد كلمة المرور", confirmField, c, row);
        c.gridy = row++; add(msgLabel, c);
        c.gridy = row++; add(submitBtn, c);
        c.gridy = row;   add(backBtn, c);

        backBtn.addActionListener(e -> frame.showScreen("login"));

        submitBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String pw = new String(passField.getPassword());
            String confirm = new String(confirmField.getPassword());

            String error = validate(name, email, phone, pw, confirm);
            if (error != null) { showMsg(error, true); return; }

            showMsg(" ", true);
            submitBtn.setEnabled(false);
            submitBtn.setText("جاري التحميل...");

            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    api.register(new RegisterRequest(name, email, phone, pw));
                    return null;
                }
                @Override protected void done() {
                    submitBtn.setEnabled(true);
                    submitBtn.setText("إنشاء الحساب");
                    try {
                        get();
                        showMsg("تم إنشاء الحساب، سجلي دخول", false);
                        JOptionPane.showMessageDialog(RegisterPanel.this, "تم إنشاء الحساب بنجاح");
                        frame.showScreen("login");
                    } catch (Exception ex) {
                        showMsg(ErrorHandler.messageOf(ex), true);
                    }
                }
            }.execute();
        });
    }

    private String validate(String name, String email, String phone, String pw, String confirm) {
        if (Validators.isEmpty(name)) return "الاسم مطلوب";
        if (!Validators.isValidEmail(email)) return "البريد غير صحيح";
        if (!Validators.isValidPhone(phone)) return "رقم الهاتف غير صحيح (01xxxxxxxxx)";
        if (!Validators.isValidPassword(pw)) return "كلمة المرور 6 أحرف على الأقل";
        if (!pw.equals(confirm)) return "كلمتا المرور غير متطابقتين";
        return null;
    }

    private void showMsg(String text, boolean isError) {
        msgLabel.setForeground(isError ? Color.RED : new Color(0, 128, 0));
        msgLabel.setText("<html>" + text.replace("\n", "<br>") + "</html>");
    }

    private int addRow(String label, JComponent field, GridBagConstraints c, int row) {
        c.gridy = row++; add(new JLabel(label), c);
        c.gridy = row++; add(field, c);
        return row;
    }
}