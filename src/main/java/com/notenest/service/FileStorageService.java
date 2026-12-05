package com.notenest.service;

import com.notenest.exception.InvalidFileException;
import com.notenest.exception.ResourceNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    private static final byte[] PDF_MAGIC = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private static final Pattern STORED_NAME = Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.pdf$");

    private final Path root;
    private final long maxBytes;

    public FileStorageService(@Value("${app.upload-dir:./uploads}") String uploadDir,
                              @Value("${app.max-file-size-bytes:10485760}") long maxBytes) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxBytes = maxBytes;
    }

    /** Validates the upload and saves it under a random name. Returns the stored name. */
    public String storePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("Please choose a PDF file to upload");
        }
        if (file.getSize() > maxBytes) {
            throw new InvalidFileException("File is too large. The maximum size is " + (maxBytes / (1024 * 1024)) + " MB");
        }
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(PDF_MAGIC.length);
            if (!Arrays.equals(header, PDF_MAGIC)) {
                throw new InvalidFileException("Only valid PDF files are allowed");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the uploaded file", e);
        }
        try {
            Files.createDirectories(root);
            String storedName = UUID.randomUUID() + ".pdf";
            file.transferTo(resolve(storedName));
            return storedName;
        } catch (IOException e) {
            throw new IllegalStateException("Could not store the uploaded file", e);
        }
    }

    /** Returns the path of a stored file, or throws if it does not exist. */
    public Path load(String storedName) {
        Path path = resolve(storedName);
        if (!Files.isRegularFile(path)) {
            throw new ResourceNotFoundException("File not found");
        }
        return path;
    }

    public void delete(String storedName) {
        try {
            Files.deleteIfExists(resolve(storedName));
        } catch (IOException e) {
            throw new IllegalStateException("Could not delete the file", e);
        }
    }

    private Path resolve(String storedName) {
        if (storedName == null || !STORED_NAME.matcher(storedName).matches()) {
            throw new InvalidFileException("Invalid file name");
        }
        Path path = root.resolve(storedName).normalize();
        if (!path.startsWith(root)) {
            throw new InvalidFileException("Invalid file name");
        }
        return path;
    }
}
