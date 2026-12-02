package com.satik99.jobpilot.resume;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ResumeTextExtractor {

    private static final int MAX_PAGES = 10;
    private static final int MAX_CHARS = 50_000;
    private static final byte[] PDF_MAGIC = "%PDF-".getBytes(StandardCharsets.US_ASCII);

    public String extract(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw bad("Please choose a PDF file.");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw bad("Could not read the upload.");
        }
        if (!startsWith(bytes, PDF_MAGIC)) {
            throw bad("Only PDF files are supported.");
        }

        try (PDDocument doc = Loader.loadPDF(bytes)) {
            if (doc.getNumberOfPages() > MAX_PAGES) {
                throw bad("Resume must be " + MAX_PAGES + " pages or fewer.");
            }
            String text = clean(new PDFTextStripper().getText(doc));
            if (text.length() < 50) {
                throw bad("No readable text found. Scanned (image-only) PDFs aren't supported.");
            }
            return text.length() > MAX_CHARS ? text.substring(0, MAX_CHARS) : text;
        } catch (InvalidPasswordException e) {
            throw bad("Password-protected PDFs aren't supported.");
        } catch (IOException e) {
            throw bad("This file isn't a valid PDF.");
        }
    }

    static String clean(String raw) {
        return raw.replace('\0', ' ')                    // Postgres TEXT can't store NUL bytes
                .replaceAll("[ \\t\\x0B\\f\\r]+", " ")  // collapse spaces/tabs
                .replaceAll(" *\\n *", "\n")            // trim around line breaks
                .replaceAll("\\n{3,}", "\n\n")          // max one blank line
                .trim();
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        return data.length >= prefix.length
                && Arrays.equals(Arrays.copyOf(data, prefix.length), prefix);
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}