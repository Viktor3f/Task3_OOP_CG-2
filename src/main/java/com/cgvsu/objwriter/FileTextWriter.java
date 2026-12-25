package com.cgvsu.objwriter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileTextWriter implements TextWriter {

    @Override
    public void write(String destination, String content) {
        if (destination == null || destination.isBlank()) {
            throw new ObjWriterException("File name cannot be null or empty.");
        }
        if (content == null) {
            throw new ObjWriterException("Content cannot be null.");
        }

        try {
            Files.writeString(Path.of(destination), content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ObjWriterException("Failed to write file '" + destination + "': " + e.getMessage(), e);
        }
    }
}
