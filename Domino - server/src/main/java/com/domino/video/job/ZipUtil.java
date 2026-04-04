package com.domino.video.job;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ZipUtil {
    public static void zipFiles(Path zipPath, List<Path> files) throws IOException {
        if (zipPath == null) throw new IllegalArgumentException("zipPath is null");
        Files.createDirectories(zipPath.getParent());
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipPath))) {
            for (Path file : files) {
                if (file == null || !Files.exists(file) || Files.isDirectory(file)) continue;
                ZipEntry entry = new ZipEntry(file.getFileName().toString());
                zos.putNextEntry(entry);
                try (BufferedInputStream bis = new BufferedInputStream(Files.newInputStream(file))) {
                    bis.transferTo(zos);
                }
                zos.closeEntry();
            }
        }
    }
}

