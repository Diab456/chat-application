package com.chatapp.chat_application.infrastructure.adapter.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileStorageAdapter {
    
    private static final String UPLOAD_DIR = "uploads";
    
    public String storeFile(byte[] fileData, String fileName) {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            Path filePath = uploadPath.resolve(fileName);
            Files.write(filePath, fileData);
            
            log.info("File stored successfully: {}", fileName);
            return filePath.toString();
        } catch (IOException e) {
            log.error("Error storing file: {}", fileName, e);
            throw new RuntimeException("Failed to store file", e);
        }
    }
    
    public byte[] retrieveFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            byte[] fileData = Files.readAllBytes(path);
            log.info("File retrieved successfully: {}", filePath);
            return fileData;
        } catch (IOException e) {
            log.error("Error retrieving file: {}", filePath, e);
            throw new RuntimeException("Failed to retrieve file", e);
        }
    }
    
    public void deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            Files.deleteIfExists(path);
            log.info("File deleted successfully: {}", filePath);
        } catch (IOException e) {
            log.error("Error deleting file: {}", filePath, e);
            throw new RuntimeException("Failed to delete file", e);
        }
    }
    
    public boolean fileExists(String filePath) {
        Path path = Paths.get(filePath);
        return Files.exists(path);
    }
    
    public long getFileSize(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.size(path);
        } catch (IOException e) {
            log.error("Error getting file size: {}", filePath, e);
            return 0;
        }
    }
    
    public void copyFile(String sourcePath, String destinationPath) {
        try {
            Path source = Paths.get(sourcePath);
            Path destination = Paths.get(destinationPath);
            Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
            log.info("File copied from {} to {}", sourcePath, destinationPath);
        } catch (IOException e) {
            log.error("Error copying file from {} to {}", sourcePath, destinationPath, e);
            throw new RuntimeException("Failed to copy file", e);
        }
    }
    
    public void moveFile(String sourcePath, String destinationPath) {
        try {
            Path source = Paths.get(sourcePath);
            Path destination = Paths.get(destinationPath);
            Files.move(source, destination, StandardCopyOption.REPLACE_EXISTING);
            log.info("File moved from {} to {}", sourcePath, destinationPath);
        } catch (IOException e) {
            log.error("Error moving file from {} to {}", sourcePath, destinationPath, e);
            throw new RuntimeException("Failed to move file", e);
        }
    }
}