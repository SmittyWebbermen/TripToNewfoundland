import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A dark-forest-themed graphical user interface for A Trip to Newfoundland.
 *
 * Layout:
 *   - Top:    banner with the current location
 *   - Center: "Where you are" (full description) above the "Journal" (story log)
 *   - Right:  items here (click to take), and your pack (click to use)
 *   - Bottom: command input, direction buttons, Save/Load buttons, status bar
 *
 * All commands (typed, from buttons, or from clicking an item) go to Game.runGameGUI.
 */
public class GameGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String GAME_TITLE = "A Trip to Newfoundland";
    private static final String HINTS = "Commands: go, take, use, open, read, talk, give, attack, flee, eat, throw, wear, play, i, save, load";

    // ----- Dark forest color palette -----
    private static final Color NIGHT        = new Color(20, 28, 22);    // window background
    private static final Color PINE         = new Color(30, 42, 33);    // panels
    private static final Color PINE_LIGHT   = new Color(37, 52, 41);    // description + input
    private static final Color BARK         = new Color(46, 34, 24);    // banner
    private static final Color BONE         = new Color(222, 218, 198); // normal text
    private static final Color LANTERN      = new Color(234, 189, 92);  // highlights, titles
    private static final Color MOSS         = new Color(134, 176, 112); // player's commands
    private static final Color EDGE         = new Color(70, 94, 72);    // borders
    private static final Color BUTTON_GREEN = new Color(47, 68, 52);    // direction buttons
    private static final Color FADED        = new Color(92, 108, 94);   // disabled button text
    private static final Color MUTED_TEXT   = new Color(150, 160, 140); // hints, status bar
    private static final Color SELECT       = new Color(64, 86, 66);    // selected list item

    // Use Java's cross-platform look so our colors show up the same on every computer.
    static {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // If this fails, Swing just keeps its default look.
        }
        UIManager.put("Button.disabledText", FADED);
        UIManager.put("Button.select", SELECT);
    }

    private final JLabel locationLabel;
    private final JTextArea descriptionArea;
    private final JTextPane logPane;
    private final StyledDocument logDoc;
    private final SimpleAttributeSet normalStyle;
    private final SimpleAttributeSet commandStyle;
    private final SimpleAttributeSet roomStyle;
    private final DefaultListModel<String> roomItemsModel;
    private final JList<String> roomItemsList;
    private final DefaultListModel<String> inventoryModel;
    private final JList<String> inventoryList;
    private final JTextField inputField;
    private final JButton enterButton;
    private final JButton saveButton;
    private final JButton loadButton;
    private final JLabel statusLabel;
    private final Timer statusTimer;
    private final Map<String, JButton> directionButtons = new HashMap<>();
    private final VictoryScreen victory = new VictoryScreen();

    public GameGUI() {
        super(GAME_TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 700);
        setLocationRelativeTo(null); // center on screen

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(NIGHT);
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(root);

        Font bodyFont = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
        Font smallFont = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

        // ----- Top: location banner -----
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(BARK);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, LANTERN), new EmptyBorder(10, 14, 10, 14)));

        locationLabel = new JLabel("Unknown");
        locationLabel.setFont(new Font(Font.SERIF, Font.BOLD, 26));
        locationLabel.setForeground(LANTERN);

        JLabel titleLabel = new JLabel(GAME_TITLE);
        titleLabel.setFont(new Font(Font.SERIF, Font.ITALIC, 14));
        titleLabel.setForeground(BONE);

        banner.add(locationLabel, BorderLayout.WEST);
        banner.add(titleLabel, BorderLayout.EAST);
        root.add(banner, BorderLayout.NORTH);

        // ----- Center top: "Where you are" (full description) -----
        descriptionArea = new JTextArea();
        descriptionArea.setEditable(false);
        descriptionArea.setFocusable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(bodyFont);
        descriptionArea.setBackground(PINE_LIGHT);
        descriptionArea.setForeground(BONE);
        descriptionArea.setMargin(new Insets(8, 10, 8, 10));
        JScrollPane descriptionScroll = titledScroll(descriptionArea, "Where you are", LANTERN);
        descriptionScroll.setPreferredSize(new Dimension(0, 250));

        // ----- Center bottom: "Journal" (story log) with colored text -----
        logPane = new JTextPane();
        logPane.setEditable(false);
        logPane.setBackground(PINE);
        logPane.setMargin(new Insets(8, 10, 8, 10));
        logDoc = logPane.getStyledDocument();
        normalStyle = makeStyle(BONE, false);
        commandStyle = makeStyle(MOSS, false);
        roomStyle = makeStyle(LANTERN, true);
        JScrollPane logScroll = titledScroll(logPane, "Journal", EDGE);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(descriptionScroll, BorderLayout.NORTH);
        centerPanel.add(logScroll, BorderLayout.CENTER);
        root.add(centerPanel, BorderLayout.CENTER);

        // ----- Right: items here (click to take) and your pack (click to use) -----
        roomItemsModel = new DefaultListModel<>();
        roomItemsList = makeClickList(roomItemsModel, bodyFont, name -> runCommand("take " + name));
        inventoryModel = new DefaultListModel<>();
        inventoryList = makeClickList(inventoryModel, bodyFont, name -> runCommand("use " + name));

        JPanel sidePanel = new JPanel(new GridLayout(2, 1, 0, 10));
        sidePanel.setOpaque(false);
        sidePanel.add(listWithHint(roomItemsList, "Around you", "Click an item to take it", smallFont));
        sidePanel.add(listWithHint(inventoryList, "Your pack", "Click an item to use it", smallFont));
        sidePanel.setPreferredSize(new Dimension(210, 0));
        root.add(sidePanel, BorderLayout.EAST);

        // ----- Bottom row 1: command input -----
        inputField = new JTextField();
        inputField.setFont(bodyFont);
        inputField.setBackground(PINE_LIGHT);
        inputField.setForeground(BONE);
        inputField.setCaretColor(LANTERN);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EDGE), new EmptyBorder(4, 6, 4, 6)));
        inputField.addActionListener(e -> submitCommand()); // Enter key

        enterButton = makeButton("Enter", LANTERN, NIGHT);
        enterButton.addActionListener(e -> submitCommand());

        JLabel prompt = new JLabel(">");
        prompt.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        prompt.setForeground(LANTERN);

        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setOpaque(false);
        inputRow.add(prompt, BorderLayout.WEST);
        inputRow.add(inputField, BorderLayout.CENTER);
        inputRow.add(enterButton, BorderLayout.EAST);

        // ----- Bottom row 2: direction buttons (left) and Save/Load (right) -----
        JPanel directionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        directionPanel.setOpaque(false);
        for (String dir : new String[] {"North", "South", "East", "West", "Up", "Down"}) {
            JButton b = makeButton(dir, BUTTON_GREEN, BONE);
            b.addActionListener(e -> runCommand("go " + dir.toLowerCase()));
            directionButtons.put(dir.toLowerCase(), b);
            directionPanel.add(b);
        }

        saveButton = makeButton("Save", PINE_LIGHT, BONE);
        saveButton.addActionListener(e -> runCommand("save"));
        loadButton = makeButton("Load", PINE_LIGHT, BONE);
        loadButton.addActionListener(e -> runCommand("load"));

        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filePanel.setOpaque(false);
        filePanel.add(saveButton);
        filePanel.add(loadButton);

        JPanel buttonRow = new JPanel(new BorderLayout());
        buttonRow.setOpaque(false);
        buttonRow.add(directionPanel, BorderLayout.WEST);
        buttonRow.add(filePanel, BorderLayout.EAST);

        // ----- Bottom row 3: status bar -----
        statusLabel = new JLabel(HINTS);
        statusLabel.setFont(smallFont);
        statusLabel.setForeground(MUTED_TEXT);
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, EDGE), new EmptyBorder(6, 2, 0, 0)));

        // After a flashed message, go back to showing the command hints
        statusTimer = new Timer(3000, e -> statusLabel.setText(HINTS));
        statusTimer.setRepeats(false);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.setOpaque(false);
        bottomPanel.add(inputRow, BorderLayout.NORTH);
        bottomPanel.add(buttonRow, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        root.add(bottomPanel, BorderLayout.SOUTH);

        setGlassPane(victory);   // Lab 16: victory screen sits over everything

        setAvailableDirections(); // start with every direction greyed out
        inputField.requestFocusInWindow();
    }

    // ==================================================================
    // Methods your game can call to update the display
    // ==================================================================

    /** Adds a normal line to the journal. */
    public void appendText(String text) {
        append(text + "\n", normalStyle);
    }

    /** Adds a highlighted line to the journal when the player arrives somewhere new. */
    public void appendRoomEntry(String roomName) {
        append("~ " + roomName + " ~\n", roomStyle);
    }

    /** Updates the location name in the banner. */
    public void setLocationName(String name) {
        locationLabel.setText(name);
    }

    /** Shows the full description of the current location in the "Where you are" panel. */
    public void setRoomDescription(String description) {
        descriptionArea.setText(description == null ? "" : description.trim());
        descriptionArea.setCaretPosition(0); // show it from the top
    }

    /** Fills the "Around you" list. Each name can be clicked to take it. */
    public void setRoomItems(String... names) {
        fill(roomItemsModel, names);
    }

    /** Fills the "Your pack" list (one item per line). Each name can be clicked to use it. */
    public void setInventoryText(String items) {
        if (items.isEmpty()) {
            fill(inventoryModel);
        } else {
            fill(inventoryModel, items.split("\n"));
        }
    }

    /**
     * Enables only the direction buttons that match the exits in the current room.
     * Example: setAvailableDirections("north", "east") enables North and East,
     * and greys out the rest. Case-insensitive. Call with no arguments to grey out all.
     */
    public void setAvailableDirections(String... exits) {
        for (JButton b : directionButtons.values()) {
            b.setEnabled(false);
        }
        for (String exit : exits) {
            JButton b = directionButtons.get(exit.toLowerCase());
            if (b != null) {
                b.setEnabled(true);
            }
        }
    }

    /** Shows a message in the status bar for a few seconds, e.g. "Progress saved." */
    public void flashStatus(String message) {
        statusLabel.setText(message);
        statusTimer.restart();
    }

    /** Lab 16: fade in the victory screen */
    public void showVictory() {
        inputField.setEnabled(false);
        victory.start(Game.getHealth());
    }

    /** Locks the controls, then closes the window after a short pause (used by "exit"). */
    public void closeLater() {
        lockControls();
        Timer timer = new Timer(1500, e -> System.exit(0));
        timer.setRepeats(false);
        timer.start();
    }

    // ==================================================================
    // Command handling
    // ==================================================================

    private void submitCommand() {
        String command = inputField.getText().trim();
        inputField.setText("");
        if (!command.isEmpty()) {
            runCommand(command);
        }
        inputField.requestFocusInWindow();
    }

    /** Echoes the command, then hands it to the game. The game prints its replies back to us. */
    private void runCommand(String command) {
        append("> " + command + "\n", commandStyle);
        Game.runGameGUI(command);
        appendText(""); // blank line between turns
        inputField.requestFocusInWindow();
    }

    // ==================================================================
    // Helpers for building and styling the window
    // ==================================================================

    private void lockControls() {
        inputField.setEnabled(false);
        enterButton.setEnabled(false);
        saveButton.setEnabled(false);
        loadButton.setEnabled(false);
        roomItemsList.setEnabled(false);
        inventoryList.setEnabled(false);
        setAvailableDirections();
    }

    private static void fill(DefaultListModel<String> model, String... names) {
        model.clear();
        for (String name : names) {
            model.addElement(name);
        }
    }

    /** Adds text to the journal in the given style and scrolls to the bottom. */
    private void append(String text, SimpleAttributeSet style) {
        try {
            logDoc.insertString(logDoc.getLength(), text, style);
        } catch (BadLocationException e) {
            // Can't happen when inserting at the end of the document
        }
        logPane.setCaretPosition(logDoc.getLength());
    }

    /** A list where clicking an item runs an action with that item's name. */
    private JList<String> makeClickList(DefaultListModel<String> model, Font font, Consumer<String> onClick) {
        JList<String> list = new JList<>(model);
        list.setFont(font);
        list.setBackground(PINE);
        list.setForeground(BONE);
        list.setSelectionBackground(SELECT);
        list.setSelectionForeground(LANTERN);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setBorder(new EmptyBorder(4, 6, 4, 6));
        list.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!list.isEnabled()) {
                    return;
                }
                int index = list.locationToIndex(e.getPoint());
                // Only count clicks that land on an actual item, not the empty space below it
                if (index >= 0 && list.getCellBounds(index, index).contains(e.getPoint())) {
                    onClick.accept(model.get(index));
                }
            }
        });
        return list;
    }

    /** A titled list with a small italic hint underneath. */
    private static JPanel listWithHint(JList<String> list, String title, String hint, Font font) {
        JLabel hintLabel = new JLabel(hint);
        hintLabel.setFont(font.deriveFont(Font.ITALIC));
        hintLabel.setForeground(MUTED_TEXT);
        hintLabel.setBorder(new EmptyBorder(4, 2, 0, 0));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(titledScroll(list, title, EDGE), BorderLayout.CENTER);
        panel.add(hintLabel, BorderLayout.SOUTH);
        return panel;
    }

    /** A text style for the journal. */
    private static SimpleAttributeSet makeStyle(Color color, boolean bold) {
        SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setFontFamily(style, Font.SANS_SERIF);
        StyleConstants.setFontSize(style, 15);
        StyleConstants.setForeground(style, color);
        StyleConstants.setBold(style, bold);
        return style;
    }

    /** A flat forest-style button. */
    private static JButton makeButton(String text, Color background, Color foreground) {
        JButton b = new JButton(text);
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        b.setBackground(background);
        b.setForeground(foreground);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EDGE), new EmptyBorder(5, 14, 5, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Wraps a component in a scroll pane with a titled border. */
    private static JScrollPane titledScroll(JComponent content, String title, Color edge) {
        JScrollPane scroll = new JScrollPane(content);
        TitledBorder border = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(edge), title);
        border.setTitleFont(new Font(Font.SERIF, Font.BOLD, 14));
        border.setTitleColor(LANTERN);
        scroll.setBorder(border);
        scroll.setBackground(NIGHT);
        scroll.getViewport().setBackground(content.getBackground());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUI(new ForestScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        return scroll;
    }

    /** A slim dark scroll bar with no arrow buttons, so it blends into the forest colors. */
    private static class ForestScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = EDGE;
            trackColor = PINE;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return noButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return noButton();
        }

        private JButton noButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
    }

    /** Lets you run this class directly in Eclipse; it just starts the game. */
    public static void main(String[] args) {
        Game.main(args);
    }

    // Lab 16: dark screen, title fades in, then the restart button
    private class VictoryScreen extends JPanel {
        private static final long serialVersionUID = 1L;
        private float screenAlpha;
        private float buttonAlpha;
        private int healthLeft;
        private final JButton restartButton = makeButton("Start a new journey", LANTERN, NIGHT);
        private final Timer timer = new Timer(30, e -> step());
        private final String[][] achievements = {
            {"bearFed", "Bear Whisperer", "fed the bear"},
            {"bearBeaten", "Bear Brawler", "beat the bear in a fight"},
            {"banditsBeaten", "Bandit Buster", "beat the bandits in a fight"},
            {"banditsJarred", "Smells Like Victory", "jarred the bandits"},
            {"ghost", "Village Ghost", "found the secret sheet"},
            {"danced", "Dance Party", "got the village dancing"},
            {"carved", "Vandal", "carved the sign"},
            {"styled", "Fashion Icon", "wore something fabulous"}
        };

        VictoryScreen() {
            setOpaque(false);
            setLayout(new GridBagLayout());
            restartButton.setFont(new Font(Font.SERIF, Font.BOLD, 20));
            restartButton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(LANTERN), new EmptyBorder(10, 28, 10, 28)));
            restartButton.addActionListener(e -> {
                timer.stop();
                setVisible(false);
                inputField.setEnabled(true);
                append("\n", normalStyle);
                Game.restart();
                inputField.requestFocusInWindow();
            });
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(420, 0, 0, 0);   // below the achievements
            add(restartButton, c);
            addMouseListener(new MouseAdapter() { });   // block clicks to the game underneath
            addKeyListener(new KeyAdapter() { });
        }

        void start(int health) {
            healthLeft = health;
            screenAlpha = 0f;
            buttonAlpha = 0f;
            restartButton.setEnabled(false);
            setVisible(true);
            timer.restart();
        }

        private void step() {
            if (screenAlpha < 1f) {
                screenAlpha = Math.min(1f, screenAlpha + 0.025f);
            } else if (buttonAlpha < 1f) {
                buttonAlpha = Math.min(1f, buttonAlpha + 0.04f);
                restartButton.setEnabled(buttonAlpha > 0.5f);
            } else {
                timer.stop();
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setComposite(AlphaComposite.SrcOver.derive(screenAlpha * 0.94f));
            g2.setColor(NIGHT);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setComposite(AlphaComposite.SrcOver.derive(screenAlpha));
            int y = getHeight() / 2 - 190;
            drawCentered(g2, "YOU MADE IT", new Font(Font.SERIF, Font.BOLD, 56), LANTERN, y);
            drawCentered(g2, "You escaped to Newfoundland.", new Font(Font.SERIF, Font.ITALIC, 22), BONE, y += 42);
            drawCentered(g2, "Health left: " + healthLeft, new Font(Font.SANS_SERIF, Font.PLAIN, 15), MUTED_TEXT, y += 28);

            int pranks = 0;
            for (String flag : new String[] {"carved", "danced", "ghost"}) {
                if (Game.hasFlag(flag)) {
                    pranks++;
                }
            }
            if (pranks >= 2) {
                drawCentered(g2, "Back in the village, they still tell stories about the weird kid.",
                        new Font(Font.SERIF, Font.ITALIC, 16), BONE, y += 26);
            }

            int earned = 0;
            for (String[] a : achievements) {
                if (Game.hasFlag(a[0])) {
                    earned++;
                }
            }
            drawCentered(g2, "Achievements: " + earned + " of " + achievements.length,
                    new Font(Font.SERIF, Font.BOLD, 18), LANTERN, y += 40);
            for (String[] a : achievements) {
                if (Game.hasFlag(a[0])) {
                    drawCentered(g2, a[1] + "  -  " + a[2], new Font(Font.SANS_SERIF, Font.PLAIN, 15), BONE, y += 24);
                }
            }
            g2.dispose();
        }

        @Override
        protected void paintChildren(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.SrcOver.derive(buttonAlpha));
            super.paintChildren(g2);
            g2.dispose();
        }

        private void drawCentered(Graphics2D g2, String text, Font font, Color color, int y) {
            g2.setFont(font);
            g2.setColor(color);
            int w = g2.getFontMetrics().stringWidth(text);
            g2.drawString(text, (getWidth() - w) / 2, y);
        }
    }
}
