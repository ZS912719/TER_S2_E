package maze_generator.visualization;

import java.util.List;

public class MazeData {
    public int width;
    public int height;
    public List<int[]> edges;

    public MazeData(int width, int height, List<int[]> edges) {
        this.width = width;
        this.height = height;
        this.edges = edges;
    }
}
