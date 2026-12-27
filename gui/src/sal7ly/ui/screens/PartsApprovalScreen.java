package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.components.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PartsApprovalScreen extends JPanel {

    public static class PartItem {
        public String name, status;
        public double unitPrice;
        public int quantity;
        public PartItem(String name, double unitPrice, int quantity, String status) {
            this.name = name; this.unitPrice = unitPrice; this.quantity = quantity; this.status = status;
        }
        public double total() { return unitPrice * quantity; }
    }

    public static final List<PartItem> MOCK_PARTS = new ArrayList<>(List.of(
            new PartItem("خرطوم صرف مطبخ مرن 1.5 متر", 80, 1, "Approved"),
            new PartItem("محبس زاوية ستانلس", 120, 1, "Proposed"),
            new PartItem("جوان مانع تسريب", 30, 2, "Proposed")
    ));

    private static final double ACCEPTED_OFFER_PRICE = 200;
    private final Runnable onBack;

    private JLabel offerPriceLbl, approvedLbl, pendingLbl, totalLbl;
    private DefaultTableModel tableModel;
    private JTable table;
    private FlatButton approveBtn, rejectBtn;

    public PartsApprovalScreen(Runnable onBack) {
        this.onBack = onBack;
        setLayout(null);
        setOpaque(false);

        buildLayout();
        renderData();
    }

    private void buildLayout() {
        add(lbl("قطع الغيار والموافقة على التكلفة", Theme.bold(24), Theme.INK, 728, 104, 600, 34, JLabel.RIGHT));

        RoundPanel summaryCard = new RoundPanel(Theme.NAVY, null, 16);
        summaryCard.setBounds(Theme.px(112), Theme.px(154), Theme.px(1216), Theme.px(116));

        offerPriceLbl = lbl("", Theme.medium(15), Theme.CHIP, 900, 38, 280, 30, JLabel.RIGHT);
        approvedLbl   = lbl("", Theme.medium(15), Theme.CHIP, 600, 38, 280, 30, JLabel.RIGHT);
        pendingLbl    = lbl("", Theme.medium(15), Theme.CHIP, 320, 38, 260, 30, JLabel.RIGHT);
        totalLbl      = lbl("", Theme.bold(20), Color.WHITE, 36, 36, 260, 34, JLabel.LEFT);

        summaryCard.add(offerPriceLbl);
        summaryCard.add(approvedLbl);
        summaryCard.add(pendingLbl);
        summaryCard.add(totalLbl);
        add(summaryCard);

        RoundPanel tableCard = new RoundPanel(Theme.SURFACE, Theme.LINE, 16);
        tableCard.setBounds(Theme.px(112), Theme.px(290), Theme.px(1216), Theme.px(440));

        String[] cols = {"الحالة", "الإجمالي", "الكمية", "سعر الوحدة", "اسم القطعة"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(Theme.regular(14));
        table.setRowHeight(Theme.px(36));
        table.getTableHeader().setFont(Theme.bold(14));
        table.getSelectionModel().addListSelectionListener(e -> updateDecisionButtons());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(Theme.px(24), Theme.px(24), Theme.px(1168), Theme.px(392));
        tableCard.add(scroll);
        add(tableCard);

        approveBtn = new FlatButton("موافقة (Approve)", FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        approveBtn.setBounds(Theme.px(112), Theme.px(754), Theme.px(190), Theme.px(48));
        approveBtn.addActionListener(e -> decideSelected("Approved"));
        add(approveBtn);

        rejectBtn = new FlatButton("رفض (Reject)", FlatButton.Variant.DANGER, Theme.R_CTRL, 15);
        rejectBtn.setBounds(Theme.px(318), Theme.px(754), Theme.px(170), Theme.px(48));
        rejectBtn.addActionListener(e -> decideSelected("Rejected"));
        add(rejectBtn);

        FlatButton backBtn = new FlatButton("رجوع لمتابعة الحجز", FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
        backBtn.setBounds(Theme.px(1138), Theme.px(754), Theme.px(190), Theme.px(48));
        backBtn.addActionListener(e -> { if (onBack != null) onBack.run(); });
        add(backBtn);
    }

    private void renderData() {
        double approved = 0, pending = 0;
        tableModel.setRowCount(0);
        for (PartItem p : MOCK_PARTS) {
            if ("Approved".equals(p.status)) approved += p.total();
            else if ("Proposed".equals(p.status)) pending += p.total();

            tableModel.addRow(new Object[]{
                    p.status, String.format("%.0f ج.م", p.total()),
                    p.quantity, String.format("%.0f ج.م", p.unitPrice), p.name
            });
        }
        offerPriceLbl.setText(String.format("العرض الأساسي: %.0f ج.م", ACCEPTED_OFFER_PRICE));
        approvedLbl.setText(String.format("قطع موافق عليها: %.0f ج.م", approved));
        pendingLbl.setText(String.format("قطع معلقة: %.0f ج.م", pending));
        totalLbl.setText(String.format("الإجمالي: %.0f ج.م", ACCEPTED_OFFER_PRICE + approved));
        updateDecisionButtons();
    }

    private void updateDecisionButtons() {
        int row = table.getSelectedRow();
        boolean canDecide = row >= 0 && "Proposed".equals(MOCK_PARTS.get(row).status);
        approveBtn.setEnabled(canDecide);
        rejectBtn.setEnabled(canDecide);
    }

    private void decideSelected(String decision) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        MOCK_PARTS.get(row).status = decision;
        renderData();
    }

    private static JLabel lbl(String text, Font f, Color c, int x, int y, int w, int h, int align) {
        JLabel l = new JLabel(text, align);
        l.setFont(f);
        l.setForeground(c);
        l.setBounds(Theme.px(x), Theme.px(y), Theme.px(w), Theme.px(h));
        return l;
    }
}