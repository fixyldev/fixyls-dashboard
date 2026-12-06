package dev.fixyl.dashboard.service.provider;

import java.io.IOException;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Component;

import dev.fixyl.dashboard.file.MountsFile;
import dev.fixyl.dashboard.file.MountsFile.Mount;

@Component
public class StorageProvider {

    private static final Set<String> FILESYSTEMS = Set.of(
        "ext2",
        "ext3",
        "ext4",
        "btrfs",
        "xfs",
        "zfs",
        "ntfs",
        "vfat",
        "exfat"
    );

    private final MountsFile mountsFile;

    public StorageProvider(final MountsFile mountsFile) {
        this.mountsFile = mountsFile;
    }

    public List<Mount> getMounts() {
        return mountsFile.getMounts()
            .stream()
            // Make this filter more sophisticated in the future
            .filter(mount -> FILESYSTEMS.contains(mount.fs()))
            .toList();
    }

    public Optional<FileStoreStats> getFileStoreStats(final Path pathOfFileStore) {
        try {
            FileStore fileStore = Files.getFileStore(pathOfFileStore);

            return Optional.of(new FileStoreStats(
                fileStore.getTotalSpace(),
                fileStore.getUnallocatedSpace(),
                fileStore.getUsableSpace()
            ));
        } catch (IOException _) {
            return Optional.empty();
        }
    }

    public static record FileStoreStats(long totalSpace, long unallocatedSpace, long usableSpace) {}

}
