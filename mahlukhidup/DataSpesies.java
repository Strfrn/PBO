package mahlukhidup;

import mahlukhidup.hewan.Amfibi;
import mahlukhidup.hewan.Aves;
import mahlukhidup.hewan.Hewan;
import mahlukhidup.hewan.Mamalia;
import mahlukhidup.hewan.Pisces;
import mahlukhidup.hewan.Reptilia;
import mahlukhidup.hewan.amfibi.Axolotl;
import mahlukhidup.hewan.amfibi.KatakPohon;
import mahlukhidup.hewan.amfibi.Salamander;
import mahlukhidup.hewan.aves.Elang;
import mahlukhidup.hewan.aves.Merpati;
import mahlukhidup.hewan.aves.Penguin;
import mahlukhidup.hewan.mamalia.Kelelawar;
import mahlukhidup.hewan.mamalia.Kucing;
import mahlukhidup.hewan.mamalia.LumbaLumba;
import mahlukhidup.hewan.pisces.IkanArwana;
import mahlukhidup.hewan.pisces.IkanHiu;
import mahlukhidup.hewan.pisces.IkanNemo;
import mahlukhidup.hewan.reptilia.BuayaMuara;
import mahlukhidup.hewan.reptilia.KobraKing;
import mahlukhidup.hewan.reptilia.Komodo;
import mahlukhidup.tumbuhan.Angiospermae;
import mahlukhidup.tumbuhan.Gymnospermae;
import mahlukhidup.tumbuhan.Lumut;
import mahlukhidup.tumbuhan.Paku;
import mahlukhidup.tumbuhan.Tumbuhan;
import mahlukhidup.tumbuhan.angiospermae.Mangga;
import mahlukhidup.tumbuhan.angiospermae.Mawar;
import mahlukhidup.tumbuhan.angiospermae.Padi;
import mahlukhidup.tumbuhan.gymnospermae.Damar;
import mahlukhidup.tumbuhan.gymnospermae.PakisHaji;
import mahlukhidup.tumbuhan.gymnospermae.Pinus;
import mahlukhidup.tumbuhan.lumut.LumutDaun;
import mahlukhidup.tumbuhan.lumut.LumutHati;
import mahlukhidup.tumbuhan.lumut.LumutTanduk;
import mahlukhidup.tumbuhan.paku.PakuSarangBurung;
import mahlukhidup.tumbuhan.paku.SemanggiAir;
import mahlukhidup.tumbuhan.paku.SupliranAir;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Factory data awal 27 spesies (15 Hewan & 12 Tumbuhan) serta helper klasifikasi
 * agar dapat digunakan ulang oleh layer GUI maupun pengujian tanpa duplikasi.
 */
public final class DataSpesies {

    private DataSpesies() {
    }

    /**
     * Membuat daftar 15 spesies hewan (Kingdom Animalia) sesuai dataset proyek.
     */
    public static List<Hewan> buatDaftarHewan() {
        return List.of(
                // Mamalia
                new Kucing("Kucing Persia"),
                new LumbaLumba("Lumba-lumba Hidung Botol"),
                new Kelelawar("Kalong Besar"),
                // Aves
                new Elang("Elang Emas"),
                new Penguin("Penguin Kaisar"),
                new Merpati("Merpati Pos"),
                // Reptilia
                new BuayaMuara("Buaya Muara"),
                new KobraKing("King Kobra"),
                new Komodo("Komodo Dragon"),
                // Amfibi
                new KatakPohon("Katak Pohon Hijau"),
                new Salamander("Salamander Api"),
                new Axolotl("Axolotl Merah Muda"),
                // Pisces
                new IkanHiu("Hiu Putih Besar"),
                new IkanNemo("Ikan Badut"),
                new IkanArwana("Arwana Super Red")
        );
    }

    /**
     * Membuat daftar 12 spesies tumbuhan (Kingdom Plantae) sesuai dataset proyek.
     */
    public static List<Tumbuhan> buatDaftarTumbuhan() {
        return List.of(
                // Angiospermae
                new Mawar("Mawar Merah"),
                new Padi("Padi Ciherang"),
                new Mangga("Mangga Harum Manis"),
                // Gymnospermae
                new Pinus("Pinus Sumatera"),
                new PakisHaji("Pakis Haji"),
                new Damar("Pohon Damar"),
                // Lumut
                new LumutDaun("Lumut Daun Segar"),
                new LumutHati("Lumut Hati Payung"),
                new LumutTanduk("Lumut Tanduk Hutan"),
                // Paku
                new PakuSarangBurung("Paku Sarang Burung"),
                new SupliranAir("Kiambang Salvinia"),
                new SemanggiAir("Semanggi Air Sawah")
        );
    }

    /**
     * Menggabungkan seluruh 15 hewan dan 12 tumbuhan menjadi daftar unmodifiable berisi 27 spesies.
     */
    public static List<MahlukHidup> buatSemuaSpesies() {
        List<MahlukHidup> semua = new ArrayList<>();
        semua.addAll(buatDaftarHewan());
        semua.addAll(buatDaftarTumbuhan());
        return Collections.unmodifiableList(semua);
    }

    /**
     * Membuat instance PusatKonservasi dan mendaftarkan seluruh spesimen dari daftar yang diberikan.
     */
    public static PusatKonservasi buatPusatKonservasiDefault(List<MahlukHidup> daftarSpesies) {
        PusatKonservasi pusat = new PusatKonservasi("Ensiklopedia Makhluk Hidup");
        if (daftarSpesies != null) {
            for (MahlukHidup mh : daftarSpesies) {
                pusat.daftarkan(mh);
            }
        }
        return pusat;
    }

    /**
     * Mengembalikan nama kingdom ("Hewan", "Tumbuhan", atau "Lainnya") dari sebuah spesimen.
     */
    public static String getKingdom(MahlukHidup mh) {
        if (mh instanceof Hewan) {
            return "Hewan";
        }
        if (mh instanceof Tumbuhan) {
            return "Tumbuhan";
        }
        return "Lainnya";
    }

    /**
     * Mengembalikan nama kelompok taksonomi tingkat kelas/divisi dari sebuah spesimen.
     */
    public static String getKelompok(MahlukHidup mh) {
        if (mh instanceof Mamalia) {
            return "Mamalia";
        }
        if (mh instanceof Aves) {
            return "Aves";
        }
        if (mh instanceof Reptilia) {
            return "Reptilia";
        }
        if (mh instanceof Amfibi) {
            return "Amfibi";
        }
        if (mh instanceof Pisces) {
            return "Pisces";
        }
        if (mh instanceof Angiospermae) {
            return "Angiospermae";
        }
        if (mh instanceof Gymnospermae) {
            return "Gymnospermae";
        }
        if (mh instanceof Lumut) {
            return "Lumut";
        }
        if (mh instanceof Paku) {
            return "Paku";
        }
        return (mh != null && mh.getClass().getSuperclass() != null)
                ? mh.getClass().getSuperclass().getSimpleName()
                : "Lainnya";
    }
}
