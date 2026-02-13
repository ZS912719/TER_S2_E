package maze_generator.visualization;

import com.google.gson.*;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class MazeJsonParser {

    public static MazeData parse(String path) throws Exception {
        JsonObject obj = JsonParser.parseReader(new FileReader(path)).getAsJsonObject();

        int width = obj.get("width").getAsInt();
        int height = obj.get("height").getAsInt();

        JsonArray arr = obj.getAsJsonArray("edges");
        List<int[]> edges = new ArrayList<>();

        for (JsonElement e : arr) {
            JsonArray pair = e.getAsJsonArray();
            edges.add(new int[]{
                    pair.get(0).getAsInt(),
                    pair.get(1).getAsInt()
            });
        }

        return new MazeData(width, height, edges);
    }
}
