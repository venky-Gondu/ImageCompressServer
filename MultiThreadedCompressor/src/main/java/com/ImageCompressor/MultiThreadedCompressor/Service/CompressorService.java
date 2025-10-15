package com.ImageCompressor.MultiThreadedCompressor.Service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;

import org.springframework.stereotype.Service;


import com.ImageCompressor.MultiThreadedCompressor.utility.imagestorage;
import com.ImageCompressor.MultiThreadedCompressor.utility.ImageRecord;

@Service
public class CompressorService {

    private final ExecutorService executorService;
    private final imagestorage storage;

    public CompressorService(ExecutorService executorService, imagestorage storage) {
        this.executorService = executorService;
        this.storage = storage;
    }

    // Schedule compression asynchronously
    public void scheduleCompression(InputStream inputStream, float quality, String token) {
        // mark as processing

        executorService.submit(() -> {
            try {
                byte[] compressed = compressImageSync(inputStream, quality);
                storage.update(token, compressed, ImageRecord.Status.DONE);
            } catch (Exception e) {
                storage.update(token, null, ImageRecord.Status.FAILED);
            }
        });
    }

    // Synchronous compression (reusable)
    private byte[] compressImageSync(InputStream inputStream, float quality) throws Exception {
        BufferedImage image = ImageIO.read(inputStream);
        if (image == null) {
            throw new IllegalArgumentException("Image file is empty or unsupported");
        }

        ByteArrayOutputStream compressedOutput = new ByteArrayOutputStream();
        ImageWriter jpgWriter = ImageIO.getImageWritersByFormatName("jpg").next();
        ImageWriteParam jpgWriteParam = jpgWriter.getDefaultWriteParam();

        // lossy compression
        jpgWriteParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        jpgWriteParam.setCompressionQuality(quality);

        jpgWriter.setOutput(new MemoryCacheImageOutputStream(compressedOutput));
        jpgWriter.write(null, new IIOImage(image, null, null), jpgWriteParam);
        jpgWriter.dispose();

        return compressedOutput.toByteArray();
    }
}
