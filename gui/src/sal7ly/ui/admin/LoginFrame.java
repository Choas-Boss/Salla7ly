package sal7ly.ui.admin;

import sal7ly.api.ApiClient;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.Logo;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    public LoginFrame(ApiClient client) {
        super("Fix It for Me - Admin Login");

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.PAGE);
        root.setBorder(new EmptyBorder(Theme.px(30), Theme.px(24), Theme.px(30), Theme.px(24)));

        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CARD);
        card.setLayout(new BorderLayout(0, Theme.px(22)));
        card.setBorder(new EmptyBorder(Theme.px(34), Theme.px(38), Theme.px(34), Theme.px(38)));
        card.setPreferredSize(new Dimension(Theme.px(510), Theme.px(520)));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        Logo logo = new Logo();
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title = AdminStyle.label("Admin Portal", Theme.bold(27), Theme.INK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = AdminStyle.label("Sign in with your administrator account.",
                Theme.regular(13), Theme.MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        heading.add(logo);
        heading.add(Box.createVerticalStrut(Theme.px(24)));
        heading.add(title);
        heading.add(Box.createVerticalStrut(Theme.px(7)));
        heading.add(subtitle);

        JTextField phone = new JTextField();
        JPasswordField password = new JPasswordField();
        AdminStyle.styleInput(phone);
        AdminStyle.styleInput(password);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        addField(form, "Phone number", phone);
        form.add(Box.createVerticalStrut(Theme.px(18)));
        addField(form, "Password", password);

        JLabel message = AdminStyle.label(" ", Theme.regular(12), Theme.EMERGENCY);
        message.setAlignmentX(Component.LEFT_ALIGNMENT);

        FlatButton login = AdminStyle.button("Sign in", FlatButton.Variant.PRIMARY, 15);
        login.setPreferredSize(new Dimension(Theme.px(180), Theme.px(46)));
        login.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.px(46)));
        login.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(message);
        bottom.add(Box.createVerticalStrut(Theme.px(12)));
        bottom.add(login);

        card.add(heading, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        root.add(card);

        setContentPane(root);
        getRootPane().setDefaultButton(login);

        login.addActionListener(e -> {
            String phoneValue = phone.getText().trim();
            String passwordValue = new String(password.getPassword());
            if (phoneValue.isBlank() || passwordValue.isBlank()) {
                message.setText("Enter both your phone number and password.");
                return;
            }

            login.setEnabled(false);
            message.setForeground(Theme.MUTED);
            message.setText("Signing in...");

            Async.run(() -> client.login(phoneValue, passwordValue), auth -> {
                if (auth == null || auth.user() == null) {
                    client.clearSession();
                    message.setForeground(Theme.EMERGENCY);
                    message.setText("The server returned an incomplete login response.");
                    login.setEnabled(true);
                    return;
                }
                if (!"Admin".equals(auth.user().role())) {
                    client.clearSession();
                    message.setForeground(Theme.EMERGENCY);
                    message.setText("This screen is for Admin accounts only.");
                    login.setEnabled(true);
                    return;
                }
                dispose();
                new AdminFrame(client, auth.user()).setVisible(true);
            }, error -> {
                message.setForeground(Theme.EMERGENCY);
                message.setText(error.getMessage() == null ? "Unable to sign in." : error.getMessage());
                login.setEnabled(true);
            });
        });

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(Theme.px(600), Theme.px(650)));
        setSize(Theme.px(720), Theme.px(760));
        setLocationRelativeTo(null);
    }

    private static void addField(JPanel parent, String title, JTextField field) {
        JLabel label = AdminStyle.label(title, Theme.medium(13), Theme.INK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.px(44)));
        parent.add(label);
        parent.add(Box.createVerticalStrut(Theme.px(8)));
        parent.add(field);
    }
}
