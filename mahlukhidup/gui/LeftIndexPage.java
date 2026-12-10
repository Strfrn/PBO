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
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Halaman kiri buku ensiklopedia: judul buku, pencarian dengan DataTidakDitemukanException,
 * filter kelompok, daftar indeks spesies/habitat, dan navigasi halaman.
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
        setLayout(new BorderLayout(0, 10));

        // 1. Header & Controls (NORTH)
        JPanel northPanel = new JPanel();
        northPanel.setOpaque(false);
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("ENSIKLOPEDIA MAKHLUK HIDUP");
        titleLabel.setFont(BookTheme.FONT_BOOK_TITLE);
        titleLabel.setForeground(BookTheme.INK_PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        northPanel.add(titleLabel);

        northPanel.add(Box.createVerticalStrut(2));

        subtitleLabel = new JLabel("Indeks Lengkap \u2022 27 Spesies");
        subtitleLabel.setFont(BookTheme.FONT_SMALL);
        subtitleLabel.setForeground(BookTheme.INK_SECONDARY);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitleLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        northPanel.add(subtitleLabel);

        northPanel.add(Box.createVerticalStrut(8));
        JComponentDividerWrap.addDivider(northPanel);
        northPanel.add(Box.createVerticalStrut(8));

        controlsPanel = new JPanel();
        controlsPanel.setOpaque(false);
        controlsPanel.setLayout(new BoxLayout(controlsPanel, BoxLayout.Y_AXIS));
        controlsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Search row
        JPanel searchRow = new JPanel(new BorderLayout(6, 0));
        searchRow.setOpaque(false);
        searchRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        searchField = new JTextField();
        searchField.setFont(BookTheme.FONT_BODY);
        searchField.setForeground(BookTheme.INK_PRIMARY);
        searchField.setBackground(Color.WHITE);
        searchField.setCaretColor(BookTheme.INK_PRIMARY);
        searchField.setToolTipText("Ketik nama spesies persis (mis. Komodo Dragon)");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BookTheme.PAPER_BORDER, 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        searchField.addActionListener(e -> jalankanPencarian());

        JButton searchBtn = BookTheme.createActionButton("Cari", BookTheme.ACCENT_SEMUA, true);
        searchBtn.addActionListener(e -> jalankanPencarian());

        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);
        controlsPanel.add(searchRow);

        controlsPanel.add(Box.createVerticalStrut(8));

        // Filter row
        JPanel filterRow = new JPanel(new BorderLayout(6, 0));
        filterRow.setOpaque(false);
        filterRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        filterRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftFilter.setOpaque(false);
        JLabel filterLbl = new JLabel("Kelompok:");
        filterLbl.setFont(BookTheme.FONT_SMALL);
        filterLbl.setForeground(BookTheme.INK_SECONDARY);

        kelompokCombo = new JComboBox<>();
        kelompokCombo.setFont(BookTheme.FONT_SMALL);
        kelompokCombo.setBackground(Color.WHITE);
        kelompokCombo.setForeground(BookTheme.INK_PRIMARY);
        kelompokCombo.addActionListener(e -> {
            if (!updatingControls) {
                refreshSpeciesList(true);
            }
        });
        leftFilter.add(filterLbl);
        leftFilter.add(kelompokCombo);

        countLabel = new JLabel("27 entri");
        countLabel.setFont(BookTheme.FONT_SMALL);
        countLabel.setForeground(BookTheme.INK_MUTED);
        countLabel.setHorizontalAlignment(SwingConstants.RIGHT);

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
        JLabel habTitle = new JLabel("Zona Habitat Terdaftar:");
        habTitle.setFont(BookTheme.FONT_SECTION);
        habTitle.setForeground(BookTheme.INK_PRIMARY);
        topHab.add(habTitle, BorderLayout.NORTH);

        habitatList.setOpaque(false);
        habitatList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        habitatList.setCellRenderer(new HabitatCellRenderer());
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
        footerPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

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

        // Isi awal data habitat & spesies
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
            subtitleLabel.setText("Indeks Zona Habitat \u2022 " + totalZona + " Zona");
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
            case HEWAN -> subtitleLabel.setText("Kingdom Animalia \u2022 " + shownCount + " Spesies");
            case TUMBUHAN -> subtitleLabel.setText("Kingdom Plantae \u2022 " + shownCount + " Spesies");
            case HABITAT -> subtitleLabel.setText("Indeks Zona Habitat \u2022 " + habitatModel.size() + " Zona");
            default -> subtitleLabel.setText("Indeks Lengkap \u2022 " + shownCount + " Spesies");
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
        list.setFixedCellHeight(50);
        list.setCellRenderer(new SpeciesCellRenderer());
    }

    private static final class JComponentDividerWrap {
        static void addDivider(JPanel parent) {
            var div = BookTheme.createDivider();
            div.setAlignmentX(Component.LEFT_ALIGNMENT);
            parent.add(div);
        }
    }

    /**
     * Renderer custom untuk item daftar spesies pada halaman indeks buku.
     */
    private static final class SpeciesCellRenderer implements ListCellRenderer<MahlukHidup> {
        private final JPanel row = new JPanel(new BorderLayout(8, 0)) {
            @Override
            public void setBounds(int x, int y, int width, int height) {
                super.setBounds(x, y, width, height);
                doLayout();
            }

            @Override
            public void doLayout() {
                super.doLayout();
                textCol.doLayout();
                badgeWrap.doLayout();
            }
        };
        private final JPanel textCol = new JPanel();
        private final JLabel nameLbl = new JLabel();
        private final JLabel sciLbl = new JLabel();
        private final JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        private final JLabel badgeLbl = BookTheme.createBadge("", BookTheme.PAPER_ALT, BookTheme.INK_SECONDARY);

        SpeciesCellRenderer() {
            textCol.setOpaque(false);
            textCol.setLayout(new GridLayout(2, 1, 0, 1));

            nameLbl.setFont(BookTheme.FONT_BODY_BOLD);
            nameLbl.setForeground(BookTheme.INK_PRIMARY);
            sciLbl.setFont(new Font("Georgia", Font.ITALIC, 11));
            sciLbl.setForeground(BookTheme.INK_SECONDARY);

            textCol.add(nameLbl);
            textCol.add(sciLbl);

            badgeWrap.setOpaque(false);
            badgeWrap.add(badgeLbl);

            iconLbl.setPreferredSize(new Dimension(32, 32));
            iconLbl.setHorizontalAlignment(SwingConstants.CENTER);
            iconLbl.setVerticalAlignment(SwingConstants.CENTER);

            row.add(iconLbl, BorderLayout.WEST);
            row.add(textCol, BorderLayout.CENTER);
            row.add(badgeWrap, BorderLayout.EAST);
        }

        private final JLabel iconLbl = new JLabel();

        @Override
        public Component getListCellRendererComponent(
                JList<? extends MahlukHidup> list,
                MahlukHidup value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            boolean isHewan = value instanceof Hewan;
            Color accent = isHewan ? BookTheme.ACCENT_HEWAN : BookTheme.ACCENT_TUMBUHAN;
            Color soft = isHewan ? BookTheme.ACCENT_HEWAN_SOFT : BookTheme.ACCENT_TUMBUHAN_SOFT;

            String kelompok = DataSpesies.getKelompok(value);
            iconLbl.setIcon(AssetLoader.getCategoryEmblemIcon(kelompok, 28));

            nameLbl.setText(value.getNama());
            sciLbl.setText(value.getNamaIlmiah());

            badgeLbl.setText(kelompok);
            badgeLbl.setBackground(soft);
            badgeLbl.setForeground(accent);

            if (isSelected) {
                row.setOpaque(true);
                row.setBackground(BookTheme.SELECTION_BG);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 1, 0, accent),
                        BorderFactory.createEmptyBorder(6, 6, 5, 8)
                ));
            } else {
                row.setOpaque(index % 2 == 1);
                row.setBackground(BookTheme.PAPER_ALT);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xDC, 0xD1, 0xBC, 110)),
                        BorderFactory.createEmptyBorder(6, 9, 5, 8)
                ));
            }
            iconLbl.invalidate();
            badgeLbl.invalidate();
            nameLbl.invalidate();
            sciLbl.invalidate();
            badgeWrap.invalidate();
            textCol.invalidate();
            row.invalidate();
            return row;
        }
    }

    /**
     * Renderer custom untuk daftar zona habitat beserta jumlah spesimennya.
     */
    private final class HabitatCellRenderer implements ListCellRenderer<String> {
        private final JPanel row = new JPanel(new BorderLayout(8, 0)) {
            @Override
            public void setBounds(int x, int y, int width, int height) {
                super.setBounds(x, y, width, height);
                doLayout();
            }
        };
        private final JLabel nameLbl = new JLabel();
        private final JLabel countBadge = BookTheme.createBadge("", BookTheme.ACCENT_HABITAT_SOFT, BookTheme.ACCENT_HABITAT);

        HabitatCellRenderer() {
            nameLbl.setFont(BookTheme.FONT_BODY_BOLD);
            nameLbl.setForeground(BookTheme.INK_PRIMARY);
            row.add(nameLbl, BorderLayout.CENTER);
            row.add(countBadge, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends String> list,
                String value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            int jumlah = pusat.getZonaHabitat().getOrDefault(value, List.of()).size();
            nameLbl.setText(value);
            countBadge.setText(jumlah + " spesies");

            if (isSelected) {
                row.setOpaque(true);
                row.setBackground(BookTheme.SELECTION_BG);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 1, 0, BookTheme.ACCENT_HABITAT),
                        BorderFactory.createEmptyBorder(5, 7, 5, 8)
                ));
            } else {
                row.setOpaque(index % 2 == 1);
                row.setBackground(BookTheme.PAPER_ALT);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xDC, 0xD1, 0xBC, 110)),
                        BorderFactory.createEmptyBorder(5, 10, 5, 8)
                ));
            }
            nameLbl.invalidate();
            countBadge.invalidate();
            row.invalidate();
            return row;
        }
    }
}
