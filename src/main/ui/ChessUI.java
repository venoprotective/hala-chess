package main.ui;

import main.bot.Bot;
import main.bot.BotLevel;
import main.audio.BackgroundMusic;
import main.audio.MidiMusic;
import main.game.Game;
import main.game.GameStatus;
import main.model.board.Position;
import main.model.board.Zone;
import main.model.move.Move;
import main.model.piece.Piece;
import main.model.piece.PieceType;
import main.persistence.GameJson;
import main.rules.ZoneCrossingTraverser;
import main.util.BoardConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Sequencer;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.File;
import java.io.IOException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChessUI extends JPanel {
    private static float scale = 1.0f;

    private static final Color BG = new Color(0xFFF3F8);
    private static final Color PANEL = new Color(0xFFFCFE);
    private static final Color PANEL_DARK = new Color(0xFFF0F7);
    private static final Color BORDER = new Color(0xE9C9DE);
    private static final Color TEXT = new Color(0x583951);
    private static final Color MUTED = new Color(0x87657E);
    private static final Color ACCENT = new Color(0xAE487E);
    private static final Color PINK = new Color(0xF5AACD);
    private static final Color PINK_INK = new Color(0xA74779);
    private static final Color BLUE_INK = new Color(0x386E9E);
    private static final Color LIGHT = new Color(0xFFF0F6);
    private static final Color DARK = new Color(0xF1CDDF);
    private static final Color MIDDLE_LIGHT = new Color(0xEAF5FF);
    private static final Color MIDDLE_DARK = new Color(0xC8E1F8);
    private static final Color CENTER_LIGHT = new Color(0xFFF4D9);
    private static final Color CENTER_DARK = new Color(0xFBE5B9);
    private static final Color ALERT = new Color(0xB54469);

    private Game game = new Game();
    private final Bot bot = new Bot();
    private BotLevel botLevel = BotLevel.TWO_PLAYERS;
    private main.model.piece.Color humanColor = main.model.piece.Color.WHITE;
    private boolean botThinking;
    private boolean updatingControls;
    private Clip music;
    private Sequencer midiMusic;
    private File musicFile;

    private List<GameJson.SavedMove> reviewMoves;
    private int reviewIndex;
    private GameStatus reviewResult;

    private Position selected;
    private Set<Position> legalMoves = Set.of();

    private boolean flipped;

    private final BoardPanel boardPanel = new BoardPanel();

    private final JLabel turn =
            label("", 23, Font.BOLD, TEXT);

    private final JLabel mode =
            label("", 12, Font.BOLD, PINK_INK);

    private final JLabel check =
            label("", 12, Font.BOLD, ACCENT);

    private final JLabel blackCount =
            label("", 13, Font.PLAIN, MUTED);

    private final JLabel whiteCount =
            label("", 13, Font.PLAIN, MUTED);

    private final JLabel moveCount =
            label("", 12, Font.BOLD, MUTED);

    private final JLabel message =
            label("", 13, Font.PLAIN, MUTED);

    private final JPanel historyRows = new HistoryRows();

    private JScrollPane historyScroll;

    private final JLabel emptyHistory =
            label("Пока без ходов ♡", 13, Font.PLAIN, MUTED);

    private final JPanel historyContent =
            new JPanel(new CardLayout());

    private final JButton undoButton =
            button("Отменить ход", false);

    private final JButton flipButton =
            button("Повернуть доску", false);

    private final JComboBox<BotLevel> botLevelSelect =
            new JComboBox<>(BotLevel.values());

    private final JComboBox<String> colorSelect =
            new JComboBox<>(new String[]{"Розовые", "Голубые"});

    private final JButton saveButton = button("Сохранить JSON", false);
    private final JButton loadButton = button("Загрузить JSON", false);
    private boolean musicEnabled;

    public ChessUI() {

        super(new BorderLayout(24, 18));

        setBackground(BG);
        setBorder(new EmptyBorder(20, 26, 18, 26));
        styleCombo(botLevelSelect);
        styleCombo(colorSelect);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel logo = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        logo.setOpaque(false);

        logo.add(new PieceIcon(PieceType.KING, true, 47));
        logo.add(new PieceIcon(PieceType.PAWN, false, 40));
        logo.add(Box.createHorizontalStrut(10));

        JPanel logoText = vertical();

        logoText.add(label(
                "Hala ♡ Chess",
                30,
                Font.BOLD,
                TEXT
        ));

        logoText.add(label(
                "СТРАТЕГИЯ ·  10 × 10",
                11,
                Font.BOLD,
                ACCENT
        ));

        logo.add(logoText);
        header.add(logo, BorderLayout.WEST);

        JPanel badge = rounded(
                new Color(0xFFE6F2),
                28,
                BORDER
        );

        badge.setLayout(
                new FlowLayout(FlowLayout.CENTER, 15, 11)
        );

        badge.add(mode);

        JPanel modeArea = new JPanel(new GridBagLayout());
        modeArea.setOpaque(false);
        modeArea.add(badge);

        header.add(modeArea, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel boardArea = new JPanel(
                new BorderLayout(0, 8)
        );

        boardArea.setOpaque(false);

        JPanel legend = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 18, 0)
        );

        legend.setOpaque(false);

        legend.add(legendItem(DARK, "Углы"));
        legend.add(legendItem(MIDDLE_DARK, "Средняя зона"));
        legend.add(legendItem(CENTER_LIGHT, "Сердце доски"));

        boardArea.add(legend, BorderLayout.NORTH);
        boardArea.add(boardPanel, BorderLayout.CENTER);

        message.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        message.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, scaled(24))
        );

        message.setBorder(new EmptyBorder(0, 0, 2, 0));

        boardArea.add(message, BorderLayout.SOUTH);

        add(boardArea, BorderLayout.CENTER);
        add(createSidebar(), BorderLayout.EAST);

        undoButton.addActionListener(e -> undo());
        flipButton.addActionListener(e -> flipBoard());
        botLevelSelect.addActionListener(e -> changeBotLevel());
        colorSelect.addActionListener(e -> changeHumanColor());
        saveButton.addActionListener(e -> saveGame());
        loadButton.addActionListener(e -> loadGame());

        refresh();
    }

    public static void main(String[] args) {
        launch();
    }

    public static void launch() {

        SwingUtilities.invokeLater(() -> {

            Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getMaximumWindowBounds();
            scale = Math.max(1.0f, Math.min(1.45f,
                    Math.min(screen.width / 1440.0f, screen.height / 900.0f)));

            UIManager.put("OptionPane.background", PANEL);
            UIManager.put("Panel.background", PANEL);
            UIManager.put("OptionPane.messageForeground", TEXT);

            JFrame frame = new JFrame(
                    "Hala ♡ Chess — Шахматы Гала"
            );

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ChessUI ui = new ChessUI();
            frame.setJMenuBar(ui.createMenu());
            frame.setContentPane(ui);

            frame.setMinimumSize(dim(950, 690));
            frame.setSize(
                    Math.min(screen.width - 36, Math.max(1120, Math.round(screen.width * 0.86f))),
                    Math.min(screen.height - 36, Math.max(820, Math.round(screen.height * 0.88f)))
            );

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private JMenuBar createMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Партия");
        JMenuItem newItem = new JMenuItem("Новая партия");
        newItem.addActionListener(e -> newGame());
        JMenuItem saveItem = new JMenuItem("Сохранить в JSON...");
        saveItem.addActionListener(e -> saveGame());
        JMenuItem loadItem = new JMenuItem("Загрузить JSON...");
        loadItem.addActionListener(e -> loadGame());
        JMenuItem undoItem = new JMenuItem("Отменить ход");
        undoItem.addActionListener(e -> undo());
        gameMenu.add(newItem);
        gameMenu.addSeparator();
        gameMenu.add(saveItem);
        gameMenu.add(loadItem);
        gameMenu.addSeparator();
        gameMenu.add(undoItem);

        JMenu viewMenu = new JMenu("Вид");
        JMenuItem flipItem = new JMenuItem("Повернуть доску");
        flipItem.addActionListener(e -> flipBoard());
        viewMenu.add(flipItem);

        JMenu musicMenu = new JMenu("Музыка");
        JMenu builtInMusic = new JMenu("Встроенные мелодии");
        for (BackgroundMusic.Track track : BackgroundMusic.Track.values()) {
            JMenuItem trackItem = new JMenuItem(track.title());
            trackItem.addActionListener(e -> playDefaultMusic(track));
            builtInMusic.add(trackItem);
        }
        JMenuItem neverGonnaGiveYouUp = new JMenuItem("Never Gonna Give You Up (MIDI)");
        neverGonnaGiveYouUp.addActionListener(e -> playNeverGonnaGiveYouUp());
        builtInMusic.addSeparator();
        builtInMusic.add(neverGonnaGiveYouUp);
        JMenuItem selectMusic = new JMenuItem("Выбрать файл...");
        selectMusic.addActionListener(e -> chooseMusic());
        JMenuItem toggleMusic = new JMenuItem("Вкл. / выкл.");
        toggleMusic.addActionListener(e -> toggleMusic());
        musicMenu.add(builtInMusic);
        musicMenu.add(selectMusic);
        musicMenu.add(toggleMusic);

        JMenu reviewMenu = new JMenu("Анализ");
        JMenuItem previousMove = new JMenuItem("Предыдущий ход");
        previousMove.addActionListener(e -> showReviewMove(reviewIndex - 1));
        JMenuItem nextMove = new JMenuItem("Следующий ход");
        nextMove.addActionListener(e -> showReviewMove(reviewIndex + 1));
        JMenuItem closeReview = new JMenuItem("Закрыть просмотр");
        closeReview.addActionListener(e -> closeReview());
        reviewMenu.add(previousMove);
        reviewMenu.add(nextMove);
        reviewMenu.addSeparator();
        reviewMenu.add(closeReview);

        menuBar.add(gameMenu);
        menuBar.add(viewMenu);
        menuBar.add(musicMenu);
        menuBar.add(reviewMenu);
        styleMenuBar(menuBar);
        return menuBar;
    }

    private static void styleMenuBar(JMenuBar menuBar) {
        menuBar.setBackground(PANEL);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        for (Component component : menuBar.getComponents()) {
            if (component instanceof JMenu menu) {
                menu.setFont(new Font(Font.SANS_SERIF, Font.BOLD, scaled(13)));
                menu.setForeground(TEXT);
                menu.setBorder(new EmptyBorder(7, 11, 7, 11));
                menu.getPopupMenu().setBorder(BorderFactory.createLineBorder(BORDER));
                styleMenuItems(menu);
            }
        }
    }

    private static void styleMenuItems(JMenu menu) {
        for (Component item : menu.getMenuComponents()) {
            if (item instanceof JMenuItem menuItem) {
                menuItem.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, scaled(13)));
                menuItem.setForeground(TEXT);
                menuItem.setBackground(PANEL);
                menuItem.setBorder(new EmptyBorder(8, 16, 8, 28));
                if (menuItem instanceof JMenu nestedMenu) {
                    nestedMenu.getPopupMenu().setBorder(BorderFactory.createLineBorder(BORDER));
                    styleMenuItems(nestedMenu);
                }
            }
        }
    }

    private static void styleCombo(JComboBox<?> combo) {
        combo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, scaled(13)));
        combo.setForeground(TEXT);
        combo.setBackground(new Color(0xFFF8FC));
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(4, 8, 4, 8)
        ));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, scaled(36)));
        combo.setAlignmentX(LEFT_ALIGNMENT);
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JPanel createSidebar() {

        JPanel sidebar = vertical();

        sidebar.setPreferredSize(dim(296, 600));

        JPanel status = card();

        status.add(label(
                "♡  ЧЬЯ ОЧЕРЕДЬ?",
                11,
                Font.BOLD,
                ACCENT
        ));

        status.add(Box.createVerticalStrut(10));

        turn.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, scaled(32))
        );

        status.add(turn);
        status.add(Box.createVerticalStrut(4));

        check.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, scaled(20))
        );

        status.add(check);
        status.add(Box.createVerticalStrut(17));

        status.add(playerRow(false, blackCount));
        status.add(Box.createVerticalStrut(8));
        status.add(playerRow(true, whiteCount));

        status.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, scaled(228))
        );

        sidebar.add(status);
        sidebar.add(Box.createVerticalStrut(12));

        JPanel history = card();

        JPanel historyTitle = new JPanel(new BorderLayout());
        historyTitle.setOpaque(false);

        historyTitle.add(
                label("♡  ИСТОРИЯ ХОДОВ", 11, Font.BOLD, ACCENT),
                BorderLayout.WEST
        );

        historyTitle.add(moveCount, BorderLayout.EAST);

        historyTitle.setAlignmentX(LEFT_ALIGNMENT);

        historyTitle.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, scaled(22))
        );

        history.add(historyTitle);
        history.add(Box.createVerticalStrut(12));

        historyRows.setOpaque(true);
        historyRows.setBackground(PANEL_DARK);

        historyScroll = new JScrollPane(historyRows);

        historyScroll.setBorder(
                BorderFactory.createEmptyBorder()
        );

        historyScroll.getViewport().setBackground(PANEL_DARK);

        historyScroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        historyScroll.getVerticalScrollBar().setUnitIncrement(35);

        JPanel placeholder = new JPanel(new GridBagLayout());

        placeholder.setBackground(PANEL_DARK);
        placeholder.add(emptyHistory);

        historyContent.setOpaque(false);
        historyContent.setAlignmentX(LEFT_ALIGNMENT);
        historyContent.setMinimumSize(new Dimension(0, scaled(70)));

        historyContent.add(placeholder, "empty");
        historyContent.add(historyScroll, "moves");

        history.add(historyContent);

        sidebar.add(history);
        sidebar.add(Box.createVerticalStrut(12));

        JPanel actions = card();

        actions.add(label(
                "♡  ПАРТИЯ И НАСТРОЙКИ",
                11,
                Font.BOLD,
                ACCENT
        ));

        actions.add(Box.createVerticalStrut(10));

        JButton reset = button("Новая партия ♡", true);

        reset.addActionListener(e -> newGame());

        actions.add(reset);
        actions.add(Box.createVerticalStrut(8));
        actions.add(botLevelSelect);
        actions.add(Box.createVerticalStrut(8));
        actions.add(colorSelect);
        actions.add(Box.createVerticalStrut(8));
        actions.add(undoButton);
        actions.add(Box.createVerticalStrut(8));
        actions.add(flipButton);
        actions.add(Box.createVerticalStrut(8));
        actions.add(saveButton);
        actions.add(Box.createVerticalStrut(8));
        actions.add(loadButton);

        actions.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, scaled(340))
        );

        sidebar.add(actions);

        return sidebar;
    }

    private JPanel playerRow(boolean white, JLabel count) {

        JPanel row = rounded(
                white ? new Color(0xFFDFEF) : new Color(0xE4F3FF),
                18,
                white ? new Color(0xF3B9D7) : new Color(0xC5DEF3)
        );

        row.setLayout(new BorderLayout(8, 0));

        row.setBorder(new EmptyBorder(6, 8, 6, 10));

        row.setAlignmentX(LEFT_ALIGNMENT);

        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, scaled(43))
        );

        JPanel info = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 7, 0)
        );

        info.setOpaque(false);

        info.add(new PieceIcon(PieceType.KING, white, 28));

        info.add(label(
                white ? "Розовые" : "Голубые",
                14,
                Font.BOLD,
                white ? PINK_INK : BLUE_INK
        ));

        row.add(info, BorderLayout.WEST);

        count.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        row.add(count, BorderLayout.CENTER);

        return row;
    }

    private static JPanel vertical() {

        JPanel p = new JPanel();

        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        return p;
    }

    private static int scaled(int value) {
        return Math.round(value * scale);
    }

    private static Dimension dim(int width, int height) {
        return new Dimension(scaled(width), scaled(height));
    }

    private static JPanel card() {

        JPanel p = rounded(PANEL, 26, BORDER);

        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(15, 16, 15, 16));
        p.setAlignmentX(LEFT_ALIGNMENT);

        return p;
    }

    private static JPanel rounded(
            Color background,
            int radius,
            Color border) {

        JPanel panel = new JPanel() {

            @Override
            protected void paintComponent(Graphics graphics) {

                Graphics2D g =
                        (Graphics2D) graphics.create();

                quality(g);

                g.setColor(background);

                g.fillRoundRect(
                        0, 0,
                        getWidth() - 1,
                        getHeight() - 1,
                        radius, radius
                );

                if (border != null) {

                    g.setColor(border);

                    g.drawRoundRect(
                            0, 0,
                            getWidth() - 1,
                            getHeight() - 1,
                            radius, radius
                    );
                }

                g.dispose();

                super.paintComponent(graphics);
            }
        };

        panel.setOpaque(false);

        return panel;
    }

    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        quality(g);

        g.setPaint(new GradientPaint(
                0, 0,
                new Color(0xFFF4FA),
                getWidth(),
                getHeight(),
                new Color(0xEAF4FF)
        ));

        g.fillRect(0, 0, getWidth(), getHeight());

        // Фоновый узор из сердечек и звёздочек
        for (int y = 100; y < getHeight(); y += 84) {

            for (int x = 25; x < getWidth(); x += 92) {

                g.setColor(new Color(255, 255, 255, 180));

                if ((x + y) % 3 == 0) {

                    g.fill(heart(x + 3, y, 13));

                } else {

                    g.fill(path(
                            x + 7, y,
                            x + 10, y + 6,
                            x + 16, y + 9,
                            x + 10, y + 12,
                            x + 7, y + 18,
                            x + 4, y + 12,
                            x - 2, y + 9,
                            x + 4, y + 6
                    ));
                }
            }
        }

        g.dispose();
    }

    private static JLabel label(
            String s,
            int size,
            int style,
            Color color) {

        JLabel l = new JLabel(s);

        l.setFont(new Font(Font.SANS_SERIF, style, scaled(size)));
        l.setForeground(color);
        l.setAlignmentX(LEFT_ALIGNMENT);

        return l;
    }

    private static JButton button(
            String text,
            boolean primary) {

        JButton b = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                quality(g2);

                Color base = primary
                        ? PINK
                        : new Color(0xFCE7F4);

                if (!isEnabled()) {

                    base = new Color(0xF5EDF2);

                } else if (getModel().isPressed()) {

                    base = new Color(0xE9A3C6);

                } else if (getModel().isRollover()) {

                    base = new Color(0xFFD4EA);
                }

                g2.setColor(base);

                g2.fillRoundRect(
                        0, 0,
                        getWidth(),
                        getHeight(),
                        22, 22
                );

                if (!primary || hasFocus()) {

                    g2.setColor(hasFocus() ? ACCENT : BORDER);

                    g2.drawRoundRect(
                            0, 0,
                            getWidth() - 1,
                            getHeight() - 1,
                            22, 22
                    );
                }

                g2.dispose();

                super.paintComponent(g);
            }
        };

        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, scaled(13)));

        b.setForeground(
                primary ? new Color(0x753755) : TEXT
        );

        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);

        b.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        b.setAlignmentX(LEFT_ALIGNMENT);

        b.setMinimumSize(dim(40, 35));
        b.setPreferredSize(dim(240, 36));

        b.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, scaled(36))
        );

        return b;
    }

    private static JPanel legendItem(Color color, String text) {

        JPanel p = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 6, 0)
        );

        p.setOpaque(false);

        JPanel swatch = rounded(color, 8, BORDER);

        swatch.setPreferredSize(new Dimension(12, 12));

        p.add(swatch);
        p.add(label(text, 12, Font.PLAIN, MUTED));

        return p;
    }

    private void clearSelection() {

        selected = null;
        legalMoves = Set.of();
    }

    private void handleClick(Position pos) {

        // После завершения партии ходы запрещены
        if (reviewMoves != null || botThinking || game.getStatus() != GameStatus.IN_PROGRESS
                || (botLevel.hasBot()
                && game.getCurrentPlayer() != humanColor)) {
            return;
        }

        if (pos.equals(selected)) {

            clearSelection();
            refresh();

            return;
        }

        if (selected != null && legalMoves.contains(pos)) {

            game.makeMove(selected, pos);

            clearSelection();
            scheduleBotMove();
            refresh();

            showResultIfFinished();

            return;
        }

        Piece piece = game.getBoard().getPiece(pos);

        if (piece != null
                && piece.getColor() == game.getCurrentPlayer()) {

            selected = pos;

            legalMoves = new HashSet<>(
                    game.legalMoves(pos)
            );

        } else {

            clearSelection();
        }

        refresh();
    }

    private void newGame() {

        if (!game.getHistory().isEmpty()
                && game.getStatus() == GameStatus.IN_PROGRESS
                && JOptionPane.showConfirmDialog(
                this,
                "Начать новую партию? Текущая будет сброшена.",
                "Новая партия",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) {

            return;
        }

        resetGame();
    }

    private void changeBotLevel() {
        if (updatingControls) {
            return;
        }
        botLevel = (BotLevel) botLevelSelect.getSelectedItem();
        resetGame();
    }

    private void changeHumanColor() {
        if (updatingControls) {
            return;
        }
        humanColor = colorSelect.getSelectedIndex() == 0
                ? main.model.piece.Color.WHITE
                : main.model.piece.Color.BLACK;
        resetGame();
    }

    private void resetGame() {
        game = new Game();
        botThinking = false;
        reviewMoves = null;
        reviewIndex = 0;
        reviewResult = null;
        clearSelection();
        refresh();
        scheduleBotMove();
        scheduleBotMove();
    }

    private void saveGame() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Сохранить партию в JSON");
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".json")) {
            file = new File(file.getPath() + ".json");
        }

        try {
            List<GameJson.SavedMove> moves = reviewMoves == null
                    ? toSavedMoves(game.getHistory())
                    : reviewMoves;
            GameStatus result = reviewMoves == null ? game.getStatus() : reviewResult;
            GameJson.save(file, moves, botLevel, humanColor, flipped, result);
            message.setText("Партия сохранена: " + file.getName());
        } catch (IOException exception) {
            showFileError("Не удалось сохранить партию", exception);
        }
    }

    private void loadGame() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Загрузить партию из JSON");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            GameJson.SavedGame saved = GameJson.load(chooser.getSelectedFile());
            Game restored = replay(saved.moves()); // Проверяем все ходы до изменения открытой партии.
            if (restored.getStatus() != saved.result()) {
                throw new IOException("Результат партии не соответствует истории ходов");
            }

            updatingControls = true;
            botLevel = saved.botLevel();
            humanColor = saved.humanColor();
            flipped = saved.flipped();
            botLevelSelect.setSelectedItem(botLevel);
            colorSelect.setSelectedIndex(humanColor == main.model.piece.Color.WHITE ? 0 : 1);
            updatingControls = false;

            reviewMoves = List.copyOf(saved.moves());
            reviewIndex = 0;
            reviewResult = saved.result();
            game = new Game();
            botThinking = false;
            clearSelection();
            refresh();
        } catch (Exception exception) {
            updatingControls = false;
            showFileError("Не удалось загрузить партию", exception);
        }
    }

    private void showReviewMove(int index) {
        if (reviewMoves == null || index < 0 || index > reviewMoves.size()) {
            return;
        }
        reviewIndex = index;
        game = replay(reviewMoves.subList(0, reviewIndex));
        clearSelection();
        refresh();
        scheduleBotMove();
    }

    private void closeReview() {
        if (reviewMoves == null) {
            return;
        }
        game = replay(reviewMoves);
        reviewMoves = null;
        reviewIndex = 0;
        reviewResult = null;
        clearSelection();
        refresh();
        scheduleBotMove();
    }

    private Game replay(List<GameJson.SavedMove> moves) {
        Game restored = new Game();
        for (GameJson.SavedMove move : moves) {
            restored.makeMove(move.from(), move.to());
        }
        return restored;
    }

    private List<GameJson.SavedMove> toSavedMoves(List<Move> moves) {
        List<GameJson.SavedMove> savedMoves = new java.util.ArrayList<>();
        for (Move move : moves) {
            savedMoves.add(new GameJson.SavedMove(move.getFrom(), move.getTo()));
        }
        return savedMoves;
    }

    private void chooseMusic() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выбрать фоновую музыку (WAV, AU, AIFF)");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            closeMusic();
            musicFile = chooser.getSelectedFile();
            music = AudioSystem.getClip();
            music.open(AudioSystem.getAudioInputStream(musicFile));
            musicEnabled = false;
            toggleMusic();
        } catch (Exception exception) {
            music = null;
            musicEnabled = false;
            showFileError("Не удалось открыть аудиофайл", exception);
        }
    }

    private void playDefaultMusic(BackgroundMusic.Track track) {
        try {
            closeMusic();
            musicFile = null;
            music = BackgroundMusic.createTrack(track);
            musicEnabled = false;
            toggleMusic();
            message.setText("Включена мелодия: " + track.title() + " ♫");
        } catch (Exception exception) {
            music = null;
            musicEnabled = false;
            showFileError("Не удалось включить музыку", exception);
        }
    }

    private void playNeverGonnaGiveYouUp() {
        try {
            closeMusic();
            musicFile = null;
            midiMusic = MidiSystem.getSequencer();
            midiMusic.open();
            midiMusic.setSequence(MidiMusic.neverGonnaGiveYouUp());
            midiMusic.setLoopCount(Sequencer.LOOP_CONTINUOUSLY);
            musicEnabled = false;
            toggleMusic();
            message.setText("Включена MIDI-композиция ♫");
        } catch (Exception exception) {
            midiMusic = null;
            musicEnabled = false;
            showFileError("Не удалось включить MIDI", exception);
        }
    }

    private void toggleMusic() {
        if (music == null && midiMusic == null) {
            musicEnabled = false;
            if (musicFile == null) {
                chooseMusic();
            }
            return;
        }
        musicEnabled = !musicEnabled;
        if (musicEnabled) {
            if (music != null) {
                music.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                midiMusic.start();
            }
        } else {
            if (music != null) {
                music.stop();
            } else {
                midiMusic.stop();
            }
        }
    }

    private void closeMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
        if (midiMusic != null) {
            midiMusic.stop();
            midiMusic.close();
            midiMusic = null;
        }
    }

    private void showFileError(String title, Exception exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(), title, JOptionPane.ERROR_MESSAGE);
    }

    private void undo() {

        List<Move> history = game.getHistory();

        if (history.isEmpty()) {
            return;
        }

        int movesToUndo = botLevel.hasBot() && history.size() >= 2 ? 2 : 1;
        game = replay(toSavedMoves(history.subList(0, history.size() - movesToUndo)));

        clearSelection();
        refresh();
        scheduleBotMove();
    }

    private void scheduleBotMove() {
        if (!botLevel.hasBot() || game.getStatus() != GameStatus.IN_PROGRESS
                || reviewMoves != null || game.getCurrentPlayer() == humanColor) {
            return;
        }
        Game botGame = game;
        botThinking = true;
        new Timer(350, e -> {
            ((Timer) e.getSource()).stop();
            if (game != botGame || !botThinking) {
                return;
            }
            bot.chooseMove(game, botLevel).ifPresent(move ->
                    game.makeMove(move.from(), move.to()));
            botThinking = false;
            clearSelection();
            refresh();
            showResultIfFinished();
        }).start();
    }

    private void showResultIfFinished() {
        if (game.getStatus() != GameStatus.IN_PROGRESS && isShowing()) {
            JOptionPane.showMessageDialog(
                    this, resultMessage(), turn.getText(), JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void flipBoard() {

        flipped = !flipped;

        boardPanel.repaint();

        flipButton.setText(
                flipped
                        ? "Вернуть доску"
                        : "Повернуть доску"
        );
    }

    private void refresh() {

        GameStatus status = game.getStatus();

        boolean playing = status == GameStatus.IN_PROGRESS;

        boolean white = game.getCurrentPlayer()
                == main.model.piece.Color.WHITE;

        mode.setText(botLevel.hasBot()
                ? "♡  БОТ: " + botLevel.toString().toUpperCase()
                : "♡  ДУЭЛЬ НА ДВОИХ");
        colorSelect.setEnabled(botLevel.hasBot());

        turn.setText(switch (status) {

            case IN_PROGRESS ->
                    botThinking ? "Бот думает..." : white ? "Ход розовых" : "Ход голубых";

            case WHITE_WINS -> "Розовые победили!";

            case BLACK_WINS -> "Голубые победили!";

            case DRAW -> "Ничья ♡";
        });

        turn.setForeground(
                status == GameStatus.DRAW
                        ? TEXT
                        : status == GameStatus.WHITE_WINS
                        || (playing && white)
                        ? PINK_INK
                        : BLUE_INK
        );

        boolean threatened =
                playing && game.getWinChecker().isKingInCheck(
                        game.getBoard(),
                        game.getCurrentPlayer(),
                        game.getValidatorFactory()
                );

        check.setText(
                !playing
                        ? resultMessage()
                        : threatened
                        ? "Гала! Король под боем"
                        : "Партия в процессе ♡"
        );

        check.setForeground(
                threatened ? ALERT : ACCENT
        );

        whiteCount.setText(
                pieceCount(main.model.piece.Color.WHITE)
        );

        blackCount.setText(
                pieceCount(main.model.piece.Color.BLACK)
        );

        List<Move> history = game.getHistory();

        moveCount.setText(
                String.format("%02d", history.size())
        );

        historyRows.removeAll();

        for (int i = 0; i < history.size(); i++) {

            historyRows.add(
                    historyRow(history.get(i), i)
            );
        }

        historyRows.add(Box.createVerticalGlue());

        historyRows.revalidate();
        historyRows.repaint();

        ((CardLayout) historyContent.getLayout()).show(
                historyContent,
                history.isEmpty() ? "empty" : "moves"
        );

        if (!history.isEmpty()) {

            SwingUtilities.invokeLater(() ->
                    historyScroll.getVerticalScrollBar().setValue(
                            historyScroll.getVerticalScrollBar().getMaximum()
                    )
            );
        }

        undoButton.setEnabled(reviewMoves == null && !history.isEmpty());

        if (reviewMoves != null) {

            message.setText("Просмотр партии: ход " + reviewIndex + " из " + reviewMoves.size());

        } else if (!playing) {

            message.setText(
                    "Можно начать новую партию или отменить последний ход"
            );

        } else if (selected != null) {

            Piece p = game.getBoard().getPiece(selected);

            message.setText(
                    pieceName(p.getType())
                            + " · "
                            + selected
                            + " — "
                            + (legalMoves.isEmpty()
                            ? "нет доступных ходов"
                            : "выбери подсвеченную клетку ("
                            + legalMoves.size() + ")")
            );

        } else if (botThinking) {
            message.setText("Бот выбирает ход...");
        } else {

            message.setText(
                    "Выбери фигуру "
                            + (white ? "розовых" : "голубых")
                            + ", чтобы увидеть доступные ходы"
            );
        }

        boardPanel.repaint();
    }

    // Причина завершения партии
    private String resultMessage() {

        return switch (game.getStatus()) {

            case WHITE_WINS ->
                    game.getBoard().countPieces(
                            main.model.piece.Color.BLACK,
                            PieceType.KING
                    ) == 0
                            ? "Оба голубых короля съедены!"
                            : "Оба розовых короля в центре!";

            case BLACK_WINS ->
                    game.getBoard().countPieces(
                            main.model.piece.Color.WHITE,
                            PieceType.KING
                    ) == 0
                            ? "Оба розовых короля съедены!"
                            : "Оба голубых короля в центре!";

            case DRAW -> "У каждой стороны по 1 королю";

            case IN_PROGRESS -> "";
        };
    }

    private String pieceCount(main.model.piece.Color color) {

        int count = 0;

        for (PieceType type : PieceType.values()) {

            count += (int) game.getBoard().countPieces(
                    color,
                    type
            );
        }

        long kings = game.getBoard().countPieces(
                color,
                PieceType.KING
        );

        return count + " фигур  ·  " + kings + "/2 кор.";
    }

    private static String pieceName(PieceType type) {

        return switch (type) {

            case KING -> "Король";
            case ROOK -> "Ладья";
            case BISHOP -> "Слон";
            case PAWN -> "Пешка";
        };
    }

    private static class HistoryRows extends JPanel
            implements Scrollable {

        HistoryRows() {

            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }

        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        public int getScrollableUnitIncrement(
                Rectangle r,
                int orientation,
                int direction) {

            return 35;
        }

        public int getScrollableBlockIncrement(
                Rectangle r,
                int orientation,
                int direction) {

            return Math.max(35, r.height - 35);
        }

        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        public boolean getScrollableTracksViewportHeight() {

            return getParent() instanceof JViewport v
                    && getPreferredSize().height < v.getHeight();
        }
    }

    private JPanel historyRow(Move m, int index) {

        JPanel row = new JPanel(new BorderLayout(7, 0));

        row.setBorder(new EmptyBorder(3, 8, 3, 8));
        row.setAlignmentX(LEFT_ALIGNMENT);

        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 35)
        );

        row.setPreferredSize(new Dimension(200, 35));

        row.setBackground(
                index % 2 == 0 ? PANEL_DARK : PANEL
        );

        JLabel number = label(
                String.format("%02d", index + 1),
                12,
                Font.PLAIN,
                MUTED
        );

        number.setPreferredSize(new Dimension(24, 28));

        row.add(number, BorderLayout.WEST);

        JPanel middle = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 5, 0)
        );

        middle.setOpaque(false);

        middle.add(new PieceIcon(
                m.getMoved().getType(),
                m.getMoved().getColor()
                        == main.model.piece.Color.WHITE,
                25
        ));

        middle.add(label(
                m.getFrom()
                        + (m.isCapture() ? " × " : " → ")
                        + m.getTo(),
                14,
                Font.BOLD,
                TEXT
        ));

        row.add(middle, BorderLayout.CENTER);

        if (m.isCapture()) {

            row.add(
                    label("взятие", 11, Font.PLAIN, ACCENT),
                    BorderLayout.EAST
            );
        }

        return row;
    }

    private class BoardPanel extends JPanel {

        private Position hover;

        private int x0;
        private int y0;
        private int cell;

        BoardPanel() {

            setOpaque(false);
            setPreferredSize(new Dimension(650, 650));
            setMinimumSize(new Dimension(400, 400));

            MouseAdapter mouse = new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {

                    if (!SwingUtilities.isLeftMouseButton(e)) {
                        return;
                    }

                    Position p = at(e.getX(), e.getY());

                    if (p != null) {
                        handleClick(p);
                    }
                }

                @Override
                public void mouseMoved(MouseEvent e) {

                    hover = at(e.getX(), e.getY());

                    setCursor(
                            hover == null
                                    ? Cursor.getDefaultCursor()
                                    : Cursor.getPredefinedCursor(
                                    Cursor.HAND_CURSOR
                            )
                    );

                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {

                    hover = null;
                    repaint();
                }
            };

            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        private void geometry() {

            int n = game.getBoard().size();

            cell = Math.max(
                    1,
                    (Math.min(getWidth(), getHeight()) - 54) / n
            );

            x0 = (getWidth() - cell * n) / 2;
            y0 = (getHeight() - cell * n) / 2;
        }

        private Position at(int x, int y) {

            geometry();

            int n = game.getBoard().size();

            if (x < x0 || y < y0
                    || x >= x0 + n * cell
                    || y >= y0 + n * cell) {

                return null;
            }

            int col = (x - x0) / cell;
            int row = (y - y0) / cell;

            return new Position(
                    flipped ? row : n - 1 - row,
                    flipped ? n - 1 - col : col
            );
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            quality(g);
            geometry();

            int n = game.getBoard().size();

            int side = n * cell;

            g.setColor(new Color(0xE4C9DA));

            g.fillRoundRect(
                    x0 - 21,
                    y0 - 18,
                    side + 42,
                    side + 45,
                    28, 28
            );

            g.setColor(PANEL);

            g.fillRoundRect(
                    x0 - 23,
                    y0 - 23,
                    side + 46,
                    side + 46,
                    27, 27
            );

            g.setColor(BORDER);

            g.drawRoundRect(
                    x0 - 23,
                    y0 - 23,
                    side + 46,
                    side + 46,
                    27, 27
            );

            List<Move> history = game.getHistory();

            Move last = history.isEmpty()
                    ? null
                    : history.get(history.size() - 1);

            for (int r = 0; r < n; r++) {

                for (int c = 0; c < n; c++) {

                    Position pos = new Position(
                            flipped ? r : n - 1 - r,
                            flipped ? n - 1 - c : c
                    );

                    int x = x0 + c * cell;
                    int y = y0 + r * cell;

                    boolean light =
                            (pos.row() + pos.col()) % 2 != 0;

                    boolean center =
                            BoardConstants.CENTER_SQUARES.contains(pos);

                    boolean middle =
                            game.getBoard().zoneAt(pos) == Zone.MIDDLE;

                    Color tile = center
                            ? (light ? CENTER_LIGHT : CENTER_DARK)
                            : middle
                            ? (light ? MIDDLE_LIGHT : MIDDLE_DARK)
                            : (light ? LIGHT : DARK);

                    g.setColor(tile);
                    g.fillRect(x, y, cell, cell);

                    // Подсветка последнего хода
                    if (last != null
                            && (pos.equals(last.getFrom())
                            || pos.equals(last.getTo()))) {

                        g.setColor(
                                new Color(245, 196, 128, 115)
                        );

                        g.fillRect(x, y, cell, cell);
                    }

                    // Выбранная фигура
                    if (pos.equals(selected)) {

                        g.setColor(
                                new Color(255, 202, 232, 210)
                        );

                        g.fillRect(x, y, cell, cell);

                        g.setColor(PINK_INK);

                        g.setStroke(new BasicStroke(3));

                        g.drawRect(
                                x + 2,
                                y + 2,
                                cell - 4,
                                cell - 4
                        );
                    }

                    Piece piece = game.getBoard().getPiece(pos);

                    if (center && piece == null) {

                        g.setColor(new Color(0xDF9AAD));

                        g.fill(heart(
                                x + cell / 2.0,
                                y + cell / 2.0,
                                cell * 0.29
                        ));
                    }

                    if (piece != null) {

                        paintPiece(
                                g,
                                piece.getType(),
                                piece.getColor()
                                        == main.model.piece.Color.WHITE,
                                x + cell * 0.07,
                                y + cell * 0.07,
                                cell * 0.86
                        );
                    }

                    // Доступные ходы
                    if (legalMoves.contains(pos)) {

                        if (piece == null) {

                            int d = Math.max(8, cell / 4);

                            g.setColor(
                                    new Color(158, 69, 131, 175)
                            );

                            g.fillOval(
                                    x + (cell - d) / 2,
                                    y + (cell - d) / 2,
                                    d, d
                            );

                        } else {

                            g.setColor(
                                    new Color(184, 61, 110, 220)
                            );

                            g.setStroke(new BasicStroke(
                                    Math.max(3f, cell / 14f)
                            ));

                            g.drawOval(
                                    x + 4,
                                    y + 4,
                                    cell - 8,
                                    cell - 8
                            );
                        }
                    }

                    if (pos.equals(hover)) {

                        g.setColor(
                                new Color(255, 255, 255, 130)
                        );

                        g.setStroke(new BasicStroke(2));

                        g.drawRect(
                                x + 1,
                                y + 1,
                                cell - 2,
                                cell - 2
                        );
                    }
                }
            }

            // Границы зон
            g.setStroke(new BasicStroke(2f));

            g.setColor(new Color(182, 143, 180, 190));

            for (int line : new int[]{4, 6}) {

                int offset = line * cell;

                g.drawLine(
                        x0 + offset,
                        y0,
                        x0 + offset,
                        y0 + side
                );

                g.drawLine(
                        x0,
                        y0 + offset,
                        x0 + side,
                        y0 + offset
                );
            }

            g.setColor(new Color(0xD4A575));

            g.drawRect(
                    x0 + 4 * cell,
                    y0 + 4 * cell,
                    2 * cell,
                    2 * cell
            );

            // Маршрут фигуры при наведении
            drawMovePath(g);

            // Координаты
            g.setColor(MUTED);

            g.setFont(
                    new Font(Font.MONOSPACED, Font.BOLD, 12)
            );

            FontMetrics fm = g.getFontMetrics();

            for (int i = 0; i < n; i++) {

                String file = String.valueOf(
                        (char) ('a' + (flipped ? n - 1 - i : i))
                );

                String rank = String.valueOf(
                        flipped ? i + 1 : n - i
                );

                int midX = x0 + cell * i + cell / 2;

                int midY = y0 + cell * i + cell / 2
                        + fm.getAscent() / 2 - 1;

                g.drawString(
                        file,
                        midX - fm.stringWidth(file) / 2,
                        y0 - 8
                );

                g.drawString(
                        file,
                        midX - fm.stringWidth(file) / 2,
                        y0 + side + 15
                );

                g.drawString(
                        rank,
                        x0 - 12 - fm.stringWidth(rank) / 2,
                        midY
                );

                g.drawString(
                        rank,
                        x0 + side + 12 - fm.stringWidth(rank) / 2,
                        midY
                );
            }

            g.dispose();
        }

        private void drawMovePath(Graphics2D graphics) {

            if (selected == null
                    || hover == null
                    || !legalMoves.contains(hover)) {

                return;
            }

            Piece piece = game.getBoard().getPiece(selected);

            if (piece == null
                    || (piece.getType() != PieceType.ROOK
                    && piece.getType() != PieceType.BISHOP)) {

                return;
            }

            List<Position> points =
                    ZoneCrossingTraverser.pathForMove(
                            game.getBoard(),
                            selected,
                            hover,
                            piece,
                            piece.getType() == PieceType.ROOK
                    );

            if (points.size() < 2) {
                return;
            }

            Graphics2D g =
                    (Graphics2D) graphics.create();

            Path2D route = new Path2D.Double();

            int n = game.getBoard().size();

            for (int i = 0; i < points.size(); i++) {

                Position p = points.get(i);

                int col = flipped
                        ? n - 1 - p.col()
                        : p.col();

                int row = flipped
                        ? p.row()
                        : n - 1 - p.row();

                double x = x0 + (col + 0.5) * cell;
                double y = y0 + (row + 0.5) * cell;

                if (i == 0) {
                    route.moveTo(x, y);
                } else {
                    route.lineTo(x, y);
                }
            }

            g.setColor(new Color(255, 255, 255, 210));

            g.setStroke(new BasicStroke(
                    6,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            g.draw(route);

            g.setColor(
                    piece.getColor() == main.model.piece.Color.WHITE
                            ? PINK_INK
                            : BLUE_INK
            );

            g.setStroke(new BasicStroke(
                    3.5f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND,
                    10f,
                    new float[]{7f, 6f},
                    0f
            ));

            g.draw(route);

            g.dispose();
        }
    }

    private static class PieceIcon extends JComponent {

        private final PieceType type;

        private final boolean white;

        private final int size;

        PieceIcon(PieceType type, boolean white, int size) {

            this.type = type;
            this.white = white;
            this.size = scaled(size);

            setPreferredSize(new Dimension(this.size, this.size));
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            paintPiece(
                    (Graphics2D) graphics,
                    type,
                    white,
                    0, 0,
                    size
            );
        }
    }

    // Отрисовка кавайных фигурок
    private static void paintPiece(
            Graphics2D graphics,
            PieceType type,
            boolean white,
            double x,
            double y,
            double size) {

        Graphics2D g = (Graphics2D) graphics.create();

        quality(g);

        g.translate(x, y);
        g.scale(size / 64.0, size / 64.0);

        Color outline = white
                ? new Color(0xA44778)
                : new Color(0x4879A4);

        Color top = white
                ? new Color(0xFFE0EE)
                : new Color(0xD6F1FF);

        Color bottom = white
                ? new Color(0xF090BE)
                : new Color(0x84BFEF);

        Color detail = white
                ? new Color(0xD26CA0)
                : new Color(0x609FCD);

        g.setColor(new Color(114, 64, 106, 34));

        g.fill(new Ellipse2D.Double(10, 54, 44, 7));

        Shape body = switch (type) {

            case PAWN -> path(
                    25, 27,
                    24, 36,
                    17, 47,
                    47, 47,
                    40, 36,
                    39, 27
            );

            case ROOK -> path(
                    14, 11, 23, 11,
                    23, 18, 28, 18,
                    28, 11, 36, 11,
                    36, 18, 41, 18,
                    41, 11, 50, 11,
                    50, 24, 43, 30,
                    43, 41, 48, 47,
                    16, 47, 21, 41,
                    21, 30, 14, 24
            );

            case BISHOP -> path(
                    24, 29,
                    22, 38,
                    17, 47,
                    47, 47,
                    42, 38,
                    40, 29
            );

            case KING -> path(
                    16, 20, 23, 16,
                    32, 23, 41, 16,
                    48, 20, 51, 26,
                    42, 40, 45, 47,
                    19, 47, 22, 40,
                    13, 26
            );
        };

        fillShape(g, body, top, bottom, outline);

        if (type == PieceType.PAWN) {

            fillShape(
                    g,
                    new Ellipse2D.Double(22, 10, 20, 20),
                    top, bottom, outline
            );

        } else if (type == PieceType.BISHOP) {

            Path2D head = new Path2D.Double();

            head.moveTo(32, 9);
            head.curveTo(29, 16, 14, 20, 20, 30);
            head.curveTo(25, 37, 39, 37, 44, 30);
            head.curveTo(50, 20, 35, 16, 32, 9);
            head.closePath();

            fillShape(g, head, top, bottom, outline);

            g.setColor(outline);

            g.setStroke(new BasicStroke(
                    2.3f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            g.draw(new Line2D.Double(36, 16, 32, 21));

            fillShape(
                    g,
                    new Ellipse2D.Double(29, 5, 6, 6),
                    top, bottom, outline
            );

        } else if (type == PieceType.KING) {

            fillShape(
                    g,
                    path(
                            29, 4, 35, 4,
                            35, 10, 41, 10,
                            41, 16, 35, 16,
                            35, 23, 29, 23,
                            29, 16, 23, 16,
                            23, 10, 29, 10
                    ),
                    top, bottom, outline
            );

            g.setColor(detail);

            g.setStroke(new BasicStroke(
                    1.7f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            g.fill(heart(32, 39, 8));

        } else {

            g.setColor(detail);

            g.setStroke(new BasicStroke(
                    1.5f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            g.draw(new Line2D.Double(23, 30, 41, 30));
        }

        // Глазки, улыбка и румянец
        double faceY = switch (type) {

            case PAWN -> 19;
            case BISHOP -> 27;
            case ROOK -> 35;
            case KING -> 30;
        };

        double eyeSpacing =
                type == PieceType.PAWN ? 4.1 : 5.2;

        g.setColor(new Color(0xF58AB2));

        g.fill(new Ellipse2D.Double(
                32 - eyeSpacing - 4.4,
                faceY + 2.3,
                5, 2.8
        ));

        g.fill(new Ellipse2D.Double(
                32 + eyeSpacing - 0.5,
                faceY + 2.3,
                5, 2.8
        ));

        g.setColor(new Color(0x523B57));

        g.fill(new Ellipse2D.Double(
                32 - eyeSpacing - 1.5,
                faceY - 1.5,
                3.2, 4
        ));

        g.fill(new Ellipse2D.Double(
                32 + eyeSpacing - 1.5,
                faceY - 1.5,
                3.2, 4
        ));

        g.setStroke(new BasicStroke(
                1.2f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g.draw(new Arc2D.Double(
                29.5,
                faceY + 1.2,
                5, 3.6,
                180, 180,
                Arc2D.OPEN
        ));

        // Бантик у пешки
        if (type == PieceType.PAWN) {

            Color ribbon = white
                    ? new Color(0xE67DAF)
                    : new Color(0x78BAE9);

            fillShape(
                    g,
                    path(25, 30, 32, 34, 25, 38, 25, 30),
                    ribbon, ribbon, outline
            );

            fillShape(
                    g,
                    path(39, 30, 32, 34, 39, 38, 39, 30),
                    ribbon, ribbon, outline
            );

            g.setColor(top);

            g.fill(new Ellipse2D.Double(30, 32, 4, 4));
        }

        fillShape(
                g,
                new RoundRectangle2D.Double(
                        15, 43, 34, 8, 4, 4
                ),
                top, bottom, outline
        );

        fillShape(
                g,
                new RoundRectangle2D.Double(
                        12, 50, 40, 7, 3, 3
                ),
                top, bottom, outline
        );

        g.setColor(detail);

        g.setStroke(new BasicStroke(1.1f));

        g.draw(new Line2D.Double(17, 53, 47, 53));

        g.dispose();
    }

    private static Path2D path(double... p) {

        Path2D shape = new Path2D.Double();

        shape.moveTo(p[0], p[1]);

        for (int i = 2; i < p.length; i += 2) {
            shape.lineTo(p[i], p[i + 1]);
        }

        shape.closePath();

        return shape;
    }

    private static void fillShape(
            Graphics2D g,
            Shape shape,
            Color top,
            Color bottom,
            Color edge) {

        g.setPaint(new GradientPaint(
                0, 5, top,
                0, 58, bottom
        ));

        g.fill(shape);

        g.setColor(edge);

        g.setStroke(new BasicStroke(
                1.8f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));

        g.draw(shape);
    }

    private static Shape heart(
            double centerX,
            double centerY,
            double size) {

        Path2D h = new Path2D.Double();

        h.moveTo(0, 0.42);

        h.curveTo(
                -0.9, -0.12,
                -0.40, -0.73,
                0, -0.35
        );

        h.curveTo(
                0.40, -0.73,
                0.9, -0.12,
                0, 0.42
        );

        h.closePath();

        AffineTransform t = new AffineTransform();

        t.translate(centerX, centerY);
        t.scale(size, size);

        return t.createTransformedShape(h);
    }

    private static void quality(Graphics2D g) {

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        g.setRenderingHint(
                RenderingHints.KEY_STROKE_CONTROL,
                RenderingHints.VALUE_STROKE_PURE
        );
    }
}
