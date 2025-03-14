package pt.tecnico.sirs.A31.client;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import javax.annotation.PreDestroy;

@Component
public class MessageSequenceManager {
    private static final String CSV_FILE = "resources/message_sequences.csv";
    private final Map<String, Integer> sequenceMap = new ConcurrentHashMap<>();
    
    public MessageSequenceManager() {
        loadSequences();
    }
    
    private String createKey(String sender, String receiver) {
        return sender + "," + receiver;
    }
    
    public int getCurrentSequence(String sender, String receiver) {
        return sequenceMap.getOrDefault(createKey(sender, receiver), 0);
    }

    public void incSequence(String sender, String receiver) {
        String key = createKey(sender, receiver);
        int currentSequence = sequenceMap.getOrDefault(key, 0);
        sequenceMap.put(key, currentSequence + 1);
    }
    
    private void loadSequences() {
        try {
            if (!Files.exists(Paths.get(CSV_FILE))) {
                Files.createFile(Paths.get(CSV_FILE));
            }
            
            Files.lines(Paths.get(CSV_FILE)).forEach(line -> {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    String sender = parts[0];
                    String receiver = parts[1];
                    int sequence = Integer.parseInt(parts[2]);
                    sequenceMap.put(createKey(sender, receiver), sequence);
                }
            });
        } catch (IOException e) {
            throw new RuntimeException("Failed to load sequence numbers", e);
        }
    }
    
    @PreDestroy
    public void saveSequences() {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(CSV_FILE))) {
            for (Map.Entry<String, Integer> entry : sequenceMap.entrySet()) {
                String[] parts = entry.getKey().split(",");
                writer.write(String.format("%s,%s,%d%n", 
                    parts[0], parts[1], entry.getValue()));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save sequence numbers", e);
        }
    }
}