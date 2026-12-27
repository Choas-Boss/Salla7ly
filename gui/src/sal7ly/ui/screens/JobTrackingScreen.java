
package sal7ly.ui.screens;

import sal7ly.api.JobsApi;
import sal7ly.model.Models.JobDto;
import sal7ly.model.Models.JobStatusHistoryItemDto;
import sal7ly.ui.Theme;
import sal7ly.ui.admin.Async;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public class JobTrackingScreen extends JPanel {

    private final JobsApi jobsApi;
    private final long requestId;
    private final boolean isTechnician;
    private final Runnable onOpenParts;

    private JLabel statusBadgeLabel;
    private JLabel detailsLabel;
    private JPanel timelinePanel;

    private FlatButton startBtn;
    private FlatButton completeBtn;
    private FlatButton proposePartBtn;
    private FlatButton partsBtn;

    public JobTrackingScreen(
            JobsApi jobsApi,
            long requestId,
            boolean isTechnician,
            Runnable onOpenParts
    ) {
        this.jobsApi = jobsApi;
        this.requestId = requestId;
        this.isTechnician = isTechnician;
        this.onOpenParts = onOpenParts;

        setLayout(null);
        setBackground(Theme.PAGE);
        setPreferredSize(new Dimension(
                Theme.px(Theme.WIDTH),
                Theme.px(Theme.HEIGHT)
        ));

        buildLayout();
        loadJob();
    }

    // ---------------- Layout ----------------

    private void buildLayout() {

        // App.compose() adds the shared TopNav and Footer.
        // This screen only builds its own content.

        add(lbl(
                "متابعة الحجز #" + requestId,
                Theme.bold(12),
                Theme.INK,
                1080, 100, 248, 22,
                JLabel.RIGHT
        ));

        // ---------------- Header ----------------

        RoundPanel banner = new RoundPanel(
                Theme.NAVY,
                null,
                16
        );

        banner.setBounds(
                Theme.px(112),
                Theme.px(136),
                Theme.px(1216),
                Theme.px(140)
        );

        banner.add(lbl(
                "متابعة حالة الطلب",
                Theme.bold(28),
                Color.WHITE,
                780, 28, 396, 40,
                JLabel.RIGHT
        ));

        detailsLabel = lbl(
                "جاري تحميل بيانات الطلب...",
                Theme.regular(14),
                Theme.CHIP,
                400, 76, 776, 28,
                JLabel.RIGHT
        );

        banner.add(detailsLabel);

        statusBadgeLabel = lbl(
                "...",
                Theme.bold(14),
                Color.WHITE,
                40, 48, 180, 36,
                JLabel.CENTER
        );

        statusBadgeLabel.setOpaque(true);
        statusBadgeLabel.setBackground(new Color(0x1D4ED8));

        banner.add(statusBadgeLabel);
        add(banner);

        // ---------------- Timeline ----------------

        RoundPanel card = new RoundPanel(
                Theme.SURFACE,
                Theme.LINE,
                16
        );

        card.setBounds(
                Theme.px(112),
                Theme.px(296),
                Theme.px(1216),
                Theme.px(440)
        );

        card.add(lbl(
                "مراحل التنفيذ",
                Theme.bold(18),
                Theme.INK,
                820, 24, 360, 28,
                JLabel.RIGHT
        ));

        timelinePanel = new JPanel();

        timelinePanel.setLayout(
                new BoxLayout(timelinePanel, BoxLayout.Y_AXIS)
        );

        timelinePanel.setOpaque(false);

        timelinePanel.setComponentOrientation(
                ComponentOrientation.RIGHT_TO_LEFT
        );

        timelinePanel.setBounds(
                Theme.px(36),
                Theme.px(70),
                Theme.px(1144),
                Theme.px(340)
        );

        card.add(timelinePanel);
        add(card);

        // ---------------- Action buttons ----------------

        startBtn = new FlatButton(
                "بدء الشغل",
                FlatButton.Variant.PRIMARY,
                Theme.R_CTRL,
                15
        );

        startBtn.setBounds(
                Theme.px(112),
                Theme.px(760),
                Theme.px(210),
                Theme.px(48)
        );

        startBtn.addActionListener(e ->
                runAction(() -> jobsApi.startJob(requestId))
        );

        startBtn.setVisible(false);
        add(startBtn);

        completeBtn = new FlatButton(
                "إنهاء الشغل",
                FlatButton.Variant.PRIMARY,
                Theme.R_CTRL,
                15
        );

        completeBtn.setBounds(
                Theme.px(112),
                Theme.px(760),
                Theme.px(210),
                Theme.px(48)
        );

        completeBtn.addActionListener(e ->
                runAction(() -> jobsApi.completeJob(requestId))
        );

        completeBtn.setVisible(false);
        add(completeBtn);

        proposePartBtn = new FlatButton(
                "إضافة قطعة غيار",
                FlatButton.Variant.SECONDARY,
                Theme.R_CTRL,
                15
        );

        proposePartBtn.setBounds(
                Theme.px(338),
                Theme.px(760),
                Theme.px(190),
                Theme.px(48)
        );

        proposePartBtn.addActionListener(e ->
                openProposePartDialog()
        );

        proposePartBtn.setVisible(false);
        add(proposePartBtn);

        partsBtn = new FlatButton(
                "قطع الغيار والتكلفة",
                FlatButton.Variant.SECONDARY,
                Theme.R_CTRL,
                15
        );

        partsBtn.setBounds(
                Theme.px(544),
                Theme.px(760),
                Theme.px(210),
                Theme.px(48)
        );

        partsBtn.addActionListener(e -> {
            if (onOpenParts != null) {
                onOpenParts.run();
            }
        });

        partsBtn.setVisible(onOpenParts != null);
        add(partsBtn);

        FlatButton refreshBtn = new FlatButton(
                "تحديث",
                FlatButton.Variant.SECONDARY,
                Theme.R_CTRL,
                15
        );

        refreshBtn.setBounds(
                Theme.px(1208),
                Theme.px(760),
                Theme.px(120),
                Theme.px(48)
        );

        refreshBtn.addActionListener(e -> loadJob());

        add(refreshBtn);
    }

    // ---------------- Load job ----------------

    private void loadJob() {

        Async.run(
                () -> jobsApi.getJob(requestId),
                this::renderJob,
                err -> Async.error(this, err)
        );
    }

    // ---------------- Job actions ----------------

    private void runAction(Supplier<JobDto> call) {

        setButtonsEnabled(false);

        Async.run(
                call,
                job -> {
                    setButtonsEnabled(true);
                    renderJob(job);
                },
                err -> {
                    setButtonsEnabled(true);
                    Async.error(this, err);
                }
        );
    }

    // ---------------- Render job ----------------

    private void renderJob(JobDto job) {

        if (job == null) {
            detailsLabel.setText("لم يرجع السيرفر بيانات للطلب.");
            return;
        }

        String status = job.status() == null
                ? ""
                : job.status();

        statusBadgeLabel.setText(statusArabic(status));

        String title = job.title() != null
                ? job.title()
                : "طلب #" + job.requestId();

        String technician = job.technicianName() != null
                ? job.technicianName()
                : "-";

        String price = job.acceptedPrice() == null
                ? "—"
                : String.format(Locale.ROOT, "%.0f", job.acceptedPrice());

        detailsLabel.setText(
                String.format(
                        "%s  ·  الفني: %s  ·  السعر المتفق عليه: %s ج.م",
                        title,
                        technician,
                        price
                )
        );

        renderHistory(job.history(), status);

        boolean accepted = "Accepted".equalsIgnoreCase(status);
        boolean inProgress = "InProgress".equalsIgnoreCase(status);

        startBtn.setVisible(isTechnician && accepted);
        completeBtn.setVisible(isTechnician && inProgress);
        proposePartBtn.setVisible(isTechnician && inProgress);
        partsBtn.setVisible(onOpenParts != null);

        revalidate();
        repaint();
    }

    // ---------------- Status history ----------------

    private void renderHistory(
            List<JobStatusHistoryItemDto> history,
            String currentStatus
    ) {

        timelinePanel.removeAll();

        if (history != null && !history.isEmpty()) {

            for (JobStatusHistoryItemDto item : history) {

                if (item == null) {
                    continue;
                }

                String from = item.fromStatus() == null
                        ? "طلب جديد"
                        : statusArabic(item.fromStatus());

                String to = item.toStatus() == null
                        ? "غير معروف"
                        : statusArabic(item.toStatus());

                String date = item.changedAt() == null
                        ? ""
                        : item.changedAt();

                JLabel row = new JLabel(
                        "✓  " + from + "  ←  " + to + "   (" + date + ")",
                        JLabel.RIGHT
                );

                row.setFont(Theme.medium(15));
                row.setForeground(Theme.INK);
                row.setBorder(
                        BorderFactory.createEmptyBorder(8, 8, 8, 8)
                );

                row.setAlignmentX(Component.RIGHT_ALIGNMENT);
                row.setMaximumSize(new Dimension(
                        Integer.MAX_VALUE,
                        Theme.px(42)
                ));

                timelinePanel.add(row);
            }

        } else {

            JLabel empty = new JLabel(
                    "الحالة الحالية: " + statusArabic(currentStatus),
                    JLabel.RIGHT
            );

            empty.setFont(Theme.medium(15));
            empty.setForeground(Theme.MUTED);

            empty.setAlignmentX(Component.RIGHT_ALIGNMENT);

            timelinePanel.add(empty);
        }

        timelinePanel.revalidate();
        timelinePanel.repaint();
    }

    // ---------------- Propose part ----------------

    private void openProposePartDialog() {

        JTextField nameField = new JTextField(18);
        JTextField priceField = new JTextField(18);
        JTextField qtyField = new JTextField("1", 18);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));

        form.add(new JLabel("اسم القطعة:"));
        form.add(nameField);

        form.add(new JLabel("سعر الوحدة (ج.م):"));
        form.add(priceField);

        form.add(new JLabel("الكمية:"));
        form.add(qtyField);

        int result = sal7ly.ui.components.AppDialog.showConfirmDialog(
                this,
                form,
                "اقتراح قطعة غيار",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    "اكتب اسم قطعة الغيار."
            );
            return;
        }

        try {

            double price = Double.parseDouble(
                    priceField.getText().trim()
            );

            int quantity = Integer.parseInt(
                    qtyField.getText().trim()
            );

            if (!Double.isFinite(price) || price <= 0) {
                sal7ly.ui.components.AppDialog.showMessageDialog(
                        this,
                        "سعر القطعة يجب أن يكون أكبر من صفر."
                );
                return;
            }

            if (quantity <= 0) {
                sal7ly.ui.components.AppDialog.showMessageDialog(
                        this,
                        "الكمية يجب أن تكون أكبر من صفر."
                );
                return;
            }

            setButtonsEnabled(false);

            Async.run(
                    () -> jobsApi.proposePart(
                            requestId,
                            name,
                            price,
                            quantity
                    ),
                    part -> {
                        setButtonsEnabled(true);

                        sal7ly.ui.components.AppDialog.showMessageDialog(
                                this,
                                "تم إرسال قطعة الغيار للعميل للموافقة."
                        );

                        loadJob();
                    },
                    err -> {
                        setButtonsEnabled(true);
                        Async.error(this, err);
                    }
            );

        } catch (NumberFormatException ex) {

            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    "أدخل أرقام صحيحة للسعر والكمية."
            );
        }
    }

    // ---------------- Helpers ----------------

    private void setButtonsEnabled(boolean enabled) {

        startBtn.setEnabled(enabled);
        completeBtn.setEnabled(enabled);
        proposePartBtn.setEnabled(enabled);
        partsBtn.setEnabled(enabled);
    }

    private static String statusArabic(String status) {

        if (status == null || status.isBlank()) {
            return "غير معروف";
        }

        return switch (status) {
            case "Pending", "Open" -> "بانتظار فني";
            case "Accepted", "Assigned" -> "تم اختيار الفني";
            case "InProgress" -> "جاري التنفيذ";
            case "Completed" -> "مكتمل";
            case "Cancelled" -> "ملغي";
            default -> status;
        };
    }

    private static JLabel lbl(
            String text,
            Font font,
            Color color,
            int x,
            int y,
            int width,
            int height,
            int alignment
    ) {

        JLabel label = new JLabel(text, alignment);

        label.setFont(font);
        label.setForeground(color);

        label.setBounds(
                Theme.px(x),
                Theme.px(y),
                Theme.px(width),
                Theme.px(height)
        );

        return label;
    }
}
