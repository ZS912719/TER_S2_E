package com.pacman.generator.dao;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.springframework.stereotype.Repository;
import com.mongodb.client.model.Sorts;


@Repository
public class MazeDao {

    private final MongoCollection<Document> mazeCollection;

    public MazeDao(MongoClient mongoClient) {
        this.mazeCollection = mongoClient.getDatabase("pacman_maze").getCollection("maze");
    }

    public void saveMaze(String mazeJson) {
        try {
            Document doc = Document.parse(mazeJson);
            doc.append("createdAt", System.currentTimeMillis());
            mazeCollection.insertOne(doc);
        } catch (Exception e) {
            System.err.println("Failed to save maze to MongoDB: " + e.getMessage());
        }
    }

    public String getLatestMaze() {
        try {
            Document latestDoc = mazeCollection.find()
                    .sort(Sorts.descending("createdAt"))
                    .first();
            
            if (latestDoc != null) {
                latestDoc.remove("_id");
                return latestDoc.toJson();
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch latest maze: " + e.getMessage());
        }
        return "{}";
    }

    public String getMaze(long seed, int width, int height){
        try{
            Document query = new Document("seed", seed)
                    .append("size.width", width)
                    .append("size.height", height);

            Document doc = mazeCollection.find(query).first();
            if (doc != null) {
                doc.remove("_id");
                return doc.toJson();
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch maze: " + e.getMessage());
        }
        return "{}";
    }
}