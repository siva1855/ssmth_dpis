package com.ssmth.dpis.common.filehandling;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.ssmth.dpis.common.exception.FileHandlingException;

@Component
public class FileUploadController {

	private static final Logger logger = LoggerFactory.getLogger(FileUploadController.class);
	private static final DateTimeFormatter FILE_TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
	private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "pdf", "xls", "xlsx");
	private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "application/pdf",
			"application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

	@Value("${file.upload.basepath}")
	private String basePath;

	/**
	 * Stores an uploaded file under {@code <file.upload.basepath>/<subDir>} with a
	 * dynamic timestamped name and returns its relative storage path.
	 */
	public String uploadFile(MultipartFile file, String subDir) {
		return uploadFile(file, subDir, null);
	}

	/**
	 * Stores an uploaded file under {@code <file.upload.basepath>/<subDir>} using
	 * the format {@code <fileNamePrefix>_<yyyyMMddHHmmssSSS>.<ext>} and returns its
	 * relative storage path.
	 */
	public String uploadFile(MultipartFile file, String subDir, String fileNamePrefix) {
		if (basePath == null || basePath.isBlank()) {
			throw new FileHandlingException("File upload base path is not configured (file.upload.basepath).");
		}
		if (file == null || file.isEmpty()) {
			throw new FileHandlingException("Please select a non-empty file to upload.");
		}

		validateFileType(file);

		String originalName = file.getOriginalFilename();
		String cleanSubDir = (subDir == null ? "" : subDir.replace("\\", "/").replaceAll("^/+|/+$", ""));

		try {
			Path baseDir = Paths.get(basePath).toAbsolutePath().normalize();
			Path targetDir = cleanSubDir.isEmpty() ? baseDir : baseDir.resolve(cleanSubDir).normalize();

			if (!targetDir.startsWith(baseDir)) {
				logger.warn("Blocked invalid upload directory: {}", subDir);
				throw new FileHandlingException("Invalid upload directory specified: " + subDir);
			}

			Files.createDirectories(targetDir);

			String extension = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
			String sanitizedPrefix = sanitizeFilePrefix(fileNamePrefix, originalName);
			String timestamp = LocalDateTime.now().format(FILE_TIMESTAMP_FORMATTER);
			String storedFileName = sanitizedPrefix + "_" + timestamp + "." + extension;
			Path targetFile = targetDir.resolve(storedFileName).normalize();

			if (!targetFile.startsWith(baseDir)) {
				logger.warn("Blocked invalid target file path: {}", storedFileName);
				throw new FileHandlingException("Invalid target file path generated for: " + originalName);
			}

			Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
			logger.info("Stored file at: {}", targetFile);

			return cleanSubDir.isEmpty() ? storedFileName : cleanSubDir + "/" + storedFileName;
		} catch (FileHandlingException e) {
			throw e;
		} catch (IOException e) {
			logger.error("Failed to store uploaded file '{}': {}", originalName, e.getMessage(), e);
			throw new FileHandlingException("Failed to upload file '" + originalName + "'. Please try again.", e);
		} catch (Exception e) {
			logger.error("Unexpected error while uploading file '{}': {}", originalName, e.getMessage(), e);
			throw new FileHandlingException("Unexpected error occurred while uploading file '" + originalName + "'.",
					e);
		}
	}

	private String sanitizeFilePrefix(String fileNamePrefix, String originalName) {
		String raw = (fileNamePrefix != null && !fileNamePrefix.isBlank())
				? fileNamePrefix
				: originalName.substring(0, originalName.lastIndexOf('.'));
		String cleaned = raw.trim().replaceAll("[^a-zA-Z0-9]+", "_").replaceAll("^_+|_+$", "");
		return cleaned.isEmpty() ? "file" : cleaned;
	}

	private void validateFileType(MultipartFile file) {
		String originalName = file.getOriginalFilename();
		if (originalName == null || !originalName.contains(".")) {
			throw new FileHandlingException(
					"File extension is required. Allowed formats: jpg, jpeg, png, pdf, xls, xlsx.");
		}

		String extension = originalName.substring(originalName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
		if (!ALLOWED_EXTENSIONS.contains(extension)) {
			throw new FileHandlingException(
					"Invalid file format '." + extension + "'. Allowed formats: jpg, jpeg, png, pdf, xls, xlsx.");
		}

		String contentType = file.getContentType();
		if (contentType != null && !contentType.isBlank()
				&& !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
			throw new FileHandlingException("Invalid file content type '" + contentType
					+ "'. Allowed formats: jpg, jpeg, png, pdf, xls, xlsx.");
		}
	}

}
