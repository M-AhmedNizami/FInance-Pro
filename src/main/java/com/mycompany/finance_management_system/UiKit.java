package com.mycompany.finance_management_system;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.border.EmptyBorder;


public final class UiKit {
    private UiKit() { }

    // ---- palette (taken from the dashboard) ----
    public static final Color BG = new Color(30, 32, 36);
    public static final Color CHAT_BG = new Color(24, 26, 30);
    public static final Color CARD = new Color(34, 37, 42);
    public static final Color CARD_LIGHT = new Color(45, 48, 56);
    public static final Color BORDER = new Color(55, 58, 64);
    public static final Color TEXT = new Color(229, 231, 235);
    public static final Color MUTED = new Color(156, 163, 175);
    public static final Color BLUE = new Color(59, 130, 246);
    public static final Color GREEN = new Color(16, 185, 129);
    public static final Color PURPLE = new Color(109, 40, 217);
    public static final Color TEAL = new Color(13, 148, 136);
    public static final Color AMBER = new Color(217, 119, 6);
    public static final Color RED = new Color(239, 68, 68);

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    public static Graphics2D hq(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    private interface Painter { void paint(Graphics2D g2); }

    private static ImageIcon icon(int size, Painter p) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        double s = size / 22.0;
        g2.scale(s, s);
        p.paint(g2);
        g2.dispose();
        return new ImageIcon(img);
    }

    public static ImageIcon robotIcon(int size) {
        return icon(size, g2 -> {
            g2.setColor(new Color(233, 213, 255));
            g2.fillOval(0, 0, 22, 22);
            g2.setColor(new Color(88, 28, 135));
            g2.fillRoundRect(4, 6, 14, 12, 6, 6);
            g2.fillRect(10, 2, 2, 4);
            g2.fillOval(9, 1, 4, 4);
            g2.setColor(new Color(56, 189, 248));
            g2.fillOval(7, 10, 3, 3);
            g2.fillOval(12, 10, 3, 3);
            g2.setColor(Color.WHITE);
            g2.drawArc(8, 11, 6, 4, 180, 180);
        });
    }

    public static ImageIcon investIcon(int size) {
        return icon(size, g2 -> {
            g2.setColor(new Color(209, 250, 229));
            g2.fillOval(0, 0, 22, 22);
            g2.setColor(new Color(6, 95, 70));
            g2.fillRoundRect(5, 12, 3, 5, 1, 1);
            g2.fillRoundRect(9, 9, 3, 8, 1, 1);
            g2.fillRoundRect(13, 6, 3, 11, 1, 1);
            g2.setColor(new Color(16, 185, 129));
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(5, 9, 10, 6);
            g2.drawLine(10, 6, 17, 3);
            g2.drawLine(17, 3, 14, 3);
            g2.drawLine(17, 3, 17, 6);
        });
    }

    public static ImageIcon bankIcon(int size) {
        return icon(size, g2 -> {
            g2.setColor(new Color(254, 243, 199));
            g2.fillOval(0, 0, 22, 22);
            g2.setColor(new Color(146, 64, 14));
            Path2D roof = new Path2D.Double();
            roof.moveTo(11, 4);
            roof.lineTo(18, 8);
            roof.lineTo(4, 8);
            roof.closePath();
            g2.fill(roof);
            g2.fillRect(5, 10, 2, 5);
            g2.fillRect(8, 10, 2, 5);
            g2.fillRect(12, 10, 2, 5);
            g2.fillRect(15, 10, 2, 5);
            g2.fillRoundRect(4, 16, 14, 2, 1, 1);
        });
    }

  
    public static class RoundPanel extends JPanel {
        private Color fill;
        private final Color border;
        private final int arc;

        public RoundPanel(Color fill, Color border, int arc) {
            this.fill = fill;
            this.border = border;
            this.arc = arc;
            setOpaque(false);
        }

        public void setFill(Color c) {
            fill = c;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = hq(g);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            if (border != null) {
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class GradientHeader extends JPanel {
        private final Color from, to;

        public GradientHeader(Color from, Color to) {
            this.from = from;
            this.to = to;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = hq(g);
            g2.setPaint(new GradientPaint(0, 0, from, getWidth(), 0, to));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

   
    public static class Pill extends JButton {
        private Color fill, hover;
        private int arc = 999;
        private boolean over;

        public Pill(String text, Color fill, Color hover, Color fg) {
            super(text);
            this.fill = fill;
            this.hover = hover;
            setForeground(fg);
            setFont(font(Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { over = false; repaint(); }
            });
        }

        public void setColors(Color fill, Color hover, Color fg) {
            this.fill = fill;
            this.hover = hover;
            setForeground(fg);
            repaint();
        }

        public void setArc(int arc) {
            this.arc = arc;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = hq(g);
            Color c = !isEnabled() ? fill.darker() : (over ? hover : fill);
            g2.setColor(c);
            int a = Math.min(arc, getHeight());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), a, a);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
