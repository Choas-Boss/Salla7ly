package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class JobTrackingScreen extends JPanel {

    private final int requestId;
    private boolean isTechnician;
    private final Runnable onOpenParts;

    private String status = "Accepted"; // Accepted -> InProgress -> Completed
    private final List<String> history = new ArrayList<>(List.of(
            "✓  تم تأكيد الحجز (Accepted)  —  03:15 م"
    ));

    private JLabel statusBadgeLabel;
    private JLabel detailsLabel;
    private JPanel timelinePanel;
    private FlatButton startBtn, completeBtn, proposePartBtn, partsBtn, switchRoleBtn;

    public JobTrackingScreen(int requestId, boolean isTechnician, Runnable onOpenParts) {
        this.requestId = requestId;
        this.isTechnician = isTechnician;
        this.onOpenParts = onOpenParts;

        setLayout(null);
        setOpaque(false);

        buildLayout();
        renderJob();
    }

    private void buildLayout() {
        add(lbl("لوحة المتابعة  ‹  متابعة الحجز #" + requestId, Theme.bold(12), Theme.INK, 980, 100, 348, 22, JLabel.RIGHT));

        // Navy Header Card
        RoundPanel banner = new RoundPanel(Theme.NAVY, null, 16);
        banner.setBounds(Theme.px(112), Theme.px(136), Theme.px(1216), Theme.px(140));
        banner.add(lbl("تسريب مياه تحت حوض المطبخ", Theme.bold(28), Color.WHITE, 680, 28, 496, 40, JLabel.RIGHT));
        detailsLabel = lbl("الفني: م. أحمد عبد الرحمن  ·  العميل: سارة محمود  ·  السعر المتفق عليه: 280 ج.م",
                Theme.regular(14), Theme.CHIP, 400, 76, 776, 28, JLabel.RIGHT);
        banner.add(detailsLabel);

        statusBadgeLabel = lbl("", Theme.bold(14), Color.WHITE, 40, 48, 180, 36, JLabel.CENTER);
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
        startBtn.addActionListener(e -> {
            status = "InProgress";
            history.add("✓  بدأ الفني الشغل (InProgress)  —  04:05 م");
            renderJob();
        });
        add(startBtn);

        completeBtn = new FlatButton("إنهاء الشغل (Complete)", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        completeBtn.setBounds(Theme.px(112), Theme.px(760), Theme.px(210), Theme.px(48));
        completeBtn.addActionListener(e -> {
            status = "Completed";
            history.add("✓  تم إنهاء الشغل (Completed)  —  05:00 م");
            renderJob();
        });
        add(completeBtn);

        proposePartBtn = new FlatButton("إضافة قطعة غيار", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        proposePartBtn.setBounds(Theme.px(338), Theme.px(760), Theme.px(190), Theme.px(48));
        proposePartBtn.addActionListener(e -> openProposePartDialog());
        add(proposePartBtn);

        partsBtn = new FlatButton("قطع الغيار والتكلفة", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        partsBtn.setBounds(Theme.px(112), Theme.px(760), Theme.px(210), Theme.px(48));
        partsBtn.addActionListener(e -> { if (onOpenParts != null) onOpenParts.run(); });
        add(partsBtn);

        switchRoleBtn = new FlatButton("", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 14);
        switchRoleBtn.setBounds(Theme.px(1088), Theme.px(760), Theme.px(240), Theme.px(48));
        switchRoleBtn.addActionListener(e -> {
            isTechnician = !isTechnician;
            renderJob();
        });
        add(switchRoleBtn);
    }

    private void renderJob() {
        statusBadgeLabel.setText(status);
        switchRoleBtn.setText(isTechnician ? "عرض كـ عميل (للتجربة)" : "عرض كـ فني (للتجربة)");

        timelinePanel.removeAll();
        for (String h : history) {
            JLabel item = new JLabel(h, JLabel.RIGHT);
            item.setFont(Theme.medium(16));
            item.setForeground(Theme.INK);
            item.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            timelinePanel.add(item);
        }
        timelinePanel.revalidate();
        timelinePanel.repaint();

        startBtn.setVisible(isTechnician && "Accepted".equals(status));
        completeBtn.setVisible(isTechnician && "InProgress".equals(status));
        proposePartBtn.setVisible(isTechnician && "InProgress".equals(status));
        partsBtn.setVisible(!isTechnician);
    }

    private void openProposePartDialog() {
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField qtyField = new JTextField("1");
        Object[] msg = {"اسم القطعة:", nameField, "سعر الوحدة (ج.م):", priceField, "الكمية:", qtyField};
        if (JOptionPane.showConfirmDialog(this, msg, "اقتراح قطعة غيار", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            PartsApprovalScreen.MOCK_PARTS.add(new PartsApprovalScreen.PartItem(
                    nameField.getText().trim().isEmpty() ? "قطعة جديدة" : nameField.getText().trim(),
                    Double.parseDouble(priceField.getText().trim()),
                    Integer.parseInt(qtyField.getText().trim()),
                    "Proposed"
            ));
            JOptionPane.showMessageDialog(this, "تمت إضافة القطعة (حالتها Proposed) — تقدري تشوفيها في شاشة العميل!");
        }
    }

    private static JLabel lbl(String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text, align);
        l.setFont(f);
        l.setForeground(c);
        l.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        return l;
    }
}