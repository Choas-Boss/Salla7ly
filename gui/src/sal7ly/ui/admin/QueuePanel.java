package sal7ly.ui.admin;

import sal7ly.api.AdminApi;
import sal7ly.model.Models.DocumentQueueItem;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class QueuePanel extends JPanel
{
    private final AdminApi api;

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Doc ID", "Technician", "Technician ID", "Type", "Category ID", "Submitted"}, 0) 
    {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable table = new JTable(model);
    private final JLabel pageLabel = new JLabel(" ");
    private List<DocumentQueueItem> items = List.of();
    private int page = 1, total = 0;

    public QueuePanel(AdminApi api)
    {
        this.api = api;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        var prev = new JButton("< Prev");
        var next = new JButton("Next >");
        var refresh = new JButton("Refresh");
        var review = new JButton("Review document");
        var tech = new JButton("Technician details");
        var bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (var c : new JComponent[]{prev, next, refresh, review, tech, pageLabel}) bar.add(c);
        add(bar, BorderLayout.SOUTH);

        prev.addActionListener(e -> { if (page > 1) { page--; load(); } });
        next.addActionListener(e -> { if (page < pages()) { page++; load(); } });
        refresh.addActionListener(e -> load());
        review.addActionListener(e -> openReview());
        tech.addActionListener(e -> {
            var item = selected();
            if (item != null)
                new TechnicianDialog(SwingUtilities.getWindowAncestor(this), api, item.technicianId(), this::load).setVisible(true);
        });

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) openReview(); }
        });

        load();
    }

    private void openReview()
    {
        var item = selected();

        if (item != null)
            new ReviewDialog(SwingUtilities.getWindowAncestor(this), api, item, this::load).setVisible(true);
    }

    private DocumentQueueItem selected()
    {
        int row = table.getSelectedRow();

        if (row < 0)
        {
            JOptionPane.showMessageDialog(this, "Select a row first.");
            return null;
        }

        return items.get(row);
    }

    private int pages()
    {
        return Math.max(1, (int) Math.ceil(total / 20.0));
    }

    private void load()
    {
        Async.run(() -> api.queue(page), r -> {
            items = r.items();
            total = r.total();
            model.setRowCount(0);

            for (var d : items)
                model.addRow(new Object[]{d.id(), d.technicianName(), d.technicianId(), d.docType(),
                        d.categoryId() == null ? "-" : d.categoryId(), d.submittedAt()});

            pageLabel.setText("Page " + page + " / " + pages() + "  (" + total + " pending)");
        }, err -> Async.error(this, err));
    }
}