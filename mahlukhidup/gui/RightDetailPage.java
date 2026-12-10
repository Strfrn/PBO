package mahlukhidup.gui;

import mahlukhidup.DataSpesies;
import mahlukhidup.MahlukHidup;
import mahlukhidup.hewan.Aves;
import mahlukhidup.hewan.Hewan;
import mahlukhidup.hewan.Mamalia;
import mahlukhidup.hewan.Reptilia;
import mahlukhidup.tumbuhan.Angiospermae;
import mahlukhidup.tumbuhan.Gymnospermae;
import mahlukhidup.tumbuhan.Lumut;
import mahlukhidup.tumbuhan.Tumbuhan;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Halaman kanan buku ensiklopedia bergaya jurnal naturalis editorial:
 * hero 2-kolom dengan foto miring (-2.2°) + stiker emblem menempel di pojok foto,
 * strip fakta terbuka tanpa kotak tabel, tab perilaku bergaris bawah, dan catatan bergaris buku.
 */
public class RightDetailPage extends JPanel {

    private static final DecimalFormat NUM_FMT = new DecimalFormat("0.###");

    private final Consumer<String> onHabitatClicked;
    private final ScrollableColumnPanel contentPanel;
    private final JScrollPane scrollPane;

    private final JLabel kickerLabel;
    private final JTextArea namaTextArea;
    private final JTextArea namaIlmiahLabel;
    private final JLabel statusInlineLabel;
    private final JPanel habitatWrapPanel;
    private final MountedPhotoPanel photoPanel;
    private final EditorialSpecStrip specStrip;
    private final JTextArea footnoteArea;
    private final JPanel actionTabsPanel;
    private final RuledJournalPanel journalPanel;
    private final JTextArea catatanTextArea;
    private final JLabel colophonTaxonLabel;
    private final JLabel specimenStampLabel;
    private final JLabel footerPageLabel;
    private final Map<String, JButton> actionTabs = new LinkedHashMap<>();

    private Color currentAccent = BookTheme.ACCENT_HEWAN;
    private String activeActionName = "Tumbuh";

    public RightDetailPage(Consumer<String> onHabitatClicked) {
        this.onHabitatClicked = onHabitatClicked;
        setOpaque(false);
        setLayout(new BorderLayout(0, 6));

        contentPanel = new ScrollableColumnPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(2, 0, 8, 8));

        // =============================================================
        // 1. ASYMMETRIC EDITORIAL HERO (Judul Kiri | Foto Miring + Stiker Kanan)
        // =============================================================
        JPanel heroPanel = new JPanel(new BorderLayout(8, 0));
        heroPanel.setOpaque(false);
        heroPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));

        kickerLabel = new JLabel("ANIMALIA  \u00b7  MAMALIA");
        kickerLabel.setFont(new Font("Segoe UI", Font.BOLD, 9));
        kickerLabel.setForeground(BookTheme.ACCENT_HEWAN);
        kickerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        kickerLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        heroLeft.add(kickerLabel);

        heroLeft.add(Box.createVerticalStrut(4));

        namaTextArea = new JTextArea("Pilih Spesies");
        namaTextArea.setEditable(false);
        namaTextArea.setFocusable(false);
        namaTextArea.setLineWrap(true);
        namaTextArea.setWrapStyleWord(true);
        namaTextArea.setOpaque(false);
        namaTextArea.setFont(new Font("Georgia", Font.BOLD, 20));
        namaTextArea.setForeground(BookTheme.INK_PRIMARY);
        namaTextArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        namaTextArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroLeft.add(namaTextArea);

        heroLeft.add(Box.createVerticalStrut(2));

        namaIlmiahLabel = new JTextArea("-");
        namaIlmiahLabel.setEditable(false);
        namaIlmiahLabel.setFocusable(false);
        namaIlmiahLabel.setLineWrap(true);
        namaIlmiahLabel.setWrapStyleWord(true);
        namaIlmiahLabel.setOpaque(false);
        namaIlmiahLabel.setFont(BookTheme.FONT_SCIENTIFIC);
        namaIlmiahLabel.setForeground(BookTheme.INK_SECONDARY);
        namaIlmiahLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 4));
        namaIlmiahLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroLeft.add(namaIlmiahLabel);

        heroLeft.add(Box.createVerticalStrut(6));

        statusInlineLabel = new JLabel("\u25cf  Masih Hidup");
        statusInlineLabel.setFont(BookTheme.FONT_SMALL);
        statusInlineLabel.setForeground(BookTheme.ACCENT_TUMBUHAN);
        statusInlineLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusInlineLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        heroLeft.add(statusInlineLabel);

        heroLeft.add(Box.createVerticalStrut(7));

        JPanel accentRule = new JPanel();
        accentRule.setOpaque(true);
        accentRule.setBackground(BookTheme.ACCENT_POP);
        accentRule.setPreferredSize(new Dimension(44, 2));
        accentRule.setMaximumSize(new Dimension(44, 2));
        accentRule.setAlignmentX(Component.LEFT_ALIGNMENT);
        heroLeft.add(accentRule);

        photoPanel = new MountedPhotoPanel();

        heroPanel.add(heroLeft, BorderLayout.CENTER);
        heroPanel.add(photoPanel, BorderLayout.EAST);
        contentPanel.add(heroPanel);

        contentPanel.add(Box.createVerticalStrut(8));

        // Habitat Alami full-width agar tidak terpotong di kolom sempit
        JPanel habRow = new JPanel(new BorderLayout(8, 0));
        habRow.setOpaque(false);
        habRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel habKicker = new JLabel("HABITAT:");
        habKicker.setFont(BookTheme.FONT_KICKER);
        habKicker.setForeground(BookTheme.INK_MUTED);
        habKicker.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        habKicker.setVerticalAlignment(SwingConstants.TOP);

        habitatWrapPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 5, 2));
        habitatWrapPanel.setOpaque(false);
        habRow.add(habKicker, BorderLayout.WEST);
        habRow.add(habitatWrapPanel, BorderLayout.CENTER);
        contentPanel.add(habRow);

        contentPanel.add(Box.createVerticalStrut(8));

        // =============================================================
        // 2. OPEN EDITORIAL SPEC STRIP (Tanpa Kotak Tabel)
        // =============================================================
        specStrip = new EditorialSpecStrip();
        specStrip.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(specStrip);

        footnoteArea = new JTextArea();
        footnoteArea.setEditable(false);
        footnoteArea.setFocusable(false);
        footnoteArea.setLineWrap(true);
        footnoteArea.setWrapStyleWord(true);
        footnoteArea.setOpaque(false);
        footnoteArea.setFont(new Font("Georgia", Font.ITALIC, 11));
        footnoteArea.setForeground(BookTheme.INK_SECONDARY);
        footnoteArea.setBorder(BorderFactory.createEmptyBorder(5, 4, 2, 4));
        footnoteArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(footnoteArea);

        contentPanel.add(Box.createVerticalStrut(10));

        // =============================================================
        // 3. UNDERLINED INK BEHAVIOR TABS + RULED FIELD JOURNAL
        // =============================================================
        JLabel catatanKicker = new JLabel("CATATAN LAPANGAN");
        catatanKicker.setFont(BookTheme.FONT_KICKER);
        catatanKicker.setForeground(BookTheme.INK_MUTED);
        catatanKicker.setAlignmentX(Component.LEFT_ALIGNMENT);
        catatanKicker.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        contentPanel.add(catatanKicker);

        contentPanel.add(Box.createVerticalStrut(4));

        actionTabsPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 12, 3));
        actionTabsPanel.setOpaque(false);
        actionTabsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(actionTabsPanel);

        contentPanel.add(Box.createVerticalStrut(6));

        journalPanel = new RuledJournalPanel();
        journalPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        catatanTextArea = new JTextArea();
        catatanTextArea.setEditable(false);
        catatanTextArea.setFocusable(false);
        catatanTextArea.setLineWrap(true);
        catatanTextArea.setWrapStyleWord(true);
        catatanTextArea.setOpaque(false);
        catatanTextArea.setFont(BookTheme.FONT_JOURNAL);
        catatanTextArea.setForeground(BookTheme.INK_PRIMARY);
        catatanTextArea.setBorder(BorderFactory.createEmptyBorder(4, 28, 10, 6));

        journalPanel.add(catatanTextArea, BorderLayout.CENTER);
        contentPanel.add(journalPanel);

        contentPanel.add(Box.createVerticalStrut(10));

        JPanel colophonPanel = new JPanel(new BorderLayout(8, 6));
        colophonPanel.setOpaque(false);
        colophonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        colophonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        colophonPanel.add(BookTheme.createOrnamentalDivider(BookTheme.GOLD_FOIL), BorderLayout.NORTH);

        colophonTaxonLabel = new JLabel("Klasifikasi: Hewan  \u203a  Mamalia");
        colophonTaxonLabel.setFont(new Font("Georgia", Font.ITALIC, 11));
        colophonTaxonLabel.setForeground(BookTheme.INK_MUTED);

        specimenStampLabel = new JLabel("SPESIMEN #01", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(new Color(
                        BookTheme.ACCENT_POP_SOFT.getRed(),
                        BookTheme.ACCENT_POP_SOFT.getGreen(),
                        BookTheme.ACCENT_POP_SOFT.getBlue(),
                        135
                ));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 5, 5);
                Color stampBorder = new Color(
                        BookTheme.ACCENT_POP.getRed(),
                        BookTheme.ACCENT_POP.getGreen(),
                        BookTheme.ACCENT_POP.getBlue(),
                        115
                );
                g2.setColor(stampBorder);
                g2.setStroke(new BasicStroke(1.0f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, 5, 5);
                g2.setStroke(new BasicStroke(0.6f));
                g2.drawRoundRect(2, 2, w - 5, h - 5, 3, 3);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        specimenStampLabel.setOpaque(false);
        specimenStampLabel.setFont(new Font("Segoe UI", Font.BOLD, 9));
        specimenStampLabel.setForeground(BookTheme.ACCENT_POP);
        specimenStampLabel.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        colophonPanel.add(colophonTaxonLabel, BorderLayout.CENTER);
        colophonPanel.add(specimenStampLabel, BorderLayout.EAST);
        contentPanel.add(colophonPanel);

        scrollPane = BookTheme.wrapTransparentScroll(contentPanel);
        add(scrollPane, BorderLayout.CENTER);

        // Footer klasik nomor halaman
        footerPageLabel = new JLabel("\u2014  Halaman 1  \u2014", SwingConstants.RIGHT);
        footerPageLabel.setFont(BookTheme.FONT_PAGE_NUM);
        footerPageLabel.setForeground(BookTheme.INK_MUTED);
        footerPageLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        add(footerPageLabel, BorderLayout.SOUTH);
    }

    /**
     * Memperbarui seluruh halaman kanan berdasarkan objek MahlukHidup asli.
     */
    public void tampilkanSpesies(MahlukHidup mh, int nomorHalaman) {
        if (mh == null) {
            return;
        }

        boolean isHewan = mh instanceof Hewan;
        currentAccent = isHewan ? BookTheme.ACCENT_HEWAN : BookTheme.ACCENT_TUMBUHAN;
        String kingdomLatin = isHewan ? "ANIMALIA" : "PLANTAE";
        String kelompok = DataSpesies.getKelompok(mh);

        kickerLabel.setText(kingdomLatin + " \u00b7 " + kelompok.toUpperCase(Locale.ROOT));
        kickerLabel.setForeground(currentAccent);

        if (mh.isMasihHidup()) {
            statusInlineLabel.setText("\u25cf  Masih Hidup");
            statusInlineLabel.setForeground(BookTheme.ACCENT_TUMBUHAN);
        } else {
            statusInlineLabel.setText("\u25cf  Mati");
            statusInlineLabel.setForeground(new Color(0x9E, 0x2A, 0x2B));
        }

        namaTextArea.setText(mh.getNama());
        namaIlmiahLabel.setText(mh.getNamaIlmiah());

        photoPanel.setSpecimen(
                AssetLoader.getSpeciesImage(mh),
                AssetLoader.getCategoryEmblemIcon(kelompok, 46)
        );

        isiHabitatTags(mh);
        isiSpecStrip(mh);
        isiTabPerilaku(mh);

        journalPanel.setWatermarkEmblem(AssetLoader.getCategoryEmblemIcon(kelompok, 82));
        colophonTaxonLabel.setText("Klasifikasi: " + DataSpesies.getKingdom(mh) + "  \u203a  " + kelompok);
        specimenStampLabel.setText(String.format("SPESIMEN #%02d", Math.max(1, nomorHalaman)));

        jalankanAksi("Tumbuh", mh::tumbuh);

        footerPageLabel.setText("\u2014  Halaman " + nomorHalaman + "  \u2014");

        updateWrapWidths();
        contentPanel.revalidate();
        contentPanel.repaint();
        scrollPane.getVerticalScrollBar().setValue(0);
    }

    /**
     * Menjalankan aksi perilaku spesies via OutputCapture dan menampilkannya pada jurnal bergaris.
     */
    public void jalankanAksi(String namaAksi, Runnable aksi) {
        this.activeActionName = namaAksi;
        updateActiveTabVisuals();

        String hasil = OutputCapture.tangkap(aksi);
        catatanTextArea.setText(hasil.isEmpty() ? "(Tidak ada catatan output)" : hasil);

        journalPanel.setAccent(BookTheme.ACCENT_POP);
        updateWrapWidths();
        journalPanel.invalidate();
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void updateWrapWidths() {
        int colW = contentPanel.getWidth();
        if (colW <= 0) {
            return;
        }
        int leftHeroW = Math.max(150, colW - photoPanel.getPreferredSize().width - 24);
        namaTextArea.setSize(new Dimension(leftHeroW, Short.MAX_VALUE));
        namaIlmiahLabel.setSize(new Dimension(leftHeroW, Short.MAX_VALUE));
        footnoteArea.setSize(new Dimension(Math.max(220, colW - 18), Short.MAX_VALUE));
        catatanTextArea.setSize(new Dimension(Math.max(220, colW - 54), Short.MAX_VALUE));
    }

    private void isiHabitatTags(MahlukHidup mh) {
        habitatWrapPanel.removeAll();
        for (String hab : mh.getHabitat()) {
            JButton tag = createEditorialHabitatTag(hab);
            tag.addActionListener(e -> {
                if (onHabitatClicked != null) {
                    onHabitatClicked.accept(hab);
                }
            });
            habitatWrapPanel.add(tag);
        }
        habitatWrapPanel.revalidate();
        habitatWrapPanel.repaint();
    }

    private JButton createEditorialHabitatTag(String hab) {
        JButton btn = new JButton("\u2022 " + hab) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean over = getModel().isRollover();
                g2.setColor(over ? BookTheme.SELECTION_BG : new Color(0xF5, 0xEE, 0xE0, 175));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(over ? BookTheme.ACCENT_HABITAT : BookTheme.PAPER_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(BookTheme.FONT_SMALL);
        btn.setForeground(BookTheme.ACCENT_HABITAT);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 9));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Lihat daftar penghuni zona " + hab);
        return btn;
    }

    private void isiSpecStrip(MahlukHidup mh) {
        List<SpecItem> items = new ArrayList<>();
        items.add(new SpecItem("USIA", NUM_FMT.format(mh.getUsia()) + " thn"));
        items.add(new SpecItem("BERAT", NUM_FMT.format(mh.getBerat()) + " kg"));

        StringBuilder footnote = new StringBuilder();
        if (mh instanceof Hewan h) {
            items.add(new SpecItem("MAKANAN", BookTheme.formatEnumLabel(h.getJenisMakanan())));
            items.add(new SpecItem("REPRODUKSI", BookTheme.formatEnumLabel(h.getJenisReproduksi())));
            if (h instanceof Aves aves) {
                footnote.append("Kemampuan Terbang: ")
                        .append(aves.isKemampuanTerbang() ? "Dapat Terbang" : "Tidak Terbang");
            }
        } else if (mh instanceof Tumbuhan t) {
            items.add(new SpecItem("REPRODUKSI", BookTheme.formatEnumLabel(t.getJenisReproduksi())));
            items.add(new SpecItem("PERTUMBUHAN", BookTheme.formatEnumLabel(t.getJenisPertumbuhan())));
            footnote.append("Kebutuhan Air: ").append(BookTheme.formatEnumLabel(t.getKebutuhanAir()))
                    .append("   \u00b7   Cahaya: ").append(BookTheme.formatEnumLabel(t.getKebutuhanCahaya()));
            if (t instanceof Angiospermae ang) {
                footnote.append("   \u00b7   Keping Biji: ").append(BookTheme.formatEnumLabel(ang.getJenisKepingBiji()));
            } else if (t instanceof Gymnospermae gym) {
                footnote.append("   \u00b7   Strobilus: ").append(BookTheme.formatEnumLabel(gym.getJenisStrobilus()));
            } else if (t instanceof Lumut lum) {
                footnote.append("   \u00b7   Pembuluh Angkut: ")
                        .append(lum.isMemilikiPembuluhAngkut() ? "Ada" : "Tidak Ada");
            }
        }

        specStrip.setItems(items);
        String noteStr = footnote.toString();
        footnoteArea.setText(noteStr);
        footnoteArea.setVisible(!noteStr.isEmpty());
    }

    private void isiTabPerilaku(MahlukHidup mh) {
        actionTabsPanel.removeAll();
        actionTabs.clear();

        tambahTabPerilaku("Tumbuh", mh::tumbuh);
        tambahTabPerilaku("Berkembang Biak", mh::berkembangBiak);
        tambahTabPerilaku("Bernapas", mh::bernapas);
        tambahTabPerilaku("Respons", mh::meresponsRangsangan);

        if (mh instanceof Hewan h) {
            tambahTabPerilaku("Makan", h::makan);
            tambahTabPerilaku("Bergerak", h::bergerak);
            if (h instanceof Mamalia m) {
                tambahTabPerilaku("Menyusui Anak", m::menyusuiAnak);
            } else if (h instanceof Reptilia r) {
                tambahTabPerilaku("Berganti Kulit", r::bergantiKulit);
            }
        } else if (mh instanceof Tumbuhan t) {
            tambahTabPerilaku("Fotosintesis", t::fotosintesis);
            tambahTabPerilaku("Serap Air", t::menyerapAir);
            tambahTabPerilaku("Serap Nutrisi", t::menyerapNutrisi);
        }

        actionTabsPanel.revalidate();
        actionTabsPanel.repaint();
    }

    private void tambahTabPerilaku(String label, Runnable aksi) {
        JButton tab = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                boolean active = Boolean.TRUE.equals(getClientProperty("activeTab"));
                boolean hover = getModel().isRollover();
                if (active || hover) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(active ? BookTheme.ACCENT_POP : new Color(0x8C, 0x7B, 0x6B, 140));
                    int lineH = active ? 2 : 1;
                    g2.fillRect(0, getHeight() - lineH, getWidth(), lineH);
                    g2.dispose();
                }
            }
        };
        tab.setFont(BookTheme.FONT_BODY);
        tab.setForeground(BookTheme.INK_SECONDARY);
        tab.setContentAreaFilled(false);
        tab.setFocusPainted(false);
        tab.setBorderPainted(false);
        tab.setOpaque(false);
        tab.setRolloverEnabled(true);
        tab.setBorder(BorderFactory.createEmptyBorder(2, 1, 5, 3));
        tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tab.addActionListener(e -> jalankanAksi(label, aksi));
        actionTabs.put(label, tab);
        actionTabsPanel.add(tab);
    }

    private void updateActiveTabVisuals() {
        for (Map.Entry<String, JButton> entry : actionTabs.entrySet()) {
            boolean isActive = entry.getKey().equals(activeActionName);
            JButton tab = entry.getValue();
            tab.putClientProperty("activeTab", isActive);
            tab.setFont(isActive ? BookTheme.FONT_BODY_BOLD : BookTheme.FONT_BODY);
            tab.setForeground(isActive ? BookTheme.ACCENT_POP : BookTheme.INK_SECONDARY);
            tab.revalidate();
            tab.repaint();
        }
    }

    private record SpecItem(String label, String value) {
    }

    /**
     * Panel foto bergaya foto kolektor klasik yang miring -2.2° dengan pita perekat atas
     * dan stiker emblem kategori menempel tumpang-tindih di pojok kanan atas.
     */
    private static final class MountedPhotoPanel extends JPanel {
        private BufferedImage photo;
        private ImageIcon emblem;

        MountedPhotoPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(202, 152));
            setMinimumSize(new Dimension(184, 140));
        }

        void setSpecimen(BufferedImage photo, ImageIcon emblem) {
            this.photo = photo;
            this.emblem = emblem;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            int w = getWidth();
            int h = getHeight();
            int matW = Math.min(170, w - 26);
            int matH = Math.min(126, h - 22);
            int matX = 6;
            int matY = 14;
            double cx = matX + matW / 2.0;
            double cy = matY + matH / 2.0;

            Graphics2D rot = (Graphics2D) g2.create();
            rot.rotate(Math.toRadians(-2.2), cx, cy);

            // Bayangan lembut di bawah foto
            rot.setColor(new Color(0x2B, 0x21, 0x18, 36));
            rot.fillRoundRect(matX + 3, matY + 4, matW, matH, 5, 5);

            // Mat kertas kolektor (#FFFDF9) dengan margin bawah lebih lebar
            rot.setColor(new Color(0xFF, 0xFD, 0xF9));
            rot.fillRoundRect(matX, matY, matW, matH, 4, 4);
            rot.setColor(BookTheme.PAGE_EDGE_LINE);
            rot.setStroke(new BasicStroke(1.0f));
            rot.drawRoundRect(matX, matY, matW, matH, 4, 4);

            int padSide = 6;
            int padBottom = 11;
            int ix = matX + padSide;
            int iy = matY + padSide;
            int iw = matW - 2 * padSide;
            int ih = matH - padSide - padBottom;

            if (photo != null) {
                RoundRectangle2D.Float clip = new RoundRectangle2D.Float(ix, iy, iw, ih, 3, 3);
                rot.setClip(clip);
                double scale = Math.max(iw / (double) photo.getWidth(), ih / (double) photo.getHeight());
                int dw = (int) Math.round(photo.getWidth() * scale);
                int dh = (int) Math.round(photo.getHeight() * scale);
                int dx = ix + (iw - dw) / 2;
                int dy = iy + (ih - dh) / 2;
                rot.drawImage(photo, dx, dy, dw, dh, null);
                rot.setClip(null);
            } else {
                rot.setColor(BookTheme.PAPER_ALT);
                rot.fillRect(ix, iy, iw, ih);
            }

            rot.setColor(new Color(0x8C, 0x7B, 0x6B, 140));
            rot.setStroke(new BasicStroke(0.8f));
            rot.drawRect(ix, iy, iw, ih);

            // Strip pita arsip tipis di bagian atas tengah foto
            rot.setColor(new Color(0xE8, 0xDF, 0xCE, 195));
            rot.fillRect((int) cx - 18, matY - 5, 36, 10);
            rot.setColor(new Color(0xCB, 0xBF, 0xAA, 170));
            rot.drawRect((int) cx - 18, matY - 5, 36, 10);

            rot.dispose();

            // Stiker emblem kategori tegak menempel tumpang-tindih di pojok kanan atas foto
            if (emblem != null) {
                int ew = emblem.getIconWidth();
                int eh = emblem.getIconHeight();
                int ex = Math.min(w - ew - 2, matX + matW - (ew / 2) - 4);
                int ey = Math.max(2, matY - 12);

                g2.setColor(new Color(0x2B, 0x21, 0x18, 42));
                g2.fillOval(ex + 2, ey + 3, ew, eh);
                emblem.paintIcon(this, g2, ex, ey);
            }

            g2.dispose();
        }
    }

    /**
     * Strip fakta biologis terbuka bergaya editorial (tanpa kotak border persegi).
     */
    private static final class EditorialSpecStrip extends JPanel {
        private static final Font FONT_STRIP_LABEL = new Font("Segoe UI", Font.BOLD, 9);
        private List<SpecItem> items = List.of();

        EditorialSpecStrip() {
            setOpaque(false);
            setPreferredSize(new Dimension(380, 48));
            setMinimumSize(new Dimension(240, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        }

        void setItems(List<SpecItem> items) {
            this.items = (items != null) ? items : List.of();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Latar perkamen hangat tipis di dalam strip fakta
            g2.setColor(new Color(0xF2, 0xEA, 0xDA, 155));
            g2.fillRect(0, 2, Math.max(1, w - 1), Math.max(1, h - 5));

            // Garis atas & bawah ganda ala halaman ensiklopedia
            g2.setColor(BookTheme.PAPER_BORDER);
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawLine(0, 1, w - 1, 1);
            g2.drawLine(0, h - 2, w - 1, h - 2);

            g2.setColor(new Color(0xDC, 0xD1, 0xBC, 140));
            g2.drawLine(0, 4, w - 1, 4);
            g2.drawLine(0, h - 5, w - 1, h - 5);

            // Ornamen berlian foil emas kecil di sisi kiri & kanan strip
            int midY = h / 2;
            g2.setColor(new Color(BookTheme.GOLD_FOIL.getRed(), BookTheme.GOLD_FOIL.getGreen(), BookTheme.GOLD_FOIL.getBlue(), 190));
            g2.fillPolygon(new int[]{4, 6, 4, 2}, new int[]{midY - 2, midY, midY + 2, midY}, 4);
            if (w > 20) {
                int rx = w - 5;
                g2.fillPolygon(new int[]{rx, rx + 2, rx, rx - 2}, new int[]{midY - 2, midY, midY + 2, midY}, 4);
            }

            int n = items.size();
            if (n > 0) {
                double colW = w / (double) n;
                for (int i = 0; i < n; i++) {
                    SpecItem item = items.get(i);
                    int x0 = (int) Math.round(i * colW);
                    int x1 = (int) Math.round((i + 1) * colW);
                    int cellW = x1 - x0;

                    if (i > 0) {
                        g2.setColor(new Color(0xDC, 0xD1, 0xBC, 160));
                        g2.drawLine(x0, 9, x0, h - 10);
                    }

                    g2.setFont(FONT_STRIP_LABEL);
                    FontMetrics kFm = g2.getFontMetrics();
                    int kx = x0 + Math.max(4, (cellW - kFm.stringWidth(item.label())) / 2);
                    g2.setColor(BookTheme.INK_MUTED);
                    g2.drawString(item.label(), kx, 19);

                    g2.setFont(BookTheme.FONT_STAT_VALUE);
                    FontMetrics vFm = g2.getFontMetrics();
                    String val = item.value();
                    int vx = x0 + Math.max(4, (cellW - vFm.stringWidth(val)) / 2);
                    g2.setColor(BookTheme.INK_PRIMARY);
                    g2.drawString(val, vx, 36);
                }
            }

            g2.dispose();
        }
    }

    /**
     * Panel catatan lapangan bergaris tipis ala buku catatan naturalis dengan tanda kutip dekoratif.
     */
    private static final class RuledJournalPanel extends JPanel {
        private Color accent = BookTheme.ACCENT_POP;
        private ImageIcon watermarkEmblem;

        RuledJournalPanel() {
            super(new BorderLayout());
            setOpaque(false);
        }

        void setAccent(Color accent) {
            if (accent != null) {
                this.accent = accent;
            }
            repaint();
        }

        void setWatermarkEmblem(ImageIcon watermarkEmblem) {
            this.watermarkEmblem = watermarkEmblem;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(156, d.height));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Watermark stiker emblem kategori samar di sudut kanan bawah jurnal
            if (watermarkEmblem != null) {
                int ew = watermarkEmblem.getIconWidth();
                int eh = watermarkEmblem.getIconHeight();
                int wx = Math.max(36, w - ew - 10);
                int wy = Math.max(8, h - eh - 6);
                Composite oldComp = g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.13f));
                watermarkEmblem.paintIcon(this, g2, wx, wy);
                g2.setComposite(oldComp);

                g2.setColor(new Color(0x8C, 0x7B, 0x6B, 34));
                g2.setStroke(new BasicStroke(0.9f));
                g2.drawOval(wx - 4, wy - 4, ew + 8, eh + 8);
            }

            // Tanda kutip pembuka dekoratif besar & lembut
            g2.setFont(new Font("Georgia", Font.BOLD, 42));
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 58));
            g2.drawString("\u201c", 2, 34);

            // Garis catatan tipis selaras tinggi baris FONT_JOURNAL
            FontMetrics fm = g2.getFontMetrics(BookTheme.FONT_JOURNAL);
            int lineH = Math.max(18, fm.getHeight());
            int firstRuleY = 4 + fm.getAscent() + 3;
            g2.setColor(new Color(0xDC, 0xD1, 0xBC, 125));
            g2.setStroke(new BasicStroke(0.8f));
            for (int y = firstRuleY; y < h - 4; y += lineH) {
                g2.drawLine(26, y, w - 4, y);
            }

            g2.dispose();
        }
    }

    /**
     * Panel kolom yang melacak lebar viewport scroll pane agar text area dan wrap layout
     * membungkus baris sesuai lebar halaman kanan tanpa scroll horizontal.
     */
    private final class ScrollableColumnPanel extends JPanel implements Scrollable {
        @Override
        public void doLayout() {
            updateWrapWidths();
            super.doLayout();
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 48;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /**
     * FlowLayout yang menghitung tinggi baris secara akurat saat dibungkus ke baris berikutnya.
     */
    private static final class WrapLayout extends FlowLayout {
        WrapLayout(int align, int hgap, int vgap) {
            super(align, hgap, vgap);
        }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            Dimension minimum = layoutSize(target, false);
            minimum.width -= (getHgap() + 1);
            return minimum;
        }

        private Dimension layoutSize(Container target, boolean preferred) {
            synchronized (target.getTreeLock()) {
                int targetWidth = target.getSize().width;
                Container container = target;
                while (targetWidth == 0 && container.getParent() != null) {
                    container = container.getParent();
                    targetWidth = container.getSize().width;
                }
                if (targetWidth == 0) {
                    targetWidth = Integer.MAX_VALUE;
                }

                Insets insets = target.getInsets();
                int horizontalInsetsAndGap = insets.left + insets.right + (getHgap() * 2);
                int maxWidth = targetWidth - horizontalInsetsAndGap;

                Dimension dim = new Dimension(0, 0);
                int rowWidth = 0;
                int rowHeight = 0;
                int nmembers = target.getComponentCount();

                for (int i = 0; i < nmembers; i++) {
                    Component m = target.getComponent(i);
                    if (m.isVisible()) {
                        Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
                        if (rowWidth + d.width > maxWidth && rowWidth > 0) {
                            dim.width = Math.max(dim.width, rowWidth);
                            dim.height += rowHeight + getVgap();
                            rowWidth = 0;
                            rowHeight = 0;
                        }
                        if (rowWidth != 0) {
                            rowWidth += getHgap();
                        }
                        rowWidth += d.width;
                        rowHeight = Math.max(rowHeight, d.height);
                    }
                }
                dim.width = Math.max(dim.width, rowWidth);
                dim.height += rowHeight + insets.top + insets.bottom + getVgap() * 2;
                return dim;
            }
        }
    }
}
