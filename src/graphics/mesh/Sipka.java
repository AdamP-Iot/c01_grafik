package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public class Sipka extends Solid {

    public Sipka() {
        super(
                new VertexBuffer(
                        new Point3D(0, 0, 0),
                        new Point3D(1, 0, 0),
                        new Point3D(0.8, 0.1, 0),
                        new Point3D(0.8, -0.1, 0)
                ),
                new IndexBuffer(
                        0, 1,
                        1, 2,
                        1, 3
                )
        );
    }
}