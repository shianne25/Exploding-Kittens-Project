import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;

/**
 * class to start the game off and run the music
 * @see Main
 */
public class startScreen extends JFrame{

    private JButton startGameButton;
    private JPanel panel1;

    /**
     * close the form
     */
    public void close(){
        WindowEvent closeWindow = new WindowEvent(this,WindowEvent.WINDOW_CLOSING);
        Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(closeWindow);
    }

    /**
     * set up GUI and start music, when button clicked, run Main
     */
    public startScreen() {

        try {
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");  // Windows Look and feel
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException |
                 UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        setTitle("Start Screen Screen");
        setLocationRelativeTo(null);
        setSize(800, 800);
        setVisible(true);
        setContentPane(panel1);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(startScreen.DISPOSE_ON_CLOSE);

        SoundPlayer.loopSound("src/music.wav");

        startGameButton.setSize(800, 700);
        ImageIcon original = new ImageIcon("src/images/begin.jpg");
        Image img = original.getImage().getScaledInstance(700, 700, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        startGameButton.setIcon(icon);
        startGameButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                close();
                Main m = new Main();
                m.setVisible(true);
            }
        });
    }

    /**
     * run the form
     * @param args
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new startScreen();
            }
        });
    }

}
