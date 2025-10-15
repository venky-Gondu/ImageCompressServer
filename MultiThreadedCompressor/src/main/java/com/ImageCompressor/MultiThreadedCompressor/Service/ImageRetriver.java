package com.ImageCompressor.MultiThreadedCompressor.Service;

import org.springframework.stereotype.Service;

import com.ImageCompressor.MultiThreadedCompressor.Service.RetrievalResult.Status;
import com.ImageCompressor.MultiThreadedCompressor.utility.ImageRecord;
import com.ImageCompressor.MultiThreadedCompressor.utility.imagestorage;

@Service
public class ImageRetriver {

    private final imagestorage storage;

    public ImageRetriver(imagestorage storage) {
        this.storage = storage;
    }

    public RetrievalResult retrieve(String token) {
        ImageRecord record = storage.getRecord(token);

        if (record == null) {
            return new RetrievalResult(Status.NOT_FOUND, null);
        }

        switch (record.getStatus()) {
            case PROCESSING:
                return new RetrievalResult(Status.PROCESSING, null);

            case FAILED:
                storage.remove(token); // cleanup
                return new RetrievalResult(Status.FAILED, null);

            case DONE:
                byte[] image = record.getData();
                storage.remove(token); // one-time download
                return new RetrievalResult(Status.DONE, image);

            default:
                return new RetrievalResult(Status.FAILED, null);
        }
    }

    
}


    