import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.util.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import javax.swing.Timer;

public class Main extends JFrame{
    Stack <card> discardPile = new Stack<>();
    card replaceKitten;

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
    private JButton changePlayer2;
    private JButton changePlayer1;
    private JLabel turn;
    private JButton top;
    private JButton mid;
    private JButton bottom;
    private JLabel label;

    private JButton [] oneButtons = {button1, button2, button3, button4, button5};
    private JButton [] twoButtons = {button6, button7, button8, button9, button10};
    private JButton [] reinsert = {top, mid, bottom};

    private int playerNum = 1;

    public Main() {
        try {
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");  // Windows Look and feel
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }


        setTitle("EXPLODING KITTENS");
        setDefaultCloseOperation(startScreen.DISPOSE_ON_CLOSE);
        setSize(1100, 600);
        setVisible(true);
        setContentPane(mainPanel);

        label.setText("<html> 1. Reveal your hand <br/> 2. Click as many cards to play <br/> as you wish <br/> 3. Draw from pile to <br/> end your turn </html>");
        label.setForeground(Color.WHITE);
        instructions.setText("Click to reveal player 1's hand!");
        instructions.setForeground(Color.WHITE);
        setImage(deck, "empty.jpg");
        title.setFont(new Font("Impact", Font.PLAIN, 60));
        title.setForeground(Color.WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        turn.setFont(new Font ("Serif", Font.PLAIN, 30));
        turn.setForeground(Color.WHITE);
        mainPanel.setBackground(Color.decode("#800000"));

        //initalize the drawpile, and the playerhands
        drawPile d = new drawPile();
        playerHand h1 = new playerHand();
        playerHand h2 = new playerHand();

        //turn off reinsert exploding kitten buttons
        for(JButton j : reinsert){
            j.setVisible(false);
        }

        //read in the list of cards
        readCards(d);
        //shuffle the deck
        d.shuffleDeck();

        //deal from the drawpile to the hands, 10 cards remaining in deck
        initialDeal(d, h1);
        initialDeal(d, h2);

        //flip cards onto their back
        turnCard(oneButtons, twoButtons);

        for(JButton j : oneButtons){ //enable player 1 cards
            j.setEnabled(true);
        }
        for(JButton j : twoButtons){ //disable player 2 cards
            j.setEnabled(false);
        }
        deck.setEnabled(false); //player must play card before drawing card, so deck is disabled

        //CLICK CARD IN HAND ACTION LISTENER
        ActionListener listener = new ActionListener(){
            public void actionPerformed (ActionEvent e){
                instructions.setText("<html>Click on deck when you <br/> wish to draw a new card! </html>");
                SoundPlayer.playSound("src/meow.wav"); //cats meow when you click the card
                deck.setEnabled(true); //card played, so deck can be enabled
                JButton btn = (JButton) e.getSource();
                int index = 0; //index of the card in the hand
                ArrayList<JButton> temp = new ArrayList<JButton>(); //make a separate arrayList to check if the first hand contains btn
                for(JButton b:oneButtons){
                    temp.add(b);
                }
                if(temp.contains(btn)){ //if contains btn clicked, then use hand 1
                    for (int i = 0; i<5; i++){ //find index of button in hand
                        if(oneButtons[i]==btn){
                            index = i;
                        }
                    }
                    card c = h1.getHand().get(index); //associate button with card in hand 1 at the same index
                    String type = c.getType();
                    if(!type.equals("defuse") && !type.equals("empty")){ //not allowed to play defuses or empty cards
                        removeHand(c, h1); //remove card from hand
                        if(checkEmpty(h1)){
                            lose(1); //if the whole hand is empty -> lose
                        }
                        else{
                            switch (type){
                                case "future":
                                    updateCardImage(oneButtons, h1); //update the images of cards in hand
                                    updateDiscard(c); //adds card clicked to discard and updates the image of the discard pile
                                    seeTheFuture(d); //shows to top 3 cards
                                    break;
                                case "shuffle":
                                    updateCardImage(oneButtons, h1);
                                    updateDiscard(c);
                                    d.shuffleDeck(); //shuffle the deck
                                    break;
                                case "favour":
                                    updateCardImage(oneButtons, h1);
                                    updateDiscard(c);
                                    doFavour(h1, h2);
                                    for(JButton j : oneButtons){ //player one cannot play another card after favour
                                        j.setEnabled(false);
                                    }
                                    for(JButton j : twoButtons){
                                        j.setEnabled(true);
                                    }
                                    Timer timer = new Timer(3000, new ActionListener() { //wait to see the new card
                                        public void actionPerformed(ActionEvent e) {
                                            turnCard(oneButtons, twoButtons);
                                            playerNum = 2;
                                            updateTurn();
                                        }
                                    });
                                    timer.setRepeats(false);
                                    timer.start();
                                    break;
                                case "attack":
                                    if(haveEmpty(h2)){
                                        updateCardImage(oneButtons, h1);
                                        updateDiscard(c);
                                        for(JButton j : oneButtons){
                                            j.setEnabled(false);
                                        }
                                        for(JButton j : twoButtons){
                                            j.setEnabled(false);
                                        }
                                        Timer timer2 = new Timer(500, new ActionListener() {
                                            public void actionPerformed(ActionEvent e) {
                                                instructions.setText("<html>Player 2 must draw from the pile <br/> and their turn is skipped </html>");
                                                turnCard(oneButtons, twoButtons);
                                                playerNum = 2;
                                                updateTurn();
                                            }
                                        });
                                        timer2.setRepeats(false);
                                        timer2.start();
                                    }
                                    else{
                                        instructions.setText("<html>Other player's hand is full!<br/> Cannot attack! </html>");
                                        for(card x : h1.getHand()){
                                            if(x.getType().equals("empty")){ //put the attack back into the hand
                                                h1.replaceCard(x,c);
                                                break;
                                            }
                                        }
                                        if(discardPile.size()>0){
                                            ImageIcon original = new ImageIcon("src/images/" + discardPile.peek().getFile());
                                            Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
                                            ImageIcon icon = new ImageIcon(img);
                                            discard.setIcon(icon);
                                        }
                                        deck.setEnabled(false); //card is not actually played, must disable deck
                                    }
                                    break;
                                default:
                                    System.out.println("Something probably broke");
                                    break;
                            }
                            updateCardImage(oneButtons, h1);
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
                        if(checkEmpty(h2)){
                            lose(2);
                        }
                        else{ //does all the same stuff as above, just switched the players
                            switch (type){
                                case "future":
                                    updateCardImage(twoButtons, h2);
                                    updateDiscard(c);
                                    seeTheFuture(d);
                                    break;
                                case "shuffle":
                                    updateCardImage(twoButtons, h2);
                                    updateDiscard(c);
                                    d.shuffleDeck();
                                    break;
                                case "favour":
                                    updateCardImage(twoButtons, h2);
                                    updateDiscard(c);
                                    doFavour(h2, h1);
                                    for(JButton j : twoButtons){
                                        j.setEnabled(false);
                                    }
                                    for(JButton j : oneButtons){
                                        j.setEnabled(true);
                                    }
                                    Timer timer = new Timer(3000, new ActionListener() {
                                        public void actionPerformed(ActionEvent e) {
                                            turnCard(oneButtons, twoButtons);
                                            playerNum = 1;
                                            updateTurn();
                                        }
                                    });
                                    timer.setRepeats(false);
                                    timer.start();
                                    break;
                                case "attack":
                                    if(haveEmpty(h1)){
                                        updateCardImage(twoButtons, h2);
                                        updateDiscard(c);
                                        for(JButton j : oneButtons){
                                            j.setEnabled(false);
                                        }
                                        for(JButton j : twoButtons){
                                            j.setEnabled(false);
                                        }
                                        Timer timer2 = new Timer(500, new ActionListener() {
                                            public void actionPerformed(ActionEvent e) {
                                                instructions.setText("<html>Player 1 must draw from the pile <br/> and their turn is skipped </html>");
                                                turnCard(oneButtons, twoButtons);
                                                playerNum = 1;
                                                updateTurn();
                                            }
                                        });
                                        timer2.setRepeats(false);
                                        timer2.start();
                                    }
                                    else{
                                        instructions.setText("<html>Other player's hand is full!<br/> Cannot attack! </html>");
                                        for(card x : h2.getHand()){
                                            if(x.getType().equals("empty")){ //put the attack back into the hand
                                                h2.replaceCard(x,c);
                                                break;
                                            }
                                        }
                                        if(discardPile.size()>0){
                                            ImageIcon original = new ImageIcon("src/images/" + discardPile.peek().getFile());
                                            Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
                                            ImageIcon icon = new ImageIcon(img);
                                            discard.setIcon(icon);
                                        }
                                        deck.setEnabled(false);
                                    }
                                    break;
                                default:
                                    System.out.println("Something probably broke");
                                    break;
                            }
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

        deck.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                instructions.setText("");
                if (playerNum == 1) {
                    card c = d.getTopCard();
                    if (c.getType().equals("kitten")) {
                        updateDiscard(c);
                        SoundPlayer.playSound("src/explosion.wav");
                        if (!haveDefuse(h1)) {
                            lose(1);
                        }
                        else {
                            for (JButton j : reinsert) {
                                j.setVisible(true);
                            }
                            replaceKitten = c;
                            Timer timer = new Timer(8000, new ActionListener() { //8 seconds to choose where to put the kitten
                                public void actionPerformed(ActionEvent e) {
                                    removeDefuse(h1);
                                    turnCard(oneButtons, twoButtons);
                                    for (JButton j : oneButtons) {
                                        j.setEnabled(false);
                                    }
                                    for (JButton b : twoButtons) {
                                        b.setEnabled(true);
                                    }
                                    playerNum = 2;
                                    instructions.setText("Click to reveal player 2's hand!");
                                    updateTurn();
                                }
                            });
                            timer.setRepeats(false);
                            timer.start();
                        }
                    }
                    else{
                            for (card x : h1.getHand()) { //go through hand
                                if (x.getType().equals("empty")) { //if there's an empty slot
                                    h1.replaceCard(x, c); //replace the empty card with the card drawn
                                    updateCardImage(oneButtons, h1);
                                    d.removeCard(c); //remove the card from the drawpile
                                    instructions.setText("LOOK AT YOUR NEW CARD");
                                    break;
                                }
                            }
                        for (JButton j : oneButtons) {
                            j.setEnabled(false);
                        }
                        for (JButton b : twoButtons) {
                            b.setEnabled(true);
                        }
                        Timer timer = new Timer(4000, new ActionListener() {
                            public void actionPerformed(ActionEvent e) {
                                turnCard(oneButtons, twoButtons);
                                playerNum = 2;
                                instructions.setText("Click to reveal player 2's hand!");
                                updateTurn();
                            }
                        });
                        timer.setRepeats(false);
                        timer.start();
                        }
                    }
                else if (playerNum == 2) {
                        card c = d.getTopCard();
                        if (c.getType().equals("kitten")) {
                            updateDiscard(c);
                            SoundPlayer.playSound("src/explosion.wav");
                            if (!haveDefuse(h2)) {
                                lose(2);
                            }
                            else {
                                for (JButton j : reinsert) {
                                    j.setVisible(true);
                                }
                                replaceKitten = c;
                                Timer timer = new Timer(8000, new ActionListener() { //8 seconds to choose where to put the kitten
                                    public void actionPerformed(ActionEvent e) {
                                        removeDefuse(h2);
                                        turnCard(oneButtons, twoButtons);
                                        for (JButton j : twoButtons) {
                                            j.setEnabled(false);
                                        }
                                        for (JButton b : oneButtons) {
                                            b.setEnabled(true);
                                        }
                                        playerNum = 1;
                                        instructions.setText("Click to reveal player 1's hand!");
                                        updateTurn();
                                    }
                                });
                                timer.setRepeats(false);
                                timer.start();
                            }
                        } else {
                            for (card x : h2.getHand()) { //go through hand
                                if (x.getType().equals("empty")) { //if there's an empty slot
                                    h2.replaceCard(x, c); //replace the empty card with the card drawn
                                    updateCardImage(twoButtons, h2);
                                    d.removeCard(c); //remove the card from the drawpile
                                    instructions.setText("LOOK AT YOUR NEW CARD");
                                    break;
                                }
                            }
                            for (JButton j : twoButtons) {
                                j.setEnabled(false);
                            }
                            for (JButton b : oneButtons) {
                                b.setEnabled(true);
                            }
                            Timer timer = new Timer(4000, new ActionListener() {
                                public void actionPerformed(ActionEvent e) {
                                    turnCard(oneButtons, twoButtons);
                                    playerNum = 1;
                                    instructions.setText("Click to reveal player 1's hand!");
                                    updateTurn();
                                }
                            });
                            timer.setRepeats(false);
                            timer.start();
                        }
                    }
                    deck.setEnabled(false);
            }
        });

        changePlayer1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                if(playerNum == 1){
                    updateCardImage(oneButtons, h1);
                    instructions.setText("Click a card to play!");
                }

            }
        });
        changePlayer2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                if (playerNum == 2){
                    updateCardImage(twoButtons, h2);
                    instructions.setText("Click a card to play!");
                }

            }
        });

        top.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                reinsertKitten();
            }
        });
        mid.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                System.out.println(playerNum);
                System.out.println(d.getDrawPile());
                d.addMid(replaceKitten);
                d.removeCard(replaceKitten);
                System.out.println(d.getDrawPile());
                reinsertKitten();
            }
        });
        bottom.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                d.addBottom(replaceKitten);
                d.removeCard(replaceKitten);
                reinsertKitten();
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


    public static void readCards(drawPile deck){ //read in the list of card types and their image files
        File textFile = new File ("src/cardlist.txt");
        FileReader in;
        BufferedReader readFile;
        String line;

        try {
            in = new FileReader(textFile);
            readFile = new BufferedReader(in);
            while((line = readFile.readLine()) != null) {
                String[] splitting = line.split(", "); //split the line between the comma
                card c = new card(splitting[0], splitting[1]); // creates new object where index 0 is card name, index 1 is image file
                deck.addCard(c); //add the cards to the deck
            }
            readFile.close();
            in.close();
        }
        catch(IOException e){
            System.err.println("IOException: " + e.getMessage());
        }
    }

    public static boolean haveDefuse(playerHand h) {
        for (card i : h.getHand()) { //go through the hand
            if (i.getType().equals("defuse")) {
                return true; //if there's a defuse, it will return true
            }
        }
        return false; //if it doesn't find a defuse, it will return false
    }

    public static boolean haveEmpty(playerHand h){ //same as haveDefuse, but it checks for an empty spot instead
        for (card i: h.getHand()){
            if(i.getType().equals("empty")){
                return true;
            }
        }
        return false;
    }

    public static void initialDeal(drawPile d, playerHand h) { //initial deal method
        ArrayList<card> list = d.getDrawPile(); //make a separate list of the drawpile
        for (int i = list.size() - 1; i >= 0; i--) { //go from the back of the list to avoid concurrent error
            card c = list.get(i); //card is the card at that index
            if (c.getType().equals("defuse") && haveDefuse(h)==false) { //add the defuse to the hand first
                h.addHand(c);
                d.removeCard(c); //remove hand from drawpile
                break;
            }
        }
        for (int i = list.size() - 2 ; i>=0; i--){ //add 4 other playing cards to the hand
            card c = list.get(i);
            if (h.getHand().size()<5){
                if(!c.getType().equals("kitten") && !c.getType().equals("defuse")){
                    h.addHand(c);
                    d.removeCard(c); //remove hand from drawpile
                }
            }
        }
    }

    public void seeTheFuture(drawPile d){ //see the future
        card [] topThree = d.getTopThree(); //receive the top three cards on the drawpile
        card top = topThree[0];
        card second = topThree[1];
        card third = topThree[2];
        instructions.setText("Top three is \n"+ top.getType() + "\n " + second.getType() + "\n " + third.getType());
    }

    public void doFavour(playerHand take, playerHand gives){ //take plays the favour card, gives is the other player
        ArrayList<card> give = new ArrayList<>(gives.getHand());
        give.removeIf(n -> (n.getType().equals("empty"))); //make sure to choose out of the ones that aren't empty
        Random r = new Random();
        int index = r.nextInt(0, give.size()); //generate random index number of the ones to choose out of
        for (card c : take.getHand()){
            if (c.getType().equals("empty")){ //find the empty slot
                take.replaceCard(c, give.get(index)); //replace the empty slot with the chosen card (card at the random index in giving hand)
                break; //only do it once
            }
        }
        removeHand(give.get(index), gives); //remove the given card from the giving hand
        instructions.setText("LOOK AT YOUR NEW CARD");
    }

    public static void removeHand(card c, playerHand h){ //remove the card from the hand
        card empty = new card(); //make a new object of card that is empty
        h.replaceCard(c, empty); //replace the card in the hand with the empty card
    }

    public void removeDefuse(playerHand h){ //remove the defuse from the hand
        for (card i: h.getHand()){ //check through the hand
            if (i.getType().equals("defuse")){ //find first instance of a defuse
                removeHand(i, h); //remove the defuse by replacing it with an empty card
                updateDiscard(i);
                break;
            }
        }
    }

    public static void setImage(JButton btn, String file){ //change card button image
        ImageIcon original = new ImageIcon("src/images/"+ file);
        Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        btn.setIcon(icon);
    }

    public static void updateCardImage(JButton [] btns, playerHand h){ //updates the images of the cards in hand
        for (int i = 0; i<5; i++){
            card c = h.getHand().get(i); //get the card in the hand
            setImage(btns[i], c.getFile()); //set the button at the same index to the card image
        }
    }

    public static boolean checkEmpty(playerHand h){  //checks if the hand is empty
        for (card c: h.getHand()){
            if (!c.getType().equals("empty")){ //if the card type is not empty
                return false; //then the hand is not empty
            }
        }
        return true; //the hand is empty
    }

    public void updateDiscard(card c){ //add card to discard and change the image
        discardPile.push(c); //add the card to the discard stack
        ImageIcon original = new ImageIcon("src/images/"+ c.getFile()); //update the stack image
        Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        discard.setIcon(icon);
    }

    public void turnCard(JButton [] hand1, JButton [] hand2){ //turn all the cards to backside
        for(JButton b: hand1){
            setImage(b, "empty.jpg"); //set cards in hand1 to empty
        }
        for(JButton b: hand2){
            setImage(b, "empty.jpg"); //set cards in hand2 to empty
        }
    }

    public void lose(int x){ //make the game end because a player lost
        turn.setText("player " + x + " loses");
        Timer timer = new Timer(4000, new ActionListener() { //make the program wait for the players to see the loss
            public void actionPerformed(ActionEvent e) {
                endScreen end = new endScreen(); //open the end screen
                end.setVisible(true);
                close();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    public void updateTurn(){
        turn.setText("Player " + playerNum + "'s turn");
    }

    public void reinsertKitten(){
        discardPile.pop();
        if(discardPile.size()>0){
            ImageIcon original = new ImageIcon("src/images/"+ discardPile.peek().getFile());
            Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
            ImageIcon icon = new ImageIcon(img);
            discard.setIcon(icon);
        }
        for (JButton j : reinsert) {
            j.setVisible(false);
        }
    }

    public void close(){ //close this form
        WindowEvent closeWindow = new WindowEvent(this,WindowEvent.WINDOW_CLOSING);
        Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(closeWindow);
    }
}