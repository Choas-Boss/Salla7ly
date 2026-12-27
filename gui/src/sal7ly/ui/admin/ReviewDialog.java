package sal7ly.ui.admin;

import sal7ly.api.AdminApi;
import sal7ly.model.Models.DocumentQueueItem;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

public class ReviewDialog extends JDialog {
    private Path file;

    public ReviewDialog(Window owner, AdminApi api, DocumentQueueItem item, Runnable onDone) {
        super(owner, "Review document #" + item.id(), ModalityType.APPLICATION_MODAL);
        AdminStyle.styleDialog(this);

        JPanel root = new JPanel(new BorderLayout(0, Theme.px(16)));
        root.setBackground(Theme.PAGE);
        root.setBorder(new EmptyBorder(Theme.px(22), Theme.px(24), Theme.px(22), Theme.px(24)));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = AdminStyle.label("Document review", Theme.bold(23), Theme.INK);
        JLabel info = AdminStyle.label(item.technicianName() + "  ·  " + item.docType()
                + "  ·  Submitted " + item.submittedAt(), Theme.regular(13), Theme.MUTED);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.add(title);
        heading.add(Box.createVerticalStrut(Theme.px(6)));
        heading.add(info);
        root.add(heading, BorderLayout.NORTH);

        RoundPanel previewCard = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CARD);
        previewCard.setLayout(new BorderLayout());
        previewCard.setBorder(new EmptyBorder(Theme.px(12), Theme.px(12), Theme.px(12), Theme.px(12)));

        JLabel view = AdminStyle.label("Loading document...", Theme.medium(14), Theme.MUTED);
        view.setHorizontalAlignment(SwingConstants.CENTER);
        view.setPreferredSize(new Dimension(Theme.px(720), Theme.px(470)));
        JScrollPane previewScroll = AdminStyle.scroll(view);
        previewScroll.getViewport().setBackground(Theme.PAGE);
        previewCard.add(previewScroll, BorderLayout.CENTER);
        root.add(previewCard, BorderLayout.CENTER);

        FlatButton openExternal = AdminStyle.button("Open file externally", FlatButton.Variant.GHOST, 13);
        FlatButton approve = AdminStyle.button("Approve document", FlatButton.Variant.PRIMARY, 13);
        FlatButton reject = AdminStyle.button("Reject document", FlatButton.Variant.DANGER, 13);
        openExternal.setEnabled(false);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.px(9), 0));
        buttons.setOpaque(false);
        buttons.add(openExternal);
        buttons.add(reject);
        buttons.add(approve);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);

        Async.run(() -> api.downloadDocument(item.id()), path -> {
            file = path;
            openExternal.setEnabled(true);
            showFile(view, path);
        }, error -> {
            view.setForeground(Theme.EMERGENCY);
            view.setText("Failed to load document: " + error.getMessage());
        });

        openExternal.addActionListener(e -> {
            if (file == null) return;
            try {
                if (!Desktop.isDesktopSupported()) {
                    throw new UnsupportedOperationException("Opening files is not supported on this device.");
                }
                Desktop.getDesktop().open(file.toFile());
            } catch (Exception error) {
                Async.error(this, error);
            }
        });

        approve.addActionListener(e -> {
            setButtonsEnabled(buttons, false);
            Async.run(() -> api.review(item.id(), true, null), result -> {
                dispose();
                onDone.run();
            }, error -> {
                setButtonsEnabled(buttons, true);
                Async.error(this, error);
            });
        });

        reject.addActionListener(e -> {
            String reason = JOptionPane.showInputDialog(this, "Rejection reason (required):");
            if (reason == null || reason.isBlank()) return;
            String cleanReason = reason.trim();
            setButtonsEnabled(buttons, false);
            Async.run(() -> api.review(item.id(), false, cleanReason), result -> {
                dispose();
                onDone.run();
            }, error -> {
                setButtonsEnabled(buttons, true);
                Async.error(this, error);
            });
        });

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(Theme.px(760), Theme.px(620)));
        setSize(Theme.px(920), Theme.px(720));
        setLocationRelativeTo(owner);
    }

    private static void setButtonsEnabled(JPanel panel, boolean enabled) {
        for (Component component : panel.getComponents()) {
            component.setEnabled(enabled);
        }
    }

    private static void showFile(JLabel view, Path path) {
        if (path == null) {
            view.setText("The downloaded file path is unavailable.");
            return;
        }

        if (path.toString().toLowerCase().endsWith(".pdf")) {
            view.setText("PDF downloaded. Use 'Open file externally' to view it.");
            return;
        }

        try {
            BufferedImage image = ImageIO.read(path.toFile());
            if (image == null) {
                view.setText("This file type cannot be previewed here.");
                return;
            }

            double ratio = Math.min(1.0, Math.min(Theme.px(720) / image.getWidth(),
                    Theme.px(455) / image.getHeight()));
            int width = Math.max(1, (int) Math.round(image.getWidth() * ratio));
            int height = Math.max(1, (int) Math.round(image.getHeight() * ratio));
            Image scaled = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            view.setText(null);
            view.setIcon(new ImageIcon(scaled));
        } catch (Exception error) {
            view.setForeground(Theme.EMERGENCY);
            view.setText("Cannot preview document: " + error.getMessage());
        }
    }
}
