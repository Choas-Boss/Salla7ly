package sal7ly.ui.admin;

import javax.swing.*;
import java.awt.Component;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class Async
{
    private Async()
    {

    }

    public static <T> void run(Supplier<T> work, Consumer<T> onOk, Consumer<Throwable> onError)
    {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() { return work.get(); }
            @Override protected void done() {
                try { onOk.accept(get()); }
                catch (ExecutionException e) { onError.accept(e.getCause()); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }.execute();
    }

    public static void error(Component parent, Throwable t)
    {
        JOptionPane.showMessageDialog(parent, t.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}