package com.cgvsu.objwriter;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;
import com.cgvsu.objreader.ObjReader;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

class ObjWriterTest {

    private ModelSerializer serializer;

    @BeforeEach
    void setUp() {
        ModelValidator validator = new ObjModelValidator();
        serializer = new ObjModelSerializer(validator);
    }

    @Test
    void testSerializeVerticesTexturesNormalsAndPolygon() {
        Model model = new Model();
        model.vertices.add(new Vector3f(1.0f, 2.0f, 3.0f));
        model.vertices.add(new Vector3f(4.0f, 5.0f, 6.0f));
        model.vertices.add(new Vector3f(7.0f, 8.0f, 9.0f));

        model.textureVertices.add(new Vector2f(0.0f, 1.0f));
        model.normals.add(new Vector3f(0.0f, 0.0f, 1.0f));

        Polygon polygon = new Polygon();
        polygon.setVertexIndices(new ArrayList<>(Arrays.asList(0, 1, 2)));
        polygon.setTextureVertexIndices(new ArrayList<>(Arrays.asList(0, 0, 0)));
        polygon.setNormalIndices(new ArrayList<>(Arrays.asList(0, 0, 0)));
        model.polygons.add(polygon);

        String expected =
                "v 1.0 2.0 3.0\n" +
                "v 4.0 5.0 6.0\n" +
                "v 7.0 8.0 9.0\n" +
                "vt 0.0 1.0\n" +
                "vn 0.0 0.0 1.0\n" +
                "f 1/1/1 2/1/1 3/1/1\n";

        Assertions.assertEquals(expected, serializer.serialize(model));
    }

    @Test
    void testSerializePolygonWithOnlyVertices() {
        Model model = new Model();
        Polygon polygon = new Polygon();
        polygon.setVertexIndices(new ArrayList<>(Arrays.asList(0, 1, 2)));
        model.polygons.add(polygon);

        Assertions.assertEquals("f 1 2 3\n", serializer.serialize(model));
    }

    @Test
    void testSerializePolygonWithVerticesAndTextures() {
        Model model = new Model();
        Polygon polygon = new Polygon();
        polygon.setVertexIndices(new ArrayList<>(Arrays.asList(0, 1, 2)));
        polygon.setTextureVertexIndices(new ArrayList<>(Arrays.asList(2, 1, 0)));
        model.polygons.add(polygon);

        Assertions.assertEquals("f 1/3 2/2 3/1\n", serializer.serialize(model));
    }

    @Test
    void testSerializePolygonWithVerticesAndNormals() {
        Model model = new Model();
        Polygon polygon = new Polygon();
        polygon.setVertexIndices(new ArrayList<>(Arrays.asList(0, 1, 2)));
        polygon.setNormalIndices(new ArrayList<>(Arrays.asList(1, 2, 3)));
        model.polygons.add(polygon);

        Assertions.assertEquals("f 1//2 2//3 3//4\n", serializer.serialize(model));
    }

    @Test
    void testRoundTripWithObjReader() {
        String sourceObj =
                "v 0.0 0.0 0.0\n" +
                "v 1.0 0.0 0.0\n" +
                "v 0.0 1.0 0.0\n" +
                "vt 0.0 0.0\n" +
                "vt 1.0 0.0\n" +
                "vt 0.0 1.0\n" +
                "vn 0.0 0.0 1.0\n" +
                "f 1/1/1 2/2/1 3/3/1\n";

        Model readModel = ObjReader.read(sourceObj);
        String writtenObj = serializer.serialize(readModel);
        Model secondReadModel = ObjReader.read(writtenObj);

        Assertions.assertEquals(readModel.vertices.size(), secondReadModel.vertices.size());
        Assertions.assertEquals(readModel.textureVertices.size(), secondReadModel.textureVertices.size());
        Assertions.assertEquals(readModel.normals.size(), secondReadModel.normals.size());
        Assertions.assertEquals(readModel.polygons.size(), secondReadModel.polygons.size());
    }

    @Test
    void testModelWriterDelegatesToTextWriter() {
        Model model = new Model();
        model.vertices.add(new Vector3f(1.0f, 2.0f, 3.0f));

        AtomicReference<String> capturedDestination = new AtomicReference<>();
        AtomicReference<String> capturedContent = new AtomicReference<>();

        TextWriter inMemoryWriter = (destination, content) -> {
            capturedDestination.set(destination);
            capturedContent.set(content);
        };

        ModelWriter writer = new ObjModelWriter(serializer, inMemoryWriter);
        writer.write(model, "cube.obj");

        Assertions.assertEquals("cube.obj", capturedDestination.get());
        Assertions.assertEquals("v 1.0 2.0 3.0\n", capturedContent.get());
    }

    @Test
    void testFileTextWriterCreatesFile(@TempDir Path tempDir) throws IOException {
        Model model = new Model();
        model.vertices.add(new Vector3f(1.0f, 2.0f, 3.0f));

        Path outFile = tempDir.resolve("out.obj");
        ModelWriter writer = new ObjModelWriter(serializer, new FileTextWriter());
        writer.write(model, outFile.toString());

        Assertions.assertEquals("v 1.0 2.0 3.0\n", Files.readString(outFile));
    }

    @Test
    void testNullModelThrowsException() {
        Assertions.assertThrows(ObjWriterException.class, () -> serializer.serialize(null));
    }

    @Test
    void testInvalidPolygonVertexCountThrowsException() {
        Model model = new Model();
        Polygon polygon = new Polygon();
        model.polygons.add(polygon);

        Assertions.assertThrows(ObjWriterException.class, () -> serializer.serialize(model));
    }

    @Test
    void testBlankDestinationThrowsException() {
        Model model = new Model();
        ModelWriter writer = new ObjModelWriter(serializer, (dest, content) -> {});

        Assertions.assertThrows(ObjWriterException.class, () -> writer.write(model, "   "));
    }
}
