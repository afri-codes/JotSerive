package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Keeps documents on this server's disk under file.upload-dir. Used when sftp.storage-status is false or unset. */
@Component
@ConditionalOnProperty(name = "sftp.storage-status", havingValue = "false", matchIfMissing = true)
@Slf4j
public class DocumentLocalStorage implements DocumentStorage {

    private final Path root;

    public DocumentLocalStorage(@Value("${file.upload-dir}") String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
        log.info("Documents are stored on local disk under {}", root);
    }

    @Override
    public void storeAll(String directory, LinkedHashMap<String, byte[]> files) {
        List<Path> stored = new ArrayList<>();
        try {
            Files.createDirectories(resolve(directory));
            for (Map.Entry<String, byte[]> file : files.entrySet()) {
                Path target = resolve(file.getKey());
                log.info("Saving document to: {}", target);
                Files.write(target, file.getValue());
                stored.add(target);
            }
        } catch (IOException e) {
            log.error("Saving documents to {} failed", root, e);
            // Leave nothing behind from a half-finished request
            stored.forEach(this::deleteQuietly);
            throw new JotException("File storage operation failed");
        }
    }

    @Override
    public byte[] read(String path) {
        try {
            return Files.readAllBytes(resolve(path));
        } catch (NoSuchFileException e) {
            throw new JotException("File " + path + " not found on storage", ResponseEnum.NOT_FOUND);
        } catch (IOException e) {
            log.error("Reading document {} failed", path, e);
            throw new JotException("File storage operation failed");
        }
    }

    @Override
    public void removeAll(Collection<String> paths) {
        paths.forEach(path -> deleteQuietly(resolve(path)));
    }

    /** Maps a relative path onto the root, refusing anything that would land outside it. */
    private Path resolve(String path) {
        String relative = path.startsWith("/") ? path.substring(1) : path;
        Path resolved = root.resolve(relative).normalize();
        if (!resolved.startsWith(root)) {
            throw new JotException("Invalid storage path: " + path);
        }
        return resolved;
    }

    private void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.warn("Could not remove {}: {}", path, e.getMessage());
        }
    }
}
