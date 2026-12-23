// ui/ReviewPanel.java
package com.salla7ly.gui.ui;

import com.salla7ly.gui.api.ApiClient;
import com.salla7ly.gui.util.ErrorHandler;
import javax.swing.*;
import java.awt.*;

public class ReviewPanel extends JPanel {
    private final StarRating stars = new StarRating();
    private final JTextArea commentArea = new JTextArea(5, 30);
    private final JLabel msgLabel = new JLabel(" ");
    private final JButton submitBtn = new JButton("إرسال التقييم");
    private final JButton backBtn = new JButton("رجوع");
    private int requestId;

    public ReviewPanel(MainFrame frame, ApiClient api) {
        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;

        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        msgLabel.setForeground(Color.RED);

        c.gridy = 0; add(new JLabel("كيف كانت تجربتك مع الفني؟"), c);
        c.gridy = 1; add(stars, c);
        c.gridy = 2; add(new JLabel("تعليقك (اختياري)"), c);
        c.gridy = 3; add(new JScrollPane(commentArea), c);
        c.gridy = 4; add(msgLabel, c);
        c.gridy = 5; add(submitBtn, c);
        c.gridy = 6; add(backBtn, c);

        backBtn.addActionListener(e -> frame.showScreen("dashboard"));

        submitBtn.addActionListener(e -> {
            int rating = stars.getRating();
            if (rating < 1) { msgLabel.setText("اختاري عدد النجوم"); return; }
            String comment = commentArea.getText().trim();

            msgLabel.setText(" ");
            submitBtn.setEnabled(false);
            submitBtn.setText("جاري الإرسال...");

            new SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception {
                    api.createReview(requestId, rating, comment);
                    return null;
                }
                @Override protected void done() {
                    submitBtn.setEnabled(true);
                    submitBtn.setText("إرسال التقييم");
                    try {
                        get();
                        JOptionPane.showMessageDialog(ReviewPanel.this, "شكراً على تقييمك");
                        frame.showScreen("dashboard");
                    } catch (Exception ex) {
                        msgLabel.setText(ErrorHandler.messageOf(ex));
                    }
                }
            }.execute();
        });
    }

    public void setRequestId(int id) {
        this.requestId = id;
        stars.setRating(0);
        commentArea.setText("");
        msgLabel.setText(" ");
    }
}