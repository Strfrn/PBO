package mahlukhidup.gui;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.LinearGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.TexturePaint;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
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
        SEMUA("Semua", BookTheme.ACCENT_POP),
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
    private static final int PAGE_PAD_Y = 22;
    private static final long FLIP_DURATION_NANOS = 380_000_000L;

    private static final TexturePaint PARCHMENT_TEXTURE = createParchmentTexture();

    private final JPanel leftPageContainer;
    private final JPanel rightPageContainer;
    private final Map<BookmarkTab, BookmarkButton> bookmarkButtons = new EnumMap<>(BookmarkTab.class);
    private final Consumer<BookmarkTab> onTabSelected;
    private BookmarkTab activeTab = BookmarkTab.SEMUA;

    private Timer flipTimer;
    private boolean flipping = false;
    private boolean flipForward = true;
    private float flipProgress = 0f;
    private long flipStartNanos = 0L;
    private BufferedImage beforeRightSnapshot;
    private BufferedImage afterRightSnapshot;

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

    /**
     * Memainkan animasi membalik halaman (pseudo-3D page flip) secara halus pada 60fps.
     */
    public void animatePageTurn(boolean forward, Runnable applyPageChange) {
        if (applyPageChange == null) {
            return;
        }
        if (!isShowing() || getWidth() <= 0 || getHeight() <= 0) {
            stopFlipInternal();
            applyPageChange.run();
            return;
        }

        stopFlipInternal();
        if (rightPageContainer.getWidth() <= 0 || rightPageContainer.getHeight() <= 0) {
            doLayout();
        }

        BookMetrics m = computeMetrics();
        BufferedImage before = capturePageImage(true, m);

        applyPageChange.run();
        layoutSubtree(rightPageContainer);

        BufferedImage after = capturePageImage(true, m);
        this.beforeRightSnapshot = before;
        this.afterRightSnapshot = after;
        this.flipForward = forward;
        this.flipProgress = 0f;
        this.flipStartNanos = System.nanoTime();
        this.flipping = true;

        flipTimer = new Timer(14, e -> {
            double raw = (System.nanoTime() - flipStartNanos) / (double) FLIP_DURATION_NANOS;
            if (raw >= 1.0) {
                stopFlipInternal();
                repaint();
                return;
            }
            flipProgress = (float) easeInOutCubic(raw);
            repaint();
        });
        flipTimer.setCoalesce(true);
        flipTimer.start();
        repaint();
    }

    /**
     * Menyiapkan satu frame statis animasi pembalikan halaman (berguna untuk pengujian visual).
     */
    public void previewFlipFrame(boolean forward, float rawProgress, Runnable applyPageChange) {
        stopFlipInternal();
        if (getWidth() <= 0 || getHeight() <= 0) {
            setSize(getPreferredSize());
        }
        layoutSubtree(this);
        BookMetrics m = computeMetrics();
        BufferedImage before = capturePageImage(true, m);

        if (applyPageChange != null) {
            applyPageChange.run();
        }
        layoutSubtree(this);

        BufferedImage after = capturePageImage(true, m);
        double clamped = Math.max(0.0, Math.min(1.0, rawProgress));
        this.beforeRightSnapshot = before;
        this.afterRightSnapshot = after;
        this.flipForward = forward;
        this.flipProgress = (float) easeInOutCubic(clamped);
        this.flipping = true;
        repaint();
    }

    /**
     * Menghapus state preview animasi pembalikan halaman dan mengembalikan tampilan normal.
     */
    public void clearFlipPreview() {
        stopFlipInternal();
        repaint();
    }

    private void stopFlipInternal() {
        if (flipTimer != null) {
            flipTimer.stop();
            flipTimer = null;
        }
        flipping = false;
        beforeRightSnapshot = null;
        afterRightSnapshot = null;
    }

    private static double easeInOutCubic(double t) {
        return t < 0.5 ? 4.0 * t * t * t : 1.0 - Math.pow(-2.0 * t + 2.0, 3) / 2.0;
    }

    private static void layoutSubtree(Component root) {
        if (root instanceof Container cont) {
            cont.validate();
            cont.doLayout();
            for (Component child : cont.getComponents()) {
                layoutSubtree(child);
            }
            cont.doLayout();
        }
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if (flipping && beforeRightSnapshot != null && afterRightSnapshot != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            paintPageFlipOverlay(g2, computeMetrics());
            g2.dispose();
        }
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

        // 5. Lembaran kertas perkamen bertekstur, vignette tepi, bingkai atlas & lipatan tengah
        paintPaperBase(g2, m);

        g2.dispose();
    }

    private void paintPaperBase(Graphics2D g2, BookMetrics m) {
        RoundRectangle2D.Float paperRect = new RoundRectangle2D.Float(m.spreadX, m.spreadY, m.spreadW, m.spreadH, 6, 6);
        g2.setColor(BookTheme.PAPER_BG);
        g2.fill(paperRect);

        Shape oldClip = g2.getClip();
        g2.clip(paperRect);

        // Tekstur serat kertas perkamen tipis
        g2.setPaint(PARCHMENT_TEXTURE);
        g2.fillRect(m.spreadX, m.spreadY, m.spreadW, m.spreadH);

        // Vignette hangat tipis di tepi-tepi lembaran buku
        Color edgeWarm = new Color(0xDF, 0xD1, 0xB8, 72);
        Color edgeClear = new Color(0xDF, 0xD1, 0xB8, 0);
        g2.setPaint(new GradientPaint(m.spreadX, m.spreadY, edgeWarm, m.spreadX, m.spreadY + 22, edgeClear));
        g2.fillRect(m.spreadX, m.spreadY, m.spreadW, 22);
        g2.setPaint(new GradientPaint(m.spreadX, m.spreadY + m.spreadH, edgeWarm, m.spreadX, m.spreadY + m.spreadH - 22, edgeClear));
        g2.fillRect(m.spreadX, m.spreadY + m.spreadH - 22, m.spreadW, 22);
        g2.setPaint(new GradientPaint(m.spreadX, m.spreadY, edgeWarm, m.spreadX + 26, m.spreadY, edgeClear));
        g2.fillRect(m.spreadX, m.spreadY, 26, m.spreadH);
        g2.setPaint(new GradientPaint(m.spreadX + m.spreadW, m.spreadY, edgeWarm, m.spreadX + m.spreadW - 26, m.spreadY, edgeClear));
        g2.fillRect(m.spreadX + m.spreadW - 26, m.spreadY, 26, m.spreadH);

        g2.setClip(oldClip);

        g2.setStroke(new BasicStroke(1.0f));
        g2.setColor(BookTheme.PAPER_BORDER);
        g2.draw(paperRect);

        // Bingkai garis ganda ala atlas naturalis pada halaman kiri dan kanan
        int leftFrameW = (m.spineX - m.spreadX) - 24;
        int rightFrameW = (m.spreadX + m.spreadW - m.spineX) - 24;
        int frameH = m.spreadH - 22;
        paintAtlasPageFrame(g2, m.spreadX + 12, m.spreadY + 11, leftFrameW, frameH);
        paintAtlasPageFrame(g2, m.spineX + 12, m.spreadY + 11, rightFrameW, frameH);

        // Bayangan lipatan tengah (center spine crease)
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
    }

    private void paintAtlasPageFrame(Graphics2D g2, int x, int y, int w, int h) {
        if (w < 40 || h < 40) {
            return;
        }
        g2.setColor(new Color(0xD3, 0xC4, 0xA9, 175));
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawRect(x, y, w, h);

        g2.setColor(new Color(0xDF, 0xD3, 0xBC, 130));
        g2.setStroke(new BasicStroke(0.8f));
        g2.drawRect(x + 3, y + 3, w - 6, h - 6);

        int arm = 8;
        Color goldCorner = new Color(BookTheme.GOLD_FOIL.getRed(), BookTheme.GOLD_FOIL.getGreen(), BookTheme.GOLD_FOIL.getBlue(), 185);
        Color popDot = new Color(BookTheme.ACCENT_POP.getRed(), BookTheme.ACCENT_POP.getGreen(), BookTheme.ACCENT_POP.getBlue(), 155);
        g2.setStroke(new BasicStroke(1.4f));

        // Kiri atas
        g2.setColor(goldCorner);
        g2.drawLine(x, y + arm, x, y);
        g2.drawLine(x, y, x + arm, y);
        // Kanan atas
        g2.drawLine(x + w - arm, y, x + w, y);
        g2.drawLine(x + w, y, x + w, y + arm);
        // Kiri bawah
        g2.drawLine(x, y + h - arm, x, y + h);
        g2.drawLine(x, y + h, x + arm, y + h);
        // Kanan bawah
        g2.drawLine(x + w - arm, y + h, x + w, y + h);
        g2.drawLine(x + w, y + h - arm, x + w, y + h);

        g2.setColor(popDot);
        g2.fillOval(x + 2, y + 2, 3, 3);
        g2.fillOval(x + w - 5, y + 2, 3, 3);
        g2.fillOval(x + 2, y + h - 5, 3, 3);
        g2.fillOval(x + w - 5, y + h - 5, 3, 3);
    }

    private BufferedImage capturePageImage(boolean rightSide, BookMetrics m) {
        int pageX = rightSide ? m.spineX : m.spreadX;
        int pageW = Math.max(1, rightSide ? (m.spreadX + m.spreadW - m.spineX) : (m.spineX - m.spreadX));
        int pageH = Math.max(1, m.spreadH);

        BufferedImage img = new BufferedImage(pageW, pageH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        g2.translate(-pageX, -m.spreadY);
        paintPaperBase(g2, m);

        JPanel container = rightSide ? rightPageContainer : leftPageContainer;
        g2.translate(container.getX(), container.getY());
        g2.clipRect(0, 0, Math.max(1, container.getWidth()), Math.max(1, container.getHeight()));
        container.paint(g2);

        g2.dispose();
        return img;
    }

    private void paintPageFlipOverlay(Graphics2D g2, BookMetrics m) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setClip(m.spreadX - 4, m.spreadY - 18, m.spreadW + 8, m.spreadH + 36);

        int leftW = Math.max(1, m.spineX - m.spreadX);
        int rightW = Math.max(1, (m.spreadX + m.spreadW) - m.spineX);
        int topY = m.spreadY;
        int bottomY = m.spreadY + m.spreadH;

        if (flipForward) {
            if (flipProgress < 0.5f) {
                float phase = flipProgress / 0.5f;
                double foldRatio = Math.cos(phase * Math.PI * 0.5);
                int leafW = Math.max(2, (int) Math.round(rightW * foldRatio));
                int outerX = m.spineX + leafW;
                int curlLift = (int) Math.round(Math.sin(phase * Math.PI) * 14);

                int shadowW = 24 + (int) Math.round(Math.sin(phase * Math.PI) * 28);
                int shadowAlpha = Math.max(22, (int) Math.round(90 * Math.sin(phase * Math.PI * 0.85)));
                g2.setPaint(new GradientPaint(
                        outerX, 0, new Color(55, 38, 22, shadowAlpha),
                        outerX + shadowW, 0, new Color(55, 38, 22, 0)
                ));
                g2.fillRect(outerX, topY - 4, Math.min(shadowW, Math.max(0, (m.spreadX + m.spreadW) - outerX)), m.spreadH + 8);

                GeneralPath leaf = createCurledLeaf(m.spineX, outerX, topY, bottomY, -curlLift * 0.45, curlLift * 0.55);
                Shape prevClip = g2.getClip();
                g2.clip(leaf);

                int drawY = (int) Math.round(topY - curlLift * 0.45);
                int drawH = Math.max(1, (int) Math.round(m.spreadH + curlLift));
                g2.drawImage(beforeRightSnapshot, m.spineX, drawY, leafW, drawH, null);

                float[] dist = {0.0f, 0.78f, 1.0f};
                Color[] cols = {
                        new Color(60, 42, 26, 82),
                        new Color(255, 252, 244, 72),
                        new Color(205, 190, 166, 52)
                };
                g2.setPaint(new LinearGradientPaint(new Point2D.Float(m.spineX, 0), new Point2D.Float(outerX, 0), dist, cols));
                g2.fill(leaf);

                g2.setClip(prevClip);
                g2.setColor(new Color(0xC9, 0xBA, 0x9E, 210));
                g2.setStroke(new BasicStroke(1.1f));
                g2.draw(leaf);
            } else {
                float phase = (flipProgress - 0.5f) / 0.5f;
                double unfoldRatio = Math.sin(phase * Math.PI * 0.5);
                int leafW = Math.max(2, (int) Math.round(leftW * unfoldRatio));
                int outerX = m.spineX - leafW;
                int curlLift = (int) Math.round(Math.sin(phase * Math.PI) * 12);
                float alpha = phase > 0.80f ? Math.max(0f, 1f - (phase - 0.80f) / 0.20f) : 1f;

                Composite oldComp = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                int shadowW = 20 + (int) Math.round(Math.sin(phase * Math.PI) * 24);
                int shadowAlpha = Math.max(20, (int) Math.round(78 * Math.sin(phase * Math.PI)));
                g2.setPaint(new GradientPaint(
                        outerX - shadowW, 0, new Color(55, 38, 22, 0),
                        outerX, 0, new Color(55, 38, 22, shadowAlpha)
                ));
                g2.fillRect(Math.max(m.spreadX, outerX - shadowW), topY - 4, Math.min(shadowW, outerX - m.spreadX), m.spreadH + 8);

                GeneralPath leaf = createCurledLeaf(m.spineX, outerX, topY, bottomY, -curlLift * 0.45, curlLift * 0.55);
                paintReverseLeaf(g2, leaf, m.spineX, outerX, topY, bottomY, curlLift, beforeRightSnapshot, alpha);

                g2.setComposite(oldComp);
            }
        } else {
            if (flipProgress < 0.5f) {
                g2.drawImage(beforeRightSnapshot, m.spineX, topY, null);

                float phase = flipProgress / 0.5f;
                double foldRatio = Math.cos(phase * Math.PI * 0.5);
                int leafW = Math.max(2, (int) Math.round(leftW * foldRatio));
                int outerX = m.spineX - leafW;
                int curlLift = (int) Math.round(Math.sin(phase * Math.PI) * 12);
                float alpha = phase < 0.15f ? (phase / 0.15f) : 1f;

                Composite oldComp = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                int shadowW = 20 + (int) Math.round(Math.sin(phase * Math.PI) * 24);
                int shadowAlpha = Math.max(20, (int) Math.round(78 * Math.sin(phase * Math.PI)));
                g2.setPaint(new GradientPaint(
                        outerX - shadowW, 0, new Color(55, 38, 22, 0),
                        outerX, 0, new Color(55, 38, 22, shadowAlpha)
                ));
                g2.fillRect(Math.max(m.spreadX, outerX - shadowW), topY - 4, Math.min(shadowW, outerX - m.spreadX), m.spreadH + 8);

                GeneralPath leaf = createCurledLeaf(m.spineX, outerX, topY, bottomY, -curlLift * 0.45, curlLift * 0.55);
                paintReverseLeaf(g2, leaf, m.spineX, outerX, topY, bottomY, curlLift, afterRightSnapshot, alpha);

                g2.setComposite(oldComp);
            } else {
                g2.drawImage(beforeRightSnapshot, m.spineX, topY, null);

                float phase = (flipProgress - 0.5f) / 0.5f;
                double unfoldRatio = Math.sin(phase * Math.PI * 0.5);
                int leafW = Math.max(2, (int) Math.round(rightW * unfoldRatio));
                int outerX = m.spineX + leafW;
                int curlLift = (int) Math.round(Math.sin(phase * Math.PI) * 14);

                int shadowW = 24 + (int) Math.round(Math.sin(phase * Math.PI) * 28);
                int shadowAlpha = Math.max(22, (int) Math.round(88 * Math.sin(phase * Math.PI * 0.85)));
                g2.setPaint(new GradientPaint(
                        outerX, 0, new Color(55, 38, 22, shadowAlpha),
                        outerX + shadowW, 0, new Color(55, 38, 22, 0)
                ));
                g2.fillRect(outerX, topY - 4, Math.min(shadowW, Math.max(0, (m.spreadX + m.spreadW) - outerX)), m.spreadH + 8);

                GeneralPath leaf = createCurledLeaf(m.spineX, outerX, topY, bottomY, -curlLift * 0.45, curlLift * 0.55);
                Shape prevClip = g2.getClip();
                g2.clip(leaf);

                int drawY = (int) Math.round(topY - curlLift * 0.45);
                int drawH = Math.max(1, (int) Math.round(m.spreadH + curlLift));
                g2.drawImage(afterRightSnapshot, m.spineX, drawY, leafW, drawH, null);

                float[] dist = {0.0f, 0.78f, 1.0f};
                Color[] cols = {
                        new Color(60, 42, 26, 78),
                        new Color(255, 252, 244, 68),
                        new Color(205, 190, 166, 48)
                };
                g2.setPaint(new LinearGradientPaint(new Point2D.Float(m.spineX, 0), new Point2D.Float(outerX, 0), dist, cols));
                g2.fill(leaf);

                g2.setClip(prevClip);
                g2.setColor(new Color(0xC9, 0xBA, 0x9E, 210));
                g2.setStroke(new BasicStroke(1.1f));
                g2.draw(leaf);
            }
        }
    }

    private void paintReverseLeaf(
            Graphics2D g2,
            GeneralPath leaf,
            int spineX,
            int outerX,
            int topY,
            int bottomY,
            int curlLift,
            BufferedImage bleedSnapshot,
            float parentAlpha
    ) {
        Shape prevClip = g2.getClip();
        g2.clip(leaf);

        g2.setPaint(new GradientPaint(
                spineX, 0, new Color(0xE4, 0xD8, 0xC1),
                outerX, 0, new Color(0xFB, 0xF7, 0xEE)
        ));
        g2.fill(leaf);

        if (bleedSnapshot != null) {
            Composite prevComp = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, parentAlpha * 0.11f));
            int dy1 = (int) Math.round(topY - curlLift * 0.45);
            int dy2 = (int) Math.round(bottomY + curlLift * 0.55);
            g2.drawImage(
                    bleedSnapshot,
                    spineX, dy1, outerX, dy2,
                    0, 0, bleedSnapshot.getWidth(), bleedSnapshot.getHeight(),
                    null
            );
            g2.setComposite(prevComp);
        }

        g2.setClip(prevClip);
        g2.setColor(new Color(0xC9, 0xBA, 0x9E, 210));
        g2.setStroke(new BasicStroke(1.1f));
        g2.draw(leaf);
    }

    private static GeneralPath createCurledLeaf(
            int spineX,
            int outerX,
            int topY,
            int bottomY,
            double topShift,
            double bottomShift
    ) {
        double ctrlX = spineX + (outerX - spineX) * 0.55;
        GeneralPath p = new GeneralPath();
        p.moveTo(spineX, topY);
        p.quadTo(ctrlX, topY + topShift * 0.35, outerX, topY + topShift);
        p.lineTo(outerX, bottomY + bottomShift);
        p.quadTo(ctrlX, bottomY + bottomShift * 0.35, spineX, bottomY);
        p.closePath();
        return p;
    }

    private static TexturePaint createParchmentTexture() {
        int size = 160;
        BufferedImage tex = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = tex.createGraphics();
        Random rng = new Random(42L);

        for (int i = 0; i < 650; i++) {
            int x = rng.nextInt(size);
            int y = rng.nextInt(size);
            int alpha = 4 + rng.nextInt(7);
            g2.setColor(new Color(0x6E, 0x58, 0x40, alpha));
            g2.fillRect(x, y, 1 + rng.nextInt(2), 1);
        }

        for (int i = 0; i < 45; i++) {
            int x = rng.nextInt(size - 16);
            int y = rng.nextInt(size);
            int len = 6 + rng.nextInt(12);
            int alpha = 4 + rng.nextInt(5);
            g2.setColor(new Color(0x8C, 0x76, 0x5A, alpha));
            g2.drawLine(x, y, x + len, y);
        }

        g2.dispose();
        return new TexturePaint(tex, new Rectangle(0, 0, size, size));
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

            // Garis jahitan pita kain tipis di tepi atas dan bawah
            g2.setColor(new Color(255, 255, 255, 55));
            g2.setStroke(new BasicStroke(0.9f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10.0f, new float[]{4.0f, 3.0f}, 0.0f));
            g2.drawLine(4, 4, w - 12, 4);
            g2.drawLine(4, h - 7, w - 12, h - 7);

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
