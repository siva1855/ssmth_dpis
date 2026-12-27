package com.ssmth.dpis.common.filehandling;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ssmth.dpis.common.exception.FileHandlingException;

@Controller
public class FileDeleteController {

	private static final Logger logger = LoggerFactory.getLogger(FileDeleteController.class);
	public static final String DELETE_URI_PREFIX = "/deleteFile/";

	@Value("${file.upload.basepath}")
	private String basePath;

	/**
	 * Deletes a stored file using an encrypted path token. Uses GET/POST because
	 * HTTP DELETE is denied in SpringSecurityConfiguration. Example:
	 * {@code /deleteFile/<encryptedToken>}
	 */
	@RequestMapping(value = DELETE_URI_PREFIX + "{token}", method = { RequestMethod.GET, RequestMethod.POST })
	@ResponseBody
	public ResponseEntity<Map<String, Object>> deleteFile(@PathVariable("token") String token) {
		try {
			if (token == null || token.isBlank()) {
				return ResponseEntity.badRequest()
						.body(Map.of("deleted", false, "message", "File delete token is required."));
			}

			String decryptedPath = FilePreviewController.decryptToken(token);
			boolean deleted = deletePhysicalFile(decryptedPath);
			if (deleted) {
				return ResponseEntity.ok(Map.of("deleted", true, "message", "File deleted successfully."));
			}
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("deleted", false, "message", "Requested file was not found."));
		} catch (FileHandlingException e) {
			logger.warn("File delete error: {}", e.getMessage());
			return ResponseEntity.badRequest().body(Map.of("deleted", false, "message", e.getMessage()));
		} catch (Exception e) {
			logger.error("Unexpected error while deleting file: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Map.of("deleted", false, "message", "Unexpected error occurred while deleting the file."));
		}
	}

	/**
	 * Deletes a physical file from disk if it exists. Supports encrypted
	 * {@code /preview/<token>} URLs, {@code /deleteFile/<token>} URLs, and relative
	 * paths inside {@code file.upload.basepath}.
	 */
	public boolean deletePhysicalFile(String filePath) {
		if (filePath == null || filePath.isBlank()) {
			logger.warn("Delete requested with an empty file path.");
			return false;
		}
		try {
			Path targetFile = resolvePhysicalPath(filePath);
			if (targetFile != null && Files.deleteIfExists(targetFile)) {
				logger.info("Deleted file at: {}", targetFile);
				return true;
			}
			logger.warn("File to delete does not exist: {}", targetFile);
			return false;
		} catch (FileHandlingException e) {
			logger.warn("Cannot delete file '{}': {}", filePath, e.getMessage());
			return false;
		} catch (IOException e) {
			logger.error("I/O error while deleting file '{}': {}", filePath, e.getMessage(), e);
			return false;
		}
	}

	private Path resolvePhysicalPath(String filePath) {
		if (basePath == null || basePath.isBlank()) {
			throw new FileHandlingException("File upload base path is not configured (file.upload.basepath).");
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
		if (normalized.startsWith(FilePreviewController.PREVIEW_URI_PREFIX)) {
			String token = normalized.substring(FilePreviewController.PREVIEW_URI_PREFIX.length());
			return FilePreviewController.decryptToken(token).replace("\\", "/");
		} else if (normalized.startsWith(DELETE_URI_PREFIX)) {
			String token = normalized.substring(DELETE_URI_PREFIX.length());
			return FilePreviewController.decryptToken(token).replace("\\", "/");
		} else if (normalized.startsWith("/")) {
			return normalized.substring(1);
		}
		return normalized;
	}

}
