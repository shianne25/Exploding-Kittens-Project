import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;

public class endScreen extends JFrame{

    private JButton restartGameButton;
    private JPanel panel1;
    private JLabel label;

    public void close(){
        WindowEvent closeWindow = new WindowEvent(this,WindowEvent.WINDOW_CLOSING);
        Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(closeWindow);
    }

    public endScreen() {

        try {
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");  // Windows Look and feel
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        setTitle("End Screen");
        setLocationRelativeTo(null);
        setSize(1000, 800);
        setVisible(true);
        setContentPane(panel1);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(startScreen.DISPOSE_ON_CLOSE);

        restartGameButton.setSize(400,400);
        ImageIcon original = new ImageIcon("src/images/empty.jpg");
        Image img = original.getImage().getScaledInstance(400, 400, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        restartGameButton.setIcon(icon);

        restartGameButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                close();
                Main m = new Main();
                m.setVisible(true);
            }
        });
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new endScreen();
            }
        });
    }

}
