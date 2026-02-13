package maze_generator;

public class Main {
    public static void main(String[] args) {
        int width = 14;
        int height = 15;
        maze_generator generator = new maze_generator(width, height);

 
        generator.printMaze();

        String jsonOutput = generator.exportToJson();
        System.out.println(jsonOutput);

        String dotOutput = generator.exportToDot();
        //System.out.println(dotOutput);
    }
}