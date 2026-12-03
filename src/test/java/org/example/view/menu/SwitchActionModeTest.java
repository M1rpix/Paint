package org.example.view.menu;

import org.example.controller.Controller;
import org.example.controller.action.ActionDraw;
import org.example.controller.action.ActionSelect;
import org.example.controller.action.AppAction;
import org.example.model.Model;
import org.example.model.MyShape;
import org.example.model.factory.ShapeState;
import org.example.model.factory.ShapeType;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class SwitchActionModeTest {

    @Test
    void drawModeTakesCommandFromActionDraw() {
        Model model = new Model();
        ActionDraw draw = new ActionDraw(model, new ShapeState(ShapeType.RECTANGULAR_SHAPE, Color.RED, true));

        draw.mousePressed(new Point(10, 10));
        draw.mouseDragged(new Point(60, 50));
        draw.mouseReleased(new Point(60, 50));

        AppAction command = draw.takeCommand();
        assertNotNull(command);
    }

    @Test
    void selectModeTakesCommandFromActionSelect() {
        Model model = new Model();
        MyShape shape = new MyShape(new Rectangle2D.Double(0, 0, 1, 1));
        shape.setFrame(new Point2D.Double(100, 100), new Point2D.Double(200, 150));
        model.addShape(shape);
        model.setSelectedShape(shape);
        ActionSelect selection = new ActionSelect(model);

        selection.mousePressed(new Point(150, 125));
        selection.mouseDragged(new Point(170, 140));
        selection.mouseReleased(new Point(170, 140));

        assertNotNull(selection.takeCommand());
    }

    @Test
    void switchActionModeReplacesCurrentAction() {
        Controller controller = Controller.getInstance();
        AppAction draw = controller.getActions().get(0);
        AppAction select = controller.getActions().get(1);

        new SwitchActionMode(controller, select).execute();
        assertSame(select, controller.getAction());

        new SwitchActionMode(controller, draw).execute();
        assertSame(draw, controller.getAction());
    }
}