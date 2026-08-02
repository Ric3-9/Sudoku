import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class Sudoku extends JFrame implements ActionListener {
    private static final JTextField[][] inputs = new JTextField[9][9];
    private static final JFrame frame = new JFrame("Sudoku");
    private static final JFrame mainFrame = new JFrame("Sudoku");
    private boolean activeWindow = true;
    ArrayList<String> undoMoves = new ArrayList<>();
    ArrayList<String> lastMove = new ArrayList<>();
    Map<Integer,String> totalMoves = new HashMap<>();
    int moves = 0;
    Sudoku() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 400);

        JPanel entryPanel = new JPanel();
        entryPanel.setLayout(new GridLayout(9, 9));

        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Menu");
        menuBar.add(menu);
        JMenuItem newGame = new JMenuItem("New Game");
        JMenuItem clear = new JMenuItem("Clear");
        JMenuItem quit = new JMenuItem("Quit");
        JMenuItem undo = new JMenuItem("Undo");
        JMenuItem redo = new JMenuItem("Re-do");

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

        int counter = 1;
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                inputs[row][col] = new JTextField(1);
                inputs[row][col].setHorizontalAlignment(JTextField.CENTER);
                Border border = BorderFactory.createLineBorder(Color.black,2);
                Border padding = new EmptyBorder(5,5,5,5);
                inputs[row][col].setBorder(new CompoundBorder(border,padding));
                inputs[row][col].setText(""+counter);
                entryPanel.add(inputs[row][col]);
                counter++;
            }
        }
        frame.add(entryPanel, BorderLayout.CENTER);
        accessMainMenu();
        frame.setVisible(true);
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
                        inputs[row][col].setText("");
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
                }else {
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
}
