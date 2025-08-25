package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TETile;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static core.Main.RANDOM;

public class ShopTile extends Tile {
    List<String> upgrades = List.of("health_up", "attack_up", "enemy_cooldown_up");
    List<String> upgradeText = List.of("Increase health by 1", "Increase attack damage by 1", "Increase the base cooldown of enemies on this floor by 1");
    List<Integer> upgradeCost = List.of(5, 10, 3);

    List<ShopItem> items = new ArrayList<>();


    public ShopTile(int x, int y) {
        super(x, y);
        this.tile = new TETile('S', Color.MAGENTA, Color.DARK_GRAY, "shop", 3);
        this.info = "a mysterious shop";

        for (int i = 0; i < upgrades.size(); i++) {
            items.add(new ShopItem(upgrades.get(i), upgradeText.get(i), upgradeCost.get(i)));
        }
    }

    public void open(Player player) {
        StdDraw.clear(StdDraw.BLACK);
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.setFont(new Font("Arial", Font.BOLD, 30));
        StdDraw.text(40, 35, "=== SHOP ===");

        StdDraw.setFont(new Font("Arial", Font.PLAIN, 20));
        for (int i = 0 ; i < upgrades.size(); i++) {
            String line = String.format("%d) %-20s - %d coins", i + 1, upgradeText.get(i), upgradeCost.get(i));
            StdDraw.textLeft(10, 30 - i * 3, line);
        }
        StdDraw.textLeft(10, 10, "Q) Exit shop");
        StdDraw.textLeft(10, 7, "Coins: " + player.coins);
        StdDraw.textLeft(20, 7, "Health: " + player.health);
        StdDraw.textLeft(30, 7, "Attack Damage: " + player.damage);
        StdDraw.textLeft(45, 7, "CD Inc: " + player.cd_inc);
        StdDraw.show();
    }

    public static class ShopItem {
        String name;
        String description;
        int cost;
        int numBought = 0;

        public ShopItem(String name, String description, int cost) {
            this.name = name;
            this.description = description;
            this.cost = cost;
        }

        public void apply(Player p) {
            switch (name) {
                case "health_up" -> p.health += 1;
                case "attack_up" -> p.damage += 1;
                case "enemy_cooldown_up" -> p.cd_inc += 1;
            }
        }
    }
}
