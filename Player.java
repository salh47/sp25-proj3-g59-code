package core;
import tileengine.Tileset;

import java.util.*;
import java.util.function.ToIntFunction;

import static core.Input.*;
import static core.Main.*;

public class Player implements Agent {
    LinkedList<Tile> path = new LinkedList<>();
    Tile tile;
    int coins = 0;
    boolean moveCheck;
    int direction = 0;
    int health = 5;
    List<Tile> pathfindPath = List.of();
    int damage = 0;
    int cd_inc = 0;

    public Player() {
    }

    private boolean attemptMoveTo(Tile moveToTile) {
        if (moveToTile.tile != Tileset.WALL && moveToTile.tile != Tileset.NOTHING) {
            path.add(tile);
            tile = moveToTile;
            moveCheck = true;
            return true;
        }
        moveCheck = false;
        return false;
    }

    public void moveUp() {
        Tile moveToTile = World.tileMap[getX()][getY() + 1];
        if (attemptMoveTo(moveToTile)) {
            pathfindPath = List.of();
            lookUp();
            checkDamage();
        }
    }

    public void lookUp() {
        direction = 90;
    }

    public void moveDown() {
        Tile moveToTile = World.tileMap[getX()][getY() - 1];
        if (attemptMoveTo(moveToTile)) {
            pathfindPath = List.of();
            lookDown();
            checkDamage();
        }
    }

    public void lookDown() {
        direction = -90;
    }

    public void moveRight() {
        Tile moveToTile = World.tileMap[getX() + 1][getY()];
        if (attemptMoveTo(moveToTile)) {
            pathfindPath = List.of();
            lookRight();
            checkDamage();
        }
    }

    public void lookRight() {
        direction = 0;
    }

    public void moveLeft() {
        Tile moveToTile = World.tileMap[getX() - 1][getY()];
        if (attemptMoveTo(moveToTile)) {
            pathfindPath = List.of();
            lookLeft();
            checkDamage();
        }
    }

    public void lookLeft() {
        direction = 180;
    }

    public void checkGameOver() {
        if (health <= 0) {
            Audio.playSound("audio/game_over.wav");
            state = "mainMenu";
            enterState(state);
        }
    }

    public void checkDamage() {
        if (player.tile instanceof Mine mine) {
            player.health -= mine.damage;
            Audio.playSound("audio/explosion.wav");
            player.tile = new Tile(player.tile.x, player.tile.y, Tileset.FLOOR);
            World.tileMap[player.tile.x][player.tile.y] = player.tile;
        }

        List<Goblin> goblinList = List.copyOf(World.goblinList);
        for (Goblin goblin : goblinList) {
            if (player.tile == goblin.tile) {
                if (damage > 0) {
                    attackGoblin(goblin);
                    Audio.playSound("audio/attack.wav");
                    health -= goblin.damage;
                } else {
                    goblin.attackPlayer();
                    goblin.cooldown += 1;
                }
                checkGameOver();
            }
        }

        checkGameOver();
    }

    public void attackGoblin(Goblin goblin) {
        Audio.playSound("audio/attack.wav");
        goblin.health -= damage;
        goblin.checkDeath();
        if (goblin.health > 0) {
            goblin.tile = goblin.path.removeLast();
            goblin.cooldown += 2;
        }
    }

    public int getX() {
        return tile.x;
    }

    public int getY() {
        return tile.y;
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
        if (t instanceof Mine mine) {
            return mine.damage * 10;
        }
        return 1;
    }
}
