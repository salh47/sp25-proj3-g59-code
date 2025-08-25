package core;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.TETile;
import tileengine.Tileset;

import static core.Input.*;
import static core.Main.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class Draw {
    TETile[][] world;
    Tile[][] tileMap;
    //static Set<Tile> specialSeenTiles;
    //static Set<Tile> noLongerSeen;
    List<Agent> agents;

    public Draw(World World) {
        world = World.world;
        tileMap = World.tileMap;
        //specialSeenTiles = new HashSet<>();
        //noLongerSeen = new HashSet<>();
        agents = new ArrayList<>();
    }

    public static void drawMainMenu() {
        StdDraw.clear(StdDraw.BLACK);
        Font header = new Font("Arial", Font.BOLD, 60);
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.setFont(header);
        StdDraw.text(20, 35, "CS61B: BYOW");

        Font options = new Font("Arial", Font.PLAIN, 40);
        StdDraw.setFont(options);
        StdDraw.text(20, 25, "(N) New Game");
        StdDraw.text(20, 20, "(L) Load Game");
        StdDraw.text(20, 15, "(Q) Quit Game");

        StdDraw.show();

    }

    public static void drawSeedInput() {
        StdDraw.clear(StdDraw.BLACK);
        Font header = new Font("Arial", Font.BOLD, 60);
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.setFont(header);
        StdDraw.text(20, 35, "CS61B: BYOW");

        Font enterSeedFont = new Font("Arial", Font.PLAIN, 40);
        StdDraw.setFont(enterSeedFont);
        StdDraw.text(20, 25, "Enter seed followed by S");

        if (seedInput != null) {
            drawSeed();
        }

        StdDraw.show();
    }
    private static void drawSeed() {
        Font seedFont = new Font("Arial", Font.BOLD, 35);
        StdDraw.setFont(seedFont);
        StdDraw.setPenColor(Color.YELLOW);
        StdDraw.text(20, 15, String.valueOf(seedInput));
    }

    public void resetVisibility() {
        for (int x = 0; x < tileMap.length; x++) {
            for (int y = 0; y < tileMap[0].length; y++) {
                tileMap[x][y].visible = !LOS;
            }
        }
    }

    public void updateVisibility(Tile tile, int radius) {
        int X = tile.x;
        int Y = tile.y;

        castRayAbout(X, Y, radius, 0, 360);
    }

    public void updateVisibility(Tile tile, int radius, int beginAngle, int endAngle) {
        int X = tile.x;
        int Y = tile.y;

        castRayAbout(X, Y, radius, beginAngle, endAngle);
    }

    public void castRayAbout(int X, int Y, int dist, int beginAngle, int endAngle) {
        for (int i = beginAngle; i <= endAngle; i++) {
            double angle = Math.toRadians(i);
            castRay(X, Y, angle, dist);
        }
    }

    private void castRay(int startX, int startY, double angle, int distance) {

        double xInc = Math.cos(angle);
        double yInc = Math.sin(angle);

        double x = startX + 0.5;
        double y = startY + 0.5;

        for (int i = 0; i <= distance; i++) {
            int tileX = (int) x;
            int tileY = (int) y;

            if (tileX < 0 || tileY < 0 || tileX >= tileMap.length || tileY >= tileMap[0].length) {
                break;
            }

            tileMap[tileX][tileY].show();

            if (tileMap[tileX][tileY].tile == Tileset.WALL || tileMap[tileX][tileY].tile == Tileset.NOTHING) {
                break;
            }

            x += xInc;
            y += yInc;
        }
    }

    public void drawWorld() {
        for (int x = 0; x < tileMap.length; x++) {
            for (int y = 0; y < tileMap[0].length; y++) {
                if (tileMap[x][y].visible) {
                    world[x][y] = tileMap[x][y].tile;
                } else {
                    world[x][y] = Tileset.NOTHING;
                }
            }
        }
        world[player.getX()][player.getY()] = Tileset.AVATAR;
        for (Goblin goblin : World.goblinList) {
            if (tileMap[goblin.tile.x][goblin.tile.y].visible) {
                world[goblin.tile.x][goblin.tile.y] = new TETile('g', new Color(0, 140, 0), Color.BLACK, "a goblin", "images/goblin.png", 1);
            }
        }
    }

    public void drawPathFindPaths() {
        StdDraw.setPenColor(new Color(255, 255, 0, 64)); // yellow, 25% alpha
        for (Agent agent : agents) {
            for (Tile t : agent.getPathFindPath()) {
                if (t.visible) {
                    StdDraw.filledSquare(t.x + 0.5, t.y + 0.5, 0.5);
                } else {
                    break;
                }
            }
        }
    }
}
