package com.example.totpdemo.service;

import com.example.totpdemo.config.TotpProperties;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * QR image rendering: ZXing encodes the otpauth:// URI text into a
 * PNG. (java-otp does not do QR at all, so this calls ZXing directly.)
 */
@Service
public class QrCodeService {

    private final int size;

    public QrCodeService(TotpProperties properties) {
        this.size = properties.qrSize();
    }

    public byte[] generatePng(String otpAuthUri) {
        try {
            BitMatrix matrix = new QRCodeWriter().encode(
                    otpAuthUri, BarcodeFormat.QR_CODE, size, size);
            BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", out);
            return out.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Failed to generate QR code", e);
        }
    }

    public String mimeType() {
        return "image/png";
    }
}
