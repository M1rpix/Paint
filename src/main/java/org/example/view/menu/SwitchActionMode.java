package org.example.view.menu;

import org.example.controller.Controller;
import org.example.controller.action.AppAction;

public class SwitchActionMode implements AppCommand {

    private final Controller controller;
    private final AppAction target;

    public SwitchActionMode(Controller controller, AppAction target) {
        this.controller = controller;
        this.target = target;
    }

    @Override
    public void execute() {
        controller.switchAction(target);
    }
}