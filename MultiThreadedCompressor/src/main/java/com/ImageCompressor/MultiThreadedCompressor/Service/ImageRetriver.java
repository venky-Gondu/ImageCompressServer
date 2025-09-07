package com.ImageCompressor.MultiThreadedCompressor.Service;

import org.springframework.stereotype.Service;

import com.ImageCompressor.MultiThreadedCompressor.utility.imagestorage;


@Service
public class ImageRetriver {

    private imagestorage storage;

    public  ImageRetriver(imagestorage storage){
        this.storage=storage;

    }

    public byte[] retiver(String token){
            byte[] image=storage.getImage(token);
            if (image != null){
                storage.remove(token);

            }
        return image;

    }
    
}
