package com.cgvsu.objwriter;

import com.cgvsu.model.Model;

import java.util.Objects;

public class ObjModelWriter implements ModelWriter {
    private final ModelSerializer serializer;
    private final TextWriter textWriter;

    public ObjModelWriter(ModelSerializer serializer, TextWriter textWriter) {
        this.serializer = Objects.requireNonNull(serializer, "ModelSerializer cannot be null.");
        this.textWriter = Objects.requireNonNull(textWriter, "TextWriter cannot be null.");
    }

    @Override
    public void write(Model model, String destination) {
        if (destination == null || destination.isBlank()) {
            throw new ObjWriterException("Destination cannot be null or empty.");
        }

        String serializedModel = serializer.serialize(model);
        textWriter.write(destination, serializedModel);
    }
}
