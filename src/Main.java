import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class Main extends JFrame{
    boolean lose = false;
    Stack discardPile = new Stack();
    static boolean deckClicked = false;

    private JLabel title;
    private JButton deck;
    private JPanel mainPanel;
    private JButton button1;
    private JButton button2;
    private JButton button3;
    private JButton button4;
    private JButton button5;
    private JButton button6;
    private JButton button7;
    private JButton button8;
    private JButton button9;
    private JButton button10;
    private JLabel discard;
    private JLabel instructions;
    private JRadioButton top;
    private JRadioButton mid;
    private JRadioButton bottom;

    private JButton [] oneButtons = {button1, button2, button3, button4, button5};
    private JButton [] twoButtons = {button6, button7, button8, button9, button10};
    private JRadioButton [] radio = {top, mid, bottom};

    public Main() {
        setTitle("EXPLODING KITTENS");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 600);
        setVisible(true);
        setContentPane(mainPanel);


        setImage(deck, "empty.jpg");

        drawPile d = new drawPile();
        playerHand h1 = new playerHand();
        playerHand h2 = new playerHand();

//        for(JRadioButton j : radio){
//            j.setVisible(false);
//        }

        readCards(d);
        d.shuffleDeck();

        initialDeal(d, h1);
        initialDeal(d, h2);

        updateCardImage(oneButtons, h1);
        updateCardImage(twoButtons, h2);

        System.out.println(d.getDrawPile());

        ActionListener listener = new ActionListener(){ //button action for hand 1
            public void actionPerformed (ActionEvent e){
                JButton btn = (JButton) e.getSource();
                int index = 0;
                ArrayList<JButton> buttons1 = new ArrayList<JButton>(); //make an arrayList to check if the first hand contains btn
                for(JButton b:oneButtons){
                    buttons1.add(b);
                }
                if(buttons1.contains(btn)){ //if contains btn, then use hand 1
                    for (int i = 0; i<5; i++){ //find index of button
                        if(oneButtons[i]==btn){
                            index = i;
                        }
                    }
                    card c = h1.getHand().get(index); //associate button with card in hand at the same index
                    String type = c.getType();
                    if(!type.equals("defuse") && !type.equals("empty")){ //not allowed to play defuses
                        removeHand(c, h1);
                        updateCardImage(oneButtons, h1);
                        updateStack(c);
                        if(checkEmpty(h1)==true){
                            lose = true;
                        }
                        else{
                            switch (type){
                                case "future":
                                    seeTheFuture(d);
                                    break;
                                case "shuffle":
                                    d.shuffleDeck();
                                    break;
                                case "favour":
                                    doFavour(h1, h2);
                                    break;
                                default:
                                    System.out.println("Something probably broke");
                                    break;
                            }
                            updateCardImage(oneButtons, h1);
                            updateCardImage(twoButtons, h2);
                        }
                    }
                }
                else{ //else it's hand2 so it uses hand2
                    for(int i = 0; i<5; i++){ //find index of button in 2nd button set
                        if(twoButtons[i]==btn){
                            index = i;
                        }
                    }
                    card c = h2.getHand().get(index); //associate button with the card in hand 2
                    String type = c.getType();
                    if(!type.equals("defuse") && !type.equals("empty")){ //not allowed to play defuses
                        removeHand(c, h2);
                        updateCardImage(twoButtons, h2);
                        updateStack(c);
                        if(checkEmpty(h2)==true){
                            lose = true;
                        }
                        else{
                            switch (type){
                                case "future":
                                    seeTheFuture(d);
                                    break;
                                case "shuffle":
                                    d.shuffleDeck();
                                    break;
                                case "favour":
                                    doFavour(h2, h1);
                                    break;
                                default:
                                    System.out.println("Something probably broke");
                                    break;
                            }
                            updateCardImage(oneButtons, h1);
                            updateCardImage(twoButtons, h2);
                        }
                    }

                }
            }
        };
        for (JButton button : oneButtons){
            button.addActionListener(listener);
        }
        for (JButton button : twoButtons){
            button.addActionListener(listener);
        }

        System.out.println(d.getTopCard());

        playCard(oneButtons);
        deckClicked = true;
        drawCard(h1, d, oneButtons, radio);

    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Main();
            }
        });
    }


    public static void readCards(drawPile deck){
        File textFile = new File ("src/cardlist.txt");
        FileReader in;
        BufferedReader readFile;
        String line;

        try {
            in = new FileReader(textFile);
            readFile = new BufferedReader(in);
            while((line = readFile.readLine()) != null) {
                String[] splitting = line.split(", ");
                card c = new card(splitting[0], splitting[1]);
                deck.addCard(c);
            }
            readFile.close();
            in.close();
        }
        catch(IOException e){
            System.err.println("IOException: " + e.getMessage());
        }
    }

    public static boolean haveDefuse(playerHand h) {
        for (card i : h.getHand()) {
            if (i.getType().equals("defuse")) {
                return true;
            }
        }
        return false;
    }

    public static void initialDeal(drawPile d, playerHand h) {
        ArrayList<card> list = d.getDrawPile();
        for (int i = list.size() - 1; i >= 0; i--) {
            card c = list.get(i);
            if (c.getType().equals("defuse") && haveDefuse(h)==false) {
                h.addHand(c);
                d.removeCard(c);
                break;
            }
        }
        for (int i = list.size() - 2 ; i>=0; i--){
            card c = list.get(i);
            if (h.getHand().size()<5){
                if(!c.getType().equals("kitten") && !c.getType().equals("defuse")){
                    h.addHand(c);
                    d.removeCard(c);
                }
            }
        }
    }

    public void seeTheFuture(drawPile d){
        card [] topThree = d.getTopThree();
        card top = topThree[0];
        card second = topThree[1];
        card third = topThree[2];
        instructions.setText("Top three is \n"+ top.getType() + "\n " + second.getType() + "\n " + third.getType());
    }

    public static void doFavour(playerHand take, playerHand gives){ //take plays the favour card, gives is the other player
        ArrayList<card> give = new ArrayList<>(gives.getHand());
        give.removeIf(n -> (n.getType().equals("empty"))); //make sure to choose out of the ones that aren't empty
        Random r = new Random();
        int index = r.nextInt(0, give.size()); //generate random index number of the ones to choose out of
        System.out.println(index);
        for (card c : take.getHand()){
            if (c.getType().equals("empty")){ //find the empty slot
                take.replaceCard(c, give.get(index)); //replace the empty slot with the chosen card (card at the random index in giving hand)
            }
        }
        removeHand(give.get(index), gives); //remove the given card from the giving hand
    }

    public static void removeHand(card c, playerHand h){
        card empty = new card();
        h.replaceCard(c, empty);
    }

    public static void removeDefuse(playerHand h){
        for (card i: h.getHand()){ //check through the hand
            if (i.getType().equals("defuse")){ //removes the first instance of a defuse, replaces it with an empty card
                removeHand(i, h);
                break;
            }
        }
    }

    public static void setImage(JButton btn, String file){
        ImageIcon original = new ImageIcon("src/images/"+ file);
        Image img = original.getImage().getScaledInstance(150, 200, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        btn.setIcon(icon);
    }

    public static void updateCardImage(JButton [] btns, playerHand h){
        for (int i = 0; i<5; i++){
            card c = h.getHand().get(i);
            setImage(btns[i], c.getFile());
        }
    }

    public static boolean checkEmpty(playerHand h){
        for (card c: h.getHand()){
            if (!c.getType().equals("empty")){
                return false;
            }
        }
        return true;
    }

    public void updateStack(card c){
        discardPile.push(c);
        ImageIcon original = new ImageIcon("src/images/"+ c.getFile());
        Image img = original.getImage().getScaledInstance(150, 200, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        discard.setIcon(icon);
    }

    public void playCard(JButton [] btns) {
        while (deckClicked == false) {
            for (JButton b : btns) {
                b.setEnabled(true);
            }
            break;
        }
    }

    public void drawCard(playerHand h, drawPile d, JButton [] btns, JRadioButton [] radio){
        deck.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                if(deckClicked == true){
                    card c = d.getTopCard();
                    if(c.getType().equals("kitten")){
                        for (JRadioButton j : radio){
                            j.setVisible(true);
                        }
                        updateStack(c);
                        //after clicking radio
//                        j.setVisible(false);
                    }
                    else{
                        System.out.println(h.getHand());
                        for (card x : h.getHand()){
                            if(x.getType().equals("empty")){
                                h.replaceCard(x,c);
                                updateCardImage(btns, h);
                                d.removeCard(c);
                            }
                        }
                    }
                }
                deckClicked = false;
            }
        });


    }

//    public static void play(playerHand h, drawPile d, JButton [] btns){
//        while(deckClicked == false){
//            for(JButton b: btns){
//                b.setEnabled(true);
//            }
//            break;
//        }
//        while(deckClicked == true){
//            System.out.println("is work");
//        }
//    }
}

