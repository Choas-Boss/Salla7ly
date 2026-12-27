package sal7ly.ui.admin;

import sal7ly.api.ApiClient;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame
{
    public LoginFrame(ApiClient client)
    {
        super("Fix It for Me - Admin Login");

        var phone = new JTextField(18);
        var pass = new JPasswordField(18);
        var msg = new JLabel(" ");
        msg.setForeground(Color.RED);
        var btn = new JButton("Login");

        var form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Phone:"));    form.add(phone);
        form.add(new JLabel("Password:")); form.add(pass);

        var root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.add(form, BorderLayout.CENTER);
        var south = new JPanel(new BorderLayout());
        south.add(msg, BorderLayout.NORTH);
        south.add(btn, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btn);

        btn.addActionListener(e -> {
            btn.setEnabled(false);
            msg.setText("Signing in...");
            Async.run(() -> client.login(phone.getText().trim(), new String(pass.getPassword())),
                    auth -> {
                        if (auth == null || auth.user() == null) {
                            client.clearSession();
                            msg.setText("The server returned an incomplete login response.");
                            btn.setEnabled(true);
                            return;
                        }
                        if (!"Admin".equals(auth.user().role())) {
                            client.clearSession();
                            msg.setText("This screen is for Admin accounts only.");
                            btn.setEnabled(true);
                            return;
                        }
                        dispose();
                        new AdminFrame(client, auth.user()).setVisible(true);
                    },
                    err -> { msg.setText(err.getMessage()); btn.setEnabled(true); });
        });

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }
}