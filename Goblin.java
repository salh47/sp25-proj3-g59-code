package core;

import tileengine.Tileset;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static core.Main.World;
import static core.Main.player;

public class Goblin extends Enemy implements Agent {
    TilePathFinder pf;
    List<Tile> pathfindPath = List.of();
    int cooldown = 2;

    public Goblin(Tile tile) {
        super(tile);
        pf = new TilePathFinder(World.tileMap, World.goblinList,this);
    }

    public void findPath() {
        pf.findPath(tile, player.tile);
        pathfindPath.remove(0);
    }

    public void move() {
        if (health > 0) {
            path.add(tile);
            try {
                tile = pathfindPath.get(0);
            } catch (Exception e) {
            }

            checkDamage();

            if (tile == player.tile) {
                attackPlayer();
            }

            while (colliding()) {
                tile = path.removeLast();
            }
        }
    }

    public boolean colliding() {
        for (Goblin goblin : World.goblinList) {
            if (this.equals(goblin)) continue;
            if (goblin.tile.x == tile.x && goblin.tile.y == tile.x && goblin.health > 0) {
                return true;
            }
        }
        return false;
    }

    public void attackPlayer() {
        Audio.playSound("audio/attack.wav");
        player.health -= damage;
        player.tile = player.path.removeLast();
        player.checkGameOver();
    }

    public void checkDamage() {
        if (tile instanceof Mine mine) {
            health -= mine.damage;
            cooldown += mine.damage;
            Audio.playSound("audio/explosion.wav");
            tile = new Tile(tile.x, tile.y, Tileset.FLOOR);
            World.tileMap[tile.x][tile.y] = tile;
        }

        checkDeath();
    }

    public void checkDeath() {
        if (health <= 0) {
            World.goblinList.remove(this);
            pathfindPath = List.of();
            Coin coin = new Coin(tile.x, tile.y, 3);
            World.tileMap[tile.x][tile.y] = coin;
            if (player.getX() == tile.x && player.getY() == tile.y) {
                player.tile = coin;
            }
        }
    }

    @Override
    public void setPathFindPath(List<Tile> path) {
        pathfindPath = path;
    }

    @Override
    public List<Tile> getPathFindPath() {
        return pathfindPath;
    }

    @Override
    public int getStepCost(Tile t) {
        if (health <= 1) {
            if (t instanceof Mine mine) {
                return mine.damage * 2;
            }
        }
        return 1;
    }
}
