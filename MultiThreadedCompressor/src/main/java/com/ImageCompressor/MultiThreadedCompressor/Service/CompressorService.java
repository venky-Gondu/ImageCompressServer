package com.ImageCompressor.MultiThreadedCompressor.Service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;

import org.springframework.stereotype.Service;

@Service
public class CompressorService {

    public byte[] compressImage(InputStream inputStream, float quality){
       
        try{
            BufferedImage image=ImageIO.read(inputStream);

            if (image == null){
                throw new CustomException("Image file is Empty");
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
        catch(Exception e){
            throw new CustomException("Failed to compress Image",e);

        }


    }
    
}
