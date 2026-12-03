package org.example.view.menu;

import org.example.model.factory.ShapeState;

import javax.swing.JColorChooser;
import java.awt.Color;

public class PickColor implements AppCommand {

    private final ShapeState shapeState;

    public PickColor(ShapeState shapeState) {
        this.shapeState = shapeState;
    }

    @Override
    public void execute() {
        Color color = JColorChooser.showDialog(null, "Выбор цвета", shapeState.getColor());
        if (color != null) {
            shapeState.setColor(color);
        }
    }
}