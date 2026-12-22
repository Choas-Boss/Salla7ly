package com.salla7ly.gui.ui;

import com.salla7ly.gui.api.ApiClient;
import com.salla7ly.gui.api.ApiException;
import com.salla7ly.gui.model.OfferDto;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class OfferComparisonPanel extends JPanel {

    private final ApiClient api;
    private final long requestId;
    private final Runnable onBack;
    private final Runnable onAccepted;

    private final OffersTableModel tableModel = new OffersTableModel();
    private final JTable table = new JTable(tableModel);
    private final JButton acceptButton = new JButton("قبول العرض المختار");
    private final JButton refreshButton = new JButton("تحديث");
    private final JButton backButton = new JButton("رجوع");
    private final JLabel statusLabel = new JLabel(" ");

    public OfferComparisonPanel(ApiClient api, long requestId, Runnable onBack, Runnable onAccepted) {
        this.api = api;
        this.requestId = requestId;
        this.onBack = onBack;
        this.onAccepted = onAccepted;

        applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("عروض الفنيين على طلبك");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);

        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSorter(new TableRowSorter<>(tableModel)); // اضغط على عنوان العمود للترتيب
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        south.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.applyComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        buttons.add(acceptButton);
        buttons.add(refreshButton);
        buttons.add(backButton);
        south.add(statusLabel, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        acceptButton.addActionListener(e -> acceptSelected());
        refreshButton.addActionListener(e -> loadOffers());
        backButton.addActionListener(e -> { if (onBack != null) onBack.run(); });

        updateButtons();
        loadOffers();
    }

    public void refresh() { loadOffers(); }

    // زرار القبول يشتغل بس على عرض حالته Pending
    private void updateButtons() {
        int row = table.getSelectedRow();
        boolean pending = row >= 0 && "Pending".equals(
                tableModel.getOffer(table.convertRowIndexToModel(row)).getStatus());
        acceptButton.setEnabled(pending);
    }

    private void setBusy(boolean busy, String message) {
        if (busy) acceptButton.setEnabled(false); else updateButtons();
        refreshButton.setEnabled(!busy);
        table.setEnabled(!busy);
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        statusLabel.setText(message == null ? " " : message);
    }

    private void loadOffers() {
        setBusy(true, "جاري تحميل العروض...");
        new SwingWorker<List<OfferDto>, Void>() {
            @Override protected List<OfferDto> doInBackground() throws Exception {
                return api.getOffersForRequest(requestId);
            }
            @Override protected void done() {
                try {
                    List<OfferDto> offers = get();
                    tableModel.setOffers(offers);
                    setBusy(false, offers.isEmpty() ? "مفيش عروض لسه على الطلب ده." : " ");
                } catch (Exception ex) {
                    setBusy(false, " ");
                    showError(ex);
                }
            }
        }.execute();
    }

    private void acceptSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return;
        OfferDto offer = tableModel.getOffer(table.convertRowIndexToModel(viewRow));

        int choice = JOptionPane.showConfirmDialog(this,
                "تقبل عرض " + offer.getTechnicianName() + " بسعر " + offer.getPrice() + " جنيه؟\n"
                        + "بعد القبول هيتقفل باقي العروض.",
                "تأكيد القبول", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        setBusy(true, "جاري قبول العرض...");
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                api.acceptOffer(offer.getId());
                return null;
            }
            @Override protected void done() {
                try {
                    get();
                    setBusy(false, " ");
                    JOptionPane.showMessageDialog(OfferComparisonPanel.this,
                            "تم قبول العرض. الفني هيوصله عنوانك دلوقتي.");
                    if (onAccepted != null) onAccepted.run();
                } catch (Exception ex) {
                    setBusy(false, " ");
                    showError(ex);
                    if (isConflict(ex)) loadOffers(); // حد قبل قبلك: حدّث القائمة
                }
            }
        }.execute();
    }

    private static Throwable root(Throwable t) {
        return (t instanceof ExecutionException && t.getCause() != null) ? t.getCause() : t;
    }

    private static boolean isConflict(Throwable t) {
        Throwable c = root(t);
        return c instanceof ApiException && ((ApiException) c).getStatus() == 409;
    }

    private void showError(Throwable t) {
        Throwable c = root(t);
        String msg = isConflict(t)
                ? "العرض ده اتغير أو الطلب اتقبل له عرض قبل كده. هنحدّث القائمة."
                : (c.getMessage() != null ? c.getMessage() : "حصل خطأ غير متوقع.");
        JOptionPane.showMessageDialog(this, msg, "خطأ", JOptionPane.ERROR_MESSAGE);
    }

    // ---------- Table model ----------
    private static class OffersTableModel extends AbstractTableModel {
        private final String[] cols = {"الفني", "السعر (جنيه)", "المدة (ساعات)", "التقييم", "الحالة", "ملاحظة"};
        private List<OfferDto> offers = new ArrayList<>();

        void setOffers(List<OfferDto> list) { offers = new ArrayList<>(list); fireTableDataChanged(); }
        OfferDto getOffer(int i) { return offers.get(i); }

        @Override public int getRowCount() { return offers.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override public Class<?> getColumnClass(int c) {
            switch (c) {
                case 1: return java.math.BigDecimal.class;
                case 2: return Integer.class;
                case 3: return Double.class;
                default: return String.class;
            }
        }

        @Override public Object getValueAt(int r, int c) {
            OfferDto o = offers.get(r);
            switch (c) {
                case 0: return o.getTechnicianName();
                case 1: return o.getPrice();
                case 2: return o.getEstimatedHours();
                case 3: return o.getAverageRating();
                case 4: return statusAr(o.getStatus());
                default: return o.getNote() == null ? "" : o.getNote();
            }
        }

        private static String statusAr(String s) {
            if (s == null) return "";
            switch (s) {
                case "Pending":  return "في الانتظار";
                case "Accepted": return "مقبول";
                case "Rejected": return "مقفول";
                default:         return s;
            }
        }
    }
}