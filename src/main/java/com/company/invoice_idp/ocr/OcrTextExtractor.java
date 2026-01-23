package com.company.invoice_idp.ocr;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;

public class OcrTextExtractor {

    public static String extractText(InputStream inputStream) {
        File tempPdf = null;
        File tempImage = null;
        File outputBase = null;

        try {
            // 1️⃣ Save PDF temporarily
            tempPdf = File.createTempFile("invoice-", ".pdf");
            Files.copy(inputStream, tempPdf.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            // 2️⃣ Load PDF (PDFBox 3.x way)
            PDDocument document = Loader.loadPDF(tempPdf);
            PDFRenderer renderer = new PDFRenderer(document);

            // 3️⃣ Render page to image (300 DPI)
            BufferedImage image = renderer.renderImageWithDPI(0, 300);
            document.close();

            // 4️⃣ Save image
            tempImage = File.createTempFile("invoice-page-", ".png");
            ImageIO.write(image, "png", tempImage);

            // 5️⃣ Prepare OCR output base
            outputBase = File.createTempFile("ocr-output-", "");
            outputBase.delete(); // tesseract wants base name

            // 6️⃣ Run tesseract on IMAGE
            Process process = new ProcessBuilder(
                    "tesseract",
                    tempImage.getAbsolutePath(),
                    outputBase.getAbsolutePath(),
                    "-l", "eng"
            ).redirectErrorStream(true).start();

            process.waitFor();

            // 7️⃣ Read OCR result
            File txtFile = new File(outputBase.getAbsolutePath() + ".txt");
            return Files.readString(txtFile.toPath());

        } catch (Exception e) {
            throw new RuntimeException("OCR failed", e);

        } finally {
            if (tempPdf != null) tempPdf.delete();
            if (tempImage != null) tempImage.delete();
            if (outputBase != null) {
                new File(outputBase.getAbsolutePath() + ".txt").delete();
            }
        }
    }
}
