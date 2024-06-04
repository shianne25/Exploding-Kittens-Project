import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;

/**
 * class to display instructions
 * @see Main
 * @see startScreen
 */
public class instruction extends JFrame{

    private JLabel howToPlay;
    private JLabel allCards;
    private JPanel panel;
    private JButton returnStart;
    private JButton playGame;

    /**
     * constructor that makes instruction form and opens the startScreen when returnStart button clicked or run the game when playGame button clicked
     */
    public instruction(){
        setTitle("Instructions");
        setLocationRelativeTo(null);
        setSize(1000, 800);
        setVisible(true);
        setContentPane(panel);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(startScreen.DISPOSE_ON_CLOSE);

        //set sizing of the labels
        ImageIcon original = new ImageIcon("src/images/howTo.jpg");
        Image img = original.getImage().getScaledInstance(500, 500, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        howToPlay.setIcon(icon);

        ImageIcon original1 = new ImageIcon("src/images/cardExplanations.jpg");
        Image img1 = original1.getImage().getScaledInstance(500, 500, Image.SCALE_DEFAULT);
        ImageIcon icon1 = new ImageIcon(img1);
        allCards.setIcon(icon1);

        //beautifying the screen
        panel.setBackground(Color.decode("#800000"));
        returnStart.setBackground(Color.decode("#800000"));
        returnStart.setForeground(Color.WHITE);
        playGame.setBackground(Color.decode("#800000"));
        playGame.setForeground(Color.WHITE);

        //when return to start is clicked, open the startScreen form without playing music again
        returnStart.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                close();
                startScreen s = new startScreen(false);
                s.setVisible(true);
            }
        });
        //when playGame is clicked, the main form opens and the game begins
        playGame.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                close();
                Main m = new Main();
                m.setVisible(true);
            }
        });
    }

    /**
     * method to run this class
     * @param args
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new instruction();
            }
        });
    }

    /**
     * close the form
     */
    public void close(){
        WindowEvent closeWindow = new WindowEvent(this,WindowEvent.WINDOW_CLOSING);
        Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(closeWindow);
    }

}
