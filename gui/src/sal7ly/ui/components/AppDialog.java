package sal7ly.ui.components;

import sal7ly.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

/** Message and confirm popups in the app style. Same arguments as JOptionPane. */
public final class AppDialog {

    private AppDialog() {}

    public static void showMessageDialog(Component parent, Object message) {
        show(parent, message, "", JOptionPane.INFORMATION_MESSAGE, false);
    }

    public static void showMessageDialog(Component parent, Object message, String title, int type) {
        show(parent, message, title, type, false);
    }

    public static int showConfirmDialog(Component parent, Object message) {
        return show(parent, message, "", JOptionPane.QUESTION_MESSAGE, true);
    }

    public static int showConfirmDialog(Component parent, Object message, String title, int options) {
        return show(parent, message, title, JOptionPane.QUESTION_MESSAGE, true);
    }

    public static int showConfirmDialog(Component parent, Object message, String title, int options, int type) {
        return show(parent, message, title, type, true);
    }

    private static int show(Component parent, Object message, String title, int type, boolean confirm) {
        Window owner = parent == null ? null
                : parent instanceof Window w ? w : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        int[] result = {JOptionPane.CLOSED_OPTION};

        JPanel root = new JPanel(new BorderLayout(0, Theme.px(18)));
        root.setBackground(Theme.SURFACE);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.NAVY, 2),
                BorderFactory.createEmptyBorder(Theme.px(24), Theme.px(28), Theme.px(22), Theme.px(28))));

        boolean error = type == JOptionPane.ERROR_MESSAGE;
        String heading = title == null || title.isBlank()
                ? "\u0635\u0644\u062d\u0644\u064a" : title;
        JLabel head = new JLabel(heading, JLabel.RIGHT);
        head.setFont(Theme.bold(20));
        head.setForeground(error ? Theme.EMERGENCY : Theme.NAVY);
        root.add(head, BorderLayout.NORTH);

        String text = message instanceof Component ? "" : String.valueOf(message);
        if (message instanceof Component component) {
            root.add(component, BorderLayout.CENTER);
        } else {
            JTextArea area = new JTextArea(text);
            area.setFont(Theme.regular(16));
            area.setForeground(Theme.INK);
            area.setOpaque(false);
            area.setEditable(false);
            area.setFocusable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            area.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            area.setSize(Theme.px(420), Short.MAX_VALUE);
            int height = Math.min(area.getPreferredSize().height, Theme.px(320));
            JScrollPane scroll = new JScrollPane(area);
            scroll.setBorder(null);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setPreferredSize(new Dimension(Theme.px(420), height + 4));
            root.add(scroll, BorderLayout.CENTER);
        }

        boolean logout = text.contains("\u062a\u0633\u062c\u064a\u0644 \u0627\u0644\u062e\u0631\u0648\u062c");
        boolean cancel = text.contains("\u0625\u0644\u063a\u0627\u0621 \u0627\u0644\u0637\u0644\u0628");
        String yes = !confirm ? "\u062a\u0645\u0627\u0645"
                : logout ? "\u062a\u0633\u062c\u064a\u0644 \u0627\u0644\u062e\u0631\u0648\u062c" : "\u0646\u0639\u0645";

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.TRAILING, Theme.px(10), 0));
        buttons.setOpaque(false);
        buttons.setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
        JButton ok = new FlatButton(yes,
                logout || cancel ? FlatButton.Variant.DANGER : FlatButton.Variant.PRIMARY, Theme.R_CTRL, 15);
        ok.setPreferredSize(new Dimension(Theme.px(150), Theme.px(44)));
        ok.addActionListener(e -> {
            result[0] = JOptionPane.YES_OPTION;
            dialog.dispose();
        });
        buttons.add(ok);
        if (confirm) {
            JButton no = new FlatButton(logout ? "\u0625\u0644\u063a\u0627\u0621" : "\u0644\u0627",
                    FlatButton.Variant.SECONDARY, Theme.R_CTRL, 15);
            no.setPreferredSize(new Dimension(Theme.px(110), Theme.px(44)));
            no.addActionListener(e -> {
                result[0] = JOptionPane.NO_OPTION;
                dialog.dispose();
            });
            buttons.add(no);
        }
        root.add(buttons, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return result[0];
    }
}