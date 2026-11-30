package tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.SftpProperties;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.DocumentLocalStorage;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.DocumentSftpStorage;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.services.DocumentStorage;
import tz.com.jotStakeholder.jotStakeHolderService.config.DocumentTypeFolderConfig;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that sftp.storage-status picks the right storage; nothing connects to SFTP here. */
class DocumentStorageSelectionTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(SftpProperties.class)
            .withBean(DocumentTypeFolderConfig.class)
            .withUserConfiguration(DocumentLocalStorage.class, DocumentSftpStorage.class)
            .withPropertyValues("file.upload-dir=/tmp/attachments");

    @Test
    void trueUsesSftp() {
        runner.withPropertyValues("sftp.storage-status=true").run(context -> {
            assertThat(context).hasSingleBean(DocumentStorage.class);
            assertThat(context.getBean(DocumentStorage.class)).isInstanceOf(DocumentSftpStorage.class);
        });
    }

    @Test
    void falseUsesLocalDisk() {
        runner.withPropertyValues("sftp.storage-status=false").run(context -> {
            assertThat(context).hasSingleBean(DocumentStorage.class);
            assertThat(context.getBean(DocumentStorage.class)).isInstanceOf(DocumentLocalStorage.class);
        });
    }

    @Test
    void unsetUsesLocalDisk() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(DocumentStorage.class);
            assertThat(context.getBean(DocumentStorage.class)).isInstanceOf(DocumentLocalStorage.class);
        });
    }
}
