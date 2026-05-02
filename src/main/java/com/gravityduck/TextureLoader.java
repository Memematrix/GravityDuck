package com.gravityduck;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class TextureLoader {

    private static GraphicsConfiguration gc;

    private static BufferedImage createCompatibleImage(int w, int h) {
        if (gc == null) {
            gc = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
        }
        return gc.createCompatibleImage(w, h, Transparency.TRANSLUCENT);
    }

    public static BufferedImage loadImage(String path) {
        try {
            BufferedImage img = ImageIO.read(new File(path));
            BufferedImage compatible = createCompatibleImage(img.getWidth(), img.getHeight());
            Graphics2D g2d = compatible.createGraphics();
            g2d.drawImage(img, 0, 0, null);
            g2d.dispose();
            return compatible;
        } catch (IOException e) {
            System.err.println("Failed to load image: " + path);
            e.printStackTrace();
            return null;
        }
    }

    public static BufferedImage cropImage(BufferedImage source, int x, int y, int w, int h) {
        if (source == null) return null;
        BufferedImage cropped = createCompatibleImage(w, h);
        Graphics2D g2d = cropped.createGraphics();
        g2d.drawImage(source.getSubimage(x, y, w, h), 0, 0, null);
        g2d.dispose();
        return cropped;
    }

    public static BufferedImage flipHorizontal(BufferedImage source) {
        if (source == null) return null;
        int w = source.getWidth();
        int h = source.getHeight();
        BufferedImage flipped = createCompatibleImage(w, h);
        Graphics2D g2d = flipped.createGraphics();
        g2d.drawImage(source, 0, 0, w, h, w, 0, 0, h, null);
        g2d.dispose();
        return flipped;
    }

    public static BufferedImage flipVertical(BufferedImage source) {
        if (source == null) return null;
        int w = source.getWidth();
        int h = source.getHeight();
        BufferedImage flipped = createCompatibleImage(w, h);
        Graphics2D g2d = flipped.createGraphics();
        g2d.drawImage(source, 0, 0, w, h, 0, h, w, 0, null);
        g2d.dispose();
        return flipped;
    }

    public static BufferedImage rotateLeft(BufferedImage source) {
        if (source == null) return null;
        int w = source.getWidth();
        int h = source.getHeight();
        BufferedImage rotated = createCompatibleImage(h, w);
        Graphics2D g2d = rotated.createGraphics();
        g2d.translate((h - w) / 2, (w - h) / 2);
        g2d.rotate(-Math.PI / 2, w / 2.0, h / 2.0);
        g2d.drawRenderedImage(source, null);
        g2d.dispose();
        return rotated;
    }

    public static BufferedImage rotateRight(BufferedImage source) {
        if (source == null) return null;
        int w = source.getWidth();
        int h = source.getHeight();
        BufferedImage rotated = createCompatibleImage(h, w);
        Graphics2D g2d = rotated.createGraphics();
        g2d.translate((h - w) / 2, (w - h) / 2);
        g2d.rotate(Math.PI / 2, w / 2.0, h / 2.0);
        g2d.drawRenderedImage(source, null);
        g2d.dispose();
        return rotated;
    }

    public static BufferedImage rotate180(BufferedImage source) {
        if (source == null) return null;
        int w = source.getWidth();
        int h = source.getHeight();
        BufferedImage rotated = createCompatibleImage(w, h);
        Graphics2D g2d = rotated.createGraphics();
        g2d.rotate(Math.PI, w / 2.0, h / 2.0);
        g2d.drawRenderedImage(source, null);
        g2d.dispose();
        return rotated;
    }
}
