package core;


import java.util.Map;

// refactor attempt where this class fully handles state switches and stuff
public class State {
    private String state = "mainMenu";

    private final Map<String, Map<Character, String>> stateSwitches = Map.of(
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

    public String getState() {
        return state;
    }

    public void switchState(char c) {
        Map<Character, String> map = stateSwitches.get(state);
        if (map != null && map.get(c) != null) {
            state = map.get(c);
        }
    }
}
