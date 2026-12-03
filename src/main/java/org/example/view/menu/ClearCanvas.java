package org.example.view.menu;

import org.example.controller.Controller;

public class ClearCanvas implements AppCommand {

    private final Controller controller;

    public ClearCanvas(Controller controller) {
        this.controller = controller;
    }

    @Override
    public void execute() {
        controller.clearAll();
    }
}