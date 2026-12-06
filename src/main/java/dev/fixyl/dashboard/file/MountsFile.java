package dev.fixyl.dashboard.file;

import static dev.fixyl.dashboard.constant.Paths.PROC_MOUNTS;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class MountsFile extends CompositeListFile<MountsFile.Mount> {

    private static final Set<String> FILESYSTEMS = Set.of(
        "ext2",
        "ext3",
        "ext4",
        "xfs",
        "btrfs",
        "f2fs",
        "jfs",
        "reiserfs",
        "nilfs2",
        "bcachefs",
        "ntfs",
        "ntfs3",
        "vfat",
        "msdos",
        "exfat",
        "zfs",
        "ufs",
        "hfs",
        "hfsplus",
        "minix",
        "sysv",
        "adfs",
        "affs",
        "iso9660",
        "udf",
        "squashfs",
        "erofs",
        "cramfs"
    );

    private final Path mountsFilePath;

    public MountsFile(final PathResolver pathResolver) {
        this.mountsFilePath = pathResolver.resolve(PROC_MOUNTS);
    }

    public List<Mount> getMounts() {
        return getValues();
    }

    @Override
    protected List<Mount> readFile() {
        List<Mount> values = new ArrayList<>();

        try (
            BufferedReader reader = Files.newBufferedReader(mountsFilePath);
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] splitLines = line.split("\\s+");

                if (splitLines.length != 6 || !FILESYSTEMS.contains(splitLines[2])) {
                    continue;
                }

                values.add(new Mount(splitLines[0], splitLines[1], splitLines[2]));
            }
        } catch (IOException _) {
            return List.of();
        }

        return values;
    }

    public static record Mount(String device, String path, String fs) {}

}
