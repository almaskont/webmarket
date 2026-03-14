package kz.webmarket.controller;

import kz.webmarket.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final FileStorageService fileStorageService;

    @GetMapping("/{filename:.+}")
    public ResponseEntity<InputStreamResource> serveImage(@PathVariable String filename) {
        InputStream stream = fileStorageService.getObjectStream(filename);
        String contentType = MediaType.IMAGE_JPEG_VALUE;
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) contentType = MediaType.IMAGE_PNG_VALUE;
        else if (lower.endsWith(".webp")) contentType = "image/webp";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(new InputStreamResource(stream));
    }
}
