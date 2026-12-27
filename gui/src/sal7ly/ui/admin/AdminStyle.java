package sal7ly.ui.admin;

import sal7ly.ui.Theme;
import sal7ly.ui.components.FlatButton;
import sal7ly.ui.components.RoundPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/** Shared visual helpers for the admin screens. */
final class AdminStyle {
    private AdminStyle() { }

    static JPanel page() {
        JPanel panel = new JPanel(new BorderLayout(0, Theme.px(22)));
        panel.setOpaque(true);
        panel.setBackground(Theme.PAGE);
        panel.setBorder(new EmptyBorder(Theme.px(28), Theme.px(32), Theme.px(28), Theme.px(32)));
        return panel;
    }

    static JPanel header(String title, String subtitle) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel heading = label(title, Theme.bold(28), Theme.INK);
        JLabel description = label(subtitle, Theme.regular(14), Theme.MUTED);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(Theme.px(7)));
        panel.add(description);
        return panel;
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static RoundPanel card() {
        RoundPanel panel = new RoundPanel(Theme.SURFACE, Theme.LINE, Theme.R_CARD);
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(Theme.px(18), Theme.px(18), Theme.px(18), Theme.px(18)));
        return panel;
    }

    static FlatButton button(String text, FlatButton.Variant variant, int fontSize) {
        return new FlatButton(text, variant, Theme.R_CTRL, fontSize);
    }

    static void styleTable(JTable table) {
        table.setFont(Theme.regular(13));
        table.setForeground(Theme.INK);
        table.setBackground(Theme.SURFACE);
        table.setSelectionBackground(Theme.CHIP);
        table.setSelectionForeground(Theme.NAVY);
        table.setRowHeight(Theme.px(48));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.bold(12));
        header.setForeground(Theme.MUTED);
        header.setBackground(Theme.PAGE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, Theme.px(44)));

        DefaultTableCellRenderer bodyRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable source, Object value,
                                                           boolean selected, boolean focused, int row, int column) {
                super.getTableCellRendererComponent(source, value, selected, focused, row, column);
                setFont(Theme.regular(13));
                setForeground(selected ? Theme.NAVY : Theme.INK);
                setBackground(selected ? Theme.CHIP : Theme.SURFACE);
                setBorder(BorderFactory.createEmptyBorder(0, Theme.px(12), 0, Theme.px(12)));
                setHorizontalAlignment(SwingConstants.LEFT);
                return this;
            }
        };
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(bodyRenderer);
        }

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setFont(Theme.bold(12));
        headerRenderer.setForeground(Theme.MUTED);
        headerRenderer.setBackground(Theme.PAGE);
        headerRenderer.setBorder(BorderFactory.createEmptyBorder(0, Theme.px(12), 0, Theme.px(12)));
        headerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        header.setDefaultRenderer(headerRenderer);
    }

    static JScrollPane scroll(JComponent component) {
        JScrollPane pane = new JScrollPane(component);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setOpaque(false);
        pane.getViewport().setOpaque(true);
        pane.getViewport().setBackground(Theme.SURFACE);
        pane.getVerticalScrollBar().setUnitIncrement(Theme.px(16));
        return pane;
    }

    static void styleInput(JTextField field) {
        field.setFont(Theme.regular(14));
        field.setForeground(Theme.INK);
        field.setCaretColor(Theme.NAVY);
        field.setBackground(Theme.SURFACE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE, 1, true),
                new EmptyBorder(Theme.px(10), Theme.px(12), Theme.px(10), Theme.px(12))));
        field.setPreferredSize(new Dimension(Theme.px(280), Theme.px(42)));
    }

    static void styleCombo(JComboBox<?> combo) {
        combo.setFont(Theme.regular(13));
        combo.setForeground(Theme.INK);
        combo.setBackground(Theme.SURFACE);
        combo.setPreferredSize(new Dimension(Theme.px(150), Theme.px(40)));
    }

    static JPanel transparent(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static void styleDialog(JDialog dialog) {
        dialog.getContentPane().setBackground(Theme.PAGE);
    }
}
