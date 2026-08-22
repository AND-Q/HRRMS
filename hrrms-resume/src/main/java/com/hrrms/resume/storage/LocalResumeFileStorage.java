package com.hrrms.resume.storage;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.hrrms.resume.config.FileUploadConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@RequiredArgsConstructor
public class LocalResumeFileStorage {

    private final FileUploadConfig fileUploadConfig;

    public StoredFile store(MultipartFile file) throws IOException {
        Path uploadDir = Paths.get(fileUploadConfig.getPath()).normalize();
        Files.createDirectories(uploadDir);

        String extension = FileUtil.extName(file.getOriginalFilename());
        String filename = IdUtil.simpleUUID() + "." + extension;
        Path target = uploadDir.resolve(filename).normalize();

        file.transferTo(target.toFile());
        return new StoredFile(target.toString());
    }

    public byte[] read(String location) throws IOException {
        return Files.readAllBytes(Paths.get(location));
    }

    public StoredFileResource openAsFile(String location) {
        return new StoredFileResource(new File(location), false);
    }

    public void delete(String location) throws IOException {
        Files.deleteIfExists(Paths.get(location));
    }
}
