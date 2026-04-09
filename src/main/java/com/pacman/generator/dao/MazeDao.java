package com.pacman.generator.dao;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.springframework.stereotype.Repository;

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
}