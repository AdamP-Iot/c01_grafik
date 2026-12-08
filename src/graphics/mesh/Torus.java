package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public class Torus extends Solid {
    public Torus() {
        super(
                new VertexBuffer(getVertices()),
                new IndexBuffer(getIndices())
        );
    }

    private static Point3D[] getVertices() {
        Point3D[] vertices = new Point3D[12 * 8];
        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 8; j++) {
                double u = 2 * Math.PI * i / 12;
                double v = 2 * Math.PI * j / 8;
                double d = 0.6 + 0.2 * Math.cos(v);
                vertices[i * 8 + j] = new Point3D(d * Math.cos(u), d * Math.sin(u), 0.2 * Math.sin(v));
            }
        }
        return vertices;
    }

    private static int[] getIndices() {
        int[] indices = new int[12 * 8 * 4];
        int k = 0;
        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 8; j++) {
                indices[k++] = i * 8 + j;
                indices[k++] = i * 8 + (j + 1) % 8;
                indices[k++] = i * 8 + j;
                indices[k++] = (i + 1) % 12 * 8 + j;
            }
        }
        return indices;
    }
}
