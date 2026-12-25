package sal7ly.ui.screens;

import sal7ly.model.Models.VerificationDocument;
import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.StepCard;

import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.File;
import java.util.List;

/** Technician verification documents backed by GET/POST /api/technician/documents. */
public class DocumentsScreen extends JPanel {

    public interface Actions {
        void next();
        void back();
        default void upload(int index, File file) { }
        default void refresh() { }
    }

    private static final String[] DOCS = {"البطاقة الشخصية", "الشهادة المهنية", "إثبات الخبرة"};
    private static final String[] TYPES = {"IdCard", "Certificate", "ExperienceProof"};
    public static final String LOCAL_LABEL = "مختار محليًا · لم يتم الرفع";

    private final StatusChip[] chips = new StatusChip[3];
    private final StatusChip[] uploadState = new StatusChip[3];
    private final JLabel[] files = new JLabel[3];
    private final Actions actions;
    private final List<VerificationDocument> documents;

    /** Compatibility constructor for the visual self-test. */
    public DocumentsScreen(Actions actions) {
        this(actions, List.of());
    }

    public DocumentsScreen(Actions actions, List<VerificationDocument> documents) {
        this.actions = actions;
        this.documents = documents == null ? List.of() : List.copyOf(documents);
        setLayout(null);
        setOpaque(false);

        StepCard step = new StepCard("مستندات التحقق", 4, 6);
        step.setBounds(Theme.px(300), Theme.px(135), Theme.px(840), Theme.px(104));
        add(step);

        add(label("تسجيل فني", Theme.medium(12), Theme.MUTED, 1275, 101, 54, 18, JLabel.RIGHT));
        add(label("‹", Theme.regular(14), new Color(0xB6BECC), 1256, 101, 12, 18, JLabel.CENTER));
        add(label("المستندات", Theme.medium(12), Theme.INK, 1180, 101, 60, 18, JLabel.RIGHT));

        int[] rowY = {288, 356, 424};
        for (int i = 0; i < DOCS.length; i++) {
            final int index = i;
            VerificationDocument document = findDocument(TYPES[i]);
            String statusText = document == null ? "لم يُرفع" : statusArabic(document.status());
            Color statusBg = statusColor(document == null ? null : document.status());
            Color statusFg = statusForeground(document == null ? null : document.status());

            StatusChip status = new StatusChip(statusText, statusBg, statusFg, null);
            status.setBounds(Theme.px(325), Theme.px(rowY[i]), Theme.px(105), Theme.px(28));
            if (document != null && document.rejectionReason() != null) {
                status.setToolTipText("سبب الرفض: " + document.rejectionReason());
            }
            chips[i] = status;
            add(status);

            StatusChip upload = new StatusChip("اضغط لرفع الملف", Theme.CHIP, Theme.NAVY, Theme.LINE);
            upload.setBounds(Theme.px(450), Theme.px(rowY[i]), Theme.px(150), Theme.px(28));
            upload.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            upload.setToolTipText("رفع المستند إلى السيرفر");
            upload.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) { choose(index); }
            });
            uploadState[i] = upload;
            add(upload);

            add(label(DOCS[i], Theme.regular(16), Theme.INK, 1010, rowY[i], 105, 28, JLabel.RIGHT));
            String fileName = document == null ? "" : "تم تسجيل المستند على السيرفر";
            JLabel file = label(fileName, Theme.regular(12), Theme.MUTED, 620, rowY[i] + 4, 365, 20, JLabel.RIGHT);
            files[i] = file;
            add(file);
        }

        FlatButton refresh = new FlatButton("تحديث الحالة", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        refresh.setBounds(Theme.px(300), Theme.px(500), Theme.px(130), Theme.px(44));
        refresh.addActionListener(e -> actions.refresh());
        add(refresh);

        FlatButton next = new FlatButton("متابعة", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        next.setBounds(Theme.px(300), Theme.px(570), Theme.px(128), Theme.px(48));
        next.addActionListener(e -> actions.next());
        add(next);

        FlatButton back = new FlatButton("رجوع", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        back.setBounds(Theme.px(1060), Theme.px(570), Theme.px(80), Theme.px(48));
        back.addActionListener(e -> actions.back());
        add(back);

        add(label("الملفات تُرفع إلى السيرفر، وحالة المراجعة تُعرض من بيانات الحساب.",
                Theme.regular(12), Theme.MUTED, 300, 630, 840, 20, JLabel.RIGHT));
    }

    private VerificationDocument findDocument(String docType) {
        for (VerificationDocument document : documents) {
            if (docType.equalsIgnoreCase(document.docType())) return document;
        }
        return null;
    }

    private void choose(int index) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("اختار ملف " + DOCS[index]);
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            files[index].setText("جاري رفع: " + file.getName());
            uploadState[index].setText("جاري الرفع...");
            uploadState[index].setEnabled(false);
            actions.upload(index, file);
        }
    }

    public String documentType(int index) { return TYPES[index]; }
    public String statusText(int index) { return chips[index].getText(); }
    public String fileNameText(int index) { return files[index].getText(); }
    public boolean localShown(int index) { return !files[index].getText().isBlank(); }
    public String localText(int index) { return uploadState[index].getText(); }

    /** Compatibility helper for the existing visual self-test. Active app flow uploads through Actions. */
    public void selectLocally(int index, File file) {
        files[index].setText(file == null ? "" : file.getName());
        uploadState[index].setText(LOCAL_LABEL);
    }

    private static String statusArabic(String status) {
        if (status == null) return "غير معروف";
        return switch (status) {
            case "Pending" -> "تحت المراجعة";
            case "Approved" -> "مقبول";
            case "Rejected" -> "مرفوض";
            default -> status;
        };
    }

    private static Color statusColor(String status) {
        if ("Approved".equals(status)) return new Color(0xECFDF3);
        if ("Rejected".equals(status)) return Theme.EMERGENCY_BG;
        return Theme.CHIP;
    }

    private static Color statusForeground(String status) {
        if ("Approved".equals(status)) return new Color(0x1F8A5B);
        if ("Rejected".equals(status)) return Theme.EMERGENCY;
        return Theme.NAVY;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Ui.roundRect(g2, Theme.SURFACE, Theme.px(300), Theme.px(263), Theme.px(840), Theme.px(240), Theme.fx(12));
        Ui.roundBorder(g2, Theme.LINE, Math.max(1f, Theme.fx(1)), Theme.px(300), Theme.px(263),
                Theme.px(840), Theme.px(240), Theme.fx(12));
        g2.dispose();
    }

    private JLabel label(String text, Font font, Color color, int x, int y, int width, int height, int align) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        label.setHorizontalAlignment(align);
        int pad = 20;
        int labelX = align == JLabel.RIGHT ? x - pad : (align == JLabel.CENTER ? x - pad / 2 : x);
        label.setBounds(Theme.px(labelX), Theme.px(y), Theme.px(width + pad), Theme.px(height));
        return label;
    }

    private static class StatusChip extends JLabel {
        private final Color border;
        StatusChip(String text, Color background, Color foreground, Color border) {
            super(text, JLabel.CENTER);
            setFont(Theme.medium(12));
            setOpaque(false);
            setForeground(foreground);
            setBackground(background);
            this.border = border;
        }
        @Override public void setBackground(Color color) { super.setBackground(color); repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            if (border != null) {
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
