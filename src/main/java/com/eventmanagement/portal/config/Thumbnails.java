package com.eventmanagement.portal.config;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.*;
import java.io.*;

// Crops uploads to the card shape (16:10), resizes smoothly and sharpens lightly
public final class Thumbnails {
    public static byte[] enhance(byte[] bytes, String ext) throws IOException {
        BufferedImage src = ImageIO.read(new ByteArrayInputStream(bytes));
        if (src == null) return bytes; // e.g. WebP is kept as it is
        int w = Math.min(src.getWidth(), src.getHeight() * 8 / 5);
        int h = Math.min(src.getHeight(), w * 5 / 8);
        BufferedImage out = new BufferedImage(1200, 750, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(src, 0, 0, 1200, 750, (src.getWidth() - w) / 2, (src.getHeight() - h) / 2,
                (src.getWidth() + w) / 2, (src.getHeight() + h) / 2, java.awt.Color.WHITE, null);
        g.dispose();
        float[] sharpen = {0, -0.15f, 0, -0.15f, 1.6f, -0.15f, 0, -0.15f, 0};
        out = new ConvolveOp(new Kernel(3, 3, sharpen), ConvolveOp.EDGE_NO_OP, null).filter(out, null);
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        ImageIO.write(out, ext.equals(".png") ? "png" : "jpg", result);
        return result.toByteArray();
    }
}
