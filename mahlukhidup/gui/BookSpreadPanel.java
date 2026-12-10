package mahlukhidup.gui;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Kanvas buku ensiklopedia terbuka dua halaman (left/right spread) bergaya Classic Naturalist
 * lengkap dengan sampul kulit, tumpukan tepi kertas, bayangan lipatan tengah, dan pembatas buku.
 */
public class BookSpreadPanel extends JPanel {

    /**
     * Daftar pembatas buku (bookmark ribbon tabs) di sisi kanan buku.
     */
    public enum BookmarkTab {
        SEMUA("Semua", BookTheme.ACCENT_SEMUA),
        HEWAN("Hewan", BookTheme.ACCENT_HEWAN),
        TUMBUHAN("Tumbuhan", BookTheme.ACCENT_TUMBUHAN),
        HABITAT("Habitat", BookTheme.ACCENT_HABITAT);

        private final String label;
        private final Color color;

        BookmarkTab(String label, Color color) {
            this.label = label;
            this.color = color;
        }

        public String getLabel() {
            return label;
        }

        public Color getColor() {
            return color;
        }
    }

    private static final int DESK_MARGIN_LEFT = 28;
    private static final int DESK_MARGIN_RIGHT = 124;
    private static final int DESK_MARGIN_Y = 22;
    private static final int COVER_PAD_X = 14;
    private static final int COVER_PAD_Y = 12;
    private static final int EDGE_STACK_W = 14;
    private static final int PAGE_PAD_OUTER = 26;
    private static final int PAGE_PAD_SPINE = 24;
    private static final int PAGE_PAD_Y = 20;

    private final JPanel leftPageContainer;
    private final JPanel rightPageContainer;
    private final Map<BookmarkTab, BookmarkButton> bookmarkButtons = new EnumMap<>(BookmarkTab.class);
    private final Consumer<BookmarkTab> onTabSelected;
    private BookmarkTab activeTab = BookmarkTab.SEMUA;

    public BookSpreadPanel(
            JComponent leftPageContent,
            JComponent rightPageContent,
            Consumer<BookmarkTab> onTabSelected
    ) {
        this.onTabSelected = onTabSelected;
        setLayout(null);
        setOpaque(true);

        this.leftPageContainer = new JPanel(new BorderLayout());
        this.leftPageContainer.setOpaque(false);
        if (leftPageContent != null) {
            this.leftPageContainer.add(leftPageContent, BorderLayout.CENTER);
        }
        add(this.leftPageContainer);

        this.rightPageContainer = new JPanel(new BorderLayout());
        this.rightPageContainer.setOpaque(false);
        if (rightPageContent != null) {
            this.rightPageContainer.add(rightPageContent, BorderLayout.CENTER);
        }
        add(this.rightPageContainer);

        for (BookmarkTab tab : BookmarkTab.values()) {
            BookmarkButton btn = new BookmarkButton(tab);
            bookmarkButtons.put(tab, btn);
            add(btn);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1120, 720);
    }

    public BookmarkTab getActiveTab() {
        return activeTab;
    }

    /**
     * Mengubah tab pembatas buku aktif dan memperbarui tampilan secara visual.
     */
    public void setActiveTab(BookmarkTab tab) {
        if (tab == null || this.activeTab == tab) {
            return;
        }
        this.activeTab = tab;
        revalidate();
        repaint();
    }

    /**
     * Mengganti komponen konten pada halaman kiri.
     */
    public void setLeftPage(JComponent comp) {
        leftPageContainer.removeAll();
        if (comp != null) {
            leftPageContainer.add(comp, BorderLayout.CENTER);
        }
        leftPageContainer.revalidate();
        leftPageContainer.repaint();
    }

    /**
     * Mengganti komponen konten pada halaman kanan.
     */
    public void setRightPage(JComponent comp) {
        rightPageContainer.removeAll();
        if (comp != null) {
            rightPageContainer.add(comp, BorderLayout.CENTER);
        }
        rightPageContainer.revalidate();
        rightPageContainer.repaint();
    }

    @Override
    public void doLayout() {
        BookMetrics m = computeMetrics();

        int leftX = m.spreadX + PAGE_PAD_OUTER;
        int leftW = Math.max(0, (m.spineX - m.spreadX) - PAGE_PAD_OUTER - PAGE_PAD_SPINE);
        int pageY = m.spreadY + PAGE_PAD_Y;
        int pageH = Math.max(0, m.spreadH - (2 * PAGE_PAD_Y));
        leftPageContainer.setBounds(leftX, pageY, leftW, pageH);

        int rightX = m.spineX + PAGE_PAD_SPINE;
        int rightW = Math.max(0, (m.spreadX + m.spreadW - m.spineX) - PAGE_PAD_SPINE - PAGE_PAD_OUTER);
        rightPageContainer.setBounds(rightX, pageY, rightW, pageH);

        int tabStartX = m.coverX + m.coverW - 6;
        int tabY = m.coverY + 52;
        int tabH = 38;
        int tabGap = 12;
        for (BookmarkTab tab : BookmarkTab.values()) {
            BookmarkButton btn = bookmarkButtons.get(tab);
            if (btn != null) {
                boolean active = (tab == activeTab);
                int tabW = active ? 108 : 96;
                btn.setBounds(tabStartX, tabY, tabW, tabH);
                tabY += tabH + tabGap;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();
        BookMetrics m = computeMetrics();

        // 1. Latar belakang meja dengan gradasi halus
        g2.setPaint(new GradientPaint(0, 0, BookTheme.DESK_BG, 0, h, BookTheme.DESK_VIGNETTE));
        g2.fillRect(0, 0, w, h);

        // 2. Bayangan lembut di bawah buku terbuka
        for (int i = 5; i >= 1; i--) {
            g2.setColor(new Color(0, 0, 0, 22 - i * 3));
            g2.fillRoundRect(
                    m.coverX - i + 3,
                    m.coverY - i + 6,
                    m.coverW + i * 2,
                    m.coverH + i * 2,
                    20, 20
            );
        }

        // 3. Sampul kulit coklat hangat & garis bingkai foil emas tipis
        RoundRectangle2D.Float coverRect = new RoundRectangle2D.Float(m.coverX, m.coverY, m.coverW, m.coverH, 16, 16);
        g2.setColor(BookTheme.COVER_LEATHER);
        g2.fill(coverRect);
        g2.setStroke(new BasicStroke(2.0f));
        g2.setColor(BookTheme.COVER_BORDER);
        g2.draw(coverRect);

        RoundRectangle2D.Float goldRect = new RoundRectangle2D.Float(
                m.coverX + 6, m.coverY + 6, m.coverW - 12, m.coverH - 12, 12, 12
        );
        g2.setStroke(new BasicStroke(1.0f));
        g2.setColor(new Color(BookTheme.GOLD_FOIL.getRed(), BookTheme.GOLD_FOIL.getGreen(), BookTheme.GOLD_FOIL.getBlue(), 145));
        g2.draw(goldRect);

        // 4. Tumpukan tepi kertas kiri dan kanan (efek ketebalan buku)
        paintPageEdgeStack(g2, m.coverX + COVER_PAD_X, m.spreadY + 2, EDGE_STACK_W, m.spreadH - 4, true);
        paintPageEdgeStack(g2, m.spreadX + m.spreadW, m.spreadY + 2, EDGE_STACK_W, m.spreadH - 4, false);

        // 5. Lembaran kertas krem gading dua halaman
        RoundRectangle2D.Float paperRect = new RoundRectangle2D.Float(m.spreadX, m.spreadY, m.spreadW, m.spreadH, 6, 6);
        g2.setColor(BookTheme.PAPER_BG);
        g2.fill(paperRect);
        g2.setStroke(new BasicStroke(1.0f));
        g2.setColor(BookTheme.PAPER_BORDER);
        g2.draw(paperRect);

        // 6. Bayangan lipatan tengah (center spine crease)
        int shadowHalfW = 28;
        g2.setPaint(new GradientPaint(
                m.spineX - shadowHalfW, 0, new Color(120, 96, 72, 0),
                m.spineX, 0, new Color(75, 55, 38, 68)
        ));
        g2.fillRect(m.spineX - shadowHalfW, m.spreadY + 1, shadowHalfW, m.spreadH - 2);

        g2.setPaint(new GradientPaint(
                m.spineX, 0, new Color(75, 55, 38, 60),
                m.spineX + shadowHalfW, 0, new Color(120, 96, 72, 0)
        ));
        g2.fillRect(m.spineX, m.spreadY + 1, shadowHalfW, m.spreadH - 2);

        // Garis lipatan tengah & cekungan penjilidan atas-bawah
        g2.setColor(new Color(95, 72, 52, 160));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawLine(m.spineX, m.spreadY + 4, m.spineX, m.spreadY + m.spreadH - 4);

        paintSpineNotch(g2, m.spineX, m.spreadY, true);
        paintSpineNotch(g2, m.spineX, m.spreadY + m.spreadH, false);

        g2.dispose();
    }

    private void paintPageEdgeStack(Graphics2D g2, int x, int y, int w, int h, boolean leftSide) {
        g2.setColor(BookTheme.PAGE_EDGE);
        g2.fillRect(x, y, w, h);

        g2.setColor(BookTheme.PAGE_EDGE_LINE);
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawRect(x, y, w, h);

        for (int i = 1; i <= 4; i++) {
            int offset = i * 3;
            int lineX = leftSide ? (x + offset) : (x + w - offset);
            int insetY = i;
            g2.drawLine(lineX, y + insetY, lineX, y + h - insetY);
        }
    }

    private void paintSpineNotch(Graphics2D g2, int spineX, int edgeY, boolean top) {
        GeneralPath notch = new GeneralPath();
        int dir = top ? 1 : -1;
        notch.moveTo(spineX - 10, edgeY);
        notch.quadTo(spineX, edgeY + dir * 7, spineX + 10, edgeY);
        notch.closePath();
        g2.setColor(BookTheme.COVER_LEATHER);
        g2.fill(notch);
        g2.setColor(new Color(95, 72, 52, 140));
        g2.draw(notch);
    }

    private BookMetrics computeMetrics() {
        int w = Math.max(getWidth(), 400);
        int h = Math.max(getHeight(), 300);

        int coverX = DESK_MARGIN_LEFT;
        int coverY = DESK_MARGIN_Y;
        int coverW = Math.max(240, w - DESK_MARGIN_LEFT - DESK_MARGIN_RIGHT);
        int coverH = Math.max(200, h - 2 * DESK_MARGIN_Y);

        int spreadX = coverX + COVER_PAD_X + EDGE_STACK_W;
        int spreadY = coverY + COVER_PAD_Y;
        int spreadW = Math.max(160, coverW - 2 * (COVER_PAD_X + EDGE_STACK_W));
        int spreadH = Math.max(140, coverH - 2 * COVER_PAD_Y);
        int spineX = spreadX + (spreadW / 2);

        return new BookMetrics(coverX, coverY, coverW, coverH, spreadX, spreadY, spreadW, spreadH, spineX);
    }

    private static final class BookMetrics {
        final int coverX;
        final int coverY;
        final int coverW;
        final int coverH;
        final int spreadX;
        final int spreadY;
        final int spreadW;
        final int spreadH;
        final int spineX;

        BookMetrics(int coverX, int coverY, int coverW, int coverH,
                    int spreadX, int spreadY, int spreadW, int spreadH, int spineX) {
            this.coverX = coverX;
            this.coverY = coverY;
            this.coverW = coverW;
            this.coverH = coverH;
            this.spreadX = spreadX;
            this.spreadY = spreadY;
            this.spreadW = spreadW;
            this.spreadH = spreadH;
            this.spineX = spineX;
        }
    }

    /**
     * Tombol pita pembatas buku (bookmark ribbon) di tepi kanan buku.
     */
    private final class BookmarkButton extends JButton {
        private final BookmarkTab tab;
        private boolean hovered = false;

        BookmarkButton(BookmarkTab tab) {
            super(tab.getLabel());
            this.tab = tab;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 6, 0, 12));
            setFont(BookTheme.FONT_BADGE);
            setForeground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addActionListener(e -> {
                if (activeTab != tab) {
                    setActiveTab(tab);
                }
                if (onTabSelected != null) {
                    onTabSelected.accept(tab);
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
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

            int w = getWidth();
            int h = getHeight();
            boolean active = (tab == activeTab);

            // Bayangan tipis di bawah pita pembatas buku
            g2.setColor(new Color(0, 0, 0, 55));
            g2.fill(createRibbonShape(w, h, 2, 3));

            Color baseColor = tab.getColor();
            if (!active && !hovered) {
                baseColor = new Color(
                        Math.max(0, (int) (baseColor.getRed() * 0.85)),
                        Math.max(0, (int) (baseColor.getGreen() * 0.85)),
                        Math.max(0, (int) (baseColor.getBlue() * 0.85))
                );
            } else if (hovered && !active) {
                baseColor = new Color(
                        Math.min(255, baseColor.getRed() + 14),
                        Math.min(255, baseColor.getGreen() + 14),
                        Math.min(255, baseColor.getBlue() + 14)
                );
            }

            GeneralPath ribbon = createRibbonShape(w - 2, h - 3, 0, 0);
            g2.setColor(baseColor);
            g2.fill(ribbon);

            g2.setColor(new Color(0x1E, 0x15, 0x0F, 120));
            g2.setStroke(new BasicStroke(1.0f));
            g2.draw(ribbon);

            if (active) {
                g2.setColor(BookTheme.GOLD_FOIL);
                g2.fillRect(4, 5, 3, h - 13);
            }

            g2.dispose();
            super.paintComponent(g);
        }

        private GeneralPath createRibbonShape(int w, int h, int dx, int dy) {
            GeneralPath p = new GeneralPath();
            int notch = 7;
            p.moveTo(dx, dy);
            p.lineTo(dx + w, dy);
            p.lineTo(dx + w - notch, dy + (h / 2.0f));
            p.lineTo(dx + w, dy + h);
            p.lineTo(dx, dy + h);
            p.closePath();
            return p;
        }
    }
}
