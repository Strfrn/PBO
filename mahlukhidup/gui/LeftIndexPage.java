package mahlukhidup.gui;

import mahlukhidup.DataSpesies;
import mahlukhidup.DataTidakDitemukanException;
import mahlukhidup.MahlukHidup;
import mahlukhidup.PusatKonservasi;
import mahlukhidup.hewan.Hewan;
import mahlukhidup.tumbuhan.Tumbuhan;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Halaman kiri buku ensiklopedia: header klasik terpusat, pencarian,
 * filter kelompok, daftar isi bergaya buku dengan titik penuntun (dotted leader),
 * serta navigasi halaman.
 */
public class LeftIndexPage extends JPanel {

    private static final String CARD_SPECIES = "SPECIES";
    private static final String CARD_HABITAT = "HABITAT";
    private static final String ALL_KELOMPOK = "Semua Kelompok";

    private final List<MahlukHidup> semuaSpesies;
    private final PusatKonservasi pusat;
    private final BiConsumer<MahlukHidup, Integer> onSpeciesSelected;
    private Consumer<BookSpreadPanel.BookmarkTab> onRequestTabChange;

    private final JLabel subtitleLabel;
    private final JPanel controlsPanel;
    private final JTextField searchField;
    private final JComboBox<String> kelompokCombo;
    private final JLabel countLabel;

    private final CardLayout centerCards = new CardLayout();
    private final JPanel centerPanel = new JPanel(centerCards);

    private final DefaultListModel<MahlukHidup> speciesModel = new DefaultListModel<>();
    private final JList<MahlukHidup> speciesList = new JList<>(speciesModel);

    private final DefaultListModel<String> habitatModel = new DefaultListModel<>();
    private final JList<String> habitatList = new JList<>(habitatModel);
    private final JLabel habitatSpeciesHeader;
    private final DefaultListModel<MahlukHidup> habitatSpeciesModel = new DefaultListModel<>();
    private final JList<MahlukHidup> habitatSpeciesList = new JList<>(habitatSpeciesModel);

    private final JButton prevButton;
    private final JButton nextButton;
    private final JLabel pageLabel;

    private BookSpreadPanel.BookmarkTab currentTab = BookSpreadPanel.BookmarkTab.SEMUA;
    private boolean updatingControls = false;

    public LeftIndexPage(
            List<MahlukHidup> semuaSpesies,
            PusatKonservasi pusat,
            BiConsumer<MahlukHidup, Integer> onSpeciesSelected
    ) {
        this.semuaSpesies = semuaSpesies;
        this.pusat = pusat;
        this.onSpeciesSelected = onSpeciesSelected;

        setOpaque(false);
        setLayout(new BorderLayout(0, 8));

        // 1. Editorial Book Header (NORTH)
        JPanel northPanel = new JPanel();
        northPanel.setOpaque(false);
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

        JLabel kickerLabel = new JLabel("A T L A S   B I O L O G I", SwingConstants.CENTER);
        kickerLabel.setFont(BookTheme.FONT_KICKER);
        kickerLabel.setForeground(BookTheme.INK_MUTED);
        kickerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        kickerLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        northPanel.add(kickerLabel);

        northPanel.add(Box.createVerticalStrut(2));

        JLabel titleLabel = new JLabel("Ensiklopedia Makhluk Hidup", SwingConstants.CENTER);
        titleLabel.setFont(BookTheme.FONT_BOOK_TITLE);
        titleLabel.setForeground(BookTheme.INK_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        northPanel.add(titleLabel);

        northPanel.add(Box.createVerticalStrut(4));

        var ornament = BookTheme.createOrnamentalDivider(BookTheme.ACCENT_POP);
        ornament.setAlignmentX(Component.CENTER_ALIGNMENT);
        northPanel.add(ornament);

        northPanel.add(Box.createVerticalStrut(2));

        subtitleLabel = new JLabel("Indeks Lengkap  \u00b7  27 Spesies", SwingConstants.CENTER);
        subtitleLabel.setFont(BookTheme.FONT_SMALL);
        subtitleLabel.setForeground(BookTheme.INK_SECONDARY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        northPanel.add(subtitleLabel);

        northPanel.add(Box.createVerticalStrut(8));

        controlsPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xF3, 0xEC, 0xDE, 125));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(new Color(0xDC, 0xD1, 0xBC, 170));
                g2.setStroke(new BasicStroke(0.9f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        controlsPanel.setOpaque(false);
        controlsPanel.setLayout(new BoxLayout(controlsPanel, BoxLayout.Y_AXIS));
        controlsPanel.setBorder(BorderFactory.createEmptyBorder(7, 9, 7, 9));
        controlsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Minimalist bottom-rule search row
        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        searchField = new JTextField();
        searchField.setOpaque(false);
        searchField.setFont(BookTheme.FONT_BODY);
        searchField.setForeground(BookTheme.INK_PRIMARY);
        searchField.setCaretColor(BookTheme.INK_PRIMARY);
        searchField.setToolTipText("Cari nama spesies persis (mis. Komodo Dragon)");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BookTheme.INK_MUTED),
                BorderFactory.createEmptyBorder(3, 4, 3, 4)
        ));
        searchField.addActionListener(e -> jalankanPencarian());

        JButton searchBtn = BookTheme.createActionButton("Cari", BookTheme.ACCENT_POP, true);
        searchBtn.setFont(BookTheme.FONT_SMALL);
        searchBtn.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        searchBtn.addActionListener(e -> jalankanPencarian());

        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);
        controlsPanel.add(searchRow);

        controlsPanel.add(Box.createVerticalStrut(6));

        // Filter row
        JPanel filterRow = new JPanel(new BorderLayout(6, 0));
        filterRow.setOpaque(false);
        filterRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        filterRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftFilter.setOpaque(false);
        JLabel filterLbl = new JLabel("Kelompok:");
        filterLbl.setFont(BookTheme.FONT_SMALL);
        filterLbl.setForeground(BookTheme.INK_SECONDARY);

        kelompokCombo = new JComboBox<>();
        kelompokCombo.setFont(BookTheme.FONT_SMALL);
        kelompokCombo.setBackground(BookTheme.PAPER_BG);
        kelompokCombo.setForeground(BookTheme.INK_PRIMARY);
        kelompokCombo.addActionListener(e -> {
            if (!updatingControls) {
                refreshSpeciesList(true);
            }
        });
        leftFilter.add(filterLbl);
        leftFilter.add(kelompokCombo);

        countLabel = new JLabel("27 entri");
        countLabel.setFont(new Font("Georgia", Font.ITALIC, 11));
        countLabel.setForeground(BookTheme.INK_MUTED);
        countLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        countLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));

        filterRow.add(leftFilter, BorderLayout.WEST);
        filterRow.add(countLabel, BorderLayout.EAST);
        controlsPanel.add(filterRow);

        northPanel.add(controlsPanel);
        add(northPanel, BorderLayout.NORTH);

        // 2. Center Cards (SPECIES & HABITAT)
        centerPanel.setOpaque(false);

        configureSpeciesList(speciesList);
        speciesList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && currentTab != BookSpreadPanel.BookmarkTab.HABITAT) {
                MahlukHidup selected = speciesList.getSelectedValue();
                if (selected != null) {
                    updatePageFooter();
                    notifySelected(selected, getPageNumberFor(speciesList));
                }
            }
        });
        JScrollPane speciesScroll = BookTheme.wrapTransparentScroll(speciesList);
        centerPanel.add(speciesScroll, CARD_SPECIES);

        // Habitat card
        JPanel habitatCard = new JPanel(new GridLayout(2, 1, 0, 10));
        habitatCard.setOpaque(false);

        JPanel topHab = new JPanel(new BorderLayout(0, 6));
        topHab.setOpaque(false);
        JLabel habTitle = new JLabel("ZONA HABITAT TERDAFTAR");
        habTitle.setFont(BookTheme.FONT_KICKER);
        habTitle.setForeground(BookTheme.INK_MUTED);
        topHab.add(habTitle, BorderLayout.NORTH);

        habitatList.setOpaque(false);
        habitatList.setFixedCellHeight(32);
        habitatList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        habitatList.setCellRenderer(new HabitatTocRenderer());
        habitatList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && currentTab == BookSpreadPanel.BookmarkTab.HABITAT) {
                String hab = habitatList.getSelectedValue();
                if (hab != null) {
                    muatPenghuniHabitat(hab, true);
                }
            }
        });
        topHab.add(BookTheme.wrapTransparentScroll(habitatList), BorderLayout.CENTER);

        JPanel bottomHab = new JPanel(new BorderLayout(0, 6));
        bottomHab.setOpaque(false);
        habitatSpeciesHeader = new JLabel("Penghuni Zona:");
        habitatSpeciesHeader.setFont(BookTheme.FONT_SECTION);
        habitatSpeciesHeader.setForeground(BookTheme.ACCENT_HABITAT);
        bottomHab.add(habitatSpeciesHeader, BorderLayout.NORTH);

        configureSpeciesList(habitatSpeciesList);
        habitatSpeciesList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && currentTab == BookSpreadPanel.BookmarkTab.HABITAT) {
                MahlukHidup selected = habitatSpeciesList.getSelectedValue();
                if (selected != null) {
                    updatePageFooter();
                    notifySelected(selected, getPageNumberFor(habitatSpeciesList));
                }
            }
        });
        bottomHab.add(BookTheme.wrapTransparentScroll(habitatSpeciesList), BorderLayout.CENTER);

        habitatCard.add(topHab);
        habitatCard.add(bottomHab);
        centerPanel.add(habitatCard, CARD_HABITAT);

        add(centerPanel, BorderLayout.CENTER);

        // 3. Footer pagination (SOUTH)
        JPanel footerPanel = new JPanel(new BorderLayout(8, 0));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xDC, 0xD1, 0xBC, 150)),
                BorderFactory.createEmptyBorder(7, 0, 0, 0)
        ));

        prevButton = BookTheme.createNavButton("\u2039 Sebelumnya");
        prevButton.addActionListener(e -> selectPrevious());

        nextButton = BookTheme.createNavButton("Berikutnya \u203a");
        nextButton.addActionListener(e -> selectNext());

        pageLabel = new JLabel("Hal. 1 / 27", SwingConstants.CENTER);
        pageLabel.setFont(BookTheme.FONT_PAGE_NUM);
        pageLabel.setForeground(BookTheme.INK_MUTED);

        footerPanel.add(prevButton, BorderLayout.WEST);
        footerPanel.add(pageLabel, BorderLayout.CENTER);
        footerPanel.add(nextButton, BorderLayout.EAST);

        add(footerPanel, BorderLayout.SOUTH);

        populateHabitatModel();
        applyBookmarkTab(BookSpreadPanel.BookmarkTab.SEMUA);
    }

    public void setOnRequestTabChange(Consumer<BookSpreadPanel.BookmarkTab> onRequestTabChange) {
        this.onRequestTabChange = onRequestTabChange;
    }

    /**
     * Menerapkan filter bookmark tab aktif pada halaman kiri.
     */
    public void applyBookmarkTab(BookSpreadPanel.BookmarkTab tab) {
        if (tab == null) {
            return;
        }
        this.currentTab = tab;

        if (tab == BookSpreadPanel.BookmarkTab.HABITAT) {
            controlsPanel.setVisible(false);
            int totalZona = habitatModel.size();
            subtitleLabel.setText("Indeks Zona Habitat  \u00b7  " + totalZona + " Zona");
            centerCards.show(centerPanel, CARD_HABITAT);
            if (!habitatModel.isEmpty()) {
                if (habitatList.getSelectedIndex() < 0) {
                    habitatList.setSelectedIndex(0);
                } else {
                    muatPenghuniHabitat(habitatList.getSelectedValue(), true);
                }
            } else {
                updatePageFooter();
            }
        } else {
            controlsPanel.setVisible(true);
            centerCards.show(centerPanel, CARD_SPECIES);
            isiPilihanKelompok(tab);
            refreshSpeciesList(true);
        }

        revalidate();
        repaint();
    }

    /**
     * Memilih zona habitat tertentu di mode Habitat.
     */
    public void pilihHabitat(String habitat) {
        if (habitat == null || habitat.isEmpty()) {
            return;
        }
        if (currentTab != BookSpreadPanel.BookmarkTab.HABITAT) {
            applyBookmarkTab(BookSpreadPanel.BookmarkTab.HABITAT);
        }
        for (int i = 0; i < habitatModel.size(); i++) {
            if (habitatModel.get(i).equalsIgnoreCase(habitat)) {
                habitatList.setSelectedIndex(i);
                habitatList.ensureIndexIsVisible(i);
                muatPenghuniHabitat(habitatModel.get(i), true);
                return;
            }
        }
    }

    /**
     * Berpindah ke spesies sebelumnya pada daftar aktif.
     */
    public void selectPrevious() {
        JList<MahlukHidup> activeList = getActiveSpeciesList();
        int idx = activeList.getSelectedIndex();
        if (idx > 0) {
            activeList.setSelectedIndex(idx - 1);
            activeList.ensureIndexIsVisible(idx - 1);
        }
    }

    /**
     * Berpindah ke spesies berikutnya pada daftar aktif.
     */
    public void selectNext() {
        JList<MahlukHidup> activeList = getActiveSpeciesList();
        int size = activeList.getModel().getSize();
        int idx = activeList.getSelectedIndex();
        if (idx >= 0 && idx < size - 1) {
            activeList.setSelectedIndex(idx + 1);
            activeList.ensureIndexIsVisible(idx + 1);
        } else if (idx < 0 && size > 0) {
            activeList.setSelectedIndex(0);
            activeList.ensureIndexIsVisible(0);
        }
    }

    /**
     * Mengembalikan spesies yang sedang dipilih saat ini.
     */
    public MahlukHidup getSelectedSpecies() {
        return getActiveSpeciesList().getSelectedValue();
    }

    /**
     * Memilih spesies berdasarkan nama pada mode indeks spesies.
     */
    public boolean selectSpeciesByName(String nama) {
        if (nama == null) {
            return false;
        }
        for (int i = 0; i < speciesModel.size(); i++) {
            MahlukHidup mh = speciesModel.get(i);
            if (mh.getNama().equalsIgnoreCase(nama)) {
                speciesList.setSelectedIndex(i);
                speciesList.ensureIndexIsVisible(i);
                return true;
            }
        }
        return false;
    }

    private void jalankanPencarian() {
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan nama spesies yang ingin dicari (misal: Komodo Dragon).",
                    "Pencarian Kosong",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        try {
            MahlukHidup ditemukan = pusat.cariMahlukHidup(query);
            if (currentTab != BookSpreadPanel.BookmarkTab.SEMUA) {
                if (onRequestTabChange != null) {
                    onRequestTabChange.accept(BookSpreadPanel.BookmarkTab.SEMUA);
                }
                applyBookmarkTab(BookSpreadPanel.BookmarkTab.SEMUA);
            } else if (!ALL_KELOMPOK.equals(kelompokCombo.getSelectedItem())) {
                updatingControls = true;
                kelompokCombo.setSelectedItem(ALL_KELOMPOK);
                updatingControls = false;
                refreshSpeciesList(false);
            }
            selectSpeciesByName(ditemukan.getNama());
        } catch (DataTidakDitemukanException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "DataTidakDitemukanException",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void isiPilihanKelompok(BookSpreadPanel.BookmarkTab tab) {
        updatingControls = true;
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        model.addElement(ALL_KELOMPOK);
        if (tab == BookSpreadPanel.BookmarkTab.SEMUA || tab == BookSpreadPanel.BookmarkTab.HEWAN) {
            model.addElement("Mamalia");
            model.addElement("Aves");
            model.addElement("Reptilia");
            model.addElement("Amfibi");
            model.addElement("Pisces");
        }
        if (tab == BookSpreadPanel.BookmarkTab.SEMUA || tab == BookSpreadPanel.BookmarkTab.TUMBUHAN) {
            model.addElement("Angiospermae");
            model.addElement("Gymnospermae");
            model.addElement("Lumut");
            model.addElement("Paku");
        }
        kelompokCombo.setModel(model);
        kelompokCombo.setSelectedIndex(0);
        updatingControls = false;
    }

    private void refreshSpeciesList(boolean selectFirst) {
        String selectedKelompok = (String) kelompokCombo.getSelectedItem();
        if (selectedKelompok == null) {
            selectedKelompok = ALL_KELOMPOK;
        }

        List<MahlukHidup> filtered = new ArrayList<>();
        for (MahlukHidup mh : semuaSpesies) {
            if (currentTab == BookSpreadPanel.BookmarkTab.HEWAN && !(mh instanceof Hewan)) {
                continue;
            }
            if (currentTab == BookSpreadPanel.BookmarkTab.TUMBUHAN && !(mh instanceof Tumbuhan)) {
                continue;
            }
            if (!ALL_KELOMPOK.equals(selectedKelompok)
                    && !DataSpesies.getKelompok(mh).equals(selectedKelompok)) {
                continue;
            }
            filtered.add(mh);
        }

        speciesModel.clear();
        for (MahlukHidup mh : filtered) {
            speciesModel.addElement(mh);
        }

        updateSubtitleForTab(filtered.size());
        countLabel.setText(filtered.size() + " entri");

        if (selectFirst && !speciesModel.isEmpty()) {
            speciesList.setSelectedIndex(0);
            speciesList.ensureIndexIsVisible(0);
        } else {
            updatePageFooter();
        }
    }

    private void updateSubtitleForTab(int shownCount) {
        switch (currentTab) {
            case HEWAN -> subtitleLabel.setText("Kingdom Animalia  \u00b7  " + shownCount + " Spesies");
            case TUMBUHAN -> subtitleLabel.setText("Kingdom Plantae  \u00b7  " + shownCount + " Spesies");
            case HABITAT -> subtitleLabel.setText("Indeks Zona Habitat  \u00b7  " + habitatModel.size() + " Zona");
            default -> subtitleLabel.setText("Indeks Lengkap  \u00b7  " + shownCount + " Spesies");
        }
    }

    private void populateHabitatModel() {
        habitatModel.clear();
        for (String zona : pusat.getZonaHabitat().keySet()) {
            habitatModel.addElement(zona);
        }
    }

    private void muatPenghuniHabitat(String habitat, boolean selectFirst) {
        Map<String, List<MahlukHidup>> zonaMap = pusat.getZonaHabitat();
        List<MahlukHidup> penghuni = zonaMap.getOrDefault(habitat, List.of());

        habitatSpeciesHeader.setText("Penghuni Zona: " + habitat + " (" + penghuni.size() + ")");
        habitatSpeciesModel.clear();
        for (MahlukHidup mh : penghuni) {
            habitatSpeciesModel.addElement(mh);
        }

        if (selectFirst && !habitatSpeciesModel.isEmpty()) {
            habitatSpeciesList.setSelectedIndex(0);
            habitatSpeciesList.ensureIndexIsVisible(0);
        } else {
            updatePageFooter();
        }
    }

    private JList<MahlukHidup> getActiveSpeciesList() {
        return (currentTab == BookSpreadPanel.BookmarkTab.HABITAT) ? habitatSpeciesList : speciesList;
    }

    private int getPageNumberFor(JList<MahlukHidup> list) {
        int idx = list.getSelectedIndex();
        return idx >= 0 ? (idx + 1) : 1;
    }

    private void updatePageFooter() {
        JList<MahlukHidup> activeList = getActiveSpeciesList();
        int total = activeList.getModel().getSize();
        int idx = activeList.getSelectedIndex();
        if (total <= 0 || idx < 0) {
            pageLabel.setText("Hal. 0 / " + total);
            prevButton.setEnabled(false);
            nextButton.setEnabled(false);
        } else {
            pageLabel.setText("Hal. " + (idx + 1) + " / " + total);
            prevButton.setEnabled(idx > 0);
            nextButton.setEnabled(idx < total - 1);
        }
    }

    private void notifySelected(MahlukHidup mh, int pageNumber) {
        if (onSpeciesSelected != null) {
            onSpeciesSelected.accept(mh, pageNumber);
        }
    }

    private void configureSpeciesList(JList<MahlukHidup> list) {
        list.setOpaque(false);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(46);
        list.setCellRenderer(new TocSpeciesCellRenderer());
    }

    private static String fitText(FontMetrics fm, String text, int maxWidth) {
        if (maxWidth <= 12) {
            return "";
        }
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String ellipsis = "\u2026";
        int ellW = fm.stringWidth(ellipsis);
        int end = text.length();
        while (end > 1 && fm.stringWidth(text.substring(0, end)) + ellW > maxWidth) {
            end--;
        }
        return text.substring(0, end) + ellipsis;
    }

    private static void drawDottedLeader(Graphics2D g2, int startX, int endX, int baselineY) {
        if (endX - startX < 10) {
            return;
        }
        g2.setColor(new Color(0x8C, 0x7B, 0x6B, 145));
        for (int x = startX; x <= endX; x += 6) {
            g2.fillOval(x, baselineY - 2, 2, 2);
        }
    }

    /**
     * Renderer daftar isi bergaya buku klasik: emblem bundar, nama serif,
     * garis titik-titik (dotted leader), dan nomor halaman rata kanan tanpa belang tabel.
     */
    private static final class TocSpeciesCellRenderer extends JPanel implements ListCellRenderer<MahlukHidup> {
        private static final Font FONT_NAME = new Font("Georgia", Font.BOLD, 12);
        private static final Font FONT_SCI = new Font("Georgia", Font.ITALIC, 11);
        private static final Font FONT_GROUP = new Font("Segoe UI", Font.PLAIN, 10);
        private static final Font FONT_NUM = new Font("Georgia", Font.ITALIC, 12);
        private static final Font FONT_NUM_SELECTED = new Font("Georgia", Font.BOLD | Font.ITALIC, 12);

        private MahlukHidup value;
        private int rowIndex;
        private boolean selected;

        TocSpeciesCellRenderer() {
            setOpaque(false);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends MahlukHidup> list,
                MahlukHidup value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            this.value = value;
            this.rowIndex = index;
            this.selected = isSelected;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (value == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            boolean isHewan = value instanceof Hewan;
            Color accent = isHewan ? BookTheme.ACCENT_HEWAN : BookTheme.ACCENT_TUMBUHAN;

            if (selected) {
                g2.setColor(new Color(0xED, 0xE3, 0xD0, 185));
                g2.fillRoundRect(2, 2, w - 6, h - 4, 8, 8);
                g2.setColor(accent);
                g2.fillRoundRect(2, 5, 3, h - 10, 3, 3);
            }

            String kelompok = DataSpesies.getKelompok(value);
            ImageIcon emblem = AssetLoader.getCategoryEmblemIcon(kelompok, 26);
            if (emblem != null) {
                int ey = (h - 26) / 2;
                emblem.paintIcon(this, g2, 11, ey);
            }

            int textX = 45;
            String pageStr = String.format("%02d", rowIndex + 1);
            Font numFont = selected ? FONT_NUM_SELECTED : FONT_NUM;
            g2.setFont(numFont);
            FontMetrics numFm = g2.getFontMetrics();
            int numW = numFm.stringWidth(pageStr);
            int numX = w - 12 - numW;

            // Baris 1: Nama Spesies + Dotted Leader + Nomor Halaman
            g2.setFont(FONT_NAME);
            FontMetrics nameFm = g2.getFontMetrics();
            int maxNameW = Math.max(40, numX - 10 - textX);
            String nameStr = fitText(nameFm, value.getNama(), maxNameW);
            int nameW = nameFm.stringWidth(nameStr);

            int line1Y = 19;
            g2.setColor(BookTheme.INK_PRIMARY);
            g2.drawString(nameStr, textX, line1Y);

            drawDottedLeader(g2, textX + nameW + 7, numX - 8, line1Y);

            g2.setFont(numFont);
            g2.setColor(selected ? BookTheme.ACCENT_POP : BookTheme.INK_MUTED);
            g2.drawString(pageStr, numX, line1Y);

            // Baris 2: Nama Ilmiah + Kelompok Inline
            int line2Y = 36;
            String sepAndGroup = "  \u00b7  " + kelompok;
            g2.setFont(FONT_GROUP);
            FontMetrics grpFm = g2.getFontMetrics();
            int grpW = grpFm.stringWidth(sepAndGroup);

            g2.setFont(FONT_SCI);
            FontMetrics sciFm = g2.getFontMetrics();
            int maxSciW = Math.max(40, (w - 14) - textX - grpW);
            String sciStr = fitText(sciFm, value.getNamaIlmiah(), maxSciW);
            int sciW = sciFm.stringWidth(sciStr);

            g2.setColor(BookTheme.INK_SECONDARY);
            g2.drawString(sciStr, textX, line2Y);

            g2.setFont(FONT_GROUP);
            g2.setColor(accent);
            g2.drawString(sepAndGroup, textX + sciW, line2Y);

            g2.dispose();
        }
    }

    /**
     * Renderer daftar zona habitat bergaya gazetteer klasik dengan titik penuntun.
     */
    private final class HabitatTocRenderer extends JPanel implements ListCellRenderer<String> {
        private final Font fontName = new Font("Georgia", Font.BOLD, 12);
        private final Font fontCount = new Font("Georgia", Font.ITALIC, 11);

        private String zoneName;
        private boolean selected;

        HabitatTocRenderer() {
            setOpaque(false);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends String> list,
                String value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            this.zoneName = value;
            this.selected = isSelected;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (zoneName == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (selected) {
                g2.setColor(new Color(0xED, 0xE3, 0xD0, 185));
                g2.fillRoundRect(2, 2, w - 6, h - 4, 7, 7);
                g2.setColor(BookTheme.ACCENT_HABITAT);
                g2.fillRoundRect(2, 5, 3, h - 10, 3, 3);
            }

            int jumlah = pusat.getZonaHabitat().getOrDefault(zoneName, List.of()).size();
            String countStr = jumlah + " spesies";

            g2.setFont(fontCount);
            FontMetrics cntFm = g2.getFontMetrics();
            int cntW = cntFm.stringWidth(countStr);
            int cntX = w - 12 - cntW;

            int textX = 12;
            g2.setFont(fontName);
            FontMetrics nameFm = g2.getFontMetrics();
            String labelStr = fitText(nameFm, zoneName, Math.max(40, cntX - 10 - textX));
            int labelW = nameFm.stringWidth(labelStr);

            int baseY = (h + nameFm.getAscent() - nameFm.getDescent()) / 2;
            g2.setColor(BookTheme.INK_PRIMARY);
            g2.drawString(labelStr, textX, baseY);

            drawDottedLeader(g2, textX + labelW + 7, cntX - 8, baseY);

            g2.setFont(fontCount);
            g2.setColor(selected ? BookTheme.ACCENT_POP : BookTheme.ACCENT_HABITAT);
            g2.drawString(countStr, cntX, baseY);

            g2.dispose();
        }
    }
}
