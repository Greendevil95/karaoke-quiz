package com.example.karaoke.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class FileUtils {
    private static final String APP_ROOT = System.getProperty("user.dir");
    private static final String VIDEOS_DIR = "videos";
    
    public static String getVideosDirectory() {
        return Paths.get(APP_ROOT, VIDEOS_DIR).toString();
    }
    
    public static String copyVideoFile(File sourceFile) throws IOException {
        // Создаем директорию для видео, если её нет
        Path videosDir = Paths.get(getVideosDirectory());
        if (!Files.exists(videosDir)) {
            Files.createDirectories(videosDir);
        }
        
        // Генерируем уникальное имя файла
        String fileName = System.currentTimeMillis() + "_" + sourceFile.getName();
        Path targetPath = videosDir.resolve(fileName);
        
        // Копируем файл
        Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        
        return targetPath.toString();
    }
    
    public static String copyImageFile(File sourceFile) throws IOException {
        // Создаем директорию для изображений, если её нет
        Path imagesDir = Paths.get(APP_ROOT, "images");
        if (!Files.exists(imagesDir)) {
            Files.createDirectories(imagesDir);
        }
        
        // Генерируем уникальное имя файла
        String fileName = System.currentTimeMillis() + "_" + sourceFile.getName();
        Path targetPath = imagesDir.resolve(fileName);
        
        // Копируем файл
        Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        
        return targetPath.toString();
    }

    public static String copyMusicFile(File sourceFile) throws IOException {
        Path audioDir = Paths.get(APP_ROOT, "audio");
        if (!Files.exists(audioDir)) {
            Files.createDirectories(audioDir);
        }
        String fileName = System.currentTimeMillis() + "_" + sourceFile.getName();
        Path targetPath = audioDir.resolve(fileName);
        Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        return targetPath.toString();
    }
}
