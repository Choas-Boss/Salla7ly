package sal7ly.ui.admin;

import sal7ly.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class Async {
    private Async() { }

    public static <T> void run(Supplier<T> work, Consumer<T> onOk, Consumer<Throwable> onError) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return work.get();
            }

            @Override
            protected void done() {
                try {
                    onOk.accept(get());
                } catch (ExecutionException e) {
                    onError.accept(e.getCause() == null ? e : e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    onError.accept(e);
                } catch (CancellationException e) {
                    onError.accept(e);
                }
            }
        }.execute();
    }

    public static void error(Component parent, Throwable error) {
        String message = error == null || error.getMessage() == null
                ? "An unexpected error occurred."
                : error.getMessage();

        JPanel content = new JPanel(new BorderLayout(0, Theme.px(8)));
        content.setBackground(Theme.SURFACE);
        content.setBorder(new EmptyBorder(Theme.px(18), Theme.px(20), Theme.px(12), Theme.px(20)));
        JLabel title = AdminStyle.label("Something went wrong", Theme.bold(17), Theme.EMERGENCY);
        JTextArea details = new JTextArea(message, 3, 34);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(Theme.regular(13));
        details.setForeground(Theme.MUTED);
        details.setBackground(Theme.SURFACE);
        details.setBorder(null);
        content.add(title, BorderLayout.NORTH);
        content.add(details, BorderLayout.CENTER);

        sal7ly.ui.components.AppDialog.showMessageDialog(parent, content, "Fix It for Me", JOptionPane.ERROR_MESSAGE);
    }
}
