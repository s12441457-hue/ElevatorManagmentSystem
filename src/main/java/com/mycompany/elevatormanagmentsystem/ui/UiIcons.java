package com.mycompany.elevatormanagmentsystem.ui;

import java.awt.*;
import javax.swing.Icon;

public class UiIcons {

    public static Icon building(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.8f));
                int w = size - 8, h = size - 4;
                int bx = x + 4, by = y + 2;
                g2.drawRect(bx, by, w, h);
                g2.drawLine(bx + w / 2, by, bx + w / 2, by + h);
                for (int r = 0; r < 3; r++) {
                    int wy = by + 4 + r * (h / 4);
                    g2.fillRect(bx + 3, wy, 3, 3);
                    g2.fillRect(bx + w - 6, wy, 3, 3);
                }
                g2.dispose();
            }
        };
    }

    public static Icon users(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                // الشخص الأمامي
                g2.fillOval(x + 3, y + 3, 7, 7);
                g2.fillRoundRect(x + 1, y + 11, 11, 7, 6, 6);
                // الشخص الخلفي
                g2.fillOval(x + 11, y + 4, 6, 6);
                g2.fillRoundRect(x + 10, y + 11, 9, 6, 5, 5);
                g2.dispose();
            }
        };
    }

    public static Icon addUser(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x + 3, y + 2, 7, 7);
                g2.fillRoundRect(x + 1, y + 10, 11, 7, 6, 6);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(x + 15, y + 5, x + 15, y + 11);
                g2.drawLine(x + 12, y + 8, x + 18, y + 8);
                g2.dispose();
            }
        };
    }

    public static Icon save(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(x + 2, y + 2, size - 4, size - 4, 3, 3);
                g2.drawRect(x + 5, y + 2, size - 10, 4);
                g2.drawRect(x + 5, y + size - 7, size - 10, 5);
                g2.dispose();
            }
        };
    }

    public static Icon close(int size, Color color) {
        return new Icon() {
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 3, y + 3, x + size - 3, y + size - 3);
                g2.drawLine(x + size - 3, y + 3, x + 3, y + size - 3);
                g2.dispose();
            }
        };
    }
}