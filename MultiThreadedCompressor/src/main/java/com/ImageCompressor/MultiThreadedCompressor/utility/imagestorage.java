package com.ImageCompressor.MultiThreadedCompressor.utility;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class imagestorage {
    private ConcurrentHashMap<String,byte[]> storage=new ConcurrentHashMap<>();

    public String save(byte[] image){
        String token=UUID.randomUUID().toString();
        storage.put(token,image);

        return token;
    }

    public byte[] getImage(String token){
        if (!storage.containsKey(token))
        {
            return null;
        }
        return storage.get(token);
    }

    public void remove(String token){
        storage.remove(token);
    }
    
}
