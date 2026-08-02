import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class Sudoku extends JFrame implements ActionListener {
    public static JTextField makeText(ActionListener listener, int num) {
        JTextField b = new JTextField();
        b.addActionListener(listener);
        Border border = BorderFactory.createLineBorder(Color.black,2);
        Border padding = new EmptyBorder(5,5,5,5);
        b.setBorder(new CompoundBorder(border,padding));
        b.setText(""+num);
        return b;
    }

    Sudoku() {
        JFrame frame = new JFrame("Sudoku");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(300, 300);

        JPanel entryPanel = new JPanel();
        entryPanel.setLayout(new GridLayout(9, 9));
        int count = 1;
        for (int r = 0; r < 9 ; r++) {
            for (int c = 0; c < 9 ; c++) {
                entryPanel.add(makeText(this, count++));
            }
        }
        frame.add(entryPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Sudoku::new);
    }

    public void actionPerformed(ActionEvent e) {

    }
}
