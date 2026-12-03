package org.example.view;

import org.example.controller.Controller;
import org.example.controller.state.UndoMachine;
import org.example.model.factory.ShapeState;
import org.example.model.factory.ShapeType;
import org.example.view.menu.AppCommand;
import org.example.view.menu.ClearCanvas;
import org.example.view.menu.CommandActionListener;
import org.example.view.menu.PickColor;
import org.example.view.menu.RotateLeft;
import org.example.view.menu.RotateRight;
import org.example.view.menu.SetColor;
import org.example.view.menu.SwitchActionMode;
import org.example.view.menu.SwitchFill;
import org.example.view.menu.SwitchRedo;
import org.example.view.menu.SwitchShape;
import org.example.view.menu.SwitchUndo;
import org.example.view.menu.SwitchAction;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;

public class MenuCreator {

    private static MenuCreator instance;

    private ShapeState shapeState;
    private Controller controller;
    private JRadioButtonMenuItem fillItem;
    private JRadioButtonMenuItem noFillItem;
    private AbstractAction undoAction;
    private AbstractAction redoAction;

    private MenuCreator() {
    }

    public static MenuCreator getInstance() {
        synchronized (MenuCreator.class) {
            if (instance == null) {
                instance = new MenuCreator();
            }
            return instance;
        }
    }

    public void setShapeState(ShapeState shapeState) {
        this.shapeState = shapeState;
    }

    public void setController(Controller controller) {
        this.controller = controller;
    }

    public JMenuBar createMenu() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.add(createShapeMenu());
        menuBar.add(createColorMenu());
        menuBar.add(createFillMenu());
        menuBar.add(createActionMenu());
        menuBar.add(createEditMenu());

        UndoMachine undoMachine = controller.getUndoMachine();
        undoMachine.setButtons(undoAction, redoAction);
        return menuBar;
    }

    public JToolBar createToolBar(int orientation) {
        JToolBar toolBar = new JToolBar(orientation);
        toolBar.setFloatable(false);
        ArrayList<AbstractAction> items = createToolBarItems();
        items.forEach(toolBar::add);
        return toolBar;
    }

    private ArrayList<AbstractAction> createToolBarItems() {
        ArrayList<AbstractAction> items = new ArrayList<>();

        items.add(createToolBarItem("draw", "Рисовать", "Режим рисования (F1)",
                new SwitchActionMode(controller, controller.getActions().get(0))));
        items.add(createToolBarItem("select", "Выделять", "Выделение и перетаскивание (F2)",
                new SwitchActionMode(controller, controller.getActions().get(1))));
        items.add(createToolBarItem("rotate_left", "Повернуть влево", "Повернуть выбранную фигуру на 15° влево (Ctrl+[)",
                new RotateLeft(controller)));
        items.add(createToolBarItem("rotate_right", "Повернуть вправо", "Повернуть выбранную фигуру на 15° вправо (Ctrl+])",
                new RotateRight(controller)));
        items.add(createToolBarItem("fill", "С заливкой", "Фигуры с заливкой",
                new SwitchFill(true, shapeState, fillItem, noFillItem)));
        items.add(createToolBarItem("no_fill", "Без заливки", "Фигуры только контуром",
                new SwitchFill(false, shapeState, fillItem, noFillItem)));
        items.add(createToolBarItem("clear", "Очистить", "Очистить холст",
                new ClearCanvas(controller)));

        return items;
    }

    private AbstractAction createToolBarItem(String key, String text, String toolTip, AppCommand command) {
        ImageIcon icon = null;
        if ("rotate_left".equals(key)) {
            icon = mirroredIcon("ico/rotate_16x16.png");
        } else if ("rotate_right".equals(key)) {
            icon = loadIcon("ico/rotate_16x16.png");
        } else {
            icon = loadIcon("ico/" + key + "_16x16.png");
        }
        CommandActionListener action = new CommandActionListener(command);
        action.putValue(Action.NAME, text);
        action.putValue(Action.SHORT_DESCRIPTION, toolTip);
        if (icon != null) {
            action.putValue(Action.SMALL_ICON, icon);
        }
        return action;
    }

    private AbstractAction createSwitchItem(String text, String toolTip,
                                            String iconName, String disabledIconName, AppCommand command) {
        ImageIcon icon = loadIcon("ico/" + iconName);
        ImageIcon disabledIcon = loadIcon("ico/" + disabledIconName);

        SwitchAction action = new SwitchAction(command, icon, disabledIcon);
        action.putValue(Action.NAME, text);
        action.putValue(Action.SHORT_DESCRIPTION, toolTip);
        return action;
    }

    private JMenu createActionMenu() {
        JMenu actionMenu = new JMenu("Действие");
        ButtonGroup group = new ButtonGroup();

        JRadioButtonMenuItem drawItem = new JRadioButtonMenuItem("Рисовать", true);
        drawItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        drawItem.addActionListener(new CommandActionListener(
                new SwitchActionMode(controller, controller.getActions().get(0))));
        actionMenu.add(drawItem);
        group.add(drawItem);

        JRadioButtonMenuItem selectItem = new JRadioButtonMenuItem("Выделять", false);
        selectItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0));
        selectItem.addActionListener(new CommandActionListener(
                new SwitchActionMode(controller, controller.getActions().get(1))));
        actionMenu.add(selectItem);
        group.add(selectItem);

        return actionMenu;
    }

    private JMenu createEditMenu() {
        JMenu editMenu = new JMenu("Правка");

        // Акселератор ставим на JMenuItem: AbstractAction.ACCELERATOR_KEY действует,
        // только когда действие вставлено в меню напрямую как пункт.
        JMenuItem undoItem = new JMenuItem("Отменить");
        undoAction = createSwitchItem("Отменить", "Отменить последнее действие (Ctrl+Z)",
                "undo_16x16.png", "undo_disabled_16x16.png",
                new SwitchUndo(controller.getUndoMachine()));
        undoItem.setAction(undoAction);
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK));
        editMenu.add(undoItem);

        JMenuItem redoItem = new JMenuItem("Повторить");
        redoAction = createSwitchItem("Повторить", "Повторить отменённое действие (Ctrl+Y)",
                "redo_16x16.png", "redo_disabled_16x16.png",
                new SwitchRedo(controller.getUndoMachine()));
        redoItem.setAction(redoAction);
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, KeyEvent.CTRL_DOWN_MASK));
        editMenu.add(redoItem);

        editMenu.addSeparator();

        JRadioButtonMenuItem rotateLeft = new JRadioButtonMenuItem("Повернуть влево на 15°");
        rotateLeft.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_OPEN_BRACKET, KeyEvent.CTRL_DOWN_MASK));
        rotateLeft.addActionListener(new CommandActionListener(new RotateLeft(controller)));
        editMenu.add(rotateLeft);

        JRadioButtonMenuItem rotateRight = new JRadioButtonMenuItem("Повернуть вправо на 15°");
        rotateRight.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_CLOSE_BRACKET, KeyEvent.CTRL_DOWN_MASK));
        rotateRight.addActionListener(new CommandActionListener(new RotateRight(controller)));
        editMenu.add(rotateRight);

        editMenu.addSeparator();

        JRadioButtonMenuItem clear = new JRadioButtonMenuItem("Очистить холст");
        clear.addActionListener(new CommandActionListener(new ClearCanvas(controller)));
        editMenu.add(clear);

        return editMenu;
    }

    private JMenu createFillMenu() {
        JMenu fillMenu = new JMenu("Заливка");

        fillItem = new JRadioButtonMenuItem("С заливкой", true);
        noFillItem = new JRadioButtonMenuItem("Без заливки", false);
        fillItem.addActionListener(new CommandActionListener(
                new SwitchFill(true, shapeState, fillItem, noFillItem)));
        noFillItem.addActionListener(new CommandActionListener(
                new SwitchFill(false, shapeState, fillItem, noFillItem)));
        fillMenu.add(fillItem);
        fillMenu.add(noFillItem);

        ButtonGroup group = new ButtonGroup();
        group.add(fillItem);
        group.add(noFillItem);

        return fillMenu;
    }

    private JMenu createColorMenu() {
        JMenu colorMenu = new JMenu("Цвет");

        JRadioButtonMenuItem redItem = new JRadioButtonMenuItem("Красный", true);
        redItem.addActionListener(new CommandActionListener(new SetColor(shapeState, Color.RED)));
        colorMenu.add(redItem);

        JRadioButtonMenuItem blueItem = new JRadioButtonMenuItem("Синий", false);
        blueItem.addActionListener(new CommandActionListener(new SetColor(shapeState, Color.BLUE)));
        colorMenu.add(blueItem);

        JRadioButtonMenuItem rgbItem = new JRadioButtonMenuItem("Выбор цвета");
        rgbItem.addActionListener(new CommandActionListener(new PickColor(shapeState)));
        colorMenu.add(rgbItem);

        ButtonGroup group = new ButtonGroup();
        group.add(redItem);
        group.add(blueItem);
        group.add(rgbItem);

        return colorMenu;
    }

    private JMenu createShapeMenu() {
        JMenu shapeMenu = new JMenu("Фигура");

        JRadioButtonMenuItem rectangleItem = new JRadioButtonMenuItem("Прямоугольник", true);
        rectangleItem.addActionListener(new CommandActionListener(
                new SwitchShape(shapeState, ShapeType.RECTANGULAR_SHAPE, rectangleItem)));
        shapeMenu.add(rectangleItem);

        JRadioButtonMenuItem ellipseItem = new JRadioButtonMenuItem("Эллипс", false);
        ellipseItem.addActionListener(new CommandActionListener(
                new SwitchShape(shapeState, ShapeType.ELLIPSE_SHAPE, ellipseItem)));
        shapeMenu.add(ellipseItem);

        ButtonGroup group = new ButtonGroup();
        group.add(rectangleItem);
        group.add(ellipseItem);

        return shapeMenu;
    }

    private ImageIcon loadIcon(String resourcePath) {
        URL url = getClass().getClassLoader().getResource(resourcePath);
        return url == null ? null : new ImageIcon(url);
    }

    private ImageIcon mirroredIcon(String resourcePath) {
        ImageIcon icon = loadIcon(resourcePath);
        if (icon == null) {
            return null;
        }
        int width = icon.getIconWidth();
        int height = icon.getIconHeight();
        BufferedImage flipped = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = flipped.createGraphics();
        g.drawImage(icon.getImage(), width, 0, -width, height, null);
        g.dispose();
        return new ImageIcon(flipped);
    }
}