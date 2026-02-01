package com.filemanager.service;

import com.filemanager.model.DirectoryNode;
import com.filemanager.model.FileMetadata;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

    FileMetadata uploadFile(String path, MultipartFile file);

    byte[] downloadFile(String path);

    void deleteFile(String path);

    List<FileMetadata> listFiles(String path) throws Exception;

    DirectoryNode traverseDirectory(String path, int maxDepth);

    List<FileMetadata> searchFiles(String path, String fileName, boolean recursive);

    void createDirectory(String path);

    void deleteDirectory(String path);
}
