package sal7ly.ui.admin;

import sal7ly.api.AdminApi;
import sal7ly.model.Models.TechnicianProfile;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TechnicianDialog extends JDialog {
    private final JTextArea text = new JTextArea(12, 44);
    private final FlatButton verify = AdminStyle.button("Verify", FlatButton.Variant.PRIMARY, 13);
    private final FlatButton reject = AdminStyle.button("Reject", FlatButton.Variant.DANGER, 13);
    private final FlatButton suspend = AdminStyle.button("Suspend", FlatButton.Variant.SECONDARY, 13);

    public TechnicianDialog(Window owner, AdminApi api, long techId, Runnable onDone) {
        super(owner, "Technician #" + techId, ModalityType.APPLICATION_MODAL);
        AdminStyle.styleDialog(this);

        JPanel root = new JPanel(new BorderLayout(0, Theme.px(16)));
        root.setBackground(Theme.PAGE);
        root.setBorder(new EmptyBorder(Theme.px(22), Theme.px(24), Theme.px(22), Theme.px(24)));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = AdminStyle.label("Technician profile", Theme.bold(23), Theme.INK);
        JLabel subtitle = AdminStyle.label("Review the profile and update its verification status.",
                Theme.regular(13), Theme.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(title);
        heading.add(Box.createVerticalStrut(Theme.px(6)));
        heading.add(subtitle);
        root.add(heading, BorderLayout.NORTH);

        RoundPanel content = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CARD);
        content.setLayout(new BorderLayout());
        content.setBorder(new EmptyBorder(Theme.px(18), Theme.px(18), Theme.px(18), Theme.px(18)));

        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(Theme.regular(14));
        text.setForeground(Theme.INK);
        text.setBackground(Theme.SURFACE);
        text.setBorder(null);
        text.setText("Loading technician profile...");
        content.add(AdminStyle.scroll(text), BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.px(9), 0));
        actions.setOpaque(false);
        actions.add(suspend);
        actions.add(reject);
        actions.add(verify);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);

        Async.run(() -> api.technician(techId), profile -> {
            text.setText(format(profile));
            text.setCaretPosition(0);
        }, error -> {
            text.setForeground(Theme.EMERGENCY);
            text.setText(error.getMessage());
        });

        verify.addActionListener(e -> change(api, techId, "Verified", false, onDone));
        reject.addActionListener(e -> change(api, techId, "Rejected", true, onDone));
        suspend.addActionListener(e -> change(api, techId, "Suspended", true, onDone));

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(Theme.px(620), Theme.px(520)));
        setSize(Theme.px(760), Theme.px(650));
        setLocationRelativeTo(owner);
    }

    private void change(AdminApi api, long id, String status, boolean needsReason, Runnable onDone) {
        String reason = null;
        if (needsReason) {
            reason = JOptionPane.showInputDialog(this, "Reason (required):");
            if (reason == null || reason.isBlank()) return;
            reason = reason.trim();
        }

        final String cleanReason = reason;
        setActionsEnabled(false);
        Async.run(() -> api.setVerification(id, status, cleanReason), profile -> {
            text.setText(format(profile));
            text.setCaretPosition(0);
            setActionsEnabled(true);
            onDone.run();
        }, error -> {
            setActionsEnabled(true);
            Async.error(this, error);
        });
    }

    private void setActionsEnabled(boolean enabled) {
        verify.setEnabled(enabled);
        reject.setEnabled(enabled);
        suspend.setEnabled(enabled);
    }

    private static String format(TechnicianProfile profile) {
        return "Name: " + profile.fullName()
                + "\nVerification status: " + profile.verificationStatus()
                + (profile.statusReason() != null ? "  (" + profile.statusReason() + ")" : "")
                + "\nYears of experience: " + profile.yearsExperience()
                + "\nAccepts emergencies: " + profile.acceptsEmergencies()
                + "\nCategory IDs: " + profile.categoryIds()
                + "\nCity IDs: " + profile.cityIds()
                + "\n\nAbout the technician:\n" + (profile.bio() == null ? "-" : profile.bio());
    }
}
