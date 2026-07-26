package com.agl.vms.controller;

import com.agl.vms.service.BarcodeGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;

@RestController
@RequestMapping("/qrcode")
public class BarcodeGeneratorController {
    @Autowired
    private BarcodeGeneratorService barcodeService;

    @GetMapping("/generate-qr")
    public ResponseEntity<FileSystemResource> generateVisitorQRCode() {
        try {
            File qrFile = barcodeService.generateVisitorFormQRCode();
            FileSystemResource fileResource = new FileSystemResource(qrFile);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + qrFile.getName() + "\"")
                    .contentType(MediaType.IMAGE_PNG).body(fileResource);

        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}
