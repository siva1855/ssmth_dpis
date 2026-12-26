package com.ssmth.dpis.common.controller;

import java.io.IOException;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/files")
public class FileUploadController {

	private static final Logger logger = LoggerFactory.getLogger(FileUploadController.class);

	@Value("${file.upload.base-path:D:/upload_ssmth_dpis_docs}")
	private String baseUploadPath;

	@PostConstruct
	public void init() {
		try {
			Path basePath = Paths.get(baseUploadPath);
			if (!Files.exists(basePath)) {
				Files.createDirectories(basePath);
				logger.info("Created base upload directory at: {}", basePath.toAbsolutePath());
			} else {
				logger.info("Base upload directory ready at: {}", basePath.toAbsolutePath());
			}
		} catch (IOException e) {
			logger.error("Failed to initialize base upload directory: {}", e.getMessage(), e);
		}
	}

	public String getBaseUploadPath() {
		return baseUploadPath;
	}

	/**
	 * Utility method to store a MultipartFile to the D disk base upload directory.
	 *
	 * @param file       The uploaded file
	 * @param subFolder  Subdirectory (e.g., "ssc/certificates", "ssc/photos")
	 * @return The relative view URL (e.g. "/files/view/ssc/certificates/172945..._cert.pdf")
	 * @throws IOException If file writing fails
	 */
	public String storeFile(MultipartFile file, String subFolder) throws IOException {
		if (file == null || file.isEmpty()) {
			return null;
		}

		String cleanFilename = StringUtils.cleanPath(file.getOriginalFilename());
		String extension = "";
		int extIndex = cleanFilename.lastIndexOf('.');
		if (extIndex > 0) {
			extension = cleanFilename.substring(extIndex);
		}

		String baseName = extIndex > 0 ? cleanFilename.substring(0, extIndex) : cleanFilename;
		baseName = baseName.replaceAll("[^a-zA-Z0-9_-]", "_");
		String uniqueFileName = System.currentTimeMillis() + "_" + baseName + extension;

		Path targetDir = Paths.get(baseUploadPath, subFolder != null ? subFolder : "");
		if (!Files.exists(targetDir)) {
			Files.createDirectories(targetDir);
		}

		Path targetPath = targetDir.resolve(uniqueFileName);
		Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
		logger.info("File successfully saved to D disk: {}", targetPath.toAbsolutePath());

		String relativeSub = (subFolder != null && !subFolder.isBlank())
				? (subFolder.replace('\\', '/') + "/" + uniqueFileName)
				: uniqueFileName;

		return "/files/view/" + relativeSub;
	}

	/**
	 * Deletes a file physically from D disk.
	 *
	 * @param relativeOrViewUrl The view URL or relative path
	 * @return true if deleted, false otherwise
	 */
	public boolean deletePhysicalFile(String relativeOrViewUrl) {
		try {
			Path filePath = resolveSafePath(relativeOrViewUrl);
			if (filePath != null && Files.exists(filePath)) {
				boolean deleted = Files.deleteIfExists(filePath);
				logger.info("Physical file deleted from D disk: {}", filePath.toAbsolutePath());
				return deleted;
			}
		} catch (IOException e) {
			logger.error("Error deleting physical file: {}", e.getMessage(), e);
		}
		return false;
	}

	/**
	 * Reads file bytes directly from D disk.
	 */
	public byte[] getFileBytes(String relativeOrViewUrl) throws IOException {
		Path filePath = resolveSafePath(relativeOrViewUrl);
		if (filePath != null && Files.exists(filePath)) {
			return Files.readAllBytes(filePath);
		}
		return null;
	}

	/**
	 * REST API endpoint to upload a file to D disk.
	 */
	@PostMapping("/upload")
	@ResponseBody
	public ResponseEntity<Map<String, Object>> uploadFile(
			@RequestParam("file") MultipartFile file,
			@RequestParam(value = "folder", defaultValue = "general") String folder) {
		Map<String, Object> response = new HashMap<>();
		if (file == null || file.isEmpty()) {
			response.put("status", "ERROR");
			response.put("message", "File is empty or not provided");
			return ResponseEntity.badRequest().body(response);
		}

		try {
			String viewUrl = storeFile(file, folder);
			response.put("status", "SUCCESS");
			response.put("fileName", file.getOriginalFilename());
			response.put("fileSize", file.getSize());
			response.put("fileType", file.getContentType());
			response.put("filePath", viewUrl);
			return ResponseEntity.ok(response);
		} catch (IOException e) {
			logger.error("File upload failed", e);
			response.put("status", "ERROR");
			response.put("message", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	/**
	 * View / Stream file directly from D disk in browser (inline).
	 * Supports URLs like: /files/view/ssc/certificates/172945_marksheet.pdf
	 */
	@GetMapping("/view/**")
	public ResponseEntity<Resource> viewFile(HttpServletRequest request) {
		String uri = request.getRequestURI();
		int index = uri.indexOf("/files/view/");
		if (index == -1) {
			return ResponseEntity.notFound().build();
		}

		String subPath = uri.substring(index + "/files/view/".length());
		return serveFileInline(subPath);
	}

	/**
	 * Download file directly from D disk (attachment).
	 * Supports URLs like: /files/download/ssc/certificates/172945_marksheet.pdf
	 */
	@GetMapping("/download/**")
	public ResponseEntity<Resource> downloadFile(HttpServletRequest request) {
		String uri = request.getRequestURI();
		int index = uri.indexOf("/files/download/");
		if (index == -1) {
			return ResponseEntity.notFound().build();
		}

		String subPath = uri.substring(index + "/files/download/".length());
		Path filePath = resolveSafePath(subPath);
		if (filePath == null || !Files.exists(filePath)) {
			return ResponseEntity.notFound().build();
		}

		Resource resource = new FileSystemResource(filePath.toFile());
		String originalFileName = filePath.getFileName().toString();
		// Strip leading timestamp if present (e.g. 172945_filename.pdf -> filename.pdf)
		if (originalFileName.contains("_")) {
			originalFileName = originalFileName.substring(originalFileName.indexOf('_') + 1);
		}

		return ResponseEntity.ok()
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + originalFileName + "\"")
				.body(resource);
	}

	/**
	 * Preview file using query parameter: /files/preview?filePath=...
	 */
	@GetMapping("/preview")
	public ResponseEntity<Resource> previewByParam(@RequestParam("filePath") String filePath) {
		return serveFileInline(filePath);
	}

	private ResponseEntity<Resource> serveFileInline(String subPath) {
		Path filePath = resolveSafePath(subPath);
		if (filePath == null || !Files.exists(filePath)) {
			logger.warn("File not found on D disk: {}", subPath);
			return ResponseEntity.notFound().build();
		}

		Resource resource = new FileSystemResource(filePath.toFile());
		String contentType = determineContentType(filePath);

		String fileName = filePath.getFileName().toString();
		if (fileName.contains("_")) {
			fileName = fileName.substring(fileName.indexOf('_') + 1);
		}

		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(contentType))
				.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
				.body(resource);
	}

	/**
	 * Resolve path safely within the base directory to prevent directory traversal.
	 */
	public Path resolveSafePath(String relativeOrViewUrl) {
		if (relativeOrViewUrl == null || relativeOrViewUrl.isBlank()) {
			return null;
		}

		String cleaned = relativeOrViewUrl.trim().replace('\\', '/');
		if (cleaned.startsWith("/files/view/")) {
			cleaned = cleaned.substring("/files/view/".length());
		} else if (cleaned.startsWith("/files/download/")) {
			cleaned = cleaned.substring("/files/download/".length());
		} else if (cleaned.startsWith("/")) {
			cleaned = cleaned.substring(1);
		}

		try {
			Path basePath = Paths.get(baseUploadPath).toAbsolutePath().normalize();
			Path target = basePath.resolve(cleaned).normalize();
			if (!target.startsWith(basePath)) {
				logger.warn("Security warning: Directory traversal attempt blocked for path: {}", relativeOrViewUrl);
				return null;
			}
			return target;
		} catch (Exception e) {
			logger.error("Error resolving path: {}", e.getMessage());
			return null;
		}
	}

	private String determineContentType(Path path) {
		try {
			String contentType = Files.probeContentType(path);
			if (contentType != null) {
				return contentType;
			}
		} catch (IOException ignored) {
		}

		String guessed = URLConnection.guessContentTypeFromName(path.getFileName().toString());
		if (guessed != null) {
			return guessed;
		}

		String name = path.getFileName().toString().toLowerCase();
		if (name.endsWith(".pdf")) {
			return "application/pdf";
		} else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
			return "image/jpeg";
		} else if (name.endsWith(".png")) {
			return "image/png";
		} else if (name.endsWith(".gif")) {
			return "image/gif";
		} else if (name.endsWith(".webp")) {
			return "image/webp";
		}

		return MediaType.APPLICATION_OCTET_STREAM_VALUE;
	}

}
