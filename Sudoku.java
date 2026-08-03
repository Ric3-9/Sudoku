import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class Sudoku extends JFrame implements ActionListener {
    private static final JTextField[][] inputs = new JTextField[9][9];
    private static final boolean[][] isStartingNumber = new boolean[9][9];
    private static final JFrame frame = new JFrame("Sudoku");
    private static final JFrame mainFrame = new JFrame("Sudoku");
    private boolean activeWindow = true;
    private final ArrayList<String> undoMoves = new ArrayList<>();
    private final ArrayList<String> lastMove = new ArrayList<>();
    private final Map<Integer,String> totalMoves = new HashMap<>();
    private int moves = 0;
    private final Color randNumColor = new Color(119, 214, 214);
    Sudoku() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel entryPanel = new JPanel();
        entryPanel.setLayout(new GridLayout(9, 9));
        JMenu menu = new JMenu("Menu");
        JMenuBar menuBar = new JMenuBar();

        JMenuItem newGame = new JMenuItem("New Game");
        JMenuItem clear = new JMenuItem("Clear");
        JMenuItem quit = new JMenuItem("Quit");
        JMenuItem undo = new JMenuItem("Undo");
        JMenuItem redo = new JMenuItem("Re-do");

        menuBar.add(menu);
        menuBar.add(clear);
        menuBar.add(undo);
        menuBar.add(redo);
        menu.add(newGame);
        menu.add(quit);
        clear.setActionCommand("Clear");
        undo.setActionCommand("Undo");
        redo.setActionCommand("Re-do");
        newGame.setActionCommand("New Game");
        quit.setActionCommand("Quit");
        clear.addActionListener(this);
        undo.addActionListener(this);
        redo.addActionListener(this);
        newGame.addActionListener(this);
        quit.addActionListener(this);
        frame.setJMenuBar(menuBar);

        Color color1 = new Color(224, 224, 224);
        Color color2 = Color.WHITE;

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                inputs[row][col] = new JTextField(1);
                inputs[row][col].setHorizontalAlignment(JTextField.CENTER);
                Border border = BorderFactory.createLineBorder(Color.black,1);
                Border padding = new EmptyBorder(5,5,5,5);
                inputs[row][col].setBorder(new CompoundBorder(border,padding));
                inputs[row][col].setFont(new Font("Arial",Font.BOLD,24));
                inputs[row][col].setText("");
                inputs[row][col].setOpaque(true);

                isStartingNumber[row][col] = false;
                int blockRow = row / 3;
                int blockCol = col / 3;
                int top = (row % 3 == 0) ? 3 : 1;
                int left = (col % 3 == 0) ? 3 : 1;
                int bottom = 1;
                int right = 1;
                if (row == 8) bottom = 3;
                if (col == 8) right = 3;
                inputs[row][col].setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, Color.black));

                if ((blockRow + blockCol) % 2 == 0) {
                    inputs[row][col].setBackground(color1);
                } else inputs[row][col].setBackground(color2);
                entryPanel.add(inputs[row][col]);

            }
        }
        generateMap();

        frame.add(entryPanel, BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);
        accessMainMenu();
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Sudoku::new);
    }

    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        switch (command) {
            case "Clear" -> {
                for (int row = 0; row < 9; row++) {
                    for (int col = 0; col < 9; col++) {
                        if (!isStartingNumber[row][col]) inputs[row][col].setText("");
                    }
                }
                totalMoves.clear();
                undoMoves.clear();
                lastMove.clear();
                moves = 0;
            }
            case "Quit" -> {
                activeWindow = false;
                mainFrame.setLocation(frame.getLocation());
                accessMainMenu();
            }
            case "Continue" -> {
                frame.setLocation(mainFrame.getLocation());
                mainFrame.setSize(frame.getSize());
                activeWindow = true;
            }
            case "Undo", "Re-do" -> {
                if (command.equals("Undo") && !totalMoves.isEmpty() && moves > 0) {
                    System.out.println(command + " " + totalMoves.get(moves));
                    totalMoves.remove(moves);
                    if (!undoMoves.isEmpty()) undoMoves.removeLast();
                    moves--;
                } else if (command.equals("Undo")) {
                    System.out.println("Can't undo any further");
                } else {
                    if (!lastMove.isEmpty() && moves < lastMove.size()) {
                        String redoMove = String.valueOf(lastMove.get(moves));
                        moves++;
                        totalMoves.put(moves, redoMove);
                        undoMoves.add(redoMove);
                        System.out.println(command + " " + redoMove);
                    }
                }
            }
        }

        if (!command.equals("Undo") && !command.equals("Re-do") && !command.equals("Clear")) {
            ++moves;
            totalMoves.put(moves, command);
            System.out.println(moves + " : " + totalMoves.get(moves));
            lastMove.add(String.valueOf(totalMoves.get(moves)));
            undoMoves.add(command);
        }
        frame.setVisible(activeWindow);
        mainFrame.setVisible(!activeWindow);
    }
    public void accessMainMenu() {
        mainFrame.setSize(frame.getSize());
        mainFrame.setLocation(frame.getLocation());
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JButton continueGameButton = new JButton("Continue");
        continueGameButton.addActionListener(this);
        continueGameButton.setActionCommand("Continue");
        JPanel buttonPanel = new JPanel();

        buttonPanel.add(continueGameButton);
        mainFrame.add(buttonPanel);
    }
    public boolean isValid(JTextField[][] board, int row, int col, int num) {
        String numStr = String.valueOf(num);

        for (int i = 0; i < 9; i++) {
            if (board[row][i].getText().equals(numStr)) return false;
            if (board[i][col].getText().equals(numStr)) return false;
        }
        int rowStart = row - (row % 3);
        int colStart = col - (col % 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[rowStart + r][colStart + c].getText().equals(numStr)) return false;
            }
        }
        return true;
    }

    public void generateMap() {
        ArrayList<Integer>[][] map = new ArrayList[9][9];
        Random random = new Random();
        int assignedCount = 0;
        while (assignedCount < 36) {
            int targetRow = random.nextInt(9);
            int targetCol = random.nextInt(9);

            if (inputs[targetRow][targetCol].getText().equals("")) {
                int randomDigit = random.nextInt(9) + 1;
                inputs[targetRow][targetCol].setText(String.valueOf(randomDigit));

                isStartingNumber[targetRow][targetCol] = true;

                assignedCount++;
            }
        }
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                //make it so it starts over if there are overlapping numbers
            }
        }
    }
}
