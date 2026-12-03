package org.example.view.menu;

import org.example.controller.Controller;

public class RotateLeft implements AppCommand {

    private final Controller controller;

    public RotateLeft(Controller controller) {
        this.controller = controller;
    }

    @Override
    public void execute() {
        controller.rotateSelectedCounterClockwise();
    }
}