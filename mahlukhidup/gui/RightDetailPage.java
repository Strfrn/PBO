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
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Halaman kanan buku ensiklopedia: menampilkan profil biologis, atribut enum,
 * chip habitat alami yang dapat diklik, tombol aksi polimorfisme, dan catatan lapangan.
 */
public class RightDetailPage extends JPanel {

    private static final DecimalFormat NUM_FMT = new DecimalFormat("0.###");

    private final Consumer<String> onHabitatClicked;
    private final ScrollableColumnPanel contentPanel;
    private final JScrollPane scrollPane;

    private final JPanel badgeRow;
    private final JLabel taxonomyBadge;
    private final JLabel statusBadge;
    private final JLabel emblemLabel;
    private final JLabel namaLabel;
    private final JLabel namaIlmiahLabel;
    private final IllustrationPlatePanel platePanel;
    private final JPanel faktaGridPanel;
    private final JPanel habitatWrapPanel;
    private final JPanel actionButtonsPanel;
    private final JPanel catatanBox;
    private final JLabel catatanTitleLabel;
    private final JTextArea catatanTextArea;
    private final JLabel footerPageLabel;
    private final Map<String, JButton> actionButtons = new LinkedHashMap<>();

    private Color currentAccent = BookTheme.ACCENT_HEWAN;
    private String activeActionName = "Tumbuh";

    public RightDetailPage(Consumer<String> onHabitatClicked) {
        this.onHabitatClicked = onHabitatClicked;
        setOpaque(false);
        setLayout(new BorderLayout(0, 8));

        contentPanel = new ScrollableColumnPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 8));

        // 1 & 2. Header dengan Badge, Judul Spesies, dan Stiker Emblem Kategori
        JPanel headerRow = new JPanel(new BorderLayout(10, 0));
        headerRow.setOpaque(false);
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        JPanel headerLeft = new JPanel();
        headerLeft.setOpaque(false);
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.Y_AXIS));

        badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        badgeRow.setOpaque(false);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        taxonomyBadge = BookTheme.createBadge("Animalia", BookTheme.ACCENT_HEWAN_SOFT, BookTheme.ACCENT_HEWAN);
        statusBadge = BookTheme.createBadge("Masih Hidup", BookTheme.ACCENT_TUMBUHAN_SOFT, BookTheme.ACCENT_TUMBUHAN);
        badgeRow.add(taxonomyBadge);
        badgeRow.add(statusBadge);
        headerLeft.add(badgeRow);

        headerLeft.add(Box.createVerticalStrut(6));

        namaLabel = new JLabel("Pilih Spesies");
        namaLabel.setFont(BookTheme.FONT_SPECIES_TITLE);
        namaLabel.setForeground(BookTheme.INK_PRIMARY);
        namaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        namaLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        namaLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        headerLeft.add(namaLabel);

        headerLeft.add(Box.createVerticalStrut(2));

        namaIlmiahLabel = new JLabel("-");
        namaIlmiahLabel.setFont(BookTheme.FONT_SCIENTIFIC);
        namaIlmiahLabel.setForeground(BookTheme.INK_SECONDARY);
        namaIlmiahLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        namaIlmiahLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        namaIlmiahLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        headerLeft.add(namaIlmiahLabel);

        emblemLabel = new JLabel();
        emblemLabel.setPreferredSize(new Dimension(54, 54));
        emblemLabel.setHorizontalAlignment(SwingConstants.CENTER);
        emblemLabel.setVerticalAlignment(SwingConstants.CENTER);

        headerRow.add(headerLeft, BorderLayout.CENTER);
        headerRow.add(emblemLabel, BorderLayout.EAST);
        contentPanel.add(headerRow);

        contentPanel.add(Box.createVerticalStrut(8));
        var divider1 = BookTheme.createDivider();
        divider1.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(divider1);
        contentPanel.add(Box.createVerticalStrut(8));

        // 2b. Bingkai Foto Spesimen Bergaya Plat Ensiklopedia
        platePanel = new IllustrationPlatePanel();
        platePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(platePanel);
        contentPanel.add(Box.createVerticalStrut(7));

        // 3. Profil Biologis Card
        JLabel profilTitle = new JLabel("Profil Biologis");
        profilTitle.setFont(BookTheme.FONT_SECTION);
        profilTitle.setForeground(BookTheme.INK_PRIMARY);
        profilTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        profilTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        profilTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        contentPanel.add(profilTitle);
        contentPanel.add(Box.createVerticalStrut(4));

        JPanel profilCard = createRoundedCard();
        profilCard.setLayout(new BorderLayout());
        faktaGridPanel = new JPanel(new GridBagLayout());
        faktaGridPanel.setOpaque(false);
        profilCard.add(faktaGridPanel, BorderLayout.CENTER);
        contentPanel.add(profilCard);

        contentPanel.add(Box.createVerticalStrut(7));

        // 4. Habitat Alami
        JLabel habitatTitle = new JLabel("Habitat Alami (klik zona)");
        habitatTitle.setFont(BookTheme.FONT_SECTION);
        habitatTitle.setForeground(BookTheme.INK_PRIMARY);
        habitatTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        habitatTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        habitatTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        contentPanel.add(habitatTitle);
        contentPanel.add(Box.createVerticalStrut(4));

        habitatWrapPanel = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));
        habitatWrapPanel.setOpaque(false);
        habitatWrapPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(habitatWrapPanel);

        contentPanel.add(Box.createVerticalStrut(7));

        // 5. Catatan Perilaku Biologis
        JLabel perilakuTitle = new JLabel("Catatan Perilaku Biologis");
        perilakuTitle.setFont(BookTheme.FONT_SECTION);
        perilakuTitle.setForeground(BookTheme.INK_PRIMARY);
        perilakuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        perilakuTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        perilakuTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        contentPanel.add(perilakuTitle);
        contentPanel.add(Box.createVerticalStrut(5));

        actionButtonsPanel = new JPanel(new GridLayout(0, 3, 6, 6));
        actionButtonsPanel.setOpaque(false);
        actionButtonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(actionButtonsPanel);

        contentPanel.add(Box.createVerticalStrut(10));

        // Kotak Catatan Lapangan
        catatanBox = new JPanel(new BorderLayout(0, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BookTheme.PAPER_ALT);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(BookTheme.PAPER_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(currentAccent);
                g2.fillRoundRect(0, 0, 4, getHeight() - 1, 4, 4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        catatanBox.setOpaque(false);
        catatanBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        catatanBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 12));

        catatanTitleLabel = new JLabel("Catatan Lapangan");
        catatanTitleLabel.setFont(BookTheme.FONT_BODY_BOLD);
        catatanTitleLabel.setForeground(BookTheme.INK_PRIMARY);

        catatanTextArea = new JTextArea();
        catatanTextArea.setEditable(false);
        catatanTextArea.setLineWrap(true);
        catatanTextArea.setWrapStyleWord(true);
        catatanTextArea.setOpaque(false);
        catatanTextArea.setFont(BookTheme.FONT_BODY);
        catatanTextArea.setForeground(BookTheme.INK_PRIMARY);
        catatanTextArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

        catatanBox.add(catatanTitleLabel, BorderLayout.NORTH);
        catatanBox.add(catatanTextArea, BorderLayout.CENTER);
        contentPanel.add(catatanBox);
        contentPanel.add(Box.createVerticalStrut(6));

        scrollPane = BookTheme.wrapTransparentScroll(contentPanel);
        add(scrollPane, BorderLayout.CENTER);

        // Footer nomor halaman kanan (padding kanan agar huruf miring Georgia tidak terpotong)
        footerPageLabel = new JLabel("Ensiklopedia \u2022 Lembar Detail", SwingConstants.RIGHT);
        footerPageLabel.setFont(BookTheme.FONT_PAGE_NUM);
        footerPageLabel.setForeground(BookTheme.INK_MUTED);
        footerPageLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        add(footerPageLabel, BorderLayout.SOUTH);
    }

    /**
     * Memperbarui seluruh detail halaman kanan berdasarkan objek MahlukHidup asli.
     */
    public void tampilkanSpesies(MahlukHidup mh, int nomorHalaman) {
        if (mh == null) {
            return;
        }

        boolean isHewan = mh instanceof Hewan;
        currentAccent = isHewan ? BookTheme.ACCENT_HEWAN : BookTheme.ACCENT_TUMBUHAN;
        Color softBg = isHewan ? BookTheme.ACCENT_HEWAN_SOFT : BookTheme.ACCENT_TUMBUHAN_SOFT;
        String kingdomLatin = isHewan ? "Animalia" : "Plantae";
        String kelompok = DataSpesies.getKelompok(mh);

        taxonomyBadge.setText(kingdomLatin + " \u203a " + kelompok);
        taxonomyBadge.setBackground(softBg);
        taxonomyBadge.setForeground(currentAccent);

        if (mh.isMasihHidup()) {
            statusBadge.setText("Masih Hidup");
            statusBadge.setBackground(BookTheme.ACCENT_TUMBUHAN_SOFT);
            statusBadge.setForeground(BookTheme.ACCENT_TUMBUHAN);
        } else {
            statusBadge.setText("Mati");
            statusBadge.setBackground(new Color(0xF6, 0xE4, 0xE1));
            statusBadge.setForeground(new Color(0x9E, 0x2A, 0x2B));
        }
        badgeRow.revalidate();
        badgeRow.repaint();

        namaLabel.setText(mh.getNama());
        namaIlmiahLabel.setText(mh.getNamaIlmiah());

        emblemLabel.setIcon(AssetLoader.getCategoryEmblemIcon(kelompok, 50));
        emblemLabel.setToolTipText("Kategori: " + kelompok);
        platePanel.setImage(AssetLoader.getSpeciesImage(mh));

        isiProfilBiologis(mh);
        isiHabitatChips(mh);
        isiTombolPerilaku(mh);

        jalankanAksi("Tumbuh", mh::tumbuh);

        footerPageLabel.setText("Lembar Spesies #" + nomorHalaman);

        contentPanel.revalidate();
        contentPanel.repaint();
        scrollPane.getVerticalScrollBar().setValue(0);
    }

    /**
     * Menjalankan aksi perilaku spesies via OutputCapture dan menampilkannya pada Catatan Lapangan.
     */
    public void jalankanAksi(String namaAksi, Runnable aksi) {
        this.activeActionName = namaAksi;
        updateActiveActionButtons();

        String hasil = OutputCapture.tangkap(aksi);
        catatanTitleLabel.setText("Catatan Lapangan \u2014 " + namaAksi);
        catatanTitleLabel.setForeground(currentAccent);
        catatanTextArea.setText(hasil.isEmpty() ? "(Tidak ada catatan output)" : hasil);

        int availW = Math.max(360, contentPanel.getWidth() - 32);
        catatanTextArea.setSize(new Dimension(availW, Short.MAX_VALUE));
        catatanBox.invalidate();
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void updateActiveActionButtons() {
        for (Map.Entry<String, JButton> entry : actionButtons.entrySet()) {
            boolean isActive = entry.getKey().equals(activeActionName);
            JButton btn = entry.getValue();
            btn.setForeground(isActive ? Color.WHITE : currentAccent);
            btn.putClientProperty("activeAction", isActive);
            btn.repaint();
        }
    }

    private void isiProfilBiologis(MahlukHidup mh) {
        faktaGridPanel.removeAll();
        int row = 0;

        row = addSingleFactRow(row, "Usia / Berat",
                NUM_FMT.format(mh.getUsia()) + " tahun  \u2022  " + NUM_FMT.format(mh.getBerat()) + " kg");

        if (mh instanceof Hewan h) {
            row = addSingleFactRow(row, "Jenis Makanan", h.getJenisMakanan().name());
            row = addSingleFactRow(row, "Jenis Reproduksi", h.getJenisReproduksi().name());
            if (h instanceof Aves aves) {
                addSingleFactRow(row, "Kemampuan Terbang",
                        aves.isKemampuanTerbang() ? "Ya (Dapat Terbang)" : "Tidak Terbang");
            }
        } else if (mh instanceof Tumbuhan t) {
            row = addSingleFactRow(row, "Reproduksi", t.getJenisReproduksi().name());
            row = addSingleFactRow(row, "Pertumbuhan", t.getJenisPertumbuhan().name());
            row = addSingleFactRow(row, "Kebutuhan Air / Cahaya",
                    t.getKebutuhanAir().name() + "  /  " + t.getKebutuhanCahaya().name());
            if (t instanceof Angiospermae ang) {
                addSingleFactRow(row, "Jenis Keping Biji", ang.getJenisKepingBiji().name());
            } else if (t instanceof Gymnospermae gym) {
                addSingleFactRow(row, "Jenis Strobilus", gym.getJenisStrobilus().name());
            } else if (t instanceof Lumut lum) {
                addSingleFactRow(row, "Pembuluh Angkut",
                        lum.isMemilikiPembuluhAngkut() ? "Ada" : "Tidak Ada");
            }
        }
        faktaGridPanel.revalidate();
        faktaGridPanel.repaint();
    }

    private int addSingleFactRow(int row, String key, String value) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(2, 4, 2, 10);

        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        JLabel kLbl = new JLabel(key + ":");
        kLbl.setFont(BookTheme.FONT_SMALL);
        kLbl.setForeground(BookTheme.INK_SECONDARY);
        faktaGridPanel.add(kLbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel vLbl = new JLabel(value);
        vLbl.setFont(BookTheme.FONT_BODY_BOLD);
        vLbl.setForeground(BookTheme.INK_PRIMARY);
        faktaGridPanel.add(vLbl, gbc);

        return row + 1;
    }

    private void isiHabitatChips(MahlukHidup mh) {
        habitatWrapPanel.removeAll();
        for (String hab : mh.getHabitat()) {
            JButton chip = BookTheme.createActionButton(hab, BookTheme.ACCENT_HABITAT, false);
            chip.setFont(BookTheme.FONT_SMALL);
            chip.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            chip.setToolTipText("Buka daftar spesies di zona habitat " + hab);
            chip.addActionListener(e -> {
                if (onHabitatClicked != null) {
                    onHabitatClicked.accept(hab);
                }
            });
            habitatWrapPanel.add(chip);
        }
        habitatWrapPanel.revalidate();
        habitatWrapPanel.repaint();
    }

    private void isiTombolPerilaku(MahlukHidup mh) {
        actionButtonsPanel.removeAll();
        actionButtons.clear();

        tambahTombolAksi("Tumbuh", mh::tumbuh);
        tambahTombolAksi("Berkembang Biak", mh::berkembangBiak);
        tambahTombolAksi("Bernapas", mh::bernapas);
        tambahTombolAksi("Respons", mh::meresponsRangsangan);

        if (mh instanceof Hewan h) {
            tambahTombolAksi("Makan", h::makan);
            tambahTombolAksi("Bergerak", h::bergerak);
            if (h instanceof Mamalia m) {
                tambahTombolAksi("Menyusui Anak", m::menyusuiAnak);
            } else if (h instanceof Reptilia r) {
                tambahTombolAksi("Berganti Kulit", r::bergantiKulit);
            }
        } else if (mh instanceof Tumbuhan t) {
            tambahTombolAksi("Fotosintesis", t::fotosintesis);
            tambahTombolAksi("Serap Air", t::menyerapAir);
            tambahTombolAksi("Serap Nutrisi", t::menyerapNutrisi);
        }

        actionButtonsPanel.revalidate();
        actionButtonsPanel.repaint();
    }

    private void tambahTombolAksi(String label, Runnable aksi) {
        JButton btn = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = Boolean.TRUE.equals(getClientProperty("activeAction"));
                Color fill = active ? currentAccent : (getModel().isRollover() ? BookTheme.SELECTION_BG : BookTheme.PAPER_ALT);
                Color borderCol = active ? currentAccent : BookTheme.PAPER_BORDER;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(borderCol);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(BookTheme.FONT_SMALL);
        btn.setForeground(currentAccent);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> jalankanAksi(label, aksi));
        actionButtons.put(label, btn);
        actionButtonsPanel.add(btn);
    }

    private JPanel createRoundedCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BookTheme.PAPER_ALT);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(BookTheme.PAPER_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return card;
    }

    /**
     * Panel kolom yang melacak lebar viewport scroll pane agar text area dan wrap layout
     * membungkus baris sesuai lebar halaman kanan tanpa scroll horizontal.
     */
    private static final class ScrollableColumnPanel extends JPanel implements Scrollable {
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

    /**
     * Bingkai plat foto spesimen bergaya ensiklopedia klasik dengan mat kertas krem dan garis sepia ganda.
     */
    private static final class IllustrationPlatePanel extends JPanel {
        private BufferedImage image;

        IllustrationPlatePanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(380, 152));
            setMinimumSize(new Dimension(240, 140));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 156));
        }

        void setImage(BufferedImage image) {
            this.image = image;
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
            if (w <= 20 || h <= 20) {
                g2.dispose();
                return;
            }

            // Ukuran plat foto proporsional di tengah halaman kanan
            int plateW = Math.min(w - 4, 244);
            int plateH = h - 4;
            int px = (w - plateW) / 2;
            int py = 2;

            // Mat kertas krem hangat & garis tepi ganda ala plat buku ensiklopedia
            g2.setColor(new Color(0xFF, 0xFD, 0xF8));
            g2.fillRoundRect(px, py, plateW, plateH, 8, 8);
            g2.setStroke(new BasicStroke(1.0f));
            g2.setColor(BookTheme.PAPER_BORDER);
            g2.drawRoundRect(px, py, plateW, plateH, 8, 8);

            int inset = 6;
            int ix = px + inset;
            int iy = py + inset;
            int iw = plateW - 2 * inset;
            int ih = plateH - 2 * inset;

            if (image != null) {
                RoundRectangle2D.Float clip = new RoundRectangle2D.Float(ix, iy, iw, ih, 5, 5);
                g2.setClip(clip);

                double scale = Math.max(iw / (double) image.getWidth(), ih / (double) image.getHeight());
                int dw = (int) Math.round(image.getWidth() * scale);
                int dh = (int) Math.round(image.getHeight() * scale);
                int dx = ix + (iw - dw) / 2;
                int dy = iy + (ih - dh) / 2;
                g2.drawImage(image, dx, dy, dw, dh, null);
                g2.setClip(null);
            } else {
                g2.setColor(BookTheme.PAPER_ALT);
                g2.fillRoundRect(ix, iy, iw, ih, 5, 5);
            }

            g2.setColor(new Color(0x8C, 0x7B, 0x6B, 140));
            g2.setStroke(new BasicStroke(0.9f));
            g2.drawRoundRect(ix, iy, iw, ih, 5, 5);

            g2.dispose();
        }
    }
}
