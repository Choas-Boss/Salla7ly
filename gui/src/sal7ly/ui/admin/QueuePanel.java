package sal7ly.ui.admin;

import sal7ly.api.AdminApi;
import sal7ly.model.Models.DocumentQueueItem;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class QueuePanel extends JPanel {
    private final AdminApi api;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Document ID", "Technician", "Technician ID", "Document type", "Category ID", "Submitted"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JLabel pageLabel = AdminStyle.label("Page 1", Theme.medium(12), Theme.MUTED);
    private final FlatButton previous = AdminStyle.button("‹ Previous", FlatButton.Variant.SECONDARY, 13);
    private final FlatButton next = AdminStyle.button("Next ›", FlatButton.Variant.SECONDARY, 13);
    private final FlatButton refresh = AdminStyle.button("Refresh", FlatButton.Variant.GHOST, 13);
    private final FlatButton review = AdminStyle.button("Review document", FlatButton.Variant.PRIMARY, 13);
    private final FlatButton technician = AdminStyle.button("Technician details", FlatButton.Variant.SECONDARY, 13);

    private List<DocumentQueueItem> items = List.of();
    private int page = 1;
    private int total;

    public QueuePanel(AdminApi api) {
        this.api = api;
        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel page = AdminStyle.page();
        page.add(AdminStyle.header("Verification Queue",
                "Review submitted technician documents and update verification decisions."), BorderLayout.NORTH);

        RoundPanel card = AdminStyle.card();
        card.setLayout(new BorderLayout(0, Theme.px(14)));
        card.add(tableSection(), BorderLayout.CENTER);
        card.add(footer(), BorderLayout.SOUTH);
        page.add(card, BorderLayout.CENTER);
        add(page, BorderLayout.CENTER);

        previous.addActionListener(e -> {
            if (this.page > 1) {
                this.page--;
                load();
            }
        });
        next.addActionListener(e -> {
            if (this.page < pages()) {
                this.page++;
                load();
            }
        });
        refresh.addActionListener(e -> load());
        review.addActionListener(e -> openReview());
        technician.addActionListener(e -> {
            DocumentQueueItem item = selected();
            if (item != null) {
                new TechnicianDialog(SwingUtilities.getWindowAncestor(this), this.api,
                        item.technicianId(), this::load).setVisible(true);
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) openReview();
            }
        });

        load();
    }

    private JComponent tableSection() {
        JPanel section = AdminStyle.transparent(new BorderLayout(0, Theme.px(10)));
        JPanel top = AdminStyle.transparent(new BorderLayout());
        top.add(AdminStyle.label("Pending submissions", Theme.bold(16), Theme.INK), BorderLayout.WEST);
        top.add(refresh, BorderLayout.EAST);
        section.add(top, BorderLayout.NORTH);

        AdminStyle.styleTable(table);
        JScrollPane scroll = AdminStyle.scroll(table);
        section.add(scroll, BorderLayout.CENTER);
        return section;
    }

    private JComponent footer() {
        JPanel footer = AdminStyle.transparent(new BorderLayout(Theme.px(10), 0));
        JPanel actions = AdminStyle.transparent(new FlowLayout(FlowLayout.LEFT, Theme.px(8), 0));
        actions.add(review);
        actions.add(technician);
        footer.add(actions, BorderLayout.WEST);

        JPanel paging = AdminStyle.transparent(new FlowLayout(FlowLayout.RIGHT, Theme.px(8), 0));
        paging.add(previous);
        paging.add(pageLabel);
        paging.add(next);
        footer.add(paging, BorderLayout.EAST);
        return footer;
    }

    private void openReview() {
        DocumentQueueItem item = selected();
        if (item != null) {
            new ReviewDialog(SwingUtilities.getWindowAncestor(this), api, item, this::load).setVisible(true);
        }
    }

    private DocumentQueueItem selected() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            sal7ly.ui.components.AppDialog.showMessageDialog(this, "Select a submission first.");
            return null;
        }
        int modelRow = table.convertRowIndexToModel(selectedRow);
        if (modelRow < 0 || modelRow >= items.size()) return null;
        return items.get(modelRow);
    }

    private int pages() {
        return Math.max(1, (int) Math.ceil(total / 20.0));
    }

    private void load() {
        setBusy(true);
        Async.run(() -> api.queue(page), result -> {
            items = result.items() == null ? List.of() : result.items();
            total = result.total();
            model.setRowCount(0);
            for (DocumentQueueItem document : items) {
                model.addRow(new Object[]{document.id(), document.technicianName(), document.technicianId(),
                        document.docType(), document.categoryId() == null ? "-" : document.categoryId(),
                        document.submittedAt()});
            }
            pageLabel.setText("Page " + page + " of " + pages() + "  ·  " + total + " pending");
            setBusy(false);
        }, error -> {
            setBusy(false);
            Async.error(this, error);
        });
    }

    private void setBusy(boolean busy) {
        refresh.setEnabled(!busy);
        review.setEnabled(!busy);
        technician.setEnabled(!busy);
        previous.setEnabled(!busy && page > 1);
        next.setEnabled(!busy && page < pages());
        if (busy) pageLabel.setText("Loading submissions...");
    }
}
