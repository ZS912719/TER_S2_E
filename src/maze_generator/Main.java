package maze_generator;

public class Main {
    public static void main(String[] args) {
        int width = 7;
        int height = 8;
        maze_generator generator = new maze_generator(width, height);

 

        String jsonOutput = generator.exportToJson();
        System.out.println(jsonOutput);

    }
}