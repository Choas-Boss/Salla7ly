
package sal7ly.ui.screens;

import sal7ly.ui.Theme;
import sal7ly.ui.Ui;
import sal7ly.ui.components.Footer;
import sal7ly.ui.components.TopNav;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

public class ErrorScreenPanel extends JPanel {

    private Runnable retryAction;

    private final JButton retryButton;
    private final TopNav topNav;
    private final Footer footer;

    private static final int DESIGN_WIDTH = 1440;
    private static final int DESIGN_HEIGHT = 1024;

    private static final String ERROR_TITLE =
            "حصلت مشكلة، مش قادرين نحمل القائمة";

    private static final String ERROR_SUBTITLE = "دلوقتي";
    private static final String ERROR_CODE = "ERR_NET_503";

    public ErrorScreenPanel() {
        this(null);
    }

    public ErrorScreenPanel(Runnable retryAction) {
        this.retryAction = retryAction;

        setLayout(null);
        setBackground(Theme.PAGE);
        setOpaque(true);

        setPreferredSize(new Dimension(
                Theme.px(DESIGN_WIDTH),
                Theme.px(DESIGN_HEIGHT)
        ));

        // Shared header
        topNav = new TopNav("orders", true, null);
        add(topNav);

        // Shared footer
        footer = new Footer();
        add(footer);

        // Retry button
        retryButton = createRetryButton();
        add(retryButton);
    }

    public void setRetryAction(Runnable retryAction) {
        this.retryAction = retryAction;
    }

    private JButton createRetryButton() {
        JButton button = new JButton("حاول تاني");

        button.setFont(Theme.medium(14));
        button.setForeground(Theme.INK);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(
                BorderFactory.createLineBorder(Theme.LINE)
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.addActionListener(e -> {
            if (retryAction != null) {
                retryAction.run();
            }
        });

        return button;
    }

    @Override
    public void doLayout() {

        topNav.setBounds(
                0,
                0,
                Theme.px(DESIGN_WIDTH),
                Theme.px(69)
        );

        footer.setBounds(
                0,
                Theme.px(931),
                Theme.px(DESIGN_WIDTH),
                Theme.px(93)
        );

        retryButton.setBounds(
                Theme.px(643),
                Theme.px(350),
                Theme.px(154),
                Theme.px(48)
        );
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        double scaleX = getWidth() / (double) DESIGN_WIDTH;
        double scaleY = getHeight() / (double) DESIGN_HEIGHT;

        g2.scale(scaleX, scaleY);

        paintMain(g2);

        g2.dispose();
    }

    private void paintMain(Graphics2D g2) {

        // Main background
        g2.setColor(Theme.PAGE);
        g2.fillRect(0, 69, DESIGN_WIDTH, 862);

        // Error card
        Ui.roundRect(
                g2,
                Theme.SURFACE,
                432, 100, 576, 310, 12
        );

        g2.setColor(Theme.LINE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(432, 100, 576, 310, 12, 12);

        // Error icon
        paintErrorIcon(g2, 696, 154);

        // Error title
        Ui.text(
                g2,
                ERROR_TITLE,
                Theme.bold(25),
                Theme.INK,
                720, 222,
                Ui.CENTER,
                true
        );

        // Error subtitle
        Ui.text(
                g2,
                ERROR_SUBTITLE,
                Theme.bold(25),
                Theme.INK,
                720, 258,
                Ui.CENTER,
                true
        );

        // Error code
        Ui.text(
                g2,
                ERROR_CODE,
                Theme.regular(12),
                Theme.MUTED,
                720, 291,
                Ui.CENTER,
                false
        );
    }

    private void paintErrorIcon(Graphics2D g2, int x, int y) {

        Graphics2D icon = (Graphics2D) g2.create();

        icon.setColor(new Color(0xA84F16));

        icon.setStroke(new BasicStroke(
                3f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        // Cloud outline
        Path2D cloud = new Path2D.Float();

        cloud.moveTo(x - 13, y + 8);

        cloud.curveTo(
                x - 25, y + 8,
                x - 25, y - 8,
                x - 14, y - 11
        );

        cloud.curveTo(
                x - 10, y - 25,
                x + 10, y - 24,
                x + 14, y - 10
        );

        cloud.curveTo(
                x + 27, y - 9,
                x + 25, y + 8,
                x + 14, y + 8
        );

        icon.draw(cloud);

        // Slash
        icon.drawLine(
                x - 19, y - 18,
                x + 20, y + 18
        );

        icon.dispose();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            Theme.load();
            Rectangle screen = GraphicsEnvironment
                    .getLocalGraphicsEnvironment()
                    .getMaximumWindowBounds();

            Theme.setScale(Math.min(1.0, Math.min(
                    (screen.width - 20) / (double) DESIGN_WIDTH,
                    (screen.height - 50) / (double) DESIGN_HEIGHT)));


            JFrame frame = new JFrame("Sal7ly - Error");

            frame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE
            );

            ErrorScreenPanel panel = new ErrorScreenPanel(
                    () -> sal7ly.ui.components.AppDialog.showMessageDialog(
                            frame,
                            "Retry clicked!"
                    )
            );

            frame.setContentPane(panel);

            // Makes the content area match the preferred size
            frame.pack();

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
