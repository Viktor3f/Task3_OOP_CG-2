package com.cgvsu.objwriter;

import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.util.List;
import java.util.Objects;

public class ObjModelSerializer implements ModelSerializer {
    private final ModelValidator validator;

    public ObjModelSerializer(ModelValidator validator) {
        this.validator = Objects.requireNonNull(validator, "ModelValidator cannot be null.");
    }

    @Override
    public String serialize(Model model) {
        validator.validate(model);

        StringBuilder sb = new StringBuilder();
        appendVertices(model.vertices, sb);
        appendTextureVertices(model.textureVertices, sb);
        appendNormals(model.normals, sb);
        appendPolygons(model.polygons, sb);
        return sb.toString();
    }

    private void appendVertices(List<Vector3f> vertices, StringBuilder sb) {
        if (vertices == null) {
            return;
        }
        for (Vector3f vertex : vertices) {
            appendVector3("v", vertex, sb);
        }
    }

    private void appendTextureVertices(List<Vector2f> textureVertices, StringBuilder sb) {
        if (textureVertices == null) {
            return;
        }
        for (Vector2f vt : textureVertices) {
            sb.append("vt ")
                    .append(vt.getX()).append(" ")
                    .append(vt.getY()).append("\n");
        }
    }

    private void appendNormals(List<Vector3f> normals, StringBuilder sb) {
        if (normals == null) {
            return;
        }
        for (Vector3f normal : normals) {
            appendVector3("vn", normal, sb);
        }
    }

    private void appendVector3(String token, Vector3f vector, StringBuilder sb) {
        sb.append(token).append(" ")
                .append(vector.getX()).append(" ")
                .append(vector.getY()).append(" ")
                .append(vector.getZ()).append("\n");
    }

    private void appendPolygons(List<Polygon> polygons, StringBuilder sb) {
        if (polygons == null) {
            return;
        }
        for (Polygon polygon : polygons) {
            appendPolygon(polygon, sb);
        }
    }

    private void appendPolygon(Polygon polygon, StringBuilder sb) {
        List<Integer> vertexIndices = polygon.getVertexIndices();
        List<Integer> textureIndices = polygon.getTextureVertexIndices();
        List<Integer> normalIndices = polygon.getNormalIndices();

        boolean hasTextures = textureIndices != null && !textureIndices.isEmpty();
        boolean hasNormals = normalIndices != null && !normalIndices.isEmpty();

        sb.append("f");
        for (int i = 0; i < vertexIndices.size(); i++) {
            Integer textureIndex = hasTextures ? textureIndices.get(i) : null;
            Integer normalIndex = hasNormals ? normalIndices.get(i) : null;
            appendPolygonVertex(vertexIndices.get(i), textureIndex, normalIndex, sb);
        }
        sb.append("\n");
    }

    private void appendPolygonVertex(int vertexIndex, Integer textureIndex, Integer normalIndex, StringBuilder sb) {
        sb.append(" ").append(vertexIndex + 1);

        if (textureIndex != null && normalIndex != null) {
            sb.append("/")
                    .append(textureIndex + 1)
                    .append("/")
                    .append(normalIndex + 1);
        } else if (textureIndex != null) {
            sb.append("/").append(textureIndex + 1);
        } else if (normalIndex != null) {
            sb.append("//").append(normalIndex + 1);
        }
    }
}
