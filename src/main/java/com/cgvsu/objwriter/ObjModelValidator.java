package com.cgvsu.objwriter;

import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import java.util.List;

public class ObjModelValidator implements ModelValidator {

    @Override
    public void validate(Model model) {
        if (model == null) {
            throw new ObjWriterException("Model cannot be null.");
        }

        validateListElementsNotNull(model.vertices, "Vertex");
        validateListElementsNotNull(model.textureVertices, "Texture vertex");
        validateListElementsNotNull(model.normals, "Normal");
        validatePolygons(model.polygons);
    }

    private <T> void validateListElementsNotNull(List<T> elements, String elementName) {
        if (elements == null) {
            return;
        }
        for (T element : elements) {
            if (element == null) {
                throw new ObjWriterException(elementName + " cannot be null.");
            }
        }
    }

    private void validatePolygons(List<Polygon> polygons) {
        if (polygons == null) {
            return;
        }
        for (Polygon polygon : polygons) {
            if (polygon == null) {
                throw new ObjWriterException("Polygon cannot be null.");
            }

            List<Integer> vertexIndices = polygon.getVertexIndices();
            List<Integer> textureIndices = polygon.getTextureVertexIndices();
            List<Integer> normalIndices = polygon.getNormalIndices();

            if (vertexIndices == null || vertexIndices.size() < 3) {
                throw new ObjWriterException("Polygon must have at least 3 vertices.");
            }

            validateIndices(vertexIndices, "Vertex");

            if (textureIndices != null && !textureIndices.isEmpty()) {
                if (textureIndices.size() != vertexIndices.size()) {
                    throw new ObjWriterException("Texture indices count does not match vertex indices count.");
                }
                validateIndices(textureIndices, "Texture");
            }

            if (normalIndices != null && !normalIndices.isEmpty()) {
                if (normalIndices.size() != vertexIndices.size()) {
                    throw new ObjWriterException("Normal indices count does not match vertex indices count.");
                }
                validateIndices(normalIndices, "Normal");
            }
        }
    }

    private void validateIndices(List<Integer> indices, String indexType) {
        for (Integer index : indices) {
            if (index == null || index < 0) {
                throw new ObjWriterException(indexType + " index cannot be null or negative.");
            }
        }
    }
}
