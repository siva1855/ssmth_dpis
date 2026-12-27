package com.ssmth.dpis.common.filehandling;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ssmth.dpis.common.exception.FileHandlingException;
import com.ssmth.dpis.common.util.EncryptAndDecryptUtils;

@Controller
public class FilePreviewController {

	private static final Logger logger = LoggerFactory.getLogger(FilePreviewController.class);
	public static final String PREVIEW_URI_PREFIX = "/preview/";

	@Value("${file.upload.basepath}")
	private String basePath;

	/**
	 * Streams a stored file inline for browser preview using an encrypted path token. Example: {@code /preview/<encryptedToken>}
	 */
	@GetMapping(PREVIEW_URI_PREFIX + "{token}")
	public ResponseEntity<?> previewFile(@PathVariable("token") String token) {
		try {
			if (token == null || token.isBlank()) {
				return ResponseEntity.badRequest().body("File preview token is required.");
			}

			String decryptedPath = decryptToken(token);
			Path targetFile = resolvePhysicalPath(decryptedPath);
			if (targetFile == null || !Files.exists(targetFile) || !Files.isRegularFile(targetFile)) {
				logger.warn("Preview requested for missing file: {}", decryptedPath);
				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Requested file was not found.");
			}

			Resource resource = new UrlResource(targetFile.toUri());
			MediaType mediaType = resolveMediaType(targetFile);

			return ResponseEntity.ok()
					.contentType(mediaType)
					.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + targetFile.getFileName().toString() + "\"")
					.body(resource);
		} catch (FileHandlingException e) {
			logger.warn("File preview validation error: {}", e.getMessage());
			return ResponseEntity.badRequest().body(e.getMessage());
		} catch (IOException e) {
			logger.error("I/O error while previewing file: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Unable to read the requested file. Please try again.");
		} catch (Exception e) {
			logger.error("Unexpected error while previewing file: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Unexpected error occurred while previewing the file.");
		}
	}

	/**
	 * Reads the bytes of a stored file given its encrypted {@code /preview/<token>}
	 * URL or relative path inside {@code file.upload.basepath}.
	 */
	public byte[] getFileBytes(String filePath) {
		if (filePath == null || filePath.isBlank()) {
			throw new FileHandlingException("File path is required to read file content.");
		}
		Path targetFile = resolvePhysicalPath(filePath);
		if (targetFile == null || !Files.exists(targetFile) || !Files.isRegularFile(targetFile)) {
			throw new FileHandlingException("File not found on server.");
		}
		try {
			return Files.readAllBytes(targetFile);
		} catch (IOException e) {
			logger.error("Failed to read file bytes from '{}': {}", targetFile, e.getMessage(), e);
			throw new FileHandlingException("Failed to read file content from server.", e);
		}
	}

	/**
	 * Converts a relative path into an encrypted {@code /preview/<token>} URI.
	 */
	public String toPreviewUrl(String filePath) {
		if (filePath == null || filePath.isBlank()) {
			return null;
		}
		String trimmed = filePath.trim();
		if (trimmed.startsWith(PREVIEW_URI_PREFIX)) {
			return trimmed;
		}
		String relativePath = stripKnownPrefixes(trimmed);
		return PREVIEW_URI_PREFIX + encryptPath(relativePath);
	}

	/**
	 * Encrypts a relative file path using {@link EncryptAndDecryptUtils} and
	 * converts it to a URL-safe token.
	 */
	public static String encryptPath(String relativePath) {
		if (relativePath == null || relativePath.isBlank()) {
			throw new FileHandlingException("Cannot encrypt an empty file path.");
		}
		try {
			String encrypted = EncryptAndDecryptUtils.encrypt(relativePath);
			return encrypted.replace('+', '-').replace('/', '_').replace("=", "");
		} catch (Exception e) {
			logger.error("Error encrypting file preview path: {}", e.getMessage(), e);
			throw new FileHandlingException("Failed to generate secure file preview URL.", e);
		}
	}

	/**
	 * Decrypts a URL-safe token produced by {@link #encryptPath(String)} using
	 * {@link EncryptAndDecryptUtils}.
	 */
	public static String decryptToken(String token) {
		if (token == null || token.isBlank()) {
			throw new FileHandlingException("File token is missing or empty.");
		}
		try {
			String base64 = token.replace('-', '+').replace('_', '/');
			int pad = (4 - (base64.length() % 4)) % 4;
			if (pad > 0) {
				base64 = base64 + "=".repeat(pad);
			}
			return EncryptAndDecryptUtils.decrypt(base64);
		} catch (Exception e) {
			logger.warn("Invalid encrypted file token: {}", e.getMessage());
			throw new FileHandlingException("Invalid or corrupted file link.", e);
		}
	}

	Path resolvePhysicalPath(String filePath) {
		if (basePath == null || basePath.isBlank()) {
			throw new FileHandlingException("File upload base path is not configured (file.upload.basepath).");
		}
		if (filePath == null || filePath.isBlank()) {
			throw new FileHandlingException("File path is missing or empty.");
		}
		String relativePath = stripKnownPrefixes(filePath);
		Path baseDir = Paths.get(basePath).toAbsolutePath().normalize();
		Path resolved = baseDir.resolve(relativePath).normalize();
		if (!resolved.startsWith(baseDir)) {
			logger.warn("Attempted path traversal blocked for path: {}", relativePath);
			throw new FileHandlingException("Access denied: invalid file path.");
		}
		return resolved;
	}

	private String stripKnownPrefixes(String filePath) {
		String normalized = filePath.replace("\\", "/").trim();
		if (normalized.startsWith(PREVIEW_URI_PREFIX)) {
			String token = normalized.substring(PREVIEW_URI_PREFIX.length());
			return decryptToken(token).replace("\\", "/");
		} else if (normalized.startsWith("/")) {
			return normalized.substring(1);
		}
		return normalized;
	}

	private MediaType resolveMediaType(Path targetFile) {
		try {
			String probed = Files.probeContentType(targetFile);
			if (probed != null && !probed.isBlank()) {
				return MediaType.parseMediaType(probed);
			}
		} catch (Exception ignored) {
		}

		String name = targetFile.getFileName().toString().toLowerCase(Locale.ROOT);
		if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
			return MediaType.IMAGE_JPEG;
		} else if (name.endsWith(".png")) {
			return MediaType.IMAGE_PNG;
		} else if (name.endsWith(".pdf")) {
			return MediaType.APPLICATION_PDF;
		} else if (name.endsWith(".xls")) {
			return MediaType.parseMediaType("application/vnd.ms-excel");
		} else if (name.endsWith(".xlsx")) {
			return MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
		}
		return MediaType.APPLICATION_OCTET_STREAM;
	}

}
