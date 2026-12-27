package sal7ly.ui.admin;

import sal7ly.api.AdminApi;
import sal7ly.model.Models.DocumentQueueItem;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

public class ReviewDialog extends JDialog
{
    private Path file;

    public ReviewDialog(Window owner, AdminApi api, DocumentQueueItem item, Runnable onDone)
    {
        super(owner, "Review document #" + item.id(), ModalityType.APPLICATION_MODAL);

        var info = new JLabel(item.technicianName() + "  -  " + item.docType() + "  -  submitted " + item.submittedAt());
        var view = new JLabel("Loading file...", SwingConstants.CENTER);
        view.setPreferredSize(new Dimension(640, 460));
        var openExternal = new JButton("Open file externally");
        openExternal.setEnabled(false);
        var approve = new JButton("Approve");
        var reject = new JButton("Reject");

        var bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.add(openExternal); bottom.add(approve); bottom.add(reject);
        setLayout(new BorderLayout(8, 8));
        add(info, BorderLayout.NORTH);
        add(new JScrollPane(view), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        Async.run(() -> api.downloadDocument(item.id()), path -> {
            file = path;
            openExternal.setEnabled(true);
            showFile(view, path);
        }, err -> view.setText("Failed to load file: " + err.getMessage()));

        openExternal.addActionListener(e -> {
            try { Desktop.getDesktop().open(file.toFile()); }
            catch (Exception ex) { Async.error(this, ex); }
        });

        approve.addActionListener(e -> Async.run(() -> api.review(item.id(), true, null),
                r -> { dispose(); onDone.run(); }, err -> Async.error(this, err)));

        reject.addActionListener(e -> {
            String reason = JOptionPane.showInputDialog(this, "Rejection reason (required):");
            if (reason == null || reason.isBlank()) return;
            Async.run(() -> api.review(item.id(), false, reason.trim()),
                    r -> { dispose(); onDone.run(); }, err -> Async.error(this, err));
        });

        pack();
        setLocationRelativeTo(owner);
    }

    private static void showFile(JLabel view, Path path)
    {
        if (path.toString().endsWith(".pdf"))
        {
            view.setText("PDF downloaded. Use 'Open file externally'.");
            return;
        }

        try
        {
            BufferedImage img = ImageIO.read(path.toFile());

            if (img == null)
            {
                view.setText("Cannot preview this file.");
                return;
            }

            double ratio = Math.min(1.0, Math.min(620.0 / img.getWidth(), 440.0 / img.getHeight()));
            var scaled = img.getScaledInstance((int) (img.getWidth() * ratio), (int) (img.getHeight() * ratio), Image.SCALE_SMOOTH);

            view.setText(null);
            view.setIcon(new ImageIcon(scaled));
        }
        catch (Exception e)
        {
            view.setText("Cannot preview: " + e.getMessage());
        }
    }
}