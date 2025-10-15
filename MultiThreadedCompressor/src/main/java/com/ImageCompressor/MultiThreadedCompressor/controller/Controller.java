package com.ImageCompressor.MultiThreadedCompressor.controller;

import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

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
import com.ImageCompressor.MultiThreadedCompressor.Service.RetrievalResult;
import com.ImageCompressor.MultiThreadedCompressor.utility.imagestorage;


@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/")
public class Controller {

    private final CompressorService imageService;
    private final imagestorage store;
    private final ImageRetriver retriver;

    public Controller(CompressorService imageService, imagestorage store, ImageRetriver retriver) {
        this.imageService = imageService;
        this.store = store;
        this.retriver = retriver;
    }

    @GetMapping("home")
    public String home() {
        return "Welcome to ImageCompressor Website. Upload an image to get a compressed version.";
    }

    @PostMapping("compress")
    public ResponseEntity<Map<String, String>> compressImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "quality", defaultValue = "0.5") float quality) {

        try {
            // 1. Generate token + mark as PROCESSING
            String token = store.saveProcessing();

            // 2. Schedule async compression
            imageService.scheduleCompression(file.getInputStream(), quality, token);

            // 3. Return token immediately
            String downloadUrl = "/download/" + token;
            return ResponseEntity.accepted().body(Map.of("downloadUrl", downloadUrl));

        } catch (CustomException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Unexpected error"));
        }
    }

    @GetMapping("/download/{token}")
public ResponseEntity<?> download(@PathVariable String token) {
    RetrievalResult result = retriver.retrieve(token);  // now using standalone class

    switch (result.getStatus()) {
        case NOT_FOUND:
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Image not found"));

        case PROCESSING:
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body(Map.of("status", "Image is still processing, try again later"));

        case FAILED:
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Image compression failed"));

        case DONE:
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"compressed.jpg\"")
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(result.getData());

        default:
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Unexpected error"));
    }
}


}
