package com.edumindai.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class FileProcessingService {

    private static final Logger logger = LoggerFactory.getLogger(FileProcessingService.class);

    /**
     * Extract text from a file based on its type
     * @param file The multipart file to process
     * @return The extracted text content
     * @throws IOException If file processing fails
     */
    public String extractText(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new IOException("File name is null");
        }

        String extension = fileName.toLowerCase();

        try {
            if (extension.endsWith(".pdf")) {
                return extractTextFromPDF(file);
            } else if (extension.endsWith(".pptx") || extension.endsWith(".ppt")) {
                return extractTextFromPPTX(file);
            } else if (extension.endsWith(".jpg") || extension.endsWith(".jpeg") || 
                       extension.endsWith(".png") || extension.endsWith(".gif") ||
                       extension.endsWith(".bmp") || extension.endsWith(".webp")) {
                return extractTextFromImageOCR(file);
            } else if (extension.endsWith(".txt")) {
                return new String(file.getBytes(), StandardCharsets.UTF_8);
            } else {
                throw new IOException("Unsupported file format: " + extension);
            }
        } catch (IOException e) {
            logger.error("Error processing file: {}", fileName, e);
            throw new IOException("Failed to extract text from file: " + e.getMessage(), e);
        }
    }

    /**
     * Extract text from PDF using Apache PDFBox
     */
    private String extractTextFromPDF(MultipartFile file) throws IOException {
        try {
            // Save to temp file for PDFBox 3.x compatibility
            File tempFile = File.createTempFile("pdf_", ".pdf");
            tempFile.deleteOnExit();
            org.apache.commons.io.FileUtils.writeByteArrayToFile(tempFile, file.getBytes());
            
            PDDocument document = Loader.loadPDF(tempFile);
            PDFTextStripper textStripper = new PDFTextStripper();
            String text = textStripper.getText(document);
            document.close();
            
            if (text == null || text.trim().isEmpty()) {
                throw new IOException("No text content found in PDF");
            }
            
            logger.info("Extracted {} characters from PDF", text.length());
            return text;
        } catch (Exception e) {
            logger.error("Error extracting text from PDF", e);
            throw new IOException("Failed to extract text from PDF: " + e.getMessage(), e);
        }
    }

    /**
     * Extract text from PowerPoint (PPTX) using Apache POI
     */
    private String extractTextFromPPTX(MultipartFile file) throws IOException {
        StringBuilder textBuilder = new StringBuilder();
        
        try (InputStream inputStream = new ByteArrayInputStream(file.getBytes());
             XMLSlideShow slideShow = new XMLSlideShow(inputStream)) {
            
            List<XSLFSlide> slides = slideShow.getSlides();
            
            if (slides.isEmpty()) {
                throw new IOException("No slides found in PowerPoint presentation");
            }
            
            for (int i = 0; i < slides.size(); i++) {
                XSLFSlide slide = slides.get(i);
                
                // Get all text from the slide
                String[] textBlocks = slide.getShapes().stream()
                    .filter(shape -> shape instanceof org.apache.poi.xslf.usermodel.XSLFTextShape)
                    .map(shape -> (org.apache.poi.xslf.usermodel.XSLFTextShape) shape)
                    .map(textShape -> textShape.getText())
                    .toArray(String[]::new);
                
                if (textBlocks.length > 0) {
                    textBuilder.append("Slide ").append(i + 1).append(":\n");
                    for (String textBlock : textBlocks) {
                        if (textBlock != null && !textBlock.trim().isEmpty()) {
                            textBuilder.append(textBlock).append("\n");
                        }
                    }
                    textBuilder.append("\n");
                }
            }
            
            String result = textBuilder.toString();
            if (result.trim().isEmpty()) {
                throw new IOException("Could not extract text from PowerPoint. Please ensure the file contains text.");
            }
            
            logger.info("Extracted text from {} slides", slides.size());
            return result;
        } catch (Exception e) {
            logger.error("Error extracting text from PPTX", e);
            throw new IOException("Failed to extract text from PowerPoint: " + e.getMessage(), e);
        }
    }

    /**
     * Extract text from images using Tesseract OCR
     */
    private String extractTextFromImageOCR(MultipartFile file) throws IOException {
        try {
            // Read the image
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(file.getBytes()));
            
            if (image == null) {
                throw new IOException("Could not read image file");
            }
            
            // Initialize Tesseract
            Tesseract tesseract = new Tesseract();
            
            // Set the tessdata path - using user directory
            String tessDataPath = System.getProperty("user.dir") + "/tessdata";
            tesseract.setDatapath(tessDataPath);
            
            // Perform OCR
            String text = tesseract.doOCR(image);
            
            if (text == null || text.trim().isEmpty()) {
                throw new IOException("No text found in image. The image may not contain readable text.");
            }
            
            logger.info("Extracted {} characters from image using OCR", text.length());
            return text;
            
        } catch (TesseractException e) {
            logger.error("Tesseract OCR error", e);
            throw new IOException("Failed to extract text from image using OCR: " + e.getMessage(), e);
        } catch (Exception e) {
            logger.error("Error processing image", e);
            throw new IOException("Failed to process image: " + e.getMessage(), e);
        }
    }

    /**
     * Get the file type from the file name
     */
    public String getFileType(String fileName) {
        if (fileName == null) {
            return "unknown";
        }
        
        String lowerFileName = fileName.toLowerCase();
        
        if (lowerFileName.endsWith(".pdf")) {
            return "PDF";
        } else if (lowerFileName.endsWith(".pptx") || lowerFileName.endsWith(".ppt")) {
            return "PPTX";
        } else if (lowerFileName.endsWith(".jpg") || lowerFileName.endsWith(".jpeg")) {
            return "JPEG";
        } else if (lowerFileName.endsWith(".png")) {
            return "PNG";
        } else if (lowerFileName.endsWith(".gif")) {
            return "GIF";
        } else if (lowerFileName.endsWith(".txt")) {
            return "TXT";
        }
        
        return "unknown";
    }
}
