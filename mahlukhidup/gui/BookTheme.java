package mahlukhidup.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;

/**
 * Palet warna, tipografi, dan factory komponen bergaya ensiklopedia Classic Naturalist.
 */
public final class BookTheme {

    // Desk & leather cover
    public static final Color DESK_BG = new Color(0x26, 0x1C, 0x15);
    public static final Color DESK_VIGNETTE = new Color(0x1B, 0x13, 0x0E);
    public static final Color COVER_LEATHER = new Color(0x4E, 0x34, 0x2E);
    public static final Color COVER_BORDER = new Color(0x36, 0x22, 0x1D);
    public static final Color GOLD_FOIL = new Color(0xC8, 0xA4, 0x62);

    // Paper & page edges
    public static final Color PAGE_EDGE = new Color(0xE8, 0xDF, 0xCE);
    public static final Color PAGE_EDGE_LINE = new Color(0xCB, 0xBF, 0xAA);
    public static final Color PAPER_BG = new Color(0xFA, 0xF6, 0xEE);
    public static final Color PAPER_ALT = new Color(0xF3, 0xEC, 0xDE);
    public static final Color PAPER_BORDER = new Color(0xDC, 0xD1, 0xBC);

    // Ink
    public static final Color INK_PRIMARY = new Color(0x2B, 0x21, 0x18);
    public static final Color INK_SECONDARY = new Color(0x5E, 0x4E, 0x40);
    public static final Color INK_MUTED = new Color(0x8C, 0x7B, 0x6B);

    // Accents
    public static final Color ACCENT_SEMUA = new Color(0x7B, 0x3F, 0x2B);
    public static final Color ACCENT_POP = new Color(0xA6, 0x34, 0x46);
    public static final Color ACCENT_POP_SOFT = new Color(0xF6, 0xE6, 0xE9);
    public static final Color ACCENT_HEWAN = new Color(0x2B, 0x5B, 0x75);
    public static final Color ACCENT_HEWAN_SOFT = new Color(0xE3, 0xEE, 0xF4);
    public static final Color ACCENT_TUMBUHAN = new Color(0x2E, 0x6B, 0x4E);
    public static final Color ACCENT_TUMBUHAN_SOFT = new Color(0xE3, 0xF1, 0xEA);
    public static final Color ACCENT_HABITAT = new Color(0x8B, 0x5E, 0x34);
    public static final Color ACCENT_HABITAT_SOFT = new Color(0xF4, 0xEB, 0xDC);
    public static final Color SELECTION_BG = new Color(0xED, 0xE3, 0xD0);

    // Typography
    public static final Font FONT_BOOK_TITLE = new Font("Georgia", Font.BOLD, 19);
    public static final Font FONT_SPECIES_TITLE = new Font("Georgia", Font.BOLD, 22);
    public static final Font FONT_SCIENTIFIC = new Font("Georgia", Font.ITALIC, 13);
    public static final Font FONT_SECTION = new Font("Georgia", Font.BOLD, 13);
    public static final Font FONT_PAGE_NUM = new Font("Georgia", Font.ITALIC, 11);
    public static final Font FONT_KICKER = new Font("Segoe UI", Font.BOLD, 10);
    public static final Font FONT_STAT_VALUE = new Font("Georgia", Font.BOLD, 13);
    public static final Font FONT_JOURNAL = new Font("Georgia", Font.ITALIC, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BADGE = new Font("Segoe UI", Font.BOLD, 11);

    private BookTheme() {
    }

    /**
     * Membuat badge berbentuk pill membulat untuk kategori, enum, atau chip habitat.
     */
    public static JLabel createBadge(String text, Color bg, Color fg) {
        JLabel label = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 60));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setOpaque(false);
        label.setBackground(bg);
        label.setForeground(fg);
        label.setFont(FONT_BADGE);
        label.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return label;
    }

    /**
     * Membuat tombol aksi membulat dengan efek hover tanpa chrome bawaan Look & Feel.
     */
    public static JButton createActionButton(String text, Color accent, boolean primary) {
        Color baseBg = primary ? accent : PAPER_ALT;
        Color hoverBg = primary ? darken(accent, 0.12f) : SELECTION_BG;
        Color baseFg = primary ? Color.WHITE : accent;
        Color borderCol = primary ? darken(accent, 0.18f) : PAPER_BORDER;

        JButton button = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (isEnabled()) {
                            hovered = true;
                            repaint();
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = !isEnabled() ? PAPER_ALT : (hovered ? hoverBg : baseBg);
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(borderCol);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BODY_BOLD);
        button.setForeground(baseFg);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setMargin(new Insets(5, 12, 5, 12));
        button.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Membuat tombol navigasi halaman bergaya kertas perkamen dengan state hover dan disabled.
     */
    public static JButton createNavButton(String text) {
        JButton button = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (isEnabled()) {
                            hovered = true;
                            repaint();
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = !isEnabled() ? PAPER_BG : (hovered ? SELECTION_BG : PAPER_ALT);
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(isEnabled() ? PAPER_BORDER : new Color(0xDC, 0xD1, 0xBC, 120));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_SMALL);
        button.setForeground(INK_PRIMARY);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Membuat garis pemisah horizontal tipis berwarna sepia.
     */
    public static JComponent createDivider() {
        JPanel divider = new JPanel();
        divider.setOpaque(true);
        divider.setBackground(PAPER_BORDER);
        divider.setPreferredSize(new Dimension(1, 1));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setMinimumSize(new Dimension(1, 1));
        return divider;
    }

    /**
     * Membuat pemisah ornamen buku klasik dengan garis tipis sepia dan berlian kecil di tengah.
     */
    public static JComponent createOrnamentalDivider(Color accent) {
        Color ornamentCol = (accent != null) ? accent : GOLD_FOIL;
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int cy = getHeight() / 2;
                int cx = w / 2;

                g2.setColor(PAPER_BORDER);
                g2.setStroke(new BasicStroke(1.0f));
                if (cx - 18 > 8) {
                    g2.drawLine(8, cy, cx - 18, cy);
                    g2.drawLine(cx + 18, cy, w - 8, cy);
                }

                g2.setColor(ornamentCol);
                GeneralPath diamond = new GeneralPath();
                diamond.moveTo(cx, cy - 4);
                diamond.lineTo(cx + 5, cy);
                diamond.lineTo(cx, cy + 4);
                diamond.lineTo(cx - 5, cy);
                diamond.closePath();
                g2.fill(diamond);

                g2.fillOval(cx - 12, cy - 1, 3, 3);
                g2.fillOval(cx + 9, cy - 1, 3, 3);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(1, 14));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 14));
        panel.setMinimumSize(new Dimension(1, 14));
        return panel;
    }

    /**
     * Memformat konstanta Enum agar lebih alami dibaca pada teks editorial.
     */
    public static String formatEnumLabel(Enum<?> value) {
        if (value == null) {
            return "-";
        }
        String[] parts = value.name().split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i];
            if (p.isEmpty()) {
                continue;
            }
            if (i > 0) {
                sb.append(' ');
            }
            if ("DAN".equalsIgnoreCase(p)) {
                sb.append('&');
            } else {
                sb.append(Character.toUpperCase(p.charAt(0)));
                if (p.length() > 1) {
                    sb.append(p.substring(1).toLowerCase());
                }
            }
        }
        return sb.toString();
    }

    /**
     * Membungkus komponen dalam JScrollPane transparan tanpa border agar menyatu dengan kertas.
     */
    public static JScrollPane wrapTransparentScroll(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());
        return scroll;
    }

    private static void styleScrollBar(JScrollBar bar) {
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(9, 9));
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = PAGE_EDGE_LINE;
                this.trackColor = PAPER_BG;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(0, 0));
                btn.setMinimumSize(new Dimension(0, 0));
                btn.setMaximumSize(new Dimension(0, 0));
                return btn;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                // Biarkan latar kertas terlihat bersih
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !bar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x8C, 0x7B, 0x6B, 110));
                g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                        Math.max(4, thumbBounds.width - 4), Math.max(8, thumbBounds.height - 4), 6, 6);
                g2.dispose();
            }
        });
    }

    private static Color darken(Color color, float fraction) {
        int r = Math.max(0, Math.round(color.getRed() * (1.0f - fraction)));
        int g = Math.max(0, Math.round(color.getGreen() * (1.0f - fraction)));
        int b = Math.max(0, Math.round(color.getBlue() * (1.0f - fraction)));
        return new Color(r, g, b, color.getAlpha());
    }
}
