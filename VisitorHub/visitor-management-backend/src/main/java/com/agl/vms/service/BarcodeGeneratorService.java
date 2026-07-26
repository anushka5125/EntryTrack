package com.agl.vms.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class BarcodeGeneratorService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BarcodeGeneratorService.class);

    @Value("${client.baseUrl}")
    private String visitorFormBaseUrl;

    @Value("${barcodeGenerator.visitorFormRoute}")
    private String visitorFormRoute;

    @Value("${barcodeGenerator.filePath}")
    private String filePath;

    @Value("${barcodeGenerator.qrCodeWidth:300}") // Default width 300
    private int qrCodeWidth;

    @Value("${barcodeGenerator.qrCodeHeight:300}") // Default height 300
    private int qrCodeHeight;

    public File generateVisitorFormQRCode() throws WriterException, IOException {
        String visitorFormUrl = visitorFormBaseUrl + visitorFormRoute;
        LOGGER.info("Generating QR code for visitor form URL: {}", visitorFormUrl);

        try {
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(visitorFormUrl, BarcodeFormat.QR_CODE, qrCodeWidth, qrCodeHeight);

            // Generate a unique filename with timestamp
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String dynamicFilePath = filePath.replace(".png", "_" + timestamp + ".png");

            // Ensure the directory exists
            Path outputPath = FileSystems.getDefault().getPath(dynamicFilePath);
            Files.createDirectories(outputPath.getParent());

            // Write the QR code to the file
            MatrixToImageWriter.writeToPath(bitMatrix, "PNG", outputPath);

            LOGGER.info("QR Code successfully generated and saved to {}", dynamicFilePath);
            return outputPath.toFile();
        } catch (WriterException | IOException e) {
            LOGGER.error("Error generating QR Code: {}", e.getMessage(), e);
            throw e;
        }
    }
}
