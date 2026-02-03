package com.example.demo.serviceimpl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import com.google.zxing.WriterException;

import com.example.demo.exception.QrCodeGenerationException;
import org.springframework.stereotype.Service;

import com.example.demo.service.QrCodeService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
@Service
public class QrCodeServiceImpl implements QrCodeService {

    @Override
    public String generateBase64QrCode(String text) {
        try {
            BitMatrix matrix = new MultiFormatWriter()
                    .encode(text, BarcodeFormat.QR_CODE, 250, 250);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);

            return Base64.getEncoder().encodeToString(outputStream.toByteArray());

        } catch (WriterException | IOException e) {
            throw new QrCodeGenerationException(
                    "Failed to generate QR code for input text", e
            );
        }
    }


}
