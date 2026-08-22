package com.hrrms.resume.storage;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

@Getter
@Slf4j
@RequiredArgsConstructor
public class StoredFileResource implements AutoCloseable {

    private final File file;

    private final boolean temporary;

    @Override
    public void close() {
        if (!temporary || file == null) {
            return;
        }

        try {
            Files.deleteIfExists(file.toPath());
        } catch (IOException e) {
            log.warn("删除临时简历文件失败: {}", file.getAbsolutePath(), e);
        }
    }
}
