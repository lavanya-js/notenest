package com.notenest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.notenest.exception.InvalidFileException;
import com.notenest.exception.ResourceNotFoundException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class FileStorageServiceTest {

    private static final long MAX_BYTES = 1024;

    @TempDir
    Path tempDir;

    private FileStorageService storage;

    @BeforeEach
    void setUp() {
        storage = new FileStorageService(tempDir.toString(), MAX_BYTES);
    }

    private MockMultipartFile file(String name, byte[] content) {
        return new MockMultipartFile("file", name, "application/pdf", content);
    }

    private byte[] pdfBytes() {
        return "%PDF-1.4 sample content".getBytes(StandardCharsets.US_ASCII);
    }

    @Test
    void storesValidPdfUnderRandomName() throws Exception {
        String stored = storage.storePdf(file("my notes.pdf", pdfBytes()));

        assertTrue(stored.endsWith(".pdf"));
        assertFalse(stored.contains("my notes"), "stored name must not reuse the uploaded name");
        assertTrue(Files.isRegularFile(tempDir.resolve(stored)));
    }

    @Test
    void rejectsFileThatIsNotAPdfEvenIfNamedPdf() {
        byte[] fake = "MZ this is really an executable".getBytes(StandardCharsets.US_ASCII);

        assertThrows(InvalidFileException.class, () -> storage.storePdf(file("notes.pdf", fake)));
    }

    @Test
    void rejectsEmptyFile() {
        assertThrows(InvalidFileException.class, () -> storage.storePdf(file("empty.pdf", new byte[0])));
    }

    @Test
    void rejectsFileOverTheSizeLimit() {
        byte[] big = new byte[(int) MAX_BYTES + 100];
        System.arraycopy(pdfBytes(), 0, big, 0, pdfBytes().length);

        assertThrows(InvalidFileException.class, () -> storage.storePdf(file("big.pdf", big)));
    }

    @Test
    void loadRejectsPathTraversalNames() {
        assertThrows(InvalidFileException.class, () -> storage.load("../../secret.pdf"));
        assertThrows(InvalidFileException.class, () -> storage.load("..\\..\\secret.pdf"));
        assertThrows(InvalidFileException.class, () -> storage.load("notes.pdf"));
    }

    @Test
    void deleteRemovesTheStoredFile() {
        String stored = storage.storePdf(file("a.pdf", pdfBytes()));
        assertTrue(Files.exists(storage.load(stored)));

        storage.delete(stored);

        assertThrows(ResourceNotFoundException.class, () -> storage.load(stored));
    }

    @Test
    void loadedFileHasTheOriginalContent() throws Exception {
        String stored = storage.storePdf(file("a.pdf", pdfBytes()));

        assertEquals("%PDF-1.4 sample content", Files.readString(storage.load(stored)));
    }
}
