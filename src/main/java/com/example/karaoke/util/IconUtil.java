package com.example.karaoke.util;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class IconUtil {

    public static ImageView load(String name, double size) {
        Image img = new Image(
                IconUtil.class.getResource("/icons/" + name).toExternalForm()
        );

        ImageView view = new ImageView(img);
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);

        return view;
    }
}
