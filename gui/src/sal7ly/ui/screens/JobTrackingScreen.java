package sal7ly.ui.screens;

import sal7ly.api.JobsApi;
import sal7ly.api.JobsApi.JobDto;
import sal7ly.api.JobsApi.StatusHistoryDto;
import sal7ly.ui.Theme;
import sal7ly.ui.admin.Async;
import sal7ly.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class JobTrackingScreen extends JPanel {

    private final JobsApi jobsApi;
    private final int requestId;
    private final boolean isTechnician;
    private final TopNav.Listener router;
    private final Runnable onOpenParts;

    private JLabel statusBadgeLabel;
    private JLabel detailsLabel;
    private JPanel timelinePanel;
    private FlatButton startBtn, completeBtn, proposePartBtn, partsBtn;

    public JobTrackingScreen(JobsApi jobsApi, int requestId, boolean isTechnician,
                             TopNav.Listener router, Runnable onOpenParts) {
        this.jobsApi = jobsApi;
        this.requestId = requestId;
        this.isTechnician = isTechnician;
        this.router = router;
        this.onOpenParts = onOpenParts;

        setLayout(null);
        setBackground(Theme.PAGE);
        setPreferredSize(new Dimension(Theme.px(Theme.WIDTH), Theme.px(Theme.HEIGHT)));

        buildLayout();
        loadJob();
    }

    private void buildLayout() {
        TopNav nav = new TopNav(isTechnician ? "jobs" : "orders", !isTechnician, router);
        nav.setBounds(0, 0, Theme.px(1440), Theme.px(69));
        add(nav);

        Footer footer = new Footer();
        footer.setBounds(0, Theme.px(931), Theme.px(1440), Theme.px(93));
        add(footer);

        // Breadcrumb
        add(lbl("متابعة الحجز #" + requestId, Theme.bold(12), Theme.INK, 1080, 100, 248, 22, JLabel.RIGHT));

        // Navy Header Card
        RoundPanel banner = new RoundPanel(Theme.NAVY, null, 16);
        banner.setBounds(Theme.px(112), Theme.px(136), Theme.px(1216), Theme.px(140));
        banner.add(lbl("متابعة حالة الطلب", Theme.bold(28), Color.WHITE, 780, 28, 396, 40, JLabel.RIGHT));
        detailsLabel = lbl("جاري تحميل بيانات الطلب...", Theme.regular(14), Theme.CHIP, 400, 76, 776, 28, JLabel.RIGHT);
        banner.add(detailsLabel);

        statusBadgeLabel = lbl("...", Theme.bold(14), Color.WHITE, 40, 48, 180, 36, JLabel.CENTER);
        statusBadgeLabel.setOpaque(true);
        statusBadgeLabel.setBackground(new Color(0x1D4ED8));
        banner.add(statusBadgeLabel);
        add(banner);

        // Timeline Card
        RoundPanel card = new RoundPanel(Theme.SURFACE, Theme.LINE, 16);
        card.setBounds(Theme.px(112), Theme.px(296), Theme.px(1216), Theme.px(440));
        card.add(lbl("مراحل التنفيذ (Status History)", Theme.bold(18), Theme.INK, 820, 24, 360, 28, JLabel.RIGHT));

        timelinePanel = new JPanel();
        timelinePanel.setLayout(new BoxLayout(timelinePanel, BoxLayout.Y_AXIS));
        timelinePanel.setOpaque(false);
        timelinePanel.setBounds(Theme.px(36), Theme.px(70), Theme.px(1144), Theme.px(340));
        card.add(timelinePanel);
        add(card);

        // Action Buttons
        startBtn = new FlatButton("بدء الشغل (Start Job)", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        startBtn.setBounds(Theme.px(112), Theme.px(760), Theme.px(210), Theme.px(48));
        startBtn.addActionListener(e -> runAction(() -> jobsApi.startJob(requestId)));
        add(startBtn);

        completeBtn = new FlatButton("إنهاء الشغل (Complete)", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        completeBtn.setBounds(Theme.px(112), Theme.px(760), Theme.px(210), Theme.px(48));
        completeBtn.addActionListener(e -> runAction(() -> jobsApi.completeJob(requestId)));
        add(completeBtn);

        proposePartBtn = new FlatButton("إضافة قطعة غيار", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        proposePartBtn.setBounds(Theme.px(338), Theme.px(760), Theme.px(190), Theme.px(48));
        proposePartBtn.addActionListener(e -> openProposePartDialog());
        add(proposePartBtn);

        partsBtn = new FlatButton("قطع الغيار والتكلفة", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        partsBtn.setBounds(Theme.px(112), Theme.px(760), Theme.px(210), Theme.px(48));
        partsBtn.addActionListener(e -> { if (onOpenParts != null) onOpenParts.run(); });
        add(partsBtn);

        FlatButton refreshBtn = new FlatButton("تحديث", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        refreshBtn.setBounds(Theme.px(1208), Theme.px(760), Theme.px(120), Theme.px(48));
        refreshBtn.addActionListener(e -> loadJob());
        add(refreshBtn);
    }

    private void loadJob() {
        Async.run(() -> jobsApi.getJob(requestId), this::renderJob, err -> Async.error(this, err));
    }

    private void runAction(java.util.function.Supplier<JobDto> call) {
        setButtonsEnabled(false);
        Async.run(call, job -> {
            setButtonsEnabled(true);
            renderJob(job);
        }, err -> {
            setButtonsEnabled(true);
            Async.error(this, err);
        });
    }

    private void renderJob(JobDto job) {
        statusBadgeLabel.setText(job.status());
        detailsLabel.setText(String.format("%s  ·  الفني: %s  ·  السعر المتفق عليه: %.0f ج.م",
                job.title() != null ? job.title() : "طلب #" + job.requestId(),
                job.technicianName() != null ? job.technicianName() : "-",
                job.acceptedPrice()));

        timelinePanel.removeAll();
        List<StatusHistoryDto> history = job.history();
        if (history != null && !history.isEmpty()) {
            for (StatusHistoryDto h : history) {
                JLabel item = new JLabel(String.format("✓  %s  ←  %s   (%s)",
                        h.fromStatus() == null ? "جديد" : h.fromStatus(),
                        h.toStatus(),
                        h.changedAt() != null ? h.changedAt() : ""), JLabel.RIGHT);
                item.setFont(Theme.medium(15));
                item.setForeground(Theme.INK);
                item.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
                timelinePanel.add(item);
            }
        } else {
            JLabel empty = new JLabel("الحالة الحالية: " + job.status(), JLabel.RIGHT);
            empty.setFont(Theme.medium(15));
            timelinePanel.add(empty);
        }
        timelinePanel.revalidate();
        timelinePanel.repaint();

        String st = job.status() == null ? "" : job.status();
        startBtn.setVisible(isTechnician && "Accepted".equalsIgnoreCase(st));
        completeBtn.setVisible(isTechnician && "InProgress".equalsIgnoreCase(st));
        proposePartBtn.setVisible(isTechnician && "InProgress".equalsIgnoreCase(st));
        partsBtn.setVisible(!isTechnician);
    }

    private void openProposePartDialog() {
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField qtyField = new JTextField("1");
        Object[] msg = {"اسم القطعة:", nameField, "سعر الوحدة (ج.م):", priceField, "الكمية:", qtyField};

        int ok = JOptionPane.showConfirmDialog(this, msg, "اقتراح قطعة غيار", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            String name = nameField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int qty = Integer.parseInt(qtyField.getText().trim());
            Async.run(() -> jobsApi.proposePart(requestId, name, price, qty),
                    part -> JOptionPane.showMessageDialog(this, "تم إرسال القطعة للعميل للموافقة"),
                    err -> Async.error(this, err));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "أدخل أرقام صحيحة للسعر والكمية");
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        startBtn.setEnabled(enabled);
        completeBtn.setEnabled(enabled);
        proposePartBtn.setEnabled(enabled);
    }

    private static JLabel lbl(String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text, align);
        l.setFont(f);
        l.setForeground(c);
        l.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        return l;
    }
}
