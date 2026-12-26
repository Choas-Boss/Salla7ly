package sal7ly.ui.admin;

import sal7ly.api.AdminApi;
import sal7ly.model.Models.TechnicianProfile;
import javax.swing.*;
import java.awt.*;

public class TechnicianDialog extends JDialog
{
    private final JTextArea text = new JTextArea(12, 44);

    public TechnicianDialog(Window owner, AdminApi api, long techId, Runnable onDone)
    {
        super(owner, "Technician #" + techId, ModalityType.APPLICATION_MODAL);

        text.setEditable(false);

        var verify = new JButton("Verify");
        var reject = new JButton("Reject");
        var suspend = new JButton("Suspend");
        var bar = new JPanel(new FlowLayout(FlowLayout.CENTER));

        bar.add(verify); bar.add(reject); bar.add(suspend);

        setLayout(new BorderLayout(8, 8));
        add(new JScrollPane(text), BorderLayout.CENTER);
        add(bar, BorderLayout.SOUTH);

        Async.run(() -> api.technician(techId), p -> text.setText(format(p)), err -> text.setText(err.getMessage()));

        verify.addActionListener(e -> change(api, techId, "Verified", false, onDone));
        reject.addActionListener(e -> change(api, techId, "Rejected", true, onDone));
        suspend.addActionListener(e -> change(api, techId, "Suspended", true, onDone));

        pack();
        setLocationRelativeTo(owner);
    }

    private void change(AdminApi api, long id, String status, boolean needsReason, Runnable onDone)
    {
        String reason = null;

        if (needsReason)
        {
            reason = JOptionPane.showInputDialog(this, "Reason (required):");

            if (reason == null || reason.isBlank())
                return;

            reason = reason.trim();
        }

        final String r = reason;

        Async.run(() -> api.setVerification(id, status, r),
                p -> { text.setText(format(p)); onDone.run(); }, err -> Async.error(this, err));
    }

    private static String format(TechnicianProfile p)
    {
        return "Name: " + p.fullName() + "\nStatus: " + p.verificationStatus()
                + (p.statusReason() != null ? "  (" + p.statusReason() + ")" : "")
                + "\nYears of experience: " + p.yearsExperience()
                + "\nAccepts emergencies: " + p.acceptsEmergencies()
                + "\nCategory IDs: " + p.categoryIds() + "\nCity IDs: " + p.cityIds()
                + "\n\nBio:\n" + (p.bio() == null ? "-" : p.bio());
    }
}