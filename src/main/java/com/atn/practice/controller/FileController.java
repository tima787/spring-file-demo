package com.atn.practice.controller;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Duration;

import org.apache.logging.log4j.message.AsynchronouslyFormattable;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/file")
@Tag(name = "File Controller", description = "APIs for uploading and downloading files")
public class FileController {

	@PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@Operation(summary = "Upload File", description = "Uploads large files.") //
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully uploaded the file"),
        @ApiResponse(responseCode = "404", description = "File not found")
    })
	public ResponseEntity<String> uploadFile(@RequestParam MultipartFile file) {
	    Path filePath = Paths.get("uploads/" + file.getOriginalFilename());

	    try (InputStream inputStream = file.getInputStream();
	         OutputStream outputStream = Files.newOutputStream(filePath, StandardOpenOption.CREATE)) {
	        byte[] buffer = new byte[8192];
	        int bytesRead;
	        while ((bytesRead = inputStream.read(buffer)) != -1) {
	            outputStream.write(buffer, 0, bytesRead);
	        }
	    } catch (IOException e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error saving file");
	    }

	    return ResponseEntity.ok("File uploaded successfully");
	}
	
	@GetMapping("/download")
	@Operation(summary = "Download File", description = "Downloads large files.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully downloaded the file"),
        @ApiResponse(responseCode = "404", description = "File not found")
    })
	public ResponseEntity<Resource> downloadFile(@RequestParam String filename) throws IOException {
	    Path filePath = Paths.get("uploads/"+filename);
	    Resource resource = new FileSystemResource(filePath.toFile());
	    return ResponseEntity.ok()
	            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="+filePath.getFileName())
	            .contentType(MediaType.APPLICATION_OCTET_STREAM)
	            .contentLength(filePath.toFile().length())
	            .cacheControl(CacheControl.maxAge(Duration.ofMinutes(2)))
	            .body(resource);
	}
	
}
