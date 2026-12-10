package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

public class Curve extends Solid {
    private static final int SEGMENTS = 16; //Provedeme 16 dělení

    protected Curve(Cubic cubic) {
        super(
                new VertexBuffer(getVertices(cubic)),
                new IndexBuffer(getIndices())
        );
    }

    private static int[] getIndices() {
        int[] edges = new int[SEGMENTS * 2];  //vždy dva proto *2
        for (int i = 0; i < SEGMENTS; i++) {
            edges[i * 2] = i;
            edges[i * 2 + 1] = i + 1;
        }
        return edges;
    }

    public Curve(Mat4 basic, Point3D[] points) {    //Stačí zavolat tenhle konstruktor a patřičnou kubiku a vrátí nám jí
        this(new Cubic(basic, points));
    }

    private static Point3D[] getVertices(Cubic cubic) {
        Point3D[] vertices = new Point3D[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) {
            vertices[i] = cubic.compute((double) i / SEGMENTS);
        }
        return vertices;
    }

    public static Curve coons() {
        return new Curve(
                Cubic.COONS,
                new Point3D[]{
                        new Point3D(-4.4, 1.15, -2.1),
                        new Point3D(0.35, -0.9, 0),
                        new Point3D(0.9, 0.35, 0),
                        new Point3D(-1.85, 1.6, 2.1),
                }
        );
    }

    public static Curve ferguson() {
        return new Curve(
                Cubic.FERGUSON,
                new Point3D[]{
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(0.35, 0.35, 0.35),
                        new Point3D(-1.5, 0, 1.5),
                        new Point3D(0, 1.5, 1.5),
                }
        );
    }

    public static Curve bezier() {
        return new Curve(
                Cubic.BEZIER,
                new Point3D[]{
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(-0.35, 0.6, -0.9),
                        new Point3D(-0.35, 0.9, 0.6),
                        new Point3D(0.35, 0.35, 0.35),
                }
        );
    }

}
