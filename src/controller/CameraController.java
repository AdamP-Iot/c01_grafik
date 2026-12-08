package controller;

import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4OrthoRH;
import transforms.Mat4PerspRH;
import transforms.Vec3D;
import view.Canvas;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class CameraController extends MouseAdapter {
    private static final double ORTHO_VIEW_HEIGHT = 3.0;

    private Camera camera;
    private boolean perspective;
    private Point lastPosition;
    private final Canvas canvas;
    private final Mat4 perspectiveProjection;
    private final Mat4 orthogonalProjection;
    private final Runnable onCameraChanged;

    public CameraController(Canvas canvas, Runnable onCameraChanged, double near, double far) {
        this.canvas = canvas;
        this.onCameraChanged = onCameraChanged;
        int width = canvas.getRaster().getWidth();
        int height = canvas.getRaster().getHeight();
        this.perspectiveProjection = createProjection(width, height, near, far);
        this.orthogonalProjection = createOrthogonalProjection(width, height, near, far);
        reset();
    }

    public boolean handleKeyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_W -> camera = camera.forward(0.1);
            case KeyEvent.VK_S -> camera = camera.backward(0.1);
            case KeyEvent.VK_A -> camera = camera.left(0.1);
            case KeyEvent.VK_D -> camera = camera.right(0.1);

            case KeyEvent.VK_Q -> camera = camera.addAzimuth(-0.05);    //otočení doprava
            case KeyEvent.VK_E -> camera = camera.addAzimuth(0.05);     //otočení doleva

            case KeyEvent.VK_SHIFT -> camera = camera.up(0.1);         //posun nahoru
            case KeyEvent.VK_CONTROL -> camera = camera.down(0.1);     //posun dolu

            default -> {
                return false;
            }
        }
        return true;
    }

    // Přepnutí mezi perspektivní (Mat4PerspRH) a pravoúhlou (Mat4OrthoRH) projekcí.
    public void toggleProjection() {
        perspective = !perspective;
    }

    public void reset() {
        camera = new Camera(new Vec3D(-2.0, 0.0, 0.0), 0.0, 0.0, 1.0, true);
        perspective = true;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        lastPosition = e.getPoint();
        canvas.requestFocusInWindow();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (lastPosition == null) {
            return;
        }

        int deltaX = e.getX() - lastPosition.x;
        int deltaY = e.getY() - lastPosition.y;
        lastPosition = e.getPoint();
        rotate(deltaX, deltaY);
        onCameraChanged.run();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        lastPosition = null;
    }

    private void rotate(int deltaX, int deltaY) {
        camera = camera.addAzimuth(-deltaX * 0.01).addZenith(-deltaY * 0.01);
    }

    private static Mat4 createProjection(int width, int height, double near, double far) {
        if (!Double.isFinite(near) || !Double.isFinite(far) || near <= 0.0 || far <= near) {
            throw new IllegalArgumentException("Clipping planes must satisfy 0 < near < far");
        }
        double aspect = (double) width / height;
        return new Mat4PerspRH(Math.toRadians(60.0), 1.0 / aspect, near, far);
    }

    private static Mat4 createOrthogonalProjection(int width, int height, double near, double far) {
        double viewHeight = ORTHO_VIEW_HEIGHT;
        return new Mat4OrthoRH(viewHeight * width / height, viewHeight, near, far);
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Camera getCamera() {
        return camera;
    }

    public Mat4 getProjection() {
        return perspective ? perspectiveProjection : orthogonalProjection;
    }

    public boolean isPerspective() {
        return perspective;
    }

}
