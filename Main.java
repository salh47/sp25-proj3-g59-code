package core;

import static core.Input.*;

import tileengine.TERenderer;
import java.util.Random;

public class Main {
    public static final int WORLD_WIDTH = 90;
    public static final int WORLD_HEIGHT = 40;
    public static final int TE_WIDTH = 90;
    public static final int TE_HEIGHT = 40;
    public static Long SEED;
    public static Random RANDOM;
    public static TERenderer ter;
    public static int terW, terH;
    public static Player player = new Player();
    public static final String saveFile = "save.txt";
    public static final String version = "1.0";
    public static World World;

    public static void main(String[] args) {
        enterState(state);
        checkInput();
    }

    /*public static void run() {
        try {
            checkInput();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            run();
        }
    }*/
}
