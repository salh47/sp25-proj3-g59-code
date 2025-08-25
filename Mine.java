package core;

import tileengine.TETile;

import java.awt.*;
import java.util.Map;

public class Mine extends Obstacle {
    Map<Integer, Color> damageColors = Map.of(
            1, new Color(206, 115, 10),
            2, Color.RED,
            3, new Color(128, 0, 128)
    );

    /* scrapped idea, i am not a good artist
    Map<Integer, String> damageImages = Map.of(
            1, "images/orangebomb.png",
            2, "images/redbomb.png",
            3, "images/purplebomb.png"
    );*/

    public Mine(int x, int y, int damage) {
        super(x, y);

        this.damage = damage;
        tile = new TETile('¤', damageColors.get(damage), Color.BLACK, "a mine", 1);
        //tile = new TETile('¤', damageColors.get(damage), Color.BLACK, "a mine", damageImages.get(damage), 1);
        info = "a mine that deals " + damage + " damage";
    }
}
