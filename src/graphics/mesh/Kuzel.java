package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public class Kuzel extends Solid {
    public Kuzel() {
        super(
                new VertexBuffer(
                        new Point3D(0, 0, 0.5),
                        new Point3D(0.5, 0, -0.5),
                        new Point3D(0.35, 0.35, -0.5),
                        new Point3D(0, 0.5, -0.5),
                        new Point3D(-0.35, 0.35, -0.5),
                        new Point3D(-0.5, 0, -0.5),
                        new Point3D(-0.35, -0.35, -0.5),
                        new Point3D(0, -0.5, -0.5),
                        new Point3D(0.35, -0.35, -0.5)
                ),
                new IndexBuffer(
                        1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 1,
                        0, 1, 0, 2, 0, 3, 0, 4, 0, 5, 0, 6, 0, 7, 0, 8
                )
        );
    }
}
