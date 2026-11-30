package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.DocumentLocalStorage;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentLocalStorageTest {

    @TempDir
    Path uploadDir;

    private DocumentLocalStorage storage;

    @BeforeEach
    void setUp() {
        storage = new DocumentLocalStorage(uploadDir.toString());
    }

    private static LinkedHashMap<String, byte[]> files(Object... pathsAndContents) {
        LinkedHashMap<String, byte[]> files = new LinkedHashMap<>();
        for (int i = 0; i < pathsAndContents.length; i += 2) {
            files.put((String) pathsAndContents[i], (byte[]) pathsAndContents[i + 1]);
        }
        return files;
    }

    @Test
    void storeAllWritesFilesUnderUploadDirAndCreatesTheFolder() throws IOException {
        storage.storeAll("/others", files(
                "/others/DOC-1.pdf", SampleFiles.pdf(),
                "/others/IMG-2.png", SampleFiles.png()));

        assertThat(Files.readAllBytes(uploadDir.resolve("others/DOC-1.pdf"))).isEqualTo(SampleFiles.pdf());
        assertThat(Files.readAllBytes(uploadDir.resolve("others/IMG-2.png"))).isEqualTo(SampleFiles.png());
    }

    @Test
    void readReturnsStoredContent() {
        storage.storeAll("/others", files("/others/DOC-1.pdf", SampleFiles.pdf()));

        assertThat(storage.read("/others/DOC-1.pdf")).isEqualTo(SampleFiles.pdf());
    }

    @Test
    void readMissingFileIsNotFound() {
        assertThatThrownBy(() -> storage.read("/others/missing.pdf"))
                .isInstanceOf(JotException.class)
                .hasMessage("File /others/missing.pdf not found on storage")
                .extracting(e -> ((JotException) e).getRespEnum()).isEqualTo(ResponseEnum.NOT_FOUND);
    }

    @Test
    void storeAllRemovesWrittenFilesWhenALaterFileFails() throws IOException {
        // a directory where the second file should go makes that write fail
        Files.createDirectories(uploadDir.resolve("others/IMG-2.png"));

        assertThatThrownBy(() -> storage.storeAll("/others", files(
                "/others/DOC-1.pdf", SampleFiles.pdf(),
                "/others/IMG-2.png", SampleFiles.png())))
                .isInstanceOf(JotException.class)
                .hasMessage("File storage operation failed");

        assertThat(uploadDir.resolve("others/DOC-1.pdf")).doesNotExist();
    }

    @Test
    void removeAllDeletesFilesAndIgnoresMissingOnes() {
        storage.storeAll("/others", files("/others/DOC-1.pdf", SampleFiles.pdf()));

        assertThatCode(() -> storage.removeAll(List.of("/others/DOC-1.pdf", "/others/never-existed.pdf")))
                .doesNotThrowAnyException();
        assertThat(uploadDir.resolve("others/DOC-1.pdf")).doesNotExist();
    }

    @Test
    void pathsOutsideUploadDirAreRefused() {
        assertThatThrownBy(() -> storage.read("/../../etc/passwd"))
                .isInstanceOf(JotException.class)
                .hasMessage("Invalid storage path: /../../etc/passwd");
    }
}
