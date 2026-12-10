package mahlukhidup.gui;

import mahlukhidup.MahlukHidup;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pemanggil & cache aset gambar spesies dan stiker emblem kategori.
 * Memuat dari classpath terlebih dahulu lalu fallback ke path filesystem proyek.
 */
public final class AssetLoader {

    private static final String RESOURCE_ROOT = "/mahlukhidup/gui/assets/";
    private static final String FILE_ROOT = "mahlukhidup/gui/assets/";

    private static final Map<String, BufferedImage> IMAGE_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, ImageIcon> EMBLEM_ICON_CACHE = new ConcurrentHashMap<>();

    private AssetLoader() {
    }

    /**
     * Mengambil gambar spesimen untuk class konkret MahlukHidup.
     */
    public static BufferedImage getSpeciesImage(MahlukHidup mh) {
        if (mh == null) {
            return null;
        }
        String key = mh.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        return loadImage("species/" + key + ".png");
    }

    /**
     * Mengambil ikon stiker emblem kategori berbentuk lingkaran dengan bingkai tipis emas antik.
     */
    public static ImageIcon getCategoryEmblemIcon(String kelompok, int size) {
        if (kelompok == null || kelompok.isBlank() || size <= 0) {
            return null;
        }
        String cleanKey = kelompok.toLowerCase(Locale.ROOT).trim();
        String cacheKey = cleanKey + "_" + size;
        return EMBLEM_ICON_CACHE.computeIfAbsent(cacheKey, k -> {
            BufferedImage raw = loadImage("emblems/" + cleanKey + ".png");
            if (raw == null) {
                return null;
            }
            BufferedImage circular = renderCircularSticker(raw, size);
            return new ImageIcon(circular);
        });
    }

    private static BufferedImage loadImage(String relativePath) {
        return IMAGE_CACHE.computeIfAbsent(relativePath, path -> {
            try (InputStream is = AssetLoader.class.getResourceAsStream(RESOURCE_ROOT + path)) {
                if (is != null) {
                    BufferedImage img = ImageIO.read(is);
                    if (img != null) {
                        return img;
                    }
                }
            } catch (IOException ignored) {
                // Lanjutkan ke fallback filesystem
            }

            File file = new File(FILE_ROOT + path);
            if (!file.isFile()) {
                file = new File("../" + FILE_ROOT + path);
            }
            if (file.isFile()) {
                try {
                    return ImageIO.read(file);
                } catch (IOException ignored) {
                    return null;
                }
            }
            return null;
        });
    }

    private static BufferedImage renderCircularSticker(BufferedImage src, int size) {
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        float inset = 1.0f;
        float diameter = size - 2.0f * inset;
        Ellipse2D.Float circle = new Ellipse2D.Float(inset, inset, diameter, diameter);

        g2.setClip(circle);
        g2.drawImage(src, Math.round(inset), Math.round(inset), Math.round(diameter), Math.round(diameter), null);
        g2.setClip(null);

        g2.setStroke(new BasicStroke(1.2f));
        g2.setColor(BookTheme.GOLD_FOIL);
        g2.draw(circle);

        g2.dispose();
        return out;
    }
}
