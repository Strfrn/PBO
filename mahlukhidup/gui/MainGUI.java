package mahlukhidup.gui;

import mahlukhidup.DataSpesies;
import mahlukhidup.MahlukHidup;
import mahlukhidup.PusatKonservasi;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.text.JTextComponent;
import java.awt.Dimension;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Entry point GUI Ensiklopedia Makhluk Hidup bergaya buku terbuka dua halaman.
 * CLI lama tetap dapat dijalankan secara terpisah melalui mahlukhidup.Main.
 */
public final class MainGUI {

    private MainGUI() {
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan Look & Feel default jika system LAF tidak tersedia
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = buatFrame();
            frame.setVisible(true);
        });
    }

    /**
     * Membangun JFrame utama lengkap dengan BookSpreadPanel, halaman kiri, dan halaman kanan.
     */
    public static JFrame buatFrame() {
        List<MahlukHidup> semuaSpesies = DataSpesies.buatSemuaSpesies();
        PusatKonservasi pusat = DataSpesies.buatPusatKonservasiDefault(semuaSpesies);

        final BookSpreadPanel[] spreadRef = new BookSpreadPanel[1];
        final LeftIndexPage[] leftRef = new LeftIndexPage[1];
        final MahlukHidup[] lastSpecies = {null};
        final int[] lastPage = {-1};
        final BookSpreadPanel.BookmarkTab[] lastTab = {BookSpreadPanel.BookmarkTab.SEMUA};

        RightDetailPage rightPage = new RightDetailPage(habitat -> {
            if (spreadRef[0] != null && leftRef[0] != null) {
                spreadRef[0].setActiveTab(BookSpreadPanel.BookmarkTab.HABITAT);
                leftRef[0].pilihHabitat(habitat);
            }
        });

        LeftIndexPage leftPage = new LeftIndexPage(semuaSpesies, pusat, (mh, pageNum) -> {
            if (mh == null) {
                return;
            }
            BookSpreadPanel.BookmarkTab curTab = (spreadRef[0] != null)
                    ? spreadRef[0].getActiveTab()
                    : BookSpreadPanel.BookmarkTab.SEMUA;

            if (spreadRef[0] == null || lastSpecies[0] == null || lastSpecies[0] == mh) {
                rightPage.tampilkanSpesies(mh, pageNum);
            } else {
                boolean forward = (curTab != lastTab[0])
                        ? (curTab.ordinal() >= lastTab[0].ordinal())
                        : (pageNum >= lastPage[0]);
                spreadRef[0].animatePageTurn(forward, () -> rightPage.tampilkanSpesies(mh, pageNum));
            }

            lastSpecies[0] = mh;
            lastPage[0] = pageNum;
            lastTab[0] = curTab;
        });
        leftRef[0] = leftPage;

        BookSpreadPanel bookSpread = new BookSpreadPanel(
                leftPage,
                rightPage,
                leftPage::applyBookmarkTab
        );
        spreadRef[0] = bookSpread;

        leftPage.setOnRequestTabChange(bookSpread::setActiveTab);

        JFrame frame = new JFrame("Ensiklopedia Makhluk Hidup \u2014 Pemrograman Berbasis Objek");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(bookSpread);
        frame.setMinimumSize(new Dimension(980, 640));
        frame.pack();
        frame.setLocationRelativeTo(null);

        pasangNavigasiKeyboard(bookSpread, leftPage);

        // Buka halaman pertama saat aplikasi dimulai
        if (!semuaSpesies.isEmpty()) {
            leftPage.selectSpeciesByName(semuaSpesies.get(0).getNama());
        }

        return frame;
    }

    private static void pasangNavigasiKeyboard(BookSpreadPanel root, LeftIndexPage leftPage) {
        var inputMap = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        var actionMap = root.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "prevPage");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, InputEvent.ALT_DOWN_MASK), "prevPageForce");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "nextPage");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, InputEvent.ALT_DOWN_MASK), "nextPageForce");

        actionMap.put("prevPage", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!(KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner() instanceof JTextComponent)) {
                    leftPage.selectPrevious();
                }
            }
        });
        actionMap.put("prevPageForce", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                leftPage.selectPrevious();
            }
        });
        actionMap.put("nextPage", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!(KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner() instanceof JTextComponent)) {
                    leftPage.selectNext();
                }
            }
        });
        actionMap.put("nextPageForce", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                leftPage.selectNext();
            }
        });
    }
}
