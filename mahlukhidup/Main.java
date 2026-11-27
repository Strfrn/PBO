package mahlukhidup;

/**
 * Runner Utama untuk Aplikasi Ensiklopedia Makhluk Hidup Berbasis Terminal.
 */
public class Main {
    public static void main(String[] args) {
        EnsiklopediaApp app = new EnsiklopediaApp();

        // Dukungan argumen CLI: jika dijalankan dengan flag --demo, jalankan demo otomatis
        if (args.length > 0 && args[0].equalsIgnoreCase("--demo")) {
            app.jalankanDemoOtomatis();
            return;
        }

        // Jalankan aplikasi ensiklopedia interaktif terminal
        app.jalankan();
    }
}
