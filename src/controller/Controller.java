package controller;

import graphics.mesh.*;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.WireframeMeshRenderer;
import graphics.viewport.Viewport;
import transforms.Camera;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Mat4Identity;
import transforms.Mat4RotX;
import transforms.Mat4RotY;
import transforms.Mat4RotZ;
import transforms.Mat4Scale;
import transforms.Mat4Transl;
import transforms.Point2D;
import transforms.Point3D;
import view.Canvas;
import view.gui.CheckBox;
import view.gui.Toolbar;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {

    // Pořadí názvů odpovídá pořadí těles v seznamu solids ("Kubika" zatím nemá těleso – cvičení 11).
    private static final List<String> SHAPE_NAMES = List.of("Krychle", "Čtyřstěn", "Kužel", "Torus", "Kubika");

    private static final double ROTATION_STEP = Math.toRadians(5);
    private static final double MOVE_STEP = 0.2;

    private final Arrow arrow;
    private final Canvas canvas;
    private final Toolbar toolbar;
    private final List<Solid> solids;
    private final Viewport viewport;
    private final CameraController cameraController;
    private final WireframeMeshRenderer meshRenderer;

    private Solid selectedSolid = null;

    private Solid coons;
    private Solid ferguson;
    private Solid bezier;

    private Timer torusAnimation;


    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.canvas.setFocusable(true);
        int width = canvas.getRaster().getWidth();
        int height = canvas.getRaster().getHeight();
        this.viewport = new Viewport(width, height);
        this.meshRenderer = new WireframeMeshRenderer(new GraphicsLineRasterizer(canvas.getRaster()), width, height);

        this.arrow = new Arrow();
        this.solids = new ArrayList<>();

        this.solids.add(new Cube());
        this.solids.add(new Ctyrsten());
        this.solids.add(new Kuzel());
        this.solids.add(new Torus());

        resetModels();

        Point3D[] body = {
                new Point3D(0.0, -0.8, 0.0),      //Počáteční bod
                new Point3D(0.0, -0.4, 4, 0.7), //Řídící bod
                new Point3D(0.0, 0.4, 0.7),       //Řídící bod
                new Point3D(0.0, 0.8, 0.0),       //Konečný bod
        };
        Cubic coon = new Cubic(Cubic.COONS, body);
        Point3D point = coon.compute(0.5); //body určí body a "coon" nám vytvoří křivku
        this.coons = Curve.coons();
        this.ferguson = Curve.ferguson();
        this.bezier = Curve.bezier();

        this.cameraController = new CameraController(canvas, this::render, 0.1, 100.0);
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Initialization -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public void init() {
        registerShapeOptions();
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        render();
        torusAnimation = new Timer(16, _ -> {
            Solid torus = solids.get(3);
            torus.setModel(new Mat4RotX(Math.toRadians(5)).mul(torus.getModel()));
            render();
        });
    }

    private void resetModels() {
        solids.get(0).setModel(new Mat4Transl(3, -1.1, -0.3));
        solids.get(1).setModel(new Mat4Scale(0.35).mul(new Mat4Transl(3, 2.8, -0.3)));
        solids.get(2).setModel(new Mat4Transl(3, 1.1, -0.3));
        solids.get(3).setModel(new Mat4Transl(3, -2.8, -0.3));
        arrow.setModel(new Mat4Transl(3, 0, -0.3));
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Actions -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    private void registerToolbarActions() {
        toolbar.getAxesCheckBox().addActionListener(_ -> render());
        toolbar.getArrowCheckBox().addActionListener(_ -> render());
        toolbar.getResetButton().addActionListener(_ -> resetScene());
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());
        toolbar.getCameraButton().addActionListener(_ -> {
            cameraController.toggleProjection();
            updateProjectionLabel();
            render();
        });
        torusAnimation = new Timer(16, _ -> {
            Solid torus = solids.get(3);
            torus.setModel(new Mat4RotX(Math.toRadians(1)).mul(torus.getModel()));
            render();
        });

        toolbar.getKeysButton().addActionListener(_ -> JOptionPane.showMessageDialog(canvas,
                "Animace\n" +
                        "X -> Rotace Torusu\n\n" +

                        "Pohyb kamery myší\n" +
                        "Klik myši -> výběr tělesa\n" +
                        "Klik + Tažení myši -> rozhlížení\n" +

                        "\nPohyb kamery keybindama\n" +
                        "W, A, S, D -> pohyb\n" +
                        "Q, E – natočení doleva a doprava\n" +
                        "\n" +
                        "Shift, Ctrl -> pohyb nahoru a dolů kamery\n" +
                        "Šipky doleva, doprava, nahoru, dolu -> transformace x a y\n" +
                        "\n" +

                        "\nPosun a rotace\n" +

                        "PgUp, PgDn -> posun po Z\n" +
                        "I, K -> rotace kolem X\n" +
                        "J, L -> rotace kolem Y\n" +
                        "U, O -> rotace kolem Z\n" +
                        "\n" +

                        "\nScale a Reset\n" +

                        "+ / − -> zvětšení a zmenšení\n" +
                        "R -> reset scény",

                "Ovládání", JOptionPane.INFORMATION_MESSAGE));

        for (CheckBox option : toolbar.getShapeOptions().values()) {
            option.addActionListener(_ -> render());
        }
    }

    private void registerShapeOptions() {
        for (String name : SHAPE_NAMES) {
            toolbar.registerShapeOption(name);
        }
        showAllSolids();
    }

    private void showAllSolids() {
        for (int i = 0; i < solids.size(); i++) {
            toolbar.getShapeOptions().get(SHAPE_NAMES.get(i)).setSelected(true);
        }
    }

    private void updateProjectionLabel() {
        toolbar.getCameraButton().setText(cameraController.isPerspective() ? "Perspektivní projekce" : "Ortogonální projekce");
    }

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
                toolbar.getShapesButton(), 0,
                toolbar.getShapesButton().getHeight()
        );
    }

    private void restoreToolbarFocus() {
        SwingUtilities.invokeLater(toolbar::requestFocusInWindow);
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreToolbarFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreToolbarFocus();
            }
        });
    }

    private void registerResetShortcut() {
        // A window-level binding lets R reset the scene even when the canvas does not have focus.
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(KeyEvent.VK_R, 0), "resetScene");
        canvas.getActionMap().put("resetScene", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetScene();
            }
        });
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // Nejdřív kamera (CameraController), potom transformace vybraného tělesa.
                if (cameraController.handleKeyPressed(e.getKeyCode()) || handleSolidKeyPressed(e.getKeyCode())) {
                    render();
                }
            }
        });

        canvas.addMouseMotionListener(cameraController);
        canvas.addMouseListener(cameraController);

        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedSolid = findSolidAt(e.getX(), e.getY());
                render();
            }
            // BONUS (cvičení 10): Umožněte transformaci aktivního tělesa tažením za gizmo.
        });
    }

    private boolean handleSolidKeyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_LEFT -> translateSelected(0, MOVE_STEP, 0);           //posun osy X
            case KeyEvent.VK_RIGHT -> translateSelected(0, -MOVE_STEP, 0);          //posun osy X

            case KeyEvent.VK_UP -> translateSelected(MOVE_STEP, 0, 0);               //posun osy Y
            case KeyEvent.VK_DOWN -> translateSelected(-MOVE_STEP, 0, 0);            //posun osy Y

            case KeyEvent.VK_PAGE_UP -> translateSelected(0, 0, MOVE_STEP);          //posun osy Z
            case KeyEvent.VK_PAGE_DOWN -> translateSelected(0, 0, -MOVE_STEP);       //posun osy Z

            case KeyEvent.VK_I -> transformSelectedLocal(new Mat4RotX(ROTATION_STEP));     //otáčení osy X
            case KeyEvent.VK_K -> transformSelectedLocal(new Mat4RotX(-ROTATION_STEP));    //otáčení osy X

            case KeyEvent.VK_J -> transformSelectedLocal(new Mat4RotY(ROTATION_STEP));     //otáčení osy Y
            case KeyEvent.VK_L -> transformSelectedLocal(new Mat4RotY(-ROTATION_STEP));    //otáčení osy Y

            case KeyEvent.VK_U -> transformSelectedLocal(new Mat4RotZ(ROTATION_STEP));     //otáčení osy Z
            case KeyEvent.VK_O -> transformSelectedLocal(new Mat4RotZ(-ROTATION_STEP));    //otáčení osy Z

            case KeyEvent.VK_PLUS, KeyEvent.VK_ADD, KeyEvent.VK_EQUALS -> transformSelectedLocal(new Mat4Scale(1.1));
            case KeyEvent.VK_MINUS, KeyEvent.VK_SUBTRACT -> transformSelectedLocal(new Mat4Scale(1 / 1.1));

            case KeyEvent.VK_X -> {
                if ((torusAnimation.isRunning())) {
                    torusAnimation.stop();
                } else {
                    torusAnimation.start();
                }
            }

            default -> {
                return false;
            }
        }
        return true;
    }

    private void translateSelected(double x, double y, double z) {
        if (selectedSolid == null) {
            return;
        }
        selectedSolid.setModel(selectedSolid.getModel().mul(new Mat4Transl(x, y, z)));
    }

    private void transformSelectedLocal(Mat4 transform) {
        if (selectedSolid == null) {
            return;
        }
        selectedSolid.setModel(transform.mul(selectedSolid.getModel()));
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Rendering -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    private boolean isVisible(int index) {
        CheckBox option = toolbar.getShapeOptions().get(SHAPE_NAMES.get(index));
        return option != null && option.isSelected();
    }

    private List<Solid> visibleSolids() {
        List<Solid> visible = new ArrayList<>();
        if (toolbar.getArrowCheckBox().isSelected()) {
            visible.add(arrow);
        }
        for (int i = 0; i < solids.size(); i++) {
            if (isVisible(i)) {
                visible.add(solids.get(i));
            }
        }
        return visible;
    }

    private void render() {
        canvas.clear();
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();

        for (Solid solid : visibleSolids()) {   //Každé těleso se vykreslí přes svou modelovací matici.
            Color color = (solid == selectedSolid) ? Color.YELLOW : Color.WHITE;
            meshRenderer.renderTransformed(solid, solid.getModel(), camera, projection, color.getRGB());
        }

        // Draw the X, Y, and Z axes only when selected; apply view and projection, but no object model transform.
        if (toolbar.getAxesCheckBox().isSelected()) {
            meshRenderer.renderLine(new Point3D(-1.1, 0.0, 0.0), new Point3D(1.1, 0.0, 0.0), camera, projection, Color.red.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, -1.1, 0.0), new Point3D(0.0, 1.1, 0.0), camera, projection, Color.green.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, 0.0, -1.1), new Point3D(0.0, 0.0, 1.1), camera, projection, Color.blue.getRGB());
        }

        CheckBox curvesOption = toolbar.getShapeOptions().get("Kubika");    //11 cvičení kubiky done
        if (curvesOption != null && curvesOption.isSelected()) {
            meshRenderer.renderTransformed(coons, solids.get(0).getModel(), camera, projection, Color.RED.getRGB());
            meshRenderer.renderTransformed(ferguson, solids.get(0).getModel(), camera, projection, Color.MAGENTA.getRGB());
            meshRenderer.renderTransformed(bezier, solids.get(0).getModel(), camera, projection, Color.CYAN.getRGB());
        }

        canvas.repaint();
    }

    private Solid findSolidAt(int mouseX, int mouseY) {
        Mat4 viewProjection = cameraController.getCamera().getViewMatrix().mul(cameraController.getProjection());
        Solid best = null;
        double bestArea = Double.MAX_VALUE;

        for (Solid solid : visibleSolids()) {
            Mat4 mvp = solid.getModel().mul(viewProjection);

            double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
            double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
            for (int j = 0; j < solid.getVertexBuffer().size(); j++) {
                Point3D p = solid.getVertexBuffer().get(j).mul(mvp);
                if (p.getW() <= 0) {
                    continue;
                }
                Point2D s = viewport.toWindow(p);
                minX = Math.min(minX, s.getX());
                maxX = Math.max(maxX, s.getX());
                minY = Math.min(minY, s.getY());
                maxY = Math.max(maxY, s.getY());
            }

            boolean inside = mouseX >= minX && mouseX <= maxX && mouseY >= minY && mouseY <= maxY;
            double area = (maxX - minX) * (maxY - minY);
            if (inside && area < bestArea) {
                best = solid;
                bestArea = area;
            }
        }
        return best;
    }

    private void resetScene() {
        toolbar.getShapeOptions().values().forEach(option -> option.setSelected(false));
        toolbar.getAxesCheckBox().setSelected(false);
        toolbar.getArrowCheckBox().setSelected(true);

        cameraController.reset();
        updateProjectionLabel();
        selectedSolid = null;
        resetModels();
        showAllSolids();

        render();
    }

}
