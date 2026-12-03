package org.example.view.menu;

import org.example.controller.Controller;

public class RotateRight implements AppCommand {

    private final Controller controller;

    public RotateRight(Controller controller) {
        this.controller = controller;
    }

    @Override
    public void execute() {
        controller.rotateSelectedClockwise();
    }
}