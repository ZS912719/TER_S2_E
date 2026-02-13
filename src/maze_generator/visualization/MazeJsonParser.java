package maze_generator.visualization;

import com.google.gson.*;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

public class MazeJsonParser {

    public static MazeData parse(String path) throws Exception {
        JsonObject obj = JsonParser.parseReader(new FileReader(path)).getAsJsonObject();

        // --- size ---
        JsonObject size = obj.getAsJsonObject("size");
        if (size == null) {
            throw new IllegalArgumentException("Invalid JSON: missing object 'size'. Expected: {\"size\":{\"width\":..,\"height\":..}, \"edges\":[...] }");
        }

        JsonElement wEl = size.get("width");
        JsonElement hEl = size.get("height");
        if (wEl == null || hEl == null) {
            throw new IllegalArgumentException("Invalid JSON: 'size' must contain 'width' and 'height'.");
        }

        int width = wEl.getAsInt();
        int height = hEl.getAsInt();

        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Invalid JSON: width/height must be > 0. Got width=" + width + ", height=" + height);
        }

        // --- edges ---
        JsonArray arr = obj.getAsJsonArray("edges");
        if (arr == null) {
            throw new IllegalArgumentException("Invalid JSON: missing array 'edges'.");
        }

        int n = width * height;
        List<int[]> edges = new ArrayList<>(arr.size());

        for (JsonElement e : arr) {
            if (!e.isJsonArray()) {
                throw new IllegalArgumentException("Invalid JSON: each element of 'edges' must be an array [a,b].");
            }
            JsonArray pair = e.getAsJsonArray();
            if (pair.size() != 2) {
                throw new IllegalArgumentException("Invalid JSON: each edge must be [a,b] with 2 integers.");
            }

            int a = pair.get(0).getAsInt();
            int b = pair.get(1).getAsInt();

            if (a < 0 || b < 0 || a >= n || b >= n) {
                throw new IllegalArgumentException("Invalid JSON: edge out of bounds [" + a + "," + b + "], n=" + n);
            }

            edges.add(new int[]{a, b});
        }

        return new MazeData(width, height, edges);
    }
}
