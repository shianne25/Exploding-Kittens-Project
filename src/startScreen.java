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
    private JButton showInstructions;

    /**
     * close the form
     */
    public void close(){
        WindowEvent closeWindow = new WindowEvent(this,WindowEvent.WINDOW_CLOSING);
        Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(closeWindow);
    }

    /**
     * set up GUI and start music if playMusic is true, when button clicked, run Main
     */
    public startScreen(boolean playMusic) {
        //beautify the look and feel
        try {
             UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");  // Windows Look and feel
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException |
                 UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        setTitle("Start Screen");
        setLocationRelativeTo(null);
        setSize(800, 800);
        setVisible(true);
        setContentPane(panel1);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(startScreen.DISPOSE_ON_CLOSE);

        //set the image of the start gam button
        startGameButton.setSize(500, 500);
        ImageIcon original = new ImageIcon("src/images/begin.png");
        Image img = original.getImage().getScaledInstance(500, 500, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        startGameButton.setIcon(icon);

        //beautify the screen
        panel1.setBackground(Color.decode("#796147"));
        startGameButton.setBackground(Color.decode("#796147"));
        showInstructions.setBackground(Color.decode("#796147"));
        showInstructions.setForeground(Color.WHITE);

        //if the parameter of the constructor is true, then it will play music, otherwise it doesn't
        if(playMusic == true){
            SoundPlayer.loopSound("src/music.wav");
        }

        //when start game button is clicked, the game will start
        startGameButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                close();
                Main m = new Main();
                m.setVisible(true);
            }
        });

        //when show instruction button is clicked, instructions will appear
        showInstructions.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                close();
                instruction i = new instruction();
                i.setVisible(true);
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
                new startScreen(true);
            }
        });
    }

}
