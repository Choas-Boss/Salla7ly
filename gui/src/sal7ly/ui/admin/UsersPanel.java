package sal7ly.ui.admin;

import sal7ly.api.AdminApi;
import sal7ly.model.Models.AdminUser;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UsersPanel extends JPanel
{
    private final AdminApi api;

    private final DefaultTableModel model =
        new DefaultTableModel(new String[]{"ID", "Name", "Phone", "Role", "Status", "Created"}, 0)
        {
            @Override public boolean isCellEditable(int r, int c)
            {
                return false;
            }
        };

    private final JTable table = new JTable(model);
    private final JComboBox<String> role = new JComboBox<>(new String[]{"All", "Client", "Technician", "Admin"});
    private final JComboBox<String> status = new JComboBox<>(new String[]{"All", "Active", "Suspended", "Deleted"});
    private final JLabel pageLabel = new JLabel(" ");
    private List<AdminUser> items = List.of();
    private int page = 1, total = 0;

    public UsersPanel(AdminApi api)
    {
        this.api = api;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        var top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        var search = new JButton("Search");
        top.add(new JLabel("Role:")); top.add(role);
        top.add(new JLabel("Status:")); top.add(status); top.add(search);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        var prev = new JButton("< Prev");
        var next = new JButton("Next >");
        var suspend = new JButton("Suspend");
        var activate = new JButton("Activate");
        var bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (var c : new JComponent[]{prev, next, suspend, activate, pageLabel}) bottom.add(c);
        add(bottom, BorderLayout.SOUTH);

        search.addActionListener(e -> { page = 1; load(); });
        prev.addActionListener(e -> { if (page > 1) { page--; load(); } });
        next.addActionListener(e -> { if (page < pages()) { page++; load(); } });
        suspend.addActionListener(e -> setStatus("Suspended"));
        activate.addActionListener(e -> setStatus("Active"));
        load();
    }

    private int pages()
    {
        return Math.max(1, (int) Math.ceil(total / 20.0));
    }

    private void setStatus(String newStatus)
    {
        int row = table.getSelectedRow();

        if (row < 0)
        {
            JOptionPane.showMessageDialog(this, "Select a user first.");
            return;
        }

        var u = items.get(row);

        if (JOptionPane.showConfirmDialog(this, newStatus + " " + u.fullName() + "?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;

        Async.run(() -> { api.setAccountStatus(u.id(), newStatus); return true; },
                ok -> load(), err -> Async.error(this, err));
    }

    private void load()
    {
        String r = "All".equals(role.getSelectedItem()) ? null : (String) role.getSelectedItem();
        String s = "All".equals(status.getSelectedItem()) ? null : (String) status.getSelectedItem();

        Async.run(() -> api.users(r, s, page), res -> {
            items = res.items();
            total = res.total();
            model.setRowCount(0);
            for (var u : items)
                model.addRow(new Object[]{u.id(), u.fullName(), u.phone(), u.role(), u.status(), u.createdAt()});
            pageLabel.setText("Page " + page + " / " + pages() + "  (" + total + " users)");
        }, err -> Async.error(this, err));
    }
}