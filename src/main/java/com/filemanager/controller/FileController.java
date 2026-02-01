package com.filemanager.controller;

import com.filemanager.model.FileMetadata;
import com.filemanager.service.FileService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class FileController {

    @Autowired
    private FileService fileService;

    @GetMapping("/files")
    public ResponseEntity<List<FileMetadata>> listFiles(@RequestParam(required = false, defaultValue = "") String path) {
        try {
            String normalizedPath = path.isEmpty() ? "" : path;
            List<FileMetadata> files = fileService.listFiles(normalizedPath);
            return ResponseEntity.ok(files);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/files/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "path", required = false, defaultValue = "") String path) {
        try {
            String fileName = file.getOriginalFilename();
            if (fileName == null || fileName.isEmpty()) {
                return ResponseEntity.badRequest().body("File name is required");
            }
            String targetPath = path.isEmpty() ? fileName : path + "/" + fileName;
            FileMetadata metadata = fileService.uploadFile(targetPath, file);
            return ResponseEntity.ok(metadata);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to upload file: " + e.getMessage());
        }
    }

    @GetMapping("/files/download/**")
    public ResponseEntity<Resource> downloadFile(HttpServletRequest request) {
        try {
            String path = extractPath(request, "/api/files/download/");
            byte[] fileContent = fileService.downloadFile(path);
            ByteArrayResource resource = new ByteArrayResource(fileContent);
            String fileName = path.substring(path.lastIndexOf("/") + 1);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(fileContent.length)
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/files/**")
    public ResponseEntity<?> deleteFile(HttpServletRequest request) {
        try {
            String path = extractPath(request, "/api/files/");
            fileService.deleteFile(path);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to delete file: " + e.getMessage());
        }
    }

    @GetMapping("/files/search")
    public ResponseEntity<List<FileMetadata>> searchFiles(
            @RequestParam(required = false, defaultValue = "") String path,
            @RequestParam String fileName,
            @RequestParam(required = false, defaultValue = "false") boolean recursive) {
        try {
            String normalizedPath = path.isEmpty() ? "" : path;
            List<FileMetadata> results = fileService.searchFiles(normalizedPath, fileName, recursive);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/directories")
    public ResponseEntity<?> createDirectory(@RequestBody DirectoryRequest request) {
        try {
            fileService.createDirectory(request.getPath());
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to create directory: " + e.getMessage());
        }
    }

    @DeleteMapping("/directories/**")
    public ResponseEntity<?> deleteDirectory(HttpServletRequest request) {
        try {
            String path = extractPath(request, "/api/directories/");
            fileService.deleteDirectory(path);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to delete directory: " + e.getMessage());
        }
    }

    private String extractPath(HttpServletRequest request, String prefix) {
        String uri = request.getRequestURI();
        if (uri.startsWith(prefix)) {
            return uri.substring(prefix.length());
        }
        return "";
    }

    public static class DirectoryRequest {
        private String path;

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }
    }
}
