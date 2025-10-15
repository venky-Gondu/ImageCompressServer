package com.ImageCompressor.MultiThreadedCompressor.utility;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class imagestorage {
    private final ConcurrentHashMap<String, ImageRecord> storage = new ConcurrentHashMap<>();

    // Create a token with PROCESSING status (no data yet)
    public String saveProcessing() {
        String token = UUID.randomUUID().toString();
        storage.put(token, new ImageRecord(ImageRecord.Status.PROCESSING, null));
        return token;
    }

    // Update token when compression is done or failed
    public void update(String token, byte[] image, ImageRecord.Status status) {
        storage.put(token, new ImageRecord(status, image));
    }

    // Get record for status check or data retrieval
    public ImageRecord getRecord(String token) {
        return storage.get(token);
    }

    // Remove after download
    public void remove(String token) {
        storage.remove(token);
    }
}
