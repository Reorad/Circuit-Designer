package ui;

import componenents.sources.Battery;
import logic.Component;
import logic.Hole;
import logic.Layer;
import logic.PerfBoard;
import logic.Pin;
import logic.Wire;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// The window: the two menus on the left, the board in the middle, messages at the bottom.
public class MainWindow extends JFrame {

    private static final Color INFO = new Color(0x2B3A33);
    private static final Color WARNING = new Color(0x9A5B00);
    private static final Color ERROR = new Color(0xB3261E);

    private final PerfBoard board;
    private final BoardPanel boardPanel;
    private final JTextArea connections = new JTextArea();
    private final JLabel message = new JLabel("Pick a part on the left, then click the board.");
    private final JLabel hover = new JLabel(" ");

    private final JList<Part> parts = new JList<>(Part.all().toArray(new Part[0]));
    private final JToggleButton wireButton = new JToggleButton("Draw wire");
    private final JToggleButton eraseButton = new JToggleButton("Erase");
    private final ButtonGroup tools = new ButtonGroup();

    public MainWindow(PerfBoard board) {
        super("Circuit Designer");
        this.board = board;
        this.boardPanel = new BoardPanel(board, this);

        JTabbedPane menus = new JTabbedPane();
        menus.addTab("Drawing", drawingMenu());
        menus.addTab("Connections", connectionsMenu());
        menus.setPreferredSize(new Dimension(250, 0));

        add(menus, BorderLayout.WEST);
        add(boardPanel, BorderLayout.CENTER);
        add(statusBar(), BorderLayout.SOUTH);

        // Esc drops the wire that is being drawn
        getRootPane().registerKeyboardAction(e -> boardPanel.cancel(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(720, 520));
        pack();
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(getWidth(), screen.width), Math.min(getHeight(), screen.height));
        setLocationRelativeTo(null);
        boardChanged();
    }

    // ---------- called by the board ----------

    public void showInfo(String text) { show(text, INFO); }
    public void showWarning(String text) { show(text, WARNING); }
    public void showError(String text) { show(text, ERROR); }
    public void showHover(String text) { hover.setText(text); }

    private void show(String text, Color color) {
        message.setText(text);
        message.setForeground(color);
    }

    // rewrites the connections menu from what is on the board now
    public void boardChanged() {
        StringBuilder text = new StringBuilder();
        for (Component c : board.getComponents()) {
            text.append(c.getName()).append("  (").append(c.getClass().getSimpleName()).append(")\n");
            int number = 1;
            for (Pin p : c.getListPins()) {
                List<Pin> others = board.connectedTo(p);
                if (others.isEmpty()) continue;
                text.append("  ").append(number++).append(". ").append(p.getName())
                        .append(" -> ").append(names(others)).append("\n");
            }
            if (number == 1) text.append("  not connected yet\n");
            text.append("\n");
        }

        for (Wire w : board.getWires()) {
            for (Hole h : board.looseEnds(w)) {
                text.append("! ").append(w.getColor()).append(" wire ends in the air\n   at ")
                        .append(BoardPanel.where(h)).append("\n");
            }
        }
        if (text.isEmpty()) text.append("The board is empty.");
        connections.setText(text.toString());
        connections.setCaretPosition(0);
    }

    private String names(List<Pin> pins) {
        List<String> names = new ArrayList<>();
        for (Pin p : pins) names.add(p.getOwner().getName() + "." + p.getName());
        return String.join(", ", names);
    }

    // ---------- menus ----------

    private JPanel drawingMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        parts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        parts.setCellRenderer(new PartRenderer());
        parts.setVisibleRowCount(5);
        parts.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || parts.getSelectedValue() == null) return;
            tools.clearSelection();
            Part part = parts.getSelectedValue();
            if (part.label().equals("Battery")) part = askVoltage(part);
            boardPanel.choosePart(part);
            showInfo("Click the board to place the " + part.label() + ".");
        });

        tools.add(wireButton);
        tools.add(eraseButton);
        wireButton.addActionListener(e -> {
            useTool(BoardPanel.Tool.WIRE);
            showInfo("Click a pin to start the wire. Right click removes a corner, Esc cancels.");
        });
        eraseButton.addActionListener(e -> {
            useTool(BoardPanel.Tool.ERASE);
            showInfo("Click a wire or a part to remove it.");
        });

        JLabel sideLabel = new JLabel("You see the front");
        JButton flipButton = new JButton("Flip board");
        flipButton.addActionListener(e -> {
            boardPanel.flip();
            boolean front = boardPanel.getSide() == Layer.TOP;
            sideLabel.setText(front ? "You see the front" : "You see the back, mirrored");
            showInfo(front ? "New wires go on the front." : "New wires go on the back.");
        });

        addRow(menu, title("Parts"), 6);
        addRow(menu, new JScrollPane(parts), 18);
        addRow(menu, title("Wires"), 6);
        addRow(menu, wide(wireButton), 8);
        addRow(menu, colorRow(), 8);
        addRow(menu, wide(eraseButton), 18);
        addRow(menu, title("Side"), 6);
        addRow(menu, wide(flipButton), 6);
        addRow(menu, sideLabel, 0);
        menu.add(Box.createVerticalGlue());
        return menu;
    }

    // the same battery with the voltage you choose; Cancel keeps the default one
    private Part askVoltage(Part battery) {
        JSpinner volts = new JSpinner(new SpinnerNumberModel(5.0, 1.0, 24.0, 0.5));
        int answer = JOptionPane.showConfirmDialog(this, volts, "Battery voltage (V)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) return battery;

        float voltage = ((Number) volts.getValue()).floatValue();
        return new Part("Battery " + voltage + "V", battery.prefix(), name -> new Battery(name, voltage));
    }

    private JScrollPane connectionsMenu() {
        connections.setEditable(false);
        connections.setLineWrap(true);
        connections.setWrapStyleWord(true);
        connections.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        connections.setMargin(new Insets(12, 12, 12, 12));
        return new JScrollPane(connections);
    }

    private JPanel statusBar() {
        JPanel bar = new JPanel(new BorderLayout(20, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        message.setFont(message.getFont().deriveFont(Font.BOLD, 14f));
        message.setForeground(INFO);
        bar.add(message, BorderLayout.CENTER);
        bar.add(hover, BorderLayout.EAST);
        return bar;
    }

    private void useTool(BoardPanel.Tool tool) {
        parts.clearSelection();
        boardPanel.chooseTool(tool);
    }

    private JPanel colorRow() {
        JPanel row = new JPanel(new GridLayout(1, 0, 4, 0));
        ButtonGroup colors = new ButtonGroup();
        for (WireColor c : WireColor.values()) {
            JToggleButton button = new JToggleButton(new ColorIcon(c.getColor()));
            button.setToolTipText(c.getName());
            button.setMargin(new Insets(4, 0, 4, 0));
            button.addActionListener(e -> {
                boardPanel.chooseColor(c.getName());
                if (!wireButton.isSelected()) wireButton.doClick();
            });
            colors.add(button);
            row.add(button);
            if (c == WireColor.RED) button.setSelected(true);
        }
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        return row;
    }

    private JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        return label;
    }

    private AbstractButton wide(AbstractButton button) {
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        button.setPreferredSize(new Dimension(200, 34));
        return button;
    }

    private void addRow(JPanel menu, JComponent row, int gap) {
        row.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(row);
        menu.add(Box.createVerticalStrut(gap));
    }

    // call it before the window is created
    public static void useSystemLook() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Using the default look: " + e.getMessage());
        }
    }

    // one line in the parts menu: name on the left, size and price on the right
    private static class PartRenderer extends DefaultListCellRenderer {
        @Override
        public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                               boolean selected, boolean focused) {
            Part part = (Part) value;
            Component sample = part.create().apply("");
            super.getListCellRendererComponent(list, "", index, selected, focused);
            setText("<html><b>" + part.label() + "</b><br>" + sample.getListPins().size() + " pins, "
                    + sample.getWidth() + "x" + sample.getHeight() + " holes</html>");
            setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            return this;
        }
    }

    private record ColorIcon(Color color) implements Icon {
        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            g.setColor(color);
            g.fillRect(x, y, 16, 16);
            g.setColor(new Color(0x7A857F));
            g.drawRect(x, y, 16, 16);
        }

        @Override
        public int getIconWidth() { return 17; }

        @Override
        public int getIconHeight() { return 17; }
    }
}
