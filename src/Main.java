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
//    static boolean deckClicked = false;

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
    private JButton changePlayer2;
    private JButton changePlayer1;

    private JButton [] oneButtons = {button1, button2, button3, button4, button5};
    private JButton [] twoButtons = {button6, button7, button8, button9, button10};
    private JRadioButton [] radio = {top, mid, bottom};

    private int playerNum = 1;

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

        for(JRadioButton j : radio){
            j.setVisible(false);
        }

        readCards(d);
        d.shuffleDeck();

        initialDeal(d, h1);
        initialDeal(d, h2);

        updateCardImage(oneButtons, h1);
        updateCardImage(twoButtons, h2);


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

                        System.out.println(h1.getHand());

                        updateCardImage(oneButtons, h1);
                        updateStack(c);
                        if(checkEmpty(h1)==true){
                            lose(1);
                        }
                        else{
                            switch (type){
                                case "future":
                                    seeTheFuture(d);
//                                    deckClicked = true;
                                    break;
                                case "shuffle":
                                    d.shuffleDeck();
//                                    deckClicked = true;
                                    break;
                                case "favour":
                                    doFavour(h1, h2);
                                    break;
                                case "attack":
//                                    deckClicked = false;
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
                            lose(2);
                        }
                        else{
                            switch (type){
                                case "future":
                                    seeTheFuture(d);
//                                    deckClicked = true;
                                    break;
                                case "shuffle":
                                    d.shuffleDeck();
//                                    deckClicked = true;
                                    break;
                                case "favour":
                                    doFavour(h2, h1);
//                                    deckClicked = true;
                                    break;
                                case "attack":
//                                    System.out.println(deckClicked);
                                    break;
                                default:
//                                    deckClicked = true;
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

        System.out.println(playerNum);

        deck.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                if(playerNum ==1){
                    System.out.println("HEY");
                    card c = d.getTopCard();
                    if(c.getType().equals("kitten")){
                        if(haveDefuse(h1)==false){
                            lose(1);
                        }
                        else{
                            for (JRadioButton j : radio){
                                j.setVisible(true);
                            }
                            updateStack(c);
                        }

                        //after clicking radio
//                        j.setVisible(false);
                    }
                    else{
                        for (card x : h1.getHand()){ //go through hand
                            if(x.getType().equals("empty")){ //if there's an empty slot
                                h1.replaceCard(x,c); //replace the empty card with the card drawn
                                updateCardImage(oneButtons, h1);
                                d.removeCard(c); //remove the card from the drawpile
                                break;
                            }
                        }
                    }
                    turnCard(oneButtons, twoButtons);
                    for(JButton j : oneButtons){
                        j.setEnabled(false);
                    }
                    for(JButton b : twoButtons){
                        b.setEnabled(true);
                    }
                    playerNum = 2;
                }
                else if(playerNum == 2){
                    card c = d.getTopCard();
                    if(c.getType().equals("kitten")){
                        if(haveDefuse(h2)==false){
                            lose(2);
                        }
                        else{
                            for (JRadioButton j : radio){
                                j.setVisible(true);
                            }
                            updateStack(c);
                        }

                        //after clicking radio
//                        j.setVisible(false);
                    }
                    else{
                        for (card x : h2.getHand()){ //go through hand
                            if(x.getType().equals("empty")){ //if there's an empty slot
                                h2.replaceCard(x,c); //replace the empty card with the card drawn
                                updateCardImage(twoButtons, h2);
                                d.removeCard(c); //remove the card from the drawpile
                                break;
                            }
                        }
                    }
                    turnCard(oneButtons, twoButtons);
                    for(JButton j : twoButtons){
                        j.setEnabled(false);
                    }
                    for(JButton b : oneButtons){
                        b.setEnabled(true);
                    }
                    playerNum = 1;
                }
            }
        });
//        while (playerNum == 1){ //HOW DO I DO THIS IT DOESN"T WORK
//            System.out.println("HIHIHI");
//            while(deckClicked == false){
//                playCard(oneButtons);
//                if(deckClicked == true){
//                    break;
//                }
////                break; //this just immediately skips it to drawcard but without it the game doesn't even load
//            }
////            deckClicked = true;
//            drawCard(h1, d, oneButtons, radio, 2);
//            break;
//        }
//
//        changePlayer(oneButtons, 1);
//
////        if (deckClicked == false){ //i dont know how to make it wait until the deck is clicked or maybe if changeplayer clicked then do this
////            System.out.println("HEY");
////            for (JButton btn : oneButtons){ //i want this to happen AFTER THEY CLICK DECK
////                btn.setEnabled(false);
////            }
////        }
//
//        while (playerNum == 2){
//            System.out.println("WHY DON'T YOU REACH HERE");
//            while(deckClicked == false){
//                playCard(twoButtons);
//                break;
//            }
////
////            deckClicked = true;
//            drawCard(h2, d, twoButtons, radio, 1);
//            break;
//        }
//


        changePlayer1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                updateCardImage(oneButtons, h1);
            }
        });
        changePlayer2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                updateCardImage(twoButtons, h2);
            }
        });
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

//    public void playCard(JButton [] btns) {
//        for (JButton b : btns) {
//            b.setEnabled(true);
//        }
//    }

//    public void drawCard(playerHand h, drawPile d, JButton [] btns, JRadioButton [] radio, int x){
//
//    }


    public void turnCard(JButton [] hand1, JButton [] hand2){
        for(JButton b: hand1){
            setImage(b, "empty.jpg");
        }
        for(JButton b: hand2){
            setImage(b, "empty.jpg");
        }
    }

    public void lose(int x){
        System.out.println("player " + x + "loses");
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

