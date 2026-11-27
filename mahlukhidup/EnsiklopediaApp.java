package mahlukhidup;

import mahlukhidup.hewan.*;
import mahlukhidup.hewan.mamalia.*;
import mahlukhidup.hewan.aves.*;
import mahlukhidup.hewan.reptilia.*;
import mahlukhidup.hewan.amfibi.*;
import mahlukhidup.hewan.pisces.*;

import mahlukhidup.tumbuhan.*;
import mahlukhidup.tumbuhan.angiospermae.*;
import mahlukhidup.tumbuhan.gymnospermae.*;
import mahlukhidup.tumbuhan.lumut.*;
import mahlukhidup.tumbuhan.paku.*;

import java.util.*;

/**
 * Aplikasi Ensiklopedia Makhluk Hidup Berbasis Terminal (CLI).
 * Menyediakan antarmuka interaktif teks untuk menjelajahi taksonomi biologi,
 * simulasi perilaku kehidupan (Polymorphism & Abstraction),
 * pencarian data dengan Exception Handling, serta pengelolaan
 * pusat konservasi menggunakan Java Collection Framework (HashMap & LinkedList).
 */
public class EnsiklopediaApp {

    private final PusatKonservasi suaka;
    private final Scanner scanner;
    private final Random random;

    // Koleksi terstruktur untuk navigasi taksonomi
    private final List<Hewan> daftarHewan;
    private final List<Tumbuhan> daftarTumbuhan;
    private final List<MahlukHidup> semuaSpesies;

    // Pengelompokan taksonomi Hewan
    private final List<Hewan> listMamalia;
    private final List<Hewan> listAves;
    private final List<Hewan> listReptilia;
    private final List<Hewan> listAmfibi;
    private final List<Hewan> listPisces;

    // Pengelompokan taksonomi Tumbuhan
    private final List<Tumbuhan> listAngiospermae;
    private final List<Tumbuhan> listGymnospermae;
    private final List<Tumbuhan> listLumut;
    private final List<Tumbuhan> listPaku;

    public EnsiklopediaApp() {
        this.suaka = new PusatKonservasi("Taman Nasional & Suaka Konservasi Hayati Nusantara");
        this.scanner = new Scanner(System.in);
        this.random = new Random();

        // 1. Instansiasi 14 Spesies Hewan
        LumbaLumba lumbaLumba = new LumbaLumba("Lumba-lumba Hidung Botol");
        Kelelawar kelelawar = new Kelelawar("Kalong Besar");

        Elang elang = new Elang("Elang Emas");
        Penguin penguin = new Penguin("Penguin Kaisar");
        Merpati merpati = new Merpati("Merpati Pos");

        BuayaMuara buaya = new BuayaMuara("Buaya Muara");
        KobraKing kobra = new KobraKing("King Kobra");
        Komodo komodo = new Komodo("Komodo Dragon");

        KatakPohon katak = new KatakPohon("Katak Pohon Hijau");
        Salamander salamander = new Salamander("Salamander Api");
        Axolotl axolotl = new Axolotl("Axolotl Merah Muda");

        IkanHiu hiu = new IkanHiu("Hiu Putih Besar");
        IkanNemo nemo = new IkanNemo("Ikan Badut");
        IkanArwana arwana = new IkanArwana("Arwana Super Red");

        this.listMamalia = List.of(lumbaLumba, kelelawar);
        this.listAves = List.of(elang, penguin, merpati);
        this.listReptilia = List.of(buaya, kobra, komodo);
        this.listAmfibi = List.of(katak, salamander, axolotl);
        this.listPisces = List.of(hiu, nemo, arwana);

        this.daftarHewan = new ArrayList<>();
        this.daftarHewan.addAll(listMamalia);
        this.daftarHewan.addAll(listAves);
        this.daftarHewan.addAll(listReptilia);
        this.daftarHewan.addAll(listAmfibi);
        this.daftarHewan.addAll(listPisces);

        // 2. Instansiasi 12 Spesies Tumbuhan
        Mawar mawar = new Mawar("Mawar Merah");
        Padi padi = new Padi("Padi Ciherang");
        Mangga mangga = new Mangga("Mangga Harum Manis");

        Pinus pinus = new Pinus("Pinus Sumatera");
        PakisHaji pakisHaji = new PakisHaji("Pakis Haji");
        Damar damar = new Damar("Pohon Damar");

        LumutDaun lumutDaun = new LumutDaun("Lumut Daun Segar");
        LumutHati lumutHati = new LumutHati("Lumut Hati Payung");
        LumutTanduk lumutTanduk = new LumutTanduk("Lumut Tanduk Hutan");

        PakuSarangBurung pakuSarang = new PakuSarangBurung("Paku Sarang Burung");
        SupliranAir kiambang = new SupliranAir("Kiambang Salvinia");
        SemanggiAir semanggi = new SemanggiAir("Semanggi Air Sawah");

        this.listAngiospermae = List.of(mawar, padi, mangga);
        this.listGymnospermae = List.of(pinus, pakisHaji, damar);
        this.listLumut = List.of(lumutDaun, lumutHati, lumutTanduk);
        this.listPaku = List.of(pakuSarang, kiambang, semanggi);

        this.daftarTumbuhan = new ArrayList<>();
        this.daftarTumbuhan.addAll(listAngiospermae);
        this.daftarTumbuhan.addAll(listGymnospermae);
        this.daftarTumbuhan.addAll(listLumut);
        this.daftarTumbuhan.addAll(listPaku);

        // 3. Gabungkan seluruh 26 spesies
        this.semuaSpesies = new ArrayList<>();
        this.semuaSpesies.addAll(daftarHewan);
        this.semuaSpesies.addAll(daftarTumbuhan);

        // 4. Daftarkan semua ke Pusat Konservasi
        for (MahlukHidup mh : semuaSpesies) {
            suaka.daftarkan(mh);
        }

        // 5. Inisialisasi data riwayat skor vitalitas awal
        suaka.catatVitalitas("Komodo Dragon", 95, 90, 92);
        suaka.catatVitalitas("Elang Emas", 88, 92, 96);
        suaka.catatVitalitas("Hiu Putih Besar", 98, 97, 99);
        suaka.catatVitalitas("Pohon Damar", 75, 80, 78);
        suaka.catatVitalitas("Lumba-lumba Hidung Botol", 91, 94, 90);
        suaka.catatVitalitas("Mawar Merah", 85, 88, 86);

        // 6. Antrian awal pemeriksaan medis (FIFO)
        suaka.getAntrianPemeriksaan().addLast(lumbaLumba);
        suaka.getAntrianPemeriksaan().addLast(buaya);
        suaka.getAntrianPemeriksaan().addLast(elang);
    }

    /**
     * Titik masuk utama loop aplikasi terminal.
     */
    public void jalankan() {
        boolean berjalan = true;

        while (berjalan) {
            tampilkanBannerUtama();
            System.out.println("  [1] Eksplorasi Berdasarkan Taksonomi (Animalia & Plantae)");
            System.out.println("  [2] Pencarian Spesimen Cepat (Exception Handling)");
            System.out.println("  [3] Direktori Berdasarkan Habitat & Ekosistem");
            System.out.println("  [4] Katalog Lengkap 26 Spesies Makhluk Hidup");
            System.out.println("  [5] Pusat Konservasi & Medis (Vitalitas & Antrian FIFO)");
            System.out.println("  [6] Sorotan Spesies Acak (Spesies Hari Ini)");
            System.out.println("  [7] Kuis Interaktif Ensiklopedia (Uji Pengetahuan)");
            System.out.println("  [8] Jalankan Demo Otomatis Praktikum (Auto-Run)");
            System.out.println("  [0] Keluar dari Aplikasi");
            garisPemisahGanda();

            int pilihan = bacaPilihan(0, 8);

            switch (pilihan) {
                case 1:
                    menuEksplorasiTaksonomi();
                    break;
                case 2:
                    menuPencarianSpesimen();
                    break;
                case 3:
                    menuJelajahHabitat();
                    break;
                case 4:
                    menuKatalogLengkap();
                    break;
                case 5:
                    menuPusatKonservasi();
                    break;
                case 6:
                    menuSpesiesAcak();
                    break;
                case 7:
                    menuKuisInteraktif();
                    break;
                case 8:
                    jalankanDemoOtomatis();
                    break;
                case 0:
                    berjalan = false;
                    System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
                    System.out.println("║   Terima kasih telah menjelajahi Ensiklopedia Makhluk Hidup!    ║");
                    System.out.println("║            Tetap lestarikan keanekaragaman hayati kita!         ║");
                    System.out.println("╚══════════════════════════════════════════════════════════════════╝\n");
                    break;
            }
        }
    }

    // =========================================================================
    // MENU 1: EKSPLORASI TAKSONOMI
    // =========================================================================

    private void menuEksplorasiTaksonomi() {
        boolean kembali = false;
        while (!kembali) {
            header("EKSPLORASI TAKSONOMI (KLASIFIKASI BIOLOGIS)");
            System.out.println("Pilih Kingdom yang ingin dipelajari:");
            System.out.println("  [1] Kingdom Animalia (Dunia Hewan - 5 Kelas, 14 Spesies)");
            System.out.println("  [2] Kingdom Plantae (Dunia Tumbuhan - 4 Divisi, 12 Spesies)");
            System.out.println("  [0] Kembali ke Menu Utama");
            garisPemisah();

            int pilihKingdom = bacaPilihan(0, 2);
            if (pilihKingdom == 0) {
                kembali = true;
            } else if (pilihKingdom == 1) {
                menuTaksonomiAnimalia();
            } else if (pilihKingdom == 2) {
                menuTaksonomiPlantae();
            }
        }
    }

    private void menuTaksonomiAnimalia() {
        boolean kembali = false;
        while (!kembali) {
            header("KINGDOM ANIMALIA (DUNIA SATWA)");
            System.out.println("Organisme eukariotik multiseluler heterotrof.");
            System.out.println("Pilih Kelas Satwa:");
            System.out.println("  [1] Mamalia    (Menyusui, berdarah panas, melahirkan)");
            System.out.println("  [2] Aves       (Unggas & Burung bersayap, berbulu)");
            System.out.println("  [3] Reptilia   (Melata, bersisik, eksotermik/berganti kulit)");
            System.out.println("  [4] Amfibi     (Metamorfosis, hidup di dua alam)");
            System.out.println("  [5] Pisces     (Ikan bertulang, bernapas dengan insang)");
            System.out.println("  [0] Kembali");
            garisPemisah();

            int pil = bacaPilihan(0, 5);
            if (pil == 0) {
                kembali = true;
            } else {
                List<Hewan> targetList = switch (pil) {
                    case 1 -> listMamalia;
                    case 2 -> listAves;
                    case 3 -> listReptilia;
                    case 4 -> listAmfibi;
                    case 5 -> listPisces;
                    default -> listMamalia;
                };
                pilihDanBukaSpesiesHewan(targetList);
            }
        }
    }

    private void menuTaksonomiPlantae() {
        boolean kembali = false;
        while (!kembali) {
            header("KINGDOM PLANTAE (DUNIA TUMBUHAN)");
            System.out.println("Organisme autotrof berklorofil yang melakukan fotosintesis.");
            System.out.println("Pilih Divisi Tumbuhan:");
            System.out.println("  [1] Angiospermae  (Tumbuhan berbiji tertutup & berbunga)");
            System.out.println("  [2] Gymnospermae  (Tumbuhan berbiji terbuka & berstrobilus)");
            System.out.println("  [3] Lumut         (Bryophyta: non-vaskular tanpa pembuluh)");
            System.out.println("  [4] Paku          (Pteridophyta: vaskular berspora)");
            System.out.println("  [0] Kembali");
            garisPemisah();

            int pil = bacaPilihan(0, 4);
            if (pil == 0) {
                kembali = true;
            } else {
                List<Tumbuhan> targetList = switch (pil) {
                    case 1 -> listAngiospermae;
                    case 2 -> listGymnospermae;
                    case 3 -> listLumut;
                    case 4 -> listPaku;
                    default -> listAngiospermae;
                };
                pilihDanBukaSpesiesTumbuhan(targetList);
            }
        }
    }

    private void pilihDanBukaSpesiesHewan(List<Hewan> list) {
        header("DAFTAR SPESIES PADA KELAS TERPILIH");
        for (int i = 0; i < list.size(); i++) {
            Hewan h = list.get(i);
            System.out.printf("  [%d] %-24s (%s)\n", (i + 1), h.getNama(), h.getNamaIlmiah());
        }
        System.out.println("  [0] Kembali");
        garisPemisah();

        int pil = bacaPilihan(0, list.size());
        if (pil > 0) {
            bukaDetailSpesies(list.get(pil - 1));
        }
    }

    private void pilihDanBukaSpesiesTumbuhan(List<Tumbuhan> list) {
        header("DAFTAR SPESIES PADA DIVISI TERPILIH");
        for (int i = 0; i < list.size(); i++) {
            Tumbuhan t = list.get(i);
            System.out.printf("  [%d] %-24s (%s)\n", (i + 1), t.getNama(), t.getNamaIlmiah());
        }
        System.out.println("  [0] Kembali");
        garisPemisah();

        int pil = bacaPilihan(0, list.size());
        if (pil > 0) {
            bukaDetailSpesies(list.get(pil - 1));
        }
    }

    // =========================================================================
    // MENU 2: PENCARIAN SPESIMEN DENGAN EXCEPTION HANDLING
    // =========================================================================

    private void menuPencarianSpesimen() {
        header("PENCARIAN SPESIMEN ENSIKLOPEDIA");
        System.out.println("Fitur ini menggunakan HashMap pencarian cepat dan menerapkan");
        System.out.println("Custom Exception: DataTidakDitemukanException jika nama tidak ditemukan.\n");

        System.out.print("Masukkan nama spesimen atau nama latin yang dicari: ");
        if (!scanner.hasNextLine()) return;
        String keyword = scanner.nextLine().trim();

        if (keyword.isEmpty()) {
            System.out.println("[!] Pencarian dibatalkan (kata kunci kosong).");
            tekanEnter();
            return;
        }

        System.out.println("\n[Sedang mencari \"" + keyword + "\" di katalog...]");
        try {
            // Memanggil pencarian fleksibel dengan exception handling
            MahlukHidup mh = suaka.cariMahlukHidupFleksibel(keyword);

            System.out.println("\n[DITEMUKAN] Spesimen berhasil ditemukan di database ensiklopedia!");
            System.out.println("  Nama Spesimen : " + mh.getNama());
            System.out.println("  Nama Latin    : " + mh.getNamaIlmiah());
            System.out.println("  Habitat       : " + mh.getHabitat());

            System.out.println("\nApakah Anda ingin membuka kartu lengkap & laboratorium aksi spesimen ini?");
            System.out.println("  [1] Ya, buka detail spesimen");
            System.out.println("  [0] Tidak, kembali ke menu");
            int buka = bacaPilihan(0, 1);
            if (buka == 1) {
                bukaDetailSpesies(mh);
            }
        } catch (DataTidakDitemukanException e) {
            System.out.println("\n┌──────────────────────────────────────────────────────────────┐");
            System.out.println("│ [!] EXCEPTION TERTANGKAP: DataTidakDitemukanException         │");
            System.out.println("├──────────────────────────────────────────────────────────────┤");
            System.out.println("│ Pesan: " + e.getMessage());
            System.out.println("│ Tips : Coba kata kunci populer seperti:");
            System.out.println("│        - Hewan: Komodo, Hiu, Elang, Buaya, Axolotl           │");
            System.out.println("│        - Tumbuhan: Mawar, Padi, Pinus, Damar, Paku, Semanggi │");
            System.out.println("└──────────────────────────────────────────────────────────────┘");
            tekanEnter();
        }
    }

    // =========================================================================
    // MENU 3: DIREKTORI HABITAT & EKOSISTEM
    // =========================================================================

    private void menuJelajahHabitat() {
        header("DIREKTORI BERDASARKAN HABITAT & EKOSISTEM");
        Map<String, List<MahlukHidup>> zona = suaka.getZonaHabitat();

        List<String> listHabitat = new ArrayList<>(zona.keySet());
        Collections.sort(listHabitat);

        System.out.println("Terdapat " + listHabitat.size() + " zona habitat alami yang terdaftar di ensiklopedia:\n");

        for (int i = 0; i < listHabitat.size(); i++) {
            String hab = listHabitat.get(i);
            int count = zona.get(hab).size();
            System.out.printf("  [%2d] %-20s (%d spesies)\n", (i + 1), hab, count);
        }
        System.out.println("  [ 0] Kembali ke Menu Utama");
        garisPemisah();

        int pil = bacaPilihan(0, listHabitat.size());
        if (pil == 0) return;

        String habitatDipilih = listHabitat.get(pil - 1);
        List<MahlukHidup> penghuni = zona.get(habitatDipilih);

        header("SPESIES DI HABITAT: " + habitatDipilih.toUpperCase());
        System.out.println("Total spesies yang mendiami habitat ini: " + penghuni.size() + "\n");
        for (int i = 0; i < penghuni.size(); i++) {
            MahlukHidup mh = penghuni.get(i);
            String tipe = (mh instanceof Hewan) ? "Animalia" : "Plantae";
            System.out.printf("  [%d] %-24s (%-26s) [%s]\n", (i + 1), mh.getNama(), mh.getNamaIlmiah(), tipe);
        }
        System.out.println("  [0] Kembali");
        garisPemisah();

        int pilSpesies = bacaPilihan(0, penghuni.size());
        if (pilSpesies > 0) {
            bukaDetailSpesies(penghuni.get(pilSpesies - 1));
        }
    }

    // =========================================================================
    // MENU 4: KATALOG LENGKAP 27 SPESIES
    // =========================================================================

    private void menuKatalogLengkap() {
        header("KATALOG LENGKAP MAKHLUK HIDUP (26 SPESIES)");
        System.out.printf("%-4s | %-24s | %-28s | %-10s | %-14s\n",
                "No", "Nama Populer", "Nama Ilmiah (Latin)", "Kingdom", "Kelas/Divisi");
        garisPemisah();

        for (int i = 0; i < semuaSpesies.size(); i++) {
            MahlukHidup mh = semuaSpesies.get(i);
            String kingdom = (mh instanceof Hewan) ? "Animalia" : "Plantae";
            String takson = getNamaKelasAtauDivisi(mh);

            System.out.printf("%-4d | %-24s | %-28s | %-10s | %-14s\n",
                    (i + 1), mh.getNama(), mh.getNamaIlmiah(), kingdom, takson);
        }
        garisPemisah();
        System.out.println("Pilih nomor spesies [1-26] untuk membuka informasi detail, atau [0] untuk kembali:");

        int pil = bacaPilihan(0, semuaSpesies.size());
        if (pil > 0) {
            bukaDetailSpesies(semuaSpesies.get(pil - 1));
        }
    }

    // =========================================================================
    // MENU 5: PUSAT KONSERVASI, VITALITAS & MEDIS
    // =========================================================================

    private void menuPusatKonservasi() {
        boolean kembali = false;
        while (!kembali) {
            header("PUSAT KONSERVASI & PEMERIKSAAN MEDIS HAYATI");
            System.out.println("Suaka: " + suaka.getNamaPusat());
            System.out.println("Total spesimen di suaka: " + suaka.getTotalSpesiesTerdaftar() + " makhluk hidup");
            System.out.println("\nMenu Konservasi:");
            System.out.println("  [1] Tampilkan Rekap Skor & Rata-rata Vitalitas Spesimen");
            System.out.println("  [2] Tampilkan Spesimen dengan Skor Vitalitas Tertinggi");
            System.out.println("  [3] Input Catatan Skor Vitalitas Baru");
            System.out.println("  [4] Tinjau Antrian Pemeriksaan Medis Satwa (Queue FIFO)");
            System.out.println("  [5] Daftarkan Satwa ke Antrian Medis");
            System.out.println("  [6] Proses Seluruh Antrian Pemeriksaan Medis (FIFO)");
            System.out.println("  [0] Kembali ke Menu Utama");
            garisPemisah();

            int pil = bacaPilihan(0, 6);
            switch (pil) {
                case 1:
                    header("REKAPITULASI SKOR VITALITAS SPESIMEN");
                    suaka.tampilkanSemuaRataRata();
                    tekanEnter();
                    break;
                case 2:
                    header("SPESIMEN DENGAN VITALITAS TERTINGGI");
                    suaka.tampilkanVitalitasTertinggi();
                    tekanEnter();
                    break;
                case 3:
                    catatVitalitasInteraktif();
                    break;
                case 4:
                    tampilkanStatusAntrianMedis();
                    tekanEnter();
                    break;
                case 5:
                    tambahAntrianMedisInteraktif();
                    break;
                case 6:
                    header("MEMPROSES ANTRIAN MEDIS (LINKEDLIST FIFO)");
                    if (suaka.getAntrianPemeriksaan().isEmpty()) {
                        System.out.println("Antrian medis saat ini kosong! Tidak ada satwa yang menunggu.");
                    } else {
                        suaka.prosesAntrianMedis();
                    }
                    tekanEnter();
                    break;
                case 0:
                    kembali = true;
                    break;
            }
        }
    }

    private void catatVitalitasInteraktif() {
        header("INPUT SKOR EVALUASI VITALITAS BARU");
        System.out.println("Pilih spesimen yang ingin dicatat skor vitalitasnya:");
        for (int i = 0; i < semuaSpesies.size(); i++) {
            System.out.printf("  [%2d] %-25s", (i + 1), semuaSpesies.get(i).getNama());
            if ((i + 1) % 2 == 0 || i == semuaSpesies.size() - 1) System.out.println();
        }
        System.out.println("  [ 0] Batal");
        garisPemisah();

        int pil = bacaPilihan(0, semuaSpesies.size());
        if (pil == 0) return;

        MahlukHidup dipilih = semuaSpesies.get(pil - 1);
        System.out.println("Input evaluasi skor vitalitas (skala 1-100) untuk " + dipilih.getNama() + ":");
        int skor = bacaPilihan(1, 100);

        suaka.catatVitalitas(dipilih.getNama(), skor);
        System.out.printf("[BERHASIL] Skor %d berhasil dicatat untuk %s.\n", skor, dipilih.getNama());
        System.out.printf("           Rata-rata vitalitas terkini: %.2f\n", suaka.hitungRataRataVitalitas(dipilih.getNama()));
        tekanEnter();
    }

    private void tampilkanStatusAntrianMedis() {
        header("STATUS ANTRIAN PEMERIKSAAN MEDIS SATWA (QUEUE FIFO)");
        LinkedList<Hewan> antrian = suaka.getAntrianPemeriksaan();
        if (antrian.isEmpty()) {
            System.out.println("Tidak ada satwa yang sedang dalam antrian.");
            return;
        }

        System.out.println("Jumlah satwa dalam antrian medis: " + antrian.size());
        System.out.println("Urutan antrian (satwa terdepan akan diperiksa lebih dahulu):");
        int nomor = 1;
        for (Hewan h : antrian) {
            System.out.printf("  %d. %-24s (%s) | Berat: %.1f kg | Makanan: %s\n",
                    nomor++, h.getNama(), h.getNamaIlmiah(), h.getBerat(), h.getJenisMakanan());
        }
    }

    private void tambahAntrianMedisInteraktif() {
        header("TAMBAH SATWA KE ANTRIAN MEDIS");
        System.out.println("Pilih hewan yang ingin dimasukkan ke antrian pemeriksaan medis:");
        for (int i = 0; i < daftarHewan.size(); i++) {
            Hewan h = daftarHewan.get(i);
            System.out.printf("  [%2d] %-25s (%s)\n", (i + 1), h.getNama(), h.getNamaIlmiah());
        }
        System.out.println("  [ 0] Batal");
        garisPemisah();

        int pil = bacaPilihan(0, daftarHewan.size());
        if (pil == 0) return;

        Hewan dipilih = daftarHewan.get(pil - 1);
        suaka.tambahAntrianMedis(dipilih);
        System.out.println("[BERHASIL] Satwa " + dipilih.getNama() + " berhasil ditambahkan ke antrian FIFO!");
        tekanEnter();
    }

    // =========================================================================
    // MENU 6: SOROTAN SPESIES ACAK
    // =========================================================================

    private void menuSpesiesAcak() {
        int index = random.nextInt(semuaSpesies.size());
        MahlukHidup acak = semuaSpesies.get(index);

        header("SOROTAN SPESIES ACAK HARI INI");
        System.out.println("Selamat datang di sorotan spesies pilihan sistem!");
        System.out.println("Spesimen terpilih: " + acak.getNama() + " (" + acak.getNamaIlmiah() + ")");
        System.out.println("Membuka kartu detail spesimen...\n");
        bukaDetailSpesies(acak);
    }

    // =========================================================================
    // MENU 7: KUIS INTERAKTIF ENSIKLOPEDIA
    // =========================================================================

    private void menuKuisInteraktif() {
        header("KUIS INTERAKTIF ENSIKLOPEDIA BIOLOGI");
        System.out.println("Uji wawasan Anda seputar taksonomi dan karakteristik 26 spesies makhluk hidup!");
        System.out.println("Kuis terdiri dari 5 pertanyaan pilihan ganda.\n");

        List<SoalKuis> bankSoal = buatBankSoal();
        Collections.shuffle(bankSoal);

        int skor = 0;
        int jumlahSoal = Math.min(5, bankSoal.size());

        for (int i = 0; i < jumlahSoal; i++) {
            SoalKuis s = bankSoal.get(i);
            System.out.println("-----------------------------------------------------------------");
            System.out.printf("Pertanyaan %d dari %d:\n", (i + 1), jumlahSoal);
            System.out.println(s.pertanyaan);
            for (int j = 0; j < s.opsi.length; j++) {
                System.out.printf("  [%d] %s\n", (j + 1), s.opsi[j]);
            }
            int jawaban = bacaPilihan(1, 4);

            if (jawaban == s.kunciJawaban) {
                System.out.println("[BENAR] Tepat sekali! " + s.penjelasan);
                skor += 20;
            } else {
                System.out.println("[SALAH] Kurang tepat. Jawaban yang benar adalah: [" + s.kunciJawaban + "] " + s.opsi[s.kunciJawaban - 1]);
                System.out.println("        Penjelasan: " + s.penjelasan);
            }
            System.out.println();
        }

        garisPemisahGanda();
        System.out.println("           HASIL AKHIR KUIS ENSIKLOPEDIA");
        garisPemisahGanda();
        System.out.printf("Skor Akhir Anda: %d / 100\n", skor);
        if (skor == 100) {
            System.out.println("Predikat: [A+] Sangat Luar Biasa! Anda adalah Ahli Biologi Sejati!");
        } else if (skor >= 60) {
            System.out.println("Predikat: [B ] Kerja Bagus! Pemahaman taksonomi Anda sangat baik.");
        } else {
            System.out.println("Predikat: [C ] Terus Belajar! Jelajahi lebih dalam ensiklopedia ini.");
        }
        tekanEnter();
    }

    private static class SoalKuis {
        String pertanyaan;
        String[] opsi;
        int kunciJawaban; // 1-indexed
        String penjelasan;

        SoalKuis(String pertanyaan, String[] opsi, int kunciJawaban, String penjelasan) {
            this.pertanyaan = pertanyaan;
            this.opsi = opsi;
            this.kunciJawaban = kunciJawaban;
            this.penjelasan = penjelasan;
        }
    }

    private List<SoalKuis> buatBankSoal() {
        List<SoalKuis> list = new ArrayList<>();
        list.add(new SoalKuis(
                "Manakah di antara tumbuhan berikut yang tergolong tumbuhan Gymnospermae (berbiji terbuka)?",
                new String[]{"Mawar Merah", "Pinus Sumatera", "Padi Ciherang", "Lumut Daun Segar"},
                2,
                "Pinus Sumatera bereproduksi menggunakan strobilus jantan dan betina sebagai Gymnospermae."
        ));
        list.add(new SoalKuis(
                "Hewan manakah yang memiliki kemampuan ekolokasi untuk navigasi dan komunikasi?",
                new String[]{"Kalong Besar & Lumba-lumba", "Buaya Muara & King Kobra", "Penguin & Merpati", "Salamander & Katak Pohon"},
                1,
                "Kalong Besar (Kelelawar) dan Lumba-lumba memanfaatkan ekolokasi frekuensi tinggi."
        ));
        list.add(new SoalKuis(
                "Tumbuhan Lumut (Bryophyta) memiliki karakteristik khusus dalam sistem vaskularnya, yaitu:",
                new String[]{"Memiliki pembuluh angkut ganda", "Tidak memiliki pembuluh angkut (non-vaskular)", "Menyerap air lewat batang berkayu", "Berkembang biak dengan strobilus"},
                2,
                "Lumut tidak memiliki xilem dan floem sejati (non-vaskular) dan menyerap air lewat rizoid."
        ));
        list.add(new SoalKuis(
                "Manakah hewan bertipe reptil purba endemik Indonesia yang dilindungi di Pulau Komodo?",
                new String[]{"Buaya Muara", "Axolotl Merah Muda", "Komodo Dragon", "King Kobra"},
                3,
                "Komodo Dragon (Varanus komodoensis) adalah kadal terbesar di dunia dari Pulau Komodo."
        ));
        list.add(new SoalKuis(
                "Tumbuhan Angiospermae berbiji monokotil yang merupakan sumber makanan pokok utama di Indonesia adalah:",
                new String[]{"Mangga Harum Manis", "Padi Ciherang", "Mawar Merah", "Paku Sarang Burung"},
                2,
                "Padi Ciherang (Oryza sativa) adalah Angiospermae dengan jenis keping biji monokotil."
        ));
        list.add(new SoalKuis(
                "Amfibi manakah yang mempertahankan ciri larval berupa insang luar bercabang sepanjang hidupnya (neoteni)?",
                new String[]{"Katak Pohon Hijau", "Salamander Api", "Axolotl Merah Muda", "Ikan Arwana Super Red"},
                3,
                "Axolotl (Ambystoma mexicanum) mempertahankan insang luar berbulu halus sepanjang usia hidupnya."
        ));
        list.add(new SoalKuis(
                "Spesies aves manakah yang tidak memiliki kemampuan terbang, namun sangat mahir menyelam di perairan dingin Antartika?",
                new String[]{"Elang Emas", "Penguin Kaisar", "Merpati Pos", "Kiambang Salvinia"},
                2,
                "Penguin Kaisar (Aptenodytes forsteri) tidak dapat terbang di udara, tetapi berenang lincah di laut."
        ));
        return list;
    }

    // =========================================================================
    // KARTU INFORMASI ENSIKLOPEDIA & SIMULASI AKSI SPESIES
    // =========================================================================

    /**
     * Menampilkan kartu ensiklopedia lengkap untuk suatu spesimen,
     * serta menyediakan menu simulasi polimorfisme interaktif.
     */
    public void bukaDetailSpesies(MahlukHidup mh) {
        boolean kembali = false;
        while (!kembali) {
            tampilkanKartuSpesies(mh);

            System.out.println("--- LABORATORIUM PERILAKU & SIMULASI POLIMORFISME ---");
            System.out.println("  [1] Bernapas (bernapas())");
            System.out.println("  [2] Tumbuh (tumbuh())");
            System.out.println("  [3] Berkembang Biak (berkembangBiak())");
            System.out.println("  [4] Respons Rangsangan (meresponsRangsangan())");

            if (mh instanceof Hewan) {
                System.out.println("  [5] Pola Makan (makan())");
                System.out.println("  [6] Pola Gerak (bergerak())");
                if (mh instanceof Mamalia) {
                    System.out.println("  [7] Menyusui Anak (menyusuiAnak())");
                } else if (mh instanceof Reptilia) {
                    System.out.println("  [7] Berganti Kulit (bergantiKulit())");
                }
            } else if (mh instanceof Tumbuhan) {
                System.out.println("  [5] Fotosintesis (fotosintesis())");
                System.out.println("  [6] Menyerap Air & Nutrisi (menyerapAir() & menyerapNutrisi())");
            }

            System.out.println("  [8] Jalankan Seluruh Simulasi Sekaligus");
            System.out.println("  [0] Kembali");
            garisPemisah();

            int aksi = bacaPilihan(0, 8);
            System.out.println();
            switch (aksi) {
                case 1:
                    System.out.print("[Bernapas] ");
                    mh.bernapas();
                    tekanEnter();
                    break;
                case 2:
                    System.out.print("[Tumbuh] ");
                    mh.tumbuh();
                    tekanEnter();
                    break;
                case 3:
                    System.out.print("[Reproduksi] ");
                    mh.berkembangBiak();
                    tekanEnter();
                    break;
                case 4:
                    System.out.print("[Respons Rangsangan] ");
                    mh.meresponsRangsangan();
                    tekanEnter();
                    break;
                case 5:
                    if (mh instanceof Hewan) {
                        System.out.print("[Makan] ");
                        ((Hewan) mh).makan();
                    } else if (mh instanceof Tumbuhan) {
                        System.out.print("[Fotosintesis] ");
                        ((Tumbuhan) mh).fotosintesis();
                    }
                    tekanEnter();
                    break;
                case 6:
                    if (mh instanceof Hewan) {
                        System.out.print("[Bergerak] ");
                        ((Hewan) mh).bergerak();
                    } else if (mh instanceof Tumbuhan) {
                        System.out.print("[Serap Air]    ");
                        ((Tumbuhan) mh).menyerapAir();
                        System.out.print("[Serap Nutrisi]");
                        ((Tumbuhan) mh).menyerapNutrisi();
                    }
                    tekanEnter();
                    break;
                case 7:
                    if (mh instanceof Mamalia) {
                        System.out.print("[Menyusui] ");
                        ((Mamalia) mh).menyusuiAnak();
                        tekanEnter();
                    } else if (mh instanceof Reptilia) {
                        System.out.print("[Ganti Kulit] ");
                        ((Reptilia) mh).bergantiKulit();
                        tekanEnter();
                    } else {
                        System.out.println("[!] Aksi khusus tidak tersedia untuk kelas ini.");
                        tekanEnter();
                    }
                    break;
                case 8:
                    jalankanSemuaSimulasi(mh);
                    tekanEnter();
                    break;
                case 0:
                    kembali = true;
                    break;
            }
        }
    }

    private void jalankanSemuaSimulasi(MahlukHidup mh) {
        System.out.println("=== SIMULASI LENGKAP KEHIDUPAN: " + mh.getNama().toUpperCase() + " ===");
        System.out.print("1. Bernapas        : "); mh.bernapas();
        System.out.print("2. Tumbuh          : "); mh.tumbuh();
        System.out.print("3. Berkembang Biak : "); mh.berkembangBiak();
        System.out.print("4. Respons Stimulus: "); mh.meresponsRangsangan();

        if (mh instanceof Hewan h) {
            System.out.print("5. Pola Makan      : "); h.makan();
            System.out.print("6. Pola Gerak      : "); h.bergerak();
            if (h instanceof Mamalia m) {
                System.out.print("7. Pengasuhan Anak : "); m.menyusuiAnak();
            } else if (h instanceof Reptilia r) {
                System.out.print("7. Regenerasi Kulit: "); r.bergantiKulit();
            }
        } else if (mh instanceof Tumbuhan t) {
            System.out.print("5. Fotosintesis    : "); t.fotosintesis();
            System.out.print("6. Penyerapan Air  : "); t.menyerapAir();
            System.out.print("7. Serapan Nutrisi : "); t.menyerapNutrisi();
        }
        System.out.println("=================================================================");
    }

    private void tampilkanKartuSpesies(MahlukHidup mh) {
        String kingdom = (mh instanceof Hewan) ? "Animalia (Hewan)" : "Plantae (Tumbuhan)";
        String takson = getNamaKelasAtauDivisi(mh);

        System.out.println("\n╔══════════════════════════════════════════════════════════════════════╗");
        System.out.printf("║ KARTU ENSIKLOPEDIA: %-48s ║\n", mh.getNama());
        System.out.println("╠══════════════════════════════════════════════════════════════════════╣");
        System.out.printf("║  Nama Latin      : %-48s ║\n", mh.getNamaIlmiah());
        System.out.printf("║  Kingdom         : %-48s ║\n", kingdom);
        System.out.printf("║  Kelas / Divisi  : %-48s ║\n", takson);
        System.out.printf("║  Status Hidup    : %-48s ║\n", (mh.isMasihHidup() ? "Hidup (Aktif di Suaka)" : "Mati"));
        System.out.printf("║  Estimasi Usia   : %-48s ║\n", mh.getUsia() + " tahun");
        System.out.printf("║  Bobot / Massa   : %-48s ║\n", mh.getBerat() + " kg");
        System.out.printf("║  Zona Habitat    : %-48s ║\n", mh.getHabitat().toString());

        if (mh instanceof Hewan h) {
            System.out.printf("║  Jenis Makanan   : %-48s ║\n", h.getJenisMakanan());
            System.out.printf("║  Reproduksi      : %-48s ║\n", h.getJenisReproduksi());
            if (h instanceof Aves av) {
                System.out.printf("║  Kemampuan Terbang: %-47s ║\n", (av.isKemampuanTerbang() ? "Mampu Terbang di Udara" : "Tidak Dapat Terbang"));
            }
        } else if (mh instanceof Tumbuhan t) {
            System.out.printf("║  Pertumbuhan     : %-48s ║\n", t.getJenisPertumbuhan());
            System.out.printf("║  Kebutuhan Air   : %-48s ║\n", t.getKebutuhanAir());
            System.out.printf("║  Kebutuhan Cahaya: %-48s ║\n", t.getKebutuhanCahaya());
            System.out.printf("║  Reproduksi      : %-48s ║\n", t.getJenisReproduksi());

            if (t instanceof Angiospermae ang) {
                System.out.printf("║  Keping Biji     : %-48s ║\n", ang.getJenisKepingBiji());
            } else if (t instanceof Gymnospermae gym) {
                System.out.printf("║  Jenis Strobilus : %-48s ║\n", gym.getJenisStrobilus());
            } else if (t instanceof Lumut lum) {
                System.out.printf("║  Pembuluh Angkut : %-48s ║\n", (lum.isMemilikiPembuluhAngkut() ? "Ada" : "Non-Vaskular (Tanpa Xilem/Floem)"));
            }
        }

        // Skor vitalitas dari pusat konservasi jika ada
        double rata = suaka.hitungRataRataVitalitas(mh.getNama());
        if (rata > 0.0) {
            System.out.printf("║  Skor Vitalitas  : Rata-rata %.2f (Terdaftar di Konservasi)      ║\n", rata);
        } else {
            System.out.println("║  Skor Vitalitas  : Belum ada skor evaluasi medis tercatat        ║");
        }

        System.out.println("╚══════════════════════════════════════════════════════════════════════╝");
    }

    private String getNamaKelasAtauDivisi(MahlukHidup mh) {
        if (mh instanceof Mamalia) return "Mamalia";
        if (mh instanceof Aves) return "Aves";
        if (mh instanceof Reptilia) return "Reptilia";
        if (mh instanceof Amfibi) return "Amfibi";
        if (mh instanceof Pisces) return "Pisces";
        if (mh instanceof Angiospermae) return "Angiospermae";
        if (mh instanceof Gymnospermae) return "Gymnospermae";
        if (mh instanceof Lumut) return "Lumut (Bryophyta)";
        if (mh instanceof Paku) return "Paku (Pteridophyta)";
        return "Lainnya";
    }

    // =========================================================================
    // MENU 8: DEMO OTOMATIS LENGKAP (AUTO-RUN)
    // =========================================================================

    public void jalankanDemoOtomatis() {
        header("DEMO OTOMATIS: HIERARKI, COLLECTION & EXCEPTION HANDLING");
        System.out.println("Menjalankan demonstrasi batch dari seluruh 26 spesies makhluk hidup...\n");

        System.out.println("--- DAFTAR SPESIES HEWAN (ANIMALIA) ---");
        for (Hewan h : daftarHewan) {
            System.out.println("\n[ " + h.getNama() + " (" + h.getNamaIlmiah() + ") ]");
            System.out.println("  Makanan      : " + h.getJenisMakanan());
            System.out.println("  Reproduksi   : " + h.getJenisReproduksi());
            System.out.println("  Habitat      : " + h.getHabitat());
            System.out.print("  Aksi Makan   : "); h.makan();
            System.out.print("  Aksi Bergerak: "); h.bergerak();
        }

        System.out.println("\n\n=================================================");
        System.out.println("--- DAFTAR SPESIES TUMBUHAN (PLANTAE) ---");
        for (Tumbuhan t : daftarTumbuhan) {
            System.out.println("\n[ " + t.getNama() + " (" + t.getNamaIlmiah() + ") ]");
            System.out.println("  Pertumbuhan  : " + t.getJenisPertumbuhan());
            System.out.println("  Kebutuhan Air: " + t.getKebutuhanAir());
            System.out.println("  Habitat      : " + t.getHabitat());
            System.out.print("  Fotosintesis : "); t.fotosintesis();
            System.out.print("  Serap Air    : "); t.menyerapAir();
        }

        System.out.println("\n\n=================================================");
        System.out.println("   DEMO PENERAPAN COLLECTION & EXCEPTION HANDLING");
        System.out.println("=================================================");
        System.out.println("Total spesimen terdaftar di katalog: " + suaka.getTotalSpesiesTerdaftar());

        System.out.println("\n>>> FITUR 1: HashMap<String, List<Integer>> Skor Vitalitas Spesimen <<<");
        suaka.tampilkanSemuaRataRata();
        suaka.tampilkanVitalitasTertinggi();

        System.out.println("\n>>> FITUR 2: Pencarian Spesimen & Custom Exception Handling <<<");
        String namaAda = "Komodo Dragon";
        System.out.println("\n[Skenario 1] Mencari spesimen yang ADA: \"" + namaAda + "\"");
        try {
            MahlukHidup mh = suaka.cariMahlukHidup(namaAda);
            System.out.println("Hasil: Ditemukan -> " + mh.getNama() + " (" + mh.getNamaIlmiah() + ")");
            System.out.println("       Habitat: " + mh.getHabitat());
        } catch (DataTidakDitemukanException e) {
            System.out.println("Exception Tertangkap: " + e.getMessage());
        }

        String namaTidakAda = "Kambing Gunung";
        System.out.println("\n[Skenario 2] Mencari spesimen yang TIDAK ADA: \"" + namaTidakAda + "\"");
        try {
            MahlukHidup mh = suaka.cariMahlukHidup(namaTidakAda);
            System.out.println("Hasil: Ditemukan -> " + mh.getNama());
        } catch (DataTidakDitemukanException e) {
            System.out.println("Exception Tertangkap: " + e.getMessage());
        }

        System.out.println("\n>>> FITUR 3: Antrian Medis Satwa (LinkedList FIFO) <<<");
        suaka.prosesAntrianMedis();

        System.out.println("\n>>> FITUR 4: HashMap Pengelompokan Habitat <<<");
        suaka.tampilkanZonaHabitat();

        tekanEnter();
    }

    // =========================================================================
    // HELPER TAMPILAN & INPUT
    // =========================================================================

    private void tampilkanBannerUtama() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                   ENSIKLOPEDIA DIGITAL MAKHLUK HIDUP                      ║");
        System.out.println("║                Eksplorasi Taksonomi, Biologi & Konservasi                 ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════════════════╝");
    }

    private void header(String judul) {
        System.out.println("\n=================================================================");
        System.out.println("  " + judul);
        System.out.println("=================================================================");
    }

    private void garisPemisah() {
        System.out.println("-----------------------------------------------------------------");
    }

    private void garisPemisahGanda() {
        System.out.println("=================================================================");
    }

    private int bacaPilihan(int min, int max) {
        while (true) {
            System.out.printf("Masukkan pilihan [%d-%d]: ", min, max);
            if (!scanner.hasNextLine()) {
                return 0; // Fallback jika input selesai / EOF
            }
            String input = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(input);
                if (val >= min && val <= max) {
                    return val;
                }
                System.out.printf("[!] Pilihan harus berada di antara rentang %d hingga %d.\n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("[!] Masukan harus berupa angka yang valid.");
            }
        }
    }

    private void tekanEnter() {
        System.out.print("\n[ Tekan Enter untuk melanjutkan... ]");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }
}
