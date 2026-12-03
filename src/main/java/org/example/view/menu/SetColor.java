package org.example.view.menu;

import org.example.model.factory.ShapeState;

import java.awt.Color;

public class SetColor implements AppCommand {

    private final ShapeState shapeState;
    private final Color color;

    public SetColor(ShapeState shapeState, Color color) {
        this.shapeState = shapeState;
        this.color = color;
    }

    @Override
    public void execute() {
        shapeState.setColor(color);
    }
}