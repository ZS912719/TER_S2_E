package maze_generator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.HashSet;

public class maze_generator {
    private int width;
    private int height;
    private unionFind ufind;
    /*private ArrayList<Mur> walls;
    private int[] grid;

    private static final int MUR_N = 1;
    private static final int MUR_S = 2;
    private static final int MUR_W = 4;
    private static final int MUR_E = 8;

    record Mur(int c1, int c2) {}
*/
    public record Edge(int u, int v){
        @Override
        public boolean equals (Object o) {
            if (this == o) return true;
            if(!(o instanceof Edge edge)) return false;
            return (u == edge.u && v == edge.v) || (u == edge.v && v == edge.u);
        }
        @Override
        public int hashCode() {
            return u+v;
        }
    }

    private final Set<Edge> graphEdges;
    private final List<Edge> allPossibleEdges;

    public maze_generator(int width, int height) {
        this.width = width;
        this.height = height;
        this.ufind = new unionFind(width * height);
        this.graphEdges = new java.util.HashSet<>();
        this.allPossibleEdges = new ArrayList<>();

        prepareGhostHouse();

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width / 2; c++) {
                int current = r * width + c;
                if (c < (width / 2 - 1)) {
                    allPossibleEdges.add(new Edge(current, current + 1));
                }
                if (r < height - 1) {
                    allPossibleEdges.add(new Edge(current, current + width));
                }
            }
        }
        create_maze();
        applyHorizontalSymmetry();
        connectSymmetryAxis();
        ufind.union(width * (height/2), width * (height/2) + 1);
    }

    private void addEdge(int u, int v){
        graphEdges.add(new Edge(u,v));
        ufind.union(u,v);
    }

    public void create_maze() {
        Collections.shuffle(allPossibleEdges);

        for (Edge edge : allPossibleEdges) {
            if (isProtectedZone(edge.u) || isProtectedZone(edge.v)) continue;
            if (ufind.union(edge.u, edge.v)) {
                addEdge(edge.u, edge.v);
            }
        }

        fillDeadEnds();
        
    }

    private void fillDeadEnds(){
        boolean changed=true;
        while (changed) {
            changed = false;
            for (int i = 0; i < width * height; i++) {
                if (isProtectedZone(i)) continue;
                
                long degree = getDegree(i);
                if (degree == 1) { 
                    addRandomNeighborConnection(i);
                    changed = true;
                }
            }
        }
    }

    private long getDegree(int node) {
        return graphEdges.stream().filter(e -> e.u == node || e.v == node).count();
    }

    private void addRandomNeighborConnection(int node) {
        int r = node / width;
        int c = node % width;

        if (r > 0 && !graphEdges.contains(new Edge(node, node - width))) {
            addEdge(node, node - width);
        } else if (c < width - 1 && !graphEdges.contains(new Edge(node, node + 1))) {
            addEdge(node, node + 1);
        }
    }

    private void prepareGhostHouse() {
        int midY = height / 2;
        int midX = width / 2;

        for (int r = midY - 2; r <= midY; r++) {
            for (int c = midX - 2; c <= midX; c++) {
                int current = r * width + c;
                
            
                if (c < midX) {
                    addEdge(current, current+1);
                }
                if (r < midY) {
                    addEdge(current, current+width);
                }
            }
        }

        for (int c = midX-4; c >=0; c--) {
            addEdge((midY-1) * width + c, (midY-1) * width + c + 1);
        }



    }

    private void applyHorizontalSymmetry() {
        Set<Edge> mirroredEdges = new HashSet<>();
        for (Edge edge : graphEdges) {
            int uMirror = getMirrorIndex(edge.u);
            int vMirror = getMirrorIndex(edge.v);
            mirroredEdges.add(new Edge(uMirror, vMirror));
        }
        graphEdges.addAll(mirroredEdges);
    }

    private int getMirrorIndex(int index) {
        int r = index / width;
        int c = index % width;
        return r * width + (width - 1 - c);
    }

    private void connectSymmetryAxis(){
        int midX = width/2-1;
        List<Integer> rows = new ArrayList<>();
        for (int r = 0; r < height; r++) rows.add(r);
        Collections.shuffle(rows);

        for (int i = 0; i < height/2; i++) {
            int r = rows.get(i);
            addEdge(r*width + midX, r*width + midX + 1);
        }
    }

    public String exportToJson() {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"size\": {\"width\": ").append(width).append(", \"height\": ").append(height).append("},\n");
        json.append("  \"edges\": [\n");

        String edgeData = graphEdges.stream()
            .map(e -> "    [" + e.u + ", " + e.v + "]")
            .collect(Collectors.joining(",\n"));

        json.append(edgeData);
        json.append("\n  ]\n");
        json.append("}");
        return json.toString();
    }

    private boolean isProtectedZone(int index) {
        int r = index / width;
        int c = index % width;
        int midY = height / 2;
        int midX = width / 2;

        if (r == midY && c < 3) return true;

        if (r >= midY - 2 && r <= midY + 2 && c >= midX - 4 && c <= midX) return true;

        return false;
    }

}