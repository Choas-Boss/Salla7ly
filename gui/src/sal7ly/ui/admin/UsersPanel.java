package sal7ly.ui.admin;

import sal7ly.api.AdminApi;
import sal7ly.model.Models.AdminUser;
import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UsersPanel extends JPanel {

    private final AdminApi api;

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"User ID", "Full name", "Phone", "Role", "Status", "Created"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    private final JComboBox<String> role =
            new JComboBox<>(new String[]{"All", "Client", "Technician", "Admin"});

    private final JComboBox<String> status =
            new JComboBox<>(new String[]{"All", "Active", "Suspended", "Deleted"});

    private final JLabel pageLabel =
            AdminStyle.label("Page 1", Theme.medium(12), Theme.MUTED);

    private final FlatButton search =
            AdminStyle.button("Apply filters", FlatButton.Variant.PRIMARY, 13);

    private final FlatButton previous =
            AdminStyle.button("‹ Previous", FlatButton.Variant.SECONDARY, 13);

    private final FlatButton next =
            AdminStyle.button("Next ›", FlatButton.Variant.SECONDARY, 13);

    private final FlatButton technicianDetails =
            AdminStyle.button("Technician Details / Verify",
                    FlatButton.Variant.PRIMARY, 13);

    private final FlatButton suspend =
            AdminStyle.button("Suspend account", FlatButton.Variant.DANGER, 13);

    private final FlatButton activate =
            AdminStyle.button("Activate account", FlatButton.Variant.SECONDARY, 13);

    private List<AdminUser> items = List.of();

    private int page = 1;
    private int total;

    public UsersPanel(AdminApi api) {
        this.api = api;

        setLayout(new BorderLayout());
        setOpaque(false);

        JPanel page = AdminStyle.page();

        page.add(AdminStyle.header(
                "Platform Users",
                "Find accounts, review their current status, and manage access."
        ), BorderLayout.NORTH);

        JPanel content = AdminStyle.transparent(
                new BorderLayout(0, Theme.px(14))
        );

        content.add(filters(), BorderLayout.NORTH);

        RoundPanel tableCard = AdminStyle.card();
        tableCard.setLayout(new BorderLayout(0, Theme.px(14)));

        tableCard.add(
                AdminStyle.label("User directory", Theme.bold(16), Theme.INK),
                BorderLayout.NORTH
        );

        AdminStyle.styleTable(table);
        tableCard.add(AdminStyle.scroll(table), BorderLayout.CENTER);
        tableCard.add(footer(), BorderLayout.SOUTH);

        content.add(tableCard, BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);
        add(page, BorderLayout.CENTER);

        // Apply filters.
        search.addActionListener(e -> {
            pageNumberReset();
            load();
        });

        // Pagination.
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

        // Account management.
        suspend.addActionListener(e -> setStatus("Suspended"));
        activate.addActionListener(e -> setStatus("Active"));

        // Technician verification.
        technicianDetails.addActionListener(e -> openTechnicianDetails());

        // Enable the technician button only when a technician is selected.
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateTechnicianDetailsButton();
            }
        });

        load();
    }

    private JComponent filters() {
        RoundPanel panel = new RoundPanel(
                Theme.SURFACE,
                Theme.LINE,
                Theme.R_CARD
        );

        panel.setLayout(new FlowLayout(
                FlowLayout.LEFT,
                Theme.px(14),
                Theme.px(12)
        ));

        JLabel roleLabel =
                AdminStyle.label("Role", Theme.medium(12), Theme.MUTED);

        JLabel statusLabel =
                AdminStyle.label("Account status", Theme.medium(12), Theme.MUTED);

        AdminStyle.styleCombo(role);
        AdminStyle.styleCombo(status);

        panel.add(roleLabel);
        panel.add(role);

        panel.add(statusLabel);
        panel.add(status);

        panel.add(search);

        return panel;
    }

    private JComponent footer() {
        JPanel footer = AdminStyle.transparent(
                new BorderLayout(Theme.px(10), 0)
        );

        JPanel actions = AdminStyle.transparent(
                new FlowLayout(FlowLayout.LEFT, Theme.px(8), 0)
        );

        actions.add(technicianDetails);
        actions.add(suspend);
        actions.add(activate);

        footer.add(actions, BorderLayout.WEST);

        JPanel paging = AdminStyle.transparent(
                new FlowLayout(FlowLayout.RIGHT, Theme.px(8), 0)
        );

        paging.add(previous);
        paging.add(pageLabel);
        paging.add(next);

        footer.add(paging, BorderLayout.EAST);

        return footer;
    }

    private void openTechnicianDetails() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow < 0) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    "Select a technician first."
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        if (modelRow < 0 || modelRow >= items.size()) {
            return;
        }

        AdminUser user = items.get(modelRow);

        if (!"Technician".equalsIgnoreCase(user.role())) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    "Please select a technician account."
            );
            return;
        }

        new TechnicianDialog(
                SwingUtilities.getWindowAncestor(this),
                api,
                user.id(),
                this::load
        ).setVisible(true);
    }

    private void updateTechnicianDetailsButton() {
        int selectedRow = table.getSelectedRow();

        boolean technicianSelected = false;

        if (selectedRow >= 0) {
            int modelRow = table.convertRowIndexToModel(selectedRow);

            if (modelRow >= 0 && modelRow < items.size()) {
                technicianSelected =
                        "Technician".equalsIgnoreCase(items.get(modelRow).role());
            }
        }

        technicianDetails.setEnabled(
                search.isEnabled() && technicianSelected
        );
    }

    private void pageNumberReset() {
        page = 1;
    }

    private int pages() {
        return Math.max(1, (int) Math.ceil(total / 20.0));
    }

    private void setStatus(String newStatus) {
        int selectedRow = table.getSelectedRow();

        if (selectedRow < 0) {
            sal7ly.ui.components.AppDialog.showMessageDialog(
                    this,
                    "Select a user first."
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);

        if (modelRow < 0 || modelRow >= items.size()) {
            return;
        }

        AdminUser user = items.get(modelRow);

        int answer = sal7ly.ui.components.AppDialog.showConfirmDialog(
                this,
                newStatus + " the account for " + user.fullName() + "?",
                "Confirm account change",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        setActionsEnabled(false);

        Async.run(() -> {
            api.setAccountStatus(user.id(), newStatus);
            return true;
        }, ok -> load(), error -> {
            setActionsEnabled(true);
            Async.error(this, error);
        });
    }

    private void load() {
        setActionsEnabled(false);

        String selectedRole =
                "All".equals(role.getSelectedItem())
                        ? null
                        : (String) role.getSelectedItem();

        String selectedStatus =
                "All".equals(status.getSelectedItem())
                        ? null
                        : (String) status.getSelectedItem();

        Async.run(() -> api.users(selectedRole, selectedStatus, page), result -> {

            items = result.items() == null
                    ? List.of()
                    : result.items();

            total = result.total();

            model.setRowCount(0);

            for (AdminUser user : items) {
                model.addRow(new Object[]{
                        user.id(),
                        user.fullName(),
                        user.phone(),
                        user.role(),
                        user.status(),
                        user.createdAt()
                });
            }

            pageLabel.setText(
                    "Page " + page + " of " + pages()
                            + "  ·  " + total + " users"
            );

            setActionsEnabled(true);

            previous.setEnabled(page > 1);
            next.setEnabled(page < pages());

        }, error -> {
            setActionsEnabled(true);
            Async.error(this, error);
        });
    }

    private void setActionsEnabled(boolean enabled) {
        search.setEnabled(enabled);
        role.setEnabled(enabled);
        status.setEnabled(enabled);

        suspend.setEnabled(enabled);
        activate.setEnabled(enabled);

        previous.setEnabled(enabled && page > 1);
        next.setEnabled(enabled && page < pages());

        updateTechnicianDetailsButton();

        if (!enabled) {
            pageLabel.setText("Loading users...");
        }
    }
}