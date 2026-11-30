package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.SftpProperties;
import tz.com.jotStakeholder.jotStakeHolderService.config.DocumentTypeFolderConfig;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps documents on the SFTP server, under file.upload.base-dir when it is set. Used when
 * sftp.storage-status=true. Each call uses its own session.
 */
@Component
@ConditionalOnProperty(name = "sftp.storage-status", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class DocumentSftpStorage implements DocumentStorage {

    private final SftpProperties sftpProperties;
    private final DocumentTypeFolderConfig documentTypeFolderConfig;

    @Override
    public void storeAll(String directory, LinkedHashMap<String, byte[]> files) {
        List<String> stored = new ArrayList<>();
        withSftp("upload of " + files.size() + " file(s)", sftp -> {
            createDirectories(sftp, remote(directory));
            try {
                for (Map.Entry<String, byte[]> file : files.entrySet()) {
                    String remotePath = remote(file.getKey());
                    try (InputStream inputStream = new ByteArrayInputStream(file.getValue())) {
                        log.info("Uploading document to: {}", remotePath);
                        sftp.put(inputStream, remotePath);
                    }
                    stored.add(remotePath);
                }
            } catch (Exception e) {
                // Leave nothing behind from a half-finished request
                stored.forEach(path -> removeQuietly(sftp, path));
                throw e;
            }
            return null;
        });
    }

    @Override
    public byte[] read(String path) {
        return withSftp(path, sftp -> {
            try (InputStream in = sftp.get(remote(path))) {
                return in.readAllBytes();
            }
        });
    }

    @Override
    public void removeAll(Collection<String> paths) {
        try {
            withSftp("cleanup", sftp -> {
                paths.forEach(path -> removeQuietly(sftp, remote(path)));
                return null;
            });
        } catch (JotException e) {
            log.error("Could not remove stored files after a failed upload: {}", paths);
        }
    }

    /** Maps a relative path onto the SFTP base directory. */
    private String remote(String path) {
        String baseDir = documentTypeFolderConfig.getBaseDir();
        return (baseDir == null ? "" : baseDir) + path;
    }

    private void removeQuietly(ChannelSftp sftp, String path) {
        try {
            sftp.rm(path);
        } catch (Exception e) {
            log.warn("Could not remove {} from SFTP: {}", path, e.getMessage());
        }
    }

    @FunctionalInterface
    private interface SftpAction<T> {
        T run(ChannelSftp sftp) throws Exception;
    }

    /** Opens an SFTP session, runs the action and always closes the session. */
    private <T> T withSftp(String target, SftpAction<T> action) {
        Session session = null;
        ChannelSftp sftp = null;
        try {
            session = new JSch().getSession(
                    sftpProperties.getUsername(),
                    sftpProperties.getHost(),
                    sftpProperties.getPort()
            );
            session.setPassword(sftpProperties.getPassword());
            session.setConfig("StrictHostKeyChecking", "no");
            session.connect();

            sftp = (ChannelSftp) session.openChannel("sftp");
            sftp.connect();

            return action.run(sftp);
        } catch (SftpException e) {
            log.error("SFTP operation failed for {}", target, e);
            if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                throw new JotException("File " + target + " not found on storage", ResponseEnum.NOT_FOUND);
            }
            throw new JotException("File storage operation failed");
        } catch (Exception e) {
            log.error("SFTP operation failed for {}", target, e);
            throw new JotException("File storage operation failed");
        } finally {
            if (sftp != null) {
                sftp.disconnect();
            }
            if (session != null) {
                session.disconnect();
            }
        }
    }

    private void createDirectories(ChannelSftp sftp, String path) throws Exception {
        String current = "";
        for (String folder : path.split("/")) {
            if (folder.isEmpty()) continue;
            current += "/" + folder;
            try {
                sftp.cd(current);
            } catch (Exception e) {
                sftp.mkdir(current);
            }
        }
    }
}
