package com.fycs.smartrecruit.utils;

import cn.hutool.core.util.StrUtil;
import com.fycs.smartrecruit.common.ApiErrorCode;
import com.fycs.smartrecruit.common.BizException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

public final class LocalFileStorageUtil {

    private static final Path ROOT_DIR = Path.of("uploads").toAbsolutePath().normalize();

    private LocalFileStorageUtil() {
    }

    /**
     * @description Persist an uploaded file to local storage.
     * @param file uploaded file
     * @param category upload category
     * @return saved file metadata
     */
    public static StoredFile save(MultipartFile file, String category) {
        if (file == null || file.isEmpty()) {
            throw badRequest("Uploaded file cannot be empty.");
        }

        String originalFilename = StrUtil.blankToDefault(file.getOriginalFilename(), "file");
        String extension = getFileExtension(originalFilename);
        String safeCategory = normalizeCategory(category);
        String generatedName = UUID.randomUUID().toString().replace("-", "");
        if (StrUtil.isNotBlank(extension)) {
            generatedName += "." + extension;
        }

        Path targetDir = ROOT_DIR.resolve(safeCategory).normalize();
        Path targetFile = targetDir.resolve(generatedName).normalize();
        if (!targetFile.startsWith(targetDir)) {
            throw badRequest("Invalid upload target path.");
        }

        try {
            Files.createDirectories(targetDir);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw internalError("Failed to save uploaded file: " + e.getMessage());
        }

        String url = "/files/" + safeCategory + "/" + generatedName;
        return new StoredFile(url, originalFilename, file.getContentType(), file.getSize());
    }

    /**
     * @description Return the normalized local upload root directory.
     * @return normalized upload root directory
     */
    public static Path getRootDir() {
        return ROOT_DIR;
    }

    private static String normalizeCategory(String category) {
        String value = StrUtil.blankToDefault(category, "common").trim().toLowerCase(Locale.ROOT);
        value = value.replaceAll("[^a-z0-9/_-]", "");
        if (StrUtil.isBlank(value)) {
            return "common";
        }
        return value.replaceAll("/+", "/");
    }

    private static String getFileExtension(String filename) {
        if (StrUtil.isBlank(filename) || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private static BizException badRequest(String message) {
        return new BizException(ApiErrorCode.BAD_REQUEST, message);
    }

    private static BizException internalError(String message) {
        return new BizException(ApiErrorCode.INTERNAL_ERROR, message);
    }

    public record StoredFile(String url, String originalFilename, String contentType, long size) {
    }
}
