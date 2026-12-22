// ui/ClientDashboard.java
package com.salla7ly.gui.ui;

import com.salla7ly.gui.api.*;
import com.salla7ly.gui.model.RequestDto;
import com.salla7ly.gui.util.ErrorHandler;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class ClientDashboard extends JPanel implements Refreshable {
    private final ApiClient api;
    private final MainFrame frame;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"#", "العنوان", "التخصص", "الحالة", "طوارئ"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton refreshBtn = new JButton("تحديث");
    private final JButton reviewBtn = new JButton("قيّمي الفني");
    private final JButton offersBtn = new JButton("عروض الفنيين");
    private final JButton logoutBtn = new JButton("تسجيل خروج");

    public ClientDashboard(MainFrame frame, ApiClient api) {
        this.frame = frame;
        this.api = api;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("طلباتي");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.CENTER);
        top.add(logoutBtn, BorderLayout.LINE_END);

        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new RequestRenderer());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        bottom.add(refreshBtn);
        bottom.add(reviewBtn);
        bottom.add(offersBtn);

        JPanel south = new JPanel(new BorderLayout());
        south.add(statusLabel, BorderLayout.NORTH);
        south.add(bottom, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> load());
        logoutBtn.addActionListener(e -> {
            TokenStore.clear();
            frame.showScreen("login");
        });
        reviewBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { statusLabel.setText("اختاري طلب الأول"); return; }
            String status = (String) model.getValueAt(row, 3);
            if (!"Completed".equals(status)) {
                statusLabel.setText("التقييم متاح للطلبات المكتملة فقط");
                return;
            }
            frame.openReview((int) model.getValueAt(row, 0));
        });
        offersBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { statusLabel.setText("اختاري طلب الأول"); return; }
            String status = (String) model.getValueAt(row, 3);
            if (!"Open".equalsIgnoreCase(status)) {
                statusLabel.setText("العروض متاحة للطلبات المفتوحة فقط");
                return;
            }
            long requestId = ((Number) model.getValueAt(row, 0)).longValue();
            frame.showOffers(requestId);
        });
    }

    @Override public void onShow() { load(); }

    private void load() {
        statusLabel.setForeground(Color.DARK_GRAY);
        statusLabel.setText("جاري تحميل الطلبات...");
        refreshBtn.setEnabled(false);

        new SwingWorker<List<RequestDto>, Void>() {
            @Override protected List<RequestDto> doInBackground() throws Exception {
                return api.getMyRequests();
            }
            @Override protected void done() {
                refreshBtn.setEnabled(true);
                try {
                    List<RequestDto> list = get();
                    model.setRowCount(0);
                    for (RequestDto r : list) {
                        model.addRow(new Object[]{r.id, r.title, r.category, r.status,
                                r.isEmergency ? "نعم" : "لا"});
                    }
                    statusLabel.setText(list.isEmpty() ? "لا توجد طلبات بعد" : " ");
                } catch (Exception ex) {
                    statusLabel.setForeground(Color.RED);
                    statusLabel.setText(ErrorHandler.messageOf(ex));
                }
            }
        }.execute();
    }

    // الطلبات الطوارئ بتظهر بالأحمر
    private static class RequestRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            boolean emergency = "نعم".equals(t.getValueAt(row, 4));
            if (!sel) c.setForeground(emergency ? new Color(200, 30, 30) : Color.BLACK);
            return c;
        }
    }
}