package core;
import static core.Draw.*;
import static core.Main.*;

import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Out;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.Tileset;

import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;

// Handles all the input within the program
public class Input {
    public static StringBuilder keyPresses = new StringBuilder();
    static char c; // last character pressed is retained
    static String state = "mainMenu";

    // A map of where state switches can occur in the program and what key is needed to do so
    private static final Map<String, Map<Character, String>> stateSwitches = Map.of(
            "mainMenu", Map.of(
                    'n', "seedInput",
                    'l', "loadGame",
                    'q', "quit"
            ),
            "seedInput", Map.of(
                    's', "game",
                    '\u001B', "mainMenu"
            )
    );
    public static String seedInput = "";
    public static boolean LOS = true;
    public static int level = 0;
    public static Draw Draw;
    public static boolean cone = true; // whether in forward (cone) or radial vision
    public static boolean showPathFinds = false;
    public static boolean inShop = false;

    public static void checkInput() {
        while (true) {
            while (StdDraw.hasNextKeyTyped()) {
                char nextC = Character.toLowerCase(StdDraw.nextKeyTyped());

                if (stateSwitches.get(state) != null && stateSwitches.get(state).get(nextC) != null) {
                    keyPresses.append(nextC);
                    state = stateSwitches.get(state).get(nextC);
                    enterState(state);
                } else {
                    handleInput(nextC);
                }
                c = nextC;
            }

            if (StdDraw.isMousePressed() && World != null) {
                int x = (int) StdDraw.mouseX();
                int y = (int) StdDraw.mouseY();
                if (x > 0 && x < World.tileMap.length && y > 0 && y < World.tileMap[0].length) {
                    Tile target = World.tileMap[x][y];
                    if (target.visible) {
                        World.pf.findPath(player.tile, target, player);
                    }
                }
            }

            renderState();
        }
    }

    public static void enterState(String newState) {
        switch (newState) {
            case "mainMenu":
                if (terW != 40 || terH != 40) {
                    ter = new TERenderer();
                    ter.initialize(40, 40);
                    terW = 40;
                    terH = 40;
                    Audio.stopBackground();
                    Audio.playAmbiance();
                }
                drawMainMenu();
                player = new Player();
                SEED = null;
                RANDOM = null;
                keyPresses = new StringBuilder();
                LOS = true;
                cone = true;
                level = 0;
                break;

            case "seedInput":
                drawSeedInput();
                break;

            case "loadGame":
                loadGameLogic();
                break;

            case "game":
                if (SEED == null) {
                    if (!seedInput.isEmpty()) {
                        SEED = Long.parseLong(seedInput);
                        RANDOM = new Random(SEED);
                        keyPresses.deleteCharAt(keyPresses.length() - 1);
                        keyPresses.append(seedInput).append("s");
                        initializeFloor();
                    } else {
                        seedInput = String.valueOf(new Random().nextLong());
                        keyPresses.deleteCharAt(keyPresses.length() - 1);
                        state = "seedInput";
                        break;
                    }
                }
                break;
            case "quit":
                System.exit(0);
                break;
        }
    }

    public static void handleInput(char c) {
        switch (state) {
            case "seedInput":
                if (longParsable(c) && longParsable(seedInput + c)) {
                    seedInput += c;
                } else if (c == '\b' && !seedInput.isEmpty()) {
                    seedInput = seedInput.substring(0, seedInput.length() - 1);
                }
                drawSeedInput();
                break;

            case "game":
                String move = simulateGame(c);
                if (!move.equals("not valid")) {
                    keyPresses.append(c);
                }
                break;
        }
    }

    public static void renderState() {
        switch (state) {
            case "mainMenu":
                break;

            case "seedInput":
                drawSeedInput();
                break;

            case "game":
                if (inShop) {
                    ShopTile shop = (ShopTile) player.tile;
                    shop.open(player);
                } else {
                    double x = StdDraw.mouseX();
                    double y = StdDraw.mouseY();
                    StdDraw.setFont(new Font("Monaco", Font.BOLD, 14));
                    StdDraw.setPenColor(Color.WHITE);
                    StdDraw.text(30, 39, "Coins: " + player.coins);
                    if (!yOutOfBounds(y) && !xOutOfBounds(x)) {
                        Tile tile = World.tileMap[(int) x][(int) y];
                        String HUDtext = getInfoOfTile(tile);
                        StdDraw.textLeft(1, 39, HUDtext);
                    }
                    if (player.tile.tile == Tileset.UNLOCKED_DOOR || player.tile instanceof Coin || player.tile instanceof ShopTile) {
                        StdDraw.text(40, 39, "[E] to interact");
                    }
                    StdDraw.text(60, 39, "Level: " + level);
                    StdDraw.text(80, 39, "Health: " + player.health);
                    StdDraw.show();

                    updateVisible();
                    Draw.drawWorld();

                    StdDraw.clear(Color.BLACK);
                    ter.drawTiles(World.world);

                    if (showPathFinds) {
                        Draw.drawPathFindPaths();
                    }
                }
        }
    }

    private static <T> boolean longParsable(T s) {
        try {
            Long.parseLong(String.valueOf(s));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static String getInfoOfTile(Tile tile) {
        if (!tile.visible) {
            return "???";
        }

        for (Goblin goblin : World.goblinList) {
            if (goblin.tile == tile) {
                return "a goblin. hp: " + goblin.health + " | cd: " + goblin.cooldown;
            }
        }

        if (tile.info != null) {
            return tile.info;
        } else if (tile == player.tile) {
            return "you";
        } else if (tile.tile == Tileset.LOCKED_DOOR) {
            return "where you came from";
        }

        return tile.tile.description();
    }

    private static boolean yOutOfBounds(double y) {
        return y < 0 || y > World.tileMap[0].length - 1;
    }

    private static boolean xOutOfBounds(double x) {
        return x < 0 || x > World.tileMap.length - 1;
    }

    public static void initializeFloor() {
        level++;
        player.cd_inc = 0;

        if (level % 3 == 0) {
            player.health += 3;
        }

        if (level == 1) {
            Audio.stopBackground();
            Audio.playGameAmbiance();
            ter = new TERenderer();
            ter.initialize(TE_WIDTH, TE_HEIGHT);
            terW = TE_WIDTH;
            terH = TE_HEIGHT;
        }
        World = new World();
        World.makeWorld();
        Draw = new Draw(World);
        Draw.agents.add(player);
        Draw.agents.addAll(World.goblinList);
        ter.drawTiles(World.world);
        Room room = World.roomList.get(RANDOM.nextInt(0, World.roomList.size()));
        Tile centerTile = room.getFloorTile(new Tile(room.center.x, room.center.y, Tileset.LOCKED_DOOR));
        centerTile.tile = Tileset.LOCKED_DOOR;
        World.tileMap[centerTile.x][centerTile.y] = centerTile;
        player.tile = centerTile;
    }

    public static void loadGameLogic() {
        File file = new File(saveFile);
        if (file.exists()) {
            state = "game";
            In in = new In(file);
            keyPresses.append(in.readLine());
            String inGamePresses = keyPresses.substring(keyPresses.indexOf("s") + 1);
            SEED = Long.parseLong(in.readLine());
            //String[] playerCoords = in.readLine().split(", ");
            RANDOM = new Random(SEED);
            initializeFloor();
            simulateGame(inGamePresses);
            //player = new Player(new Tile(Integer.parseInt(playerCoords[0]), Integer.parseInt(playerCoords[1])));
        } else {
            state = "mainMenu";
        }
    }

    public static void simulateGame(String keys) {
        for (int i = 0; i < keys.length(); i++) {
            simulateGame(keys.charAt(i));
            updateVisible();
        }
    }

    public static String simulateGame(char charKey) {
        String move = "not valid";
        if (inShop) {
            if (charKey == 'q') {
                inShop = false;
                move = "closed shop";
            }
            ShopTile shop = (ShopTile) player.tile;

            int id = charKey - '1';
            List<ShopTile.ShopItem> items = shop.items;
            if (0 <= id && id < items.size()) {
                ShopTile.ShopItem item = items.get(id);
                if (player.coins >= item.cost) {
                    // play powerup audio
                    player.coins -= item.cost;
                    item.apply(player);
                    move = "bought item";
                } else {
                    Audio.playSound("audio/error.wav");
                    move = "failed to buy item";
                }
            }

        } else {
            switch (charKey) {
                case 'w':
                    if (player.direction == 90 || !cone || !LOS) {
                        player.moveUp();
                        if (player.moveCheck) {
                            move = "movement";
                        }
                    } else {
                        player.lookUp();
                        move = "cosmetic";
                    }
                    break;
                case 's':
                    if (player.direction == -90 || !cone || !LOS) {
                        player.moveDown();
                        if (player.moveCheck) {
                            move = "movement";
                        }
                    } else {
                        player.lookDown();
                        move = "cosmetic";
                    }
                    break;
                case 'a':
                    if (player.direction == 180 || !cone || !LOS) {
                        player.moveLeft();
                        if (player.moveCheck) {
                            move = "movement";
                        }
                    } else {
                        player.lookLeft();
                        move = "cosmetic";
                    }
                    break;
                case 'd':
                    if (player.direction == 0 || !cone || !LOS) {
                        player.moveRight();
                        if (player.moveCheck) {
                            move = "movement";
                        }
                    } else {
                        player.lookRight();
                        move = "cosmetic";
                    }
                    break;
                case 'q':
                    if (c == ':') {
                        Out out = new Out(saveFile);
                        out.println(keyPresses);
                        out.println(SEED);
                        out.println(player.tile.x + ", " + player.tile.y);
                        out.close();
                        state = "quit";
                        enterState(state);
                    }
                    break;
                case 'l':
                    LOS = !LOS;
                    move = "cosmetic";
                    break;
                case 'e':
                    if (player.tile instanceof Portal portal) {
                        if (player.coins >= portal.cost) {
                            player.coins -= portal.cost;
                            Audio.playSound("audio/victory.wav");
                            initializeFloor();
                            move = "interaction";
                        } else {
                            Audio.playSound("audio/error.wav");
                            move = "failed to portal";
                        }
                    } else if (player.tile instanceof Coin coin) {
                        Audio.playSound("audio/coin_collected.wav");
                        //noLongerSeen.add(coin);
                        player.coins += coin.value;
                        player.tile = new Tile(player.tile.x, player.tile.y, Tileset.FLOOR);
                        World.tileMap[player.tile.x][player.tile.y] = player.tile;
                        move = "interaction";
                    } else if (player.tile instanceof ShopTile) {
                        inShop = true;
                        move = "opened shop";
                    }
                    break;
                case 'p':
                    cone = !cone;
                    move = "cosmetic";
                    break;
                case 'i':
                    showPathFinds = !showPathFinds;
                    move = "cosmetic";
                    break;
            }

            if (move.equals("movement") || move.equals("interaction") && player.health > 0) {
                List<Goblin> goblinList = List.copyOf(World.goblinList);
                for (Goblin goblin : goblinList) {
                    if (state.equals("game")) {
                        goblin.cooldown -= 1;
                        if (goblin.cooldown <= 0) {
                            goblin.cooldown += 2 + player.cd_inc;
                            goblin.findPath();
                            goblin.move();
                        }
                    } else if (state.equals("mainMenu")) {
                        break;
                    }
                }
            }
        }

        return move;
    }

    // Potential method for having multiple save slots
    public static void saveGame() {

    }

    public static void updateVisible() {
        Draw.resetVisibility();
        if (cone) {
            Draw.updateVisibility(player.tile, 1);
            Draw.updateVisibility(player.tile, 7, player.direction - 40, player.direction + 40);
        } else {
            Draw.updateVisibility(player.tile, 3);
        }

        /*for (Tile t : specialSeenTiles) {
            if (!noLongerSeen.contains(t)) {
                Draw.updateVisibility(t, 1);
            }
        }*/
    }
}
