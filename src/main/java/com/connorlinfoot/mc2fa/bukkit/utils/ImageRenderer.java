package com.connorlinfoot.mc2fa.bukkit.utils;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.lang.ref.SoftReference;

public class ImageRenderer extends MapRenderer {
    private SoftReference<BufferedImage> cacheImage;
    private boolean hasRendered = false;

    public ImageRenderer(String otpAuthUrl) throws IOException {
        this.cacheImage = new SoftReference<>(this.getImage(otpAuthUrl));
    }

    @SuppressWarnings("deprecation")
    @Override
    public void render(MapView view, MapCanvas canvas, Player player) {
        if (this.hasRendered) {
            return;
        }

        if (this.cacheImage.get() != null) {
            canvas.drawImage(0, 0, this.cacheImage.get());
            this.hasRendered = true;
        } else {
            player.sendMessage(ChatColor.RED + "Attempted to render the image, but the cached image was null!");
            this.hasRendered = true;
        }
    }

    private BufferedImage getImage(String otpAuthUrl) throws IOException {
        boolean useCache = ImageIO.getUseCache();
        ImageIO.setUseCache(false);
        BufferedImage image = QRCodeGenerator.createImage(otpAuthUrl, 128);
        ImageIO.setUseCache(useCache);
        return image;
    }

}
