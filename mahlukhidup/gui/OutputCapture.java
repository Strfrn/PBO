package mahlukhidup.gui;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Utility untuk menangkap keluaran System.out dari method aksi void milik domain
 * agar dapat ditampilkan secara aman di antarmuka GUI tanpa merusak stream konsol.
 */
public final class OutputCapture {

    private OutputCapture() {
    }

    /**
     * Menjalankan aksi dan mengembalikan teks yang dicetak ke System.out selama eksekusi.
     */
    public static synchronized String tangkap(Runnable aksi) {
        if (aksi == null) {
            return "";
        }
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream captureStream = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(captureStream);
            aksi.run();
            captureStream.flush();
        } finally {
            // Pastikan System.out selalu dipulihkan meskipun aksi melempar exception
            System.setOut(originalOut);
        }
        return buffer.toString(StandardCharsets.UTF_8).trim();
    }
}
