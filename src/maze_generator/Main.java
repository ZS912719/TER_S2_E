package maze_generator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
@CrossOrigin(origins = "*") // Erlaubt deinem Frontend (JS/React/Unity), die API abzufragen
public class Main {

    public static void main(String[] args) {
        // Startet den eingebauten Tomcat-Webserver auf Port 8080
        SpringApplication.run(Main.class, args);
        System.out.println("🚀 Pac-Man Maze API ist online!");
        System.out.println("Teste es hier: http://localhost:8080/api/maze?width=29&height=31");
    }

    /**
     * Der API-Endpunkt.
     * Erwartet GET-Requests und liefert reines JSON zurück.
     */
    @GetMapping(value = "/api/maze", produces = MediaType.APPLICATION_JSON_VALUE)
    public String generateMaze(
            @RequestParam(defaultValue = "29") int width,
            @RequestParam(defaultValue = "31") int height) {

        // 1. Die gewünschte Endgröße in die Kruskal-Logikgröße umrechnen
        int logicWidth = (width - 1) / 2;
        int logicHeight = (height - 1) / 2;

        // 2. Generator anwerfen
        maze_generator generator = new maze_generator(logicWidth, logicHeight);

        // 3. Das fertige JSON direkt an den Client (Browser/Frontend) zurückgeben
        return generator.exportToJson();
    }
}