package com.ImageCompressor.MultiThreadedCompressor.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ImageCompressor.MultiThreadedCompressor.Service.CompressorService;
import com.ImageCompressor.MultiThreadedCompressor.Service.CustomException;
import com.ImageCompressor.MultiThreadedCompressor.Service.ImageRetriver;
import com.ImageCompressor.MultiThreadedCompressor.utility.imagestorage;


@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/")
public class Controller {

    private CompressorService imageService;
    private imagestorage store;
    @Autowired
    private ImageRetriver retriver;

    public Controller(CompressorService imageService,imagestorage store){
        this.imageService=imageService;
        this.store=store;
    }


    @GetMapping("Home")
    public String Home(){
        return "Welcome to ImageCompressor Website UploadImage to get COmpressed Fomrat of Image";
    }
    @PostMapping("compress")
    public ResponseEntity<Map<String,String> >compressImage(@RequestParam("file") MultipartFile file,
                @RequestParam(value = "quality", defaultValue = "0.5") float quality){
       
        try{
             byte[] compressed= imageService.compressImage(file.getInputStream(),quality);
             String token=store.save(compressed);

            String downloadUrl = "/download/" + token;

            return ResponseEntity.ok(Map.of("downloadUrl", downloadUrl));
            //  return ResponseEntity.ok()
            //     .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"compressed.jpg\"")
            //     .contentType(MediaType.IMAGE_JPEG)
            //     .body(compressed);
       } catch (CustomException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Unexpected error"));
    }

    }

    @GetMapping("/download/{token}")
    public ResponseEntity<byte[]> download(@PathVariable String token){

        byte[] image=retriver.retiver(token);

         if (image == null) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"compressed.jpg\"")
            .contentType(MediaType.IMAGE_JPEG)
            .body(image);  

    }
    
}
