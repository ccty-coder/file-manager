package com.filemanager.service.impl;

import com.filemanager.exception.FileOperationException;
import com.filemanager.model.DirectoryNode;
import com.filemanager.model.FileMetadata;
import com.filemanager.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class FileServiceImpl implements FileService {

    @Value("${file.storage.base-path}")
    private String basePath;

    @Override
    public FileMetadata uploadFile(String path, MultipartFile file) {
        try {
            Path targetPath = resolvePath(path);
            Files.createDirectories(targetPath.getParent());
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return getFileMetadata(targetPath);
        } catch (IOException e) {
            throw new FileOperationException("Failed to upload file: " + e.getMessage(), e);
        }
    }

    @Override
    public byte[] downloadFile(String path) {
        try {
            Path targetPath = resolvePath(path);
            if (!Files.exists(targetPath)) {
                throw new FileOperationException("File not found: " + path);
            }
            if (Files.isDirectory(targetPath)) {
                throw new FileOperationException("Cannot download directory: " + path);
            }
            return Files.readAllBytes(targetPath);
        } catch (IOException e) {
            throw new FileOperationException("Failed to download file: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteFile(String path) {
        try {
            Path targetPath = resolvePath(path);
            if (!Files.exists(targetPath)) {
                throw new FileOperationException("File not found: " + path);
            }
            deleteRecursively(targetPath);
        } catch (IOException e) {
            throw new FileOperationException("Failed to delete file: " + e.getMessage(), e);
        }
    }

    @Override
    public List<FileMetadata> listFiles(String path) throws Exception {
        Path targetPath = resolvePath(path);
        if (!Files.exists(targetPath)) {
            throw new FileOperationException("Directory not found: " + path);
        }
        if (!Files.isDirectory(targetPath)) {
            throw new FileOperationException("Path is not a directory: " + path);
        }
        try (Stream<Path> stream = Files.list(targetPath)) {
            return stream
                .map(this::getFileMetadata)
                .collect(Collectors.toList());
        }
    }

    @Override
    public DirectoryNode traverseDirectory(String path, int maxDepth) {
        try {
            Path targetPath = resolvePath(path);
            if (!Files.exists(targetPath)) {
                throw new FileOperationException("Directory not found: " + path);
            }
            if (!Files.isDirectory(targetPath)) {
                throw new FileOperationException("Path is not a directory: " + path);
            }
            return buildDirectoryTree(targetPath, maxDepth);
        } catch (IOException e) {
            throw new FileOperationException("Failed to traverse directory: " + e.getMessage(), e);
        }
    }

    @Override
    public List<FileMetadata> searchFiles(String path, String fileName, boolean recursive) {
        try {
            Path targetPath = resolvePath(path);
            if (!Files.exists(targetPath)) {
                throw new FileOperationException("Directory not found: " + path);
            }
            List<FileMetadata> results = new ArrayList<>();
            if (recursive) {
                searchRecursively(targetPath, fileName, results);
            } else {
                try (Stream<Path> stream = Files.list(targetPath)) {
                    stream.filter(p -> p.getFileName().toString().contains(fileName))
                        .forEach(p -> results.add(getFileMetadata(p)));
                }
            }
            return results;
        } catch (IOException e) {
            throw new FileOperationException("Failed to search files: " + e.getMessage(), e);
        }
    }

    @Override
    public void createDirectory(String path) {
        try {
            Path targetPath = resolvePath(path);
            Files.createDirectories(targetPath);
        } catch (IOException e) {
            throw new FileOperationException("Failed to create directory: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteDirectory(String path) {
        try {
            Path targetPath = resolvePath(path);
            if (!Files.exists(targetPath)) {
                throw new FileOperationException("Directory not found: " + path);
            }
            if (!Files.isDirectory(targetPath)) {
                throw new FileOperationException("Path is not a directory: " + path);
            }
            deleteRecursively(targetPath);
        } catch (IOException e) {
            throw new FileOperationException("Failed to delete directory: " + e.getMessage(), e);
        }
    }

    private Path resolvePath(String path) {
        String normalizedPath = path.replace("\\", "/");
        Path resolved = Paths.get(basePath, normalizedPath).normalize();
        if (!resolved.startsWith(Paths.get(basePath).normalize())) {
            throw new FileOperationException("Access denied: path traversal detected");
        }
        return resolved;
    }

    private FileMetadata getFileMetadata(Path path) {
        try {
            java.io.File file = path.toFile();
            return new FileMetadata(
                file.getName(),
                getRelativePath(path),
                file.length(),
                file.isDirectory(),
                LocalDateTime.ofInstant(
                    java.nio.file.Files.getLastModifiedTime(path).toInstant(),
                    ZoneId.systemDefault()
                )
            );
        } catch (IOException e) {
            throw new FileOperationException("Failed to get file metadata: " + e.getMessage(), e);
        }
    }

    private String getRelativePath(Path path) {
        Path base = Paths.get(basePath).normalize();
        Path resolved = path.normalize();
        return base.relativize(resolved).toString().replace("\\", "/");
    }

    private void deleteRecursively(Path path) throws IOException {
        if (Files.isDirectory(path)) {
            try (Stream<Path> stream = Files.list(path)) {
                stream.forEach(child -> {
                    try {
                        deleteRecursively(child);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
        Files.delete(path);
    }

    private DirectoryNode buildDirectoryTree(Path path, int maxDepth) throws IOException {
        FileMetadata metadata = getFileMetadata(path);
        DirectoryNode node = new DirectoryNode(
            metadata.getName(),
            metadata.getPath(),
            metadata.isDirectory(),
            metadata.getSize(),
            metadata.getLastModified()
        );
        if (maxDepth > 0 && metadata.isDirectory()) {
            try (Stream<Path> stream = Files.list(path)) {
                stream.forEach(child -> {
                    try {
                        node.addChild(buildDirectoryTree(child, maxDepth - 1));
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
        return node;
    }

    private void searchRecursively(Path path, String fileName, List<FileMetadata> results) throws IOException {
        try (Stream<Path> stream = Files.walk(path)) {
            stream.filter(p -> p.getFileName().toString().contains(fileName))
                .forEach(p -> results.add(getFileMetadata(p)));
        }
    }
}
