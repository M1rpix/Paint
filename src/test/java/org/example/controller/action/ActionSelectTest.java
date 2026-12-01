package org.example.controller.action;

import org.example.controller.state.UndoMachine;
import org.example.model.Model;
import org.example.model.MyShape;
import org.example.view.SelectionPainter;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActionSelectTest {

    @Test
    void movingRotatedShapeKeepsItVisibleAndUndoable() {
        Model model = new Model();
        MyShape shape = rectangle(100, 100, 100, 50);
        model.addShape(shape);
        model.setSelectedShape(shape);
        shape.rotate(30);
        MyShape rotated = shape.cloneShape();
        Rectangle2D originalBounds = shape.getShape().getBounds2D();
        Point2D originalCenter = shape.getCenter();
        ActionSelect selection = new ActionSelect(model);
        Point start = new Point(150, 125);
        Point end = new Point(180, 145);

        selection.mousePressed(start);
        selection.mouseDragged(end);
        selection.mouseReleased(end);

        assertSame(shape, model.getSelectedShape());
        assertEquals(1, model.getShapes().size());
        assertSame(shape, model.getShapes().get(0));
        assertEquals(originalCenter.getX() + 30, shape.getCenter().getX(), 1e-8);
        assertEquals(originalCenter.getY() + 20, shape.getCenter().getY(), 1e-8);
        assertTranslatedBounds(originalBounds, shape.getShape().getBounds2D(), 30, 20);
        assertEquals(30, shape.getRotationDegrees(), 1e-8);
        assertTrue(shape.contains(end));

        AppAction change = selection.createChangeAction();
        assertNotNull(change);
        UndoMachine history = new UndoMachine();
        history.add(change);
        history.executeUndo();
        assertTrue(shape.sameState(rotated));
        assertSame(shape, model.getSelectedShape());
        history.executeRedo();
        assertTranslatedBounds(originalBounds, shape.getShape().getBounds2D(), 30, 20);
        assertEquals(30, shape.getRotationDegrees(), 1e-8);
    }

    @Test
    void movingThenRotatingAndMovingAgainPreservesGeometry() {
        Model model = new Model();
        MyShape shape = rectangle(100, 100, 100, 50);
        model.addShape(shape);
        model.setSelectedShape(shape);
        ActionSelect selection = new ActionSelect(model);
        shape.rotate(30);
        move(selection, new Point(150, 125), new Point(180, 145));
        assertNotNull(selection.createChangeAction());
        Rectangle2D movedBounds = shape.getShape().getBounds2D();
        Point2D movedCenter = shape.getCenter();

        shape.rotate(15);
        assertEquals(movedCenter.getX(), shape.getCenter().getX(), 1e-8);
        assertEquals(movedCenter.getY(), shape.getCenter().getY(), 1e-8);
        Rectangle2D rotatedBounds = shape.getShape().getBounds2D();
        move(selection, new Point(180, 145), new Point(170, 160));

        assertEquals(45, shape.getRotationDegrees(), 1e-8);
        assertEquals(movedBounds.getCenterX() - 10, shape.getCenter().getX(), 1e-8);
        assertEquals(movedBounds.getCenterY() + 15, shape.getCenter().getY(), 1e-8);
        assertTranslatedBounds(rotatedBounds, shape.getShape().getBounds2D(), -10, 15);
        assertTrue(shape.contains(new Point(170, 160)));
        assertSame(shape, model.getShapes().get(0));
        assertNotNull(selection.createChangeAction());
    }

    @Test
    void draggingRotationHandleThenMovingShapeDoesNotMoveItOffCanvas() {
        Model model = new Model();
        MyShape shape = rectangle(100, 100, 100, 50);
        model.addShape(shape);
        model.setSelectedShape(shape);
        ActionSelect selection = new ActionSelect(model);
        Point2D handle = SelectionPainter.rotateHandleCenter(shape);
        Point press = new Point((int) handle.getX(), (int) handle.getY());
        Point next = new Point(180, 100);
        selection.mousePressed(press);
        selection.mouseDragged(next);
        selection.mouseReleased(next);
        assertNotNull(selection.createChangeAction());
        assertTrue(Math.abs(shape.getRotationDegrees()) > 1e-8);
        assertEquals(150, shape.getCenter().getX(), 1e-8);
        assertEquals(125, shape.getCenter().getY(), 1e-8);

        Rectangle2D rotatedBounds = shape.getShape().getBounds2D();
        move(selection, new Point(150, 125), new Point(170, 135));

        assertTranslatedBounds(rotatedBounds, shape.getShape().getBounds2D(), 20, 10);
        assertSame(shape, model.getSelectedShape());
        assertTrue(shape.contains(new Point(170, 135)));
        assertNotNull(selection.createChangeAction());
    }

    private static MyShape rectangle(double x, double y, double width, double height) {
        MyShape shape = new MyShape(new Rectangle2D.Double(0, 0, 1, 1));
        shape.setFrame(new Point2D.Double(x, y), new Point2D.Double(x + width, y + height));
        return shape;
    }

    private static void move(ActionSelect selection, Point start, Point end) {
        selection.mousePressed(start);
        selection.mouseDragged(end);
        selection.mouseReleased(end);
    }

    private static void assertTranslatedBounds(Rectangle2D before, Rectangle2D after, double dx, double dy) {
        assertEquals(before.getX() + dx, after.getX(), 1e-8);
        assertEquals(before.getY() + dy, after.getY(), 1e-8);
        assertEquals(before.getWidth(), after.getWidth(), 1e-8);
        assertEquals(before.getHeight(), after.getHeight(), 1e-8);
    }
}
