package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public class Ctyrsten extends Solid {
    public Ctyrsten() {
        super(
                new VertexBuffer(
                        new Point3D(1, 1, 1),    // 0
                        new Point3D(1, -1, -1),  // 1
                        new Point3D(-1, 1, -1),  // 2
                        new Point3D(-1, -1, 1)   // 3
                ),
                new IndexBuffer(
                        0, 1,
                        0, 2,
                        0, 3,
                        1, 2,
                        1, 3,
                        2, 3
                )
        );
    }
}