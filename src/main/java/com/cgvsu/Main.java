package com.cgvsu;

import com.cgvsu.model.Model;
import com.cgvsu.objreader.ObjReader;
import com.cgvsu.objwriter.FileTextWriter;
import com.cgvsu.objwriter.ModelSerializer;
import com.cgvsu.objwriter.ModelValidator;
import com.cgvsu.objwriter.ModelWriter;
import com.cgvsu.objwriter.ObjModelSerializer;
import com.cgvsu.objwriter.ObjModelValidator;
import com.cgvsu.objwriter.ObjModelWriter;
import com.cgvsu.objwriter.TextWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        Path inputPath = Path.of("models/Cube.obj");
        String fileContent = Files.readString(inputPath);
        Model originalModel = ObjReader.read(fileContent);

        ModelValidator validator = new ObjModelValidator();
        ModelSerializer serializer = new ObjModelSerializer(validator);
        TextWriter textWriter = new FileTextWriter();
        ModelWriter modelWriter = new ObjModelWriter(serializer, textWriter);

        String outputFileName = "model_out.obj";
        modelWriter.write(originalModel, outputFileName);

        String writtenContent = Files.readString(Path.of(outputFileName));
        Model reloadedModel = ObjReader.read(writtenContent);

        System.out.println("Исходная модель -> вершины: " + originalModel.vertices.size()
                + ", текстурные координаты: " + originalModel.textureVertices.size()
                + ", нормали: " + originalModel.normals.size()
                + ", полигоны: " + originalModel.polygons.size());

        System.out.println("Сохранённая модель -> вершины: " + reloadedModel.vertices.size()
                + ", текстурные координаты: " + reloadedModel.textureVertices.size()
                + ", нормали: " + reloadedModel.normals.size()
                + ", полигоны: " + reloadedModel.polygons.size());
    }
}
