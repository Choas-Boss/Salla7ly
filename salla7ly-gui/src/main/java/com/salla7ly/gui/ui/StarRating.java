// ui/StarRating.java
package com.salla7ly.gui.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class StarRating extends JPanel {
    private final JLabel[] stars = new JLabel[5];
    private int rating = 0;

    public StarRating() {
        setLayout(new FlowLayout(FlowLayout.CENTER, 4, 0));
        for (int i = 0; i < 5; i++) {
            final int value = i + 1;
            JLabel s = new JLabel("☆");
            s.setFont(s.getFont().deriveFont(34f));
            s.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            s.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { setRating(value); }
            });
            stars[i] = s;
            add(s);
        }
    }

    public void setRating(int r) {
        rating = r;
        for (int i = 0; i < 5; i++) {
            stars[i].setText(i < r ? "★" : "☆");
            stars[i].setForeground(i < r ? new Color(255, 170, 0) : Color.GRAY);
        }
    }

    public int getRating() { return rating; }
}