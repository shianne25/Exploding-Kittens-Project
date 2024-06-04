import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;

/**
 * a class that ends the game and gives option to replay
 * @see Main
 */
public class endScreen extends JFrame{

    private JButton restartGameButton;
    private JPanel panel1;
    private JButton exit;
    private static int playerNum; //playerNum keeps track of who's turn the game ended on

    /**
     * close the form
     */
    public void close(){
        WindowEvent closeWindow = new WindowEvent(this,WindowEvent.WINDOW_CLOSING);
        Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(closeWindow);
    }

    /**
     * constructor that sets up GUI, changes button image according to who lost, when button clicked, run Main
     */
    public endScreen(int num) { //num is the player who lost

        try {
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");  // Windows Look and feel
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        setTitle("End Screen");
        setLocationRelativeTo(null);
        setSize(600, 800);
        setVisible(true);
        setContentPane(panel1);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(startScreen.DISPOSE_ON_CLOSE);
        exit.setSize(600,100);

        restartGameButton.setBorder(null); //remove border
        restartGameButton.setMargin(new java.awt.Insets(0, 0, 0, 0)); //set margins to 0
        exit.setBorder(null);
        exit.setMargin(new java.awt.Insets(0, 0, 0, 0));

        SoundPlayer.playSound("src/pikmin.wav");

        playerNum = num; //set num to playerNum so playerNum variable can be used when running this form

        if(playerNum == 1){ //game ended on 1's turn, so 2 wins
            restartGameButton.setSize(600,450);
            exit.setBackground(Color.decode("#CD9F71"));
            restartGameButton.setBackground(Color.decode("#CD9F71"));
            ImageIcon original = new ImageIcon("src/images/win2.jpg"); //set image congratulating player 2
            Image img = original.getImage().getScaledInstance(600, 450, Image.SCALE_DEFAULT);
            ImageIcon icon = new ImageIcon(img);
            restartGameButton.setIcon(icon);
        }
        else if(playerNum == 2){ //game ended on player 2's turn, so 1 wins
            restartGameButton.setSize(600,450);
            exit.setBackground(Color.decode("#ACA39B"));
            restartGameButton.setBackground(Color.decode("#ACA39B"));
            ImageIcon original = new ImageIcon("src/images/win1.jpg"); //set image congratulating player 1
            Image img = original.getImage().getScaledInstance(600, 450, Image.SCALE_DEFAULT);
            ImageIcon icon = new ImageIcon(img);
            restartGameButton.setIcon(icon);
        }

        restartGameButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                close();
                Main m = new Main();
                m.setVisible(true);
            }
        });
        exit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                close();
            }
        });
    }

    /**
     * run the program
     * @param args
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new endScreen(playerNum);
            }
        });
    }

}
