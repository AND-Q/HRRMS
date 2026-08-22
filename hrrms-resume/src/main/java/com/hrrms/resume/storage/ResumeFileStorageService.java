package com.hrrms.resume.storage;

import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import com.hrrms.resume.config.FileStorageConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class ResumeFileStorageService {

    private final FileStorageConfig fileStorageConfig;
    private final LocalResumeFileStorage localStorage;
    private final R2ResumeFileStorage r2Storage;

    public StoredFile store(MultipartFile file) throws IOException {
        if (fileStorageConfig.isR2()) {
            return r2Storage.store(file);
        }
        if (fileStorageConfig.isLocal()) {
            return localStorage.store(file);
        }
        throw unsupportedStorageType();
    }

    public byte[] read(String location) throws IOException {
        if (fileStorageConfig.isR2()) {
            validateR2Location(location);
            return r2Storage.read(location);
        }
        if (fileStorageConfig.isLocal()) {
            validateLocalLocation(location);
            return localStorage.read(location);
        }
        throw unsupportedStorageType();
    }

    public StoredFileResource openAsFile(String location, String originalFilename) throws IOException {
        if (fileStorageConfig.isR2()) {
            validateR2Location(location);
            return r2Storage.openAsFile(location, originalFilename);
        }
        if (fileStorageConfig.isLocal()) {
            validateLocalLocation(location);
            return localStorage.openAsFile(location);
        }
        throw unsupportedStorageType();
    }

    public void delete(String location) throws IOException {
        if (fileStorageConfig.isR2()) {
            validateR2Location(location);
            r2Storage.delete(location);
            return;
        }
        if (fileStorageConfig.isLocal()) {
            validateLocalLocation(location);
            localStorage.delete(location);
            return;
        }
        throw unsupportedStorageType();
    }

    private void validateR2Location(String location) {
        if (!r2Storage.isR2Location(location)) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR.getCode(),
                    "当前配置为R2存储，但简历文件路径不是R2地址");
        }
    }

    private void validateLocalLocation(String location) {
        if (r2Storage.isR2Location(location)) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR.getCode(),
                    "当前配置为本地存储，但简历文件路径是R2地址");
        }
    }

    private BusinessException unsupportedStorageType() {
        return new BusinessException(ResultCode.SYSTEM_ERROR.getCode(),
                "不支持的简历文件存储类型: " + fileStorageConfig.getType());
    }
}
