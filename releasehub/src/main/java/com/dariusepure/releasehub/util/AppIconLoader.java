package com.dariusepure.releasehub.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.File;

public class AppIconLoader {

    public static Image loadAppIcon(File projectRoot) {
        if (projectRoot != null) {
            File iconFile = new File(projectRoot, "app/src/main/ic_launcher-playstore.png");
            if (iconFile.exists()) {
                try {
                    return ImageIO.read(iconFile);
                } catch (Exception ignored) {}
            }
        }
        try {
            var url = AppIconLoader.class.getResource("/ic_launcher.png");
            if (url != null) {
                return ImageIO.read(url);
            }
        } catch (Exception ignored) {}
        return null;
    }
}
