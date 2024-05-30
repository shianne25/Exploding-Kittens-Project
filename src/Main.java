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

/**
 * main class to run the entire game
 * @see endScreen
 * @see SoundPlayer
 * @see card
 * @see playerHand
 * @see drawPile
 */
public class Main extends JFrame{
    Stack <card> discardPile = new Stack<>(); //discard pile stack
    card replaceKitten; //the exploding kitten card that is reinserted into the deck
    private int playerNum = 1; //player number keeps track of who's turn it is
    boolean reinserted = false;
    boolean deckClicked = false; //boolean for instructions text timing for see the future
    boolean attackPlayed = false; //boolean for revealing hand, will change if attack is played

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
        label.setFont(new Font("Serif", Font.PLAIN, 15));
        instructions.setFont(new Font("Serif", Font.PLAIN, 18));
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

        //listens for when a card in either the hand is clicked
        ActionListener listener = new ActionListener(){
            public void actionPerformed (ActionEvent e){
                SoundPlayer.playSound("src/meow.wav"); //cats meow when you click the card
                JButton btn = (JButton) e.getSource();
                int index = 0; //index of the card in the hand, first default it to 0
                ArrayList<JButton> temp = new ArrayList<JButton>(); //make a separate arrayList to check if the first hand contains btn
                for(JButton b:oneButtons){
                    temp.add(b);
                }
                if(temp.contains(btn)){ //if temp contains the btn clicked, then the button clicked is in player 1's hand
                    for (int i = 0; i<5; i++){ //find index of button in hand 1, oneButtons is correlated to the hand arrayList
                        if(oneButtons[i]==btn){
                            index = i;
                        }
                    }
                    card c = h1.getHand().get(index); //associate button with card in hand 1 at the same index
                    String type = c.getType(); //get the type of card
                    if(handStuck(h1,h2)){ //if the hand is stuck, clicking a defuse will let the player draw
                        instructions.setText("Click a defuse to enable deck");
                        if(type.equals("defuse")){ //only if the defuse is clicked it can enable the deck
                            deck.setEnabled(true);
                        }
                    }
                    else if(!handStuck(h1,h2)){ //the player can play a card, so they must play card that is not a defuse to enable the deck
                        if(!type.equals("defuse")){ //if the type is not a defuse, the deck will be enabled
                            instructions.setText("<html>Click on deck when you <br/> wish to draw a new card! </html>");
                            deck.setEnabled(true);
                        }
                        else{
                            instructions.setText("<html>NO DEFUSE<br/> Choose another card!</html>");
                        }
                    }
                    if(!type.equals("defuse") && !type.equals("empty")){ //not allowed to play defuses or empty cards
                        removeHand(c, h1); //remove card from hand
                        if(checkEmpty(h1)){
                            lose(1); //if the whole hand is empty -> lose
                        }
                        else{ //else the game goes on
                            switch (type){ //create different actions for each type played
                                case "future": //if a see the future card is played
                                    updateCardImage(oneButtons, h1); //update the images of cards in hand
                                    updateDiscard(c); //adds card clicked to discard and updates the image of the discard pile
                                    seeTheFuture(d); //shows to top 3 cards to the instructions
                                    break;
                                case "shuffle": //if the shuffle card is played
                                    updateCardImage(oneButtons, h1);
                                    updateDiscard(c);
                                    d.shuffleDeck(); //shuffle the deck
                                    break;
                                case "favour": //if a favour is played
                                    updateCardImage(oneButtons, h1);
                                    updateDiscard(c);
                                    doFavour(h1, h2); //player 1 takes a card from player 2
                                    if(!haveEmpty(h1)){ //if the player's hand is full, then they cannot draw another card, otherwise the game keeps going and the player can draw a card or play another card
                                        for(JButton j : oneButtons){  //then their turn is over
                                            j.setEnabled(false);
                                        }
                                        Timer timer = new Timer(3000, new ActionListener() { //wait to see the new card
                                            public void actionPerformed(ActionEvent e) {
                                                turnCard(oneButtons, twoButtons); //turn cards over to backside
                                                playerNum = 2; //change players
                                                updateTurn(); //update player number on screen
                                                deck.setEnabled(false); //and they cannot draw another card from the pile
                                                instructions.setText("Click to reveal player 2's hand!");
                                            }
                                        });
                                        timer.setRepeats(false);
                                        timer.start();
                                    }
                                    break;
                                case "attack": //if an attack is played
                                    if(haveEmpty(h2)){ //if hand 2 has space to draw another card
                                        updateCardImage(oneButtons, h1);
                                        updateDiscard(c);
                                        for(JButton j : oneButtons){ //turn off player 1's buttons immediately
                                            j.setEnabled(false);
                                        }
                                        instructions.setText("<html>Player 2 must draw from the pile <br/> and their turn is skipped </html>");
                                        Timer timer2 = new Timer(2000, new ActionListener() {
                                            public void actionPerformed(ActionEvent e) {
                                                turnCard(oneButtons, twoButtons);
                                                playerNum = 2; //change players
                                                updateTurn();
                                                attackPlayed = true; //this allows the reveal hand to display a different instruction of drawing a card than usual
                                            }
                                        });
                                        timer2.setRepeats(false);
                                        timer2.start();
                                    }
                                    else{ //else the other player has a full hand and cannot draw a card
                                        instructions.setText("<html>Other player's hand is full!<br/> Cannot attack! </html>");
                                        for(card x : h1.getHand()){
                                            if(x.getType().equals("empty")){ //put the attack back into the hand where the first empty slot is
                                                h1.replaceCard(x,c);
                                                break;
                                            }
                                        }
                                        if(discardPile.size()>0){ //if the discard pile previously had a cards in it, it displays the card on the top of that stack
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
                            updateCardImage(oneButtons, h1); //update the images of the cards in the hand
                        }
                    }
                }
                else{ //else it's hand2 so the second player is playing a card, and the logic is all the same for the second hand
                    for(int i = 0; i<5; i++){ //find index of button in 2nd button set
                        if(twoButtons[i]==btn){
                            index = i;
                        }
                    }
                    card c = h2.getHand().get(index); //associate button with the card in hand 2
                    String type = c.getType();
                    if(handStuck(h2,h1)){ //the hand is stuck so any card clicked will let the player draw
                        instructions.setText("Click a card to enable deck");
                        if(type.equals("defuse")){
                            deck.setEnabled(true);
                        }
                    }
                    else if(!handStuck(h2,h1)){ //the player can play a card, so they must play card that is not a defuse to enable the deck
                        if(!type.equals("defuse")){
                            instructions.setText("<html>Click on deck when you <br/> wish to draw a new card! </html>");
                            deck.setEnabled(true);
                        }
                        else{
                            instructions.setText("<html>NO DEFUSE<br/> Choose another card!</html>");
                        }
                    }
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
                                    if (!haveEmpty(h2)){
                                        for(JButton j : twoButtons){
                                            j.setEnabled(false);
                                        }
                                        Timer timer = new Timer(3000, new ActionListener() {
                                            public void actionPerformed(ActionEvent e) {
                                                turnCard(oneButtons, twoButtons);
                                                playerNum = 1;
                                                updateTurn();
                                                deck.setEnabled(false);
                                                instructions.setText("Click to reveal player 1's hand!");
                                            }
                                        });
                                        timer.setRepeats(false);
                                        timer.start();
                                    }

                                    break;
                                case "attack":
                                    if(haveEmpty(h1)){
                                        updateCardImage(twoButtons, h2);
                                        updateDiscard(c);
                                        for(JButton j : twoButtons){
                                            j.setEnabled(false);
                                        }
                                        instructions.setText("<html>Player 1 must draw from the pile <br/> and their turn is skipped </html>");
                                        Timer timer2 = new Timer(2000, new ActionListener() {
                                            public void actionPerformed(ActionEvent e) {
                                                turnCard(oneButtons, twoButtons);
                                                playerNum = 1;
                                                updateTurn();
                                                attackPlayed = true;
                                            }
                                        });
                                        timer2.setRepeats(false);
                                        timer2.start();
                                    }
                                    else{
                                        instructions.setText("<html>Other player's hand is full!<br/> Cannot attack! </html>");
                                        for(card x : h2.getHand()){
                                            if(x.getType().equals("empty")){
                                                h2.replaceCard(x,c);
                                                break;
                                            }
                                        }
                                        if(discardPile.size()>0){ //if the discard pile has more cards in it, then it displays the last played card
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
                reinserted = false; //kitten is not reinserted
                deckClicked = true; //deck is clicked
                instructions.setText("");
                if (playerNum == 1) { //if it's player 1's turn, then the card drawn will go to player 1's hand
                    card c = d.getTopCard(); //take the top card on the drawpile
                    if (c.getType().equals("kitten")) {
                        for (JButton j : oneButtons) {
                            j.setEnabled(false);
                        }
                        ImageIcon original = new ImageIcon("src/images/boom.png"); //update the stack image
                        Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
                        ImageIcon icon = new ImageIcon(img);
                        discard.setIcon(icon);
                        SoundPlayer.playSound("src/explosion.wav");
                        Timer timer1 = new Timer(300, new ActionListener() {
                            public void actionPerformed(ActionEvent e) {
                                updateDiscard(c);
                            }
                        });
                        timer1.setRepeats(false);
                        timer1.start();
                        if (!haveDefuse(h1)) {
                            lose(1);
                        }
                        else {
                            for (JButton j : reinsert) {
                                j.setVisible(true);
                            }
                            instructions.setText("<html> Choose where to <br>reinsert the card! </html>");
                            replaceKitten = c;
                            Timer timer = new Timer(8000, new ActionListener() { //8 seconds to choose where to put the kitten
                                public void actionPerformed(ActionEvent e) {
                                    if (!reinserted){
                                        instructions.setText("<html> Ok I will put <br/> it back on top! </html>");
                                        reinsertKitten();
                                        removeDefuse(h1);
                                        turnCard(oneButtons, twoButtons);
                                        playerNum = 2;
                                        updateTurn();
                                    }
                                    else{
                                        removeDefuse(h1);
                                        turnCard(oneButtons, twoButtons);
                                        playerNum = 2;
                                        instructions.setText("Click to reveal player 2's hand!");
                                        updateTurn();
                                    }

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
                                    instructions.setText("<html> LOOK AT YOUR <br/> NEW CARD </html>");
                                    break;
                                }
                            }
                        for (JButton j : oneButtons) {
                            j.setEnabled(false);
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
                            for (JButton j : twoButtons) {
                                j.setEnabled(false);
                            }
                            ImageIcon original = new ImageIcon("src/images/boom.png"); //update the stack image
                            Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
                            ImageIcon icon = new ImageIcon(img);
                            discard.setIcon(icon);
                            SoundPlayer.playSound("src/explosion.wav");
                            Timer timer1 = new Timer(300, new ActionListener() {
                                public void actionPerformed(ActionEvent e) {
                                    updateDiscard(c);
                                }
                            });
                            timer1.setRepeats(false);
                            timer1.start();
                            if (!haveDefuse(h2)) {
                                lose(2);
                            }
                            else {
                                for (JButton j : reinsert) {
                                    j.setVisible(true);
                                }
                                instructions.setText("<html> Choose where to <br>reinsert the card! </html>");
                                replaceKitten = c;
                                Timer timer = new Timer(8000, new ActionListener() { //8 seconds to choose where to put the kitten
                                    public void actionPerformed(ActionEvent e) {
                                        if (!reinserted){
                                            instructions.setText("<html> Ok I will put <br/> it back on top! </html>");
                                            reinsertKitten();
                                            removeDefuse(h2);
                                            turnCard(oneButtons, twoButtons);
                                            playerNum = 1;
                                            updateTurn();
                                        }
                                        else{
                                            removeDefuse(h2);
                                            turnCard(oneButtons, twoButtons);
                                            playerNum = 1;
                                            instructions.setText("Click to reveal player 1's hand!");
                                            updateTurn();
                                        }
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
                                    instructions.setText("<html> LOOK AT YOUR <br/> NEW CARD </html>");
                                    break;
                                }
                            }
                            for (JButton j : twoButtons) {
                                j.setEnabled(false);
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
                    if(attackPlayed){
                        updateCardImage(oneButtons, h1);
                        instructions.setText("DRAW A CARD!");
                        attackPlayed = false;
                    }
                    else if(handStuck(h1,h2)){
                        updateCardImage(oneButtons, h1);
                        instructions.setText("<html>Click on your defuse<br/>to enable deck!</html>");
                    }
                    else{
                        for(JButton j : oneButtons){
                            j.setEnabled(true);
                        }
                        updateCardImage(oneButtons, h1);
                        instructions.setText("Click a card to play!");
                    }
                }

            }
        });
        changePlayer2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                if (playerNum == 2){
                    if(attackPlayed){
                        updateCardImage(twoButtons, h2);
                        instructions.setText("DRAW A CARD!");
                        attackPlayed = false;
                    }
                    else if(handStuck(h2,h1)){
                        updateCardImage(twoButtons, h2);
                        instructions.setText("<html>Click on your defuse<br/>to enable deck!</html>");
                    }
                    else{
                        for(JButton j : twoButtons){
                            j.setEnabled(true);
                        }
                        updateCardImage(twoButtons, h2);
                        instructions.setText("Click a card to play!");
                    }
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
                d.addMid(replaceKitten);
                d.removeCard(replaceKitten);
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

    /**
     * reads in the list of card types and their image files -> makes card object of each line, associate card type and image file
     * @param deck
     */
    public static void readCards(drawPile deck){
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

    /**
     * checks whether or not the hand has a defuse
     * @param playerHand h
     * @return true or false depending on whether the hand has a defuse or not
     */
    public static boolean haveDefuse(playerHand h) {
        for (card i : h.getHand()) { //go through the hand
            if (i.getType().equals("defuse")) {
                return true; //if there's a defuse, it will return true
            }
        }
        return false; //if it doesn't find a defuse, it will return false
    }

    /**
     * checks for an empty slot/empty card type in the hand
     * @param playerHand h
     * @return true or false
     */
    public static boolean haveEmpty(playerHand h){
        for (card i: h.getHand()){
            if(i.getType().equals("empty")){
                return true;
            }
        }
        return false;
    }

    /**
     * deals the inital 5 cards to the hand in the parameters. the defuse is included automatically and the other 4 are randomly selected from the drawpile
     * @param drawPIle d
     * @param playerHand h
     */
    public static void initialDeal(drawPile d, playerHand h) {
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

    /**
     * see the top 3 card in the drawpile, sets the instruction text on screen to the top 3
     * @param drawPile d
     */
    public void seeTheFuture(drawPile d){ //see the future
        card [] topThree = d.getTopThree(); //receive the top three cards on the drawpile
        String first = topThree[0].getType();
        String second = topThree[1].getType();
        String third = topThree[2].getType();
        if(first.equals("kitten")){ //change the kitten to exploding kitten to be more specific
            first = "EXPLODING KITTEN";
        }
        if (second.equals("kitten")){
            second = "EXPLODING KITTEN";
        }
        if (third.equals("kitten")){
            third = "EXPLODING KITTEN";
        }
        instructions.setText("<html>Top three is: <br> 1. "+ first + "<br> 2. " + second + " <br> 3. " + third + "</html>");
        Timer timer = new Timer(8000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if(!deckClicked){
                    instructions.setText("<html>Draw a card or<br/>play another card </html>");
                }
                deckClicked = false;
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * player that plays the card takes a random card from the other hand
     * @param playerHand take
     * @param playerHand gives
     */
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
        if(haveEmpty(take)){ //if the hand is not full, they can draw from deck
            instructions.setText("<html>Click on deck when you <br/> wish to draw a new card! </html>");
        }else{ //otherwise, they can't, just look at new card
            instructions.setText("<html> LOOK AT YOUR <br/> NEW CARD </html>");
        }
    }

    /**
     * remove the specified card from the hand
     * @param card c
     * @param playerHand h
     */
    public static void removeHand(card c, playerHand h){
        card empty = new card(); //make a new object of card that is empty
        h.replaceCard(c, empty); //replace the card in the hand with the empty card
    }

    /**
     * remove the defuse from the specified hand
     * @param playerHand h
     */
    public void removeDefuse(playerHand h){ //remove the defuse from the hand
        for (card i: h.getHand()){ //check through the hand
            if (i.getType().equals("defuse")){ //find first instance of a defuse
                removeHand(i, h); //remove the defuse by replacing it with an empty card
                updateDiscard(i);
                break;
            }
        }
    }

    /**
     * change card button image
     * @param btn
     * @param file
     */
    public static void setImage(JButton btn, String file){
        ImageIcon original = new ImageIcon("src/images/"+ file);
        Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        btn.setIcon(icon);
    }

    /**
     * updates the card images in the specified hand, by associating the button in the arraylist to the card image file in the hand
     * @param btns
     * @param playerHand h
     */
    public static void updateCardImage(JButton [] btns, playerHand h){ //updates the images of the cards in hand
        for (int i = 0; i<5; i++){
            card c = h.getHand().get(i); //get the card in the hand
            setImage(btns[i], c.getFile()); //set the button at the same index to the card image
        }
    }

    /**
     * goes through the hand to find if it is all empty slots
     * @param playerHand h
     * @return true if the hand is empty, false if it is not
     */
    public static boolean checkEmpty(playerHand h){  //checks if the hand is empty
        for (card c: h.getHand()){
            if (!c.getType().equals("empty")){ //if the card type is not empty
                return false; //then the hand is not empty
            }
        }
        return true; //the hand is empty
    }

    /**
     * updates the discard pile by adding the played card to the discard stack and updates sthe image
     * @param card c
     */
    public void updateDiscard(card c){ //add card to discard and change the image
        discardPile.push(c); //add the card to the discard stack
        ImageIcon original = new ImageIcon("src/images/"+ c.getFile()); //update the stack image
        Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        discard.setIcon(icon);
    }

    /**
     * turns all of the cards onto the backside by changing the image to an empty cat
     * @param playerHand hand1
     * @param playerHand hand2
     */
    public void turnCard(JButton [] hand1, JButton [] hand2){ //turn all the cards to backside
        for(JButton b: hand1){
            setImage(b, "empty.jpg"); //set cards in hand1 to empty
        }
        for(JButton b: hand2){
            setImage(b, "empty.jpg"); //set cards in hand2 to empty
        }
    }

    /**
     * the lose method that is called when the player loses by either dying to an exploding kitten or runs out of cards
     * @param int x, this is the player that loses
     */
    public void lose(int x){ //make the game end because a player lost
        deck.setEnabled(false); //turn off the deck
        for (JButton j : oneButtons){ //disable cards in hand 1
            j.setEnabled(false);
        }
        for (JButton j : twoButtons){ //disable cards in hand 2
            j.setEnabled(false);
        }
        changePlayer1.setEnabled(false); //disable the change player buttons
        changePlayer2.setEnabled(false);
        turn.setText("Player " + x + " LOSES!"); //display who loses
        Timer timer = new Timer(4000, new ActionListener() { //make the program wait for the players to see the loss
            public void actionPerformed(ActionEvent e) {
                endScreen end = new endScreen(x); //open the end screen
                end.setVisible(true);
                close();
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * sets the turn label to the player's turn
     */
    public void updateTurn(){
        turn.setText("Player " + playerNum + "'s turn");
    }

    /**
     * reinsert the kittene back into the deck
     */
    public void reinsertKitten(){
        reinserted = true; //when reinsertKitten is called, the kitten is reinserted, so the game does not have to automatically place it back on top
        discardPile.pop(); //remove the exploding kitten that was pushed onto the discard stack
        if(discardPile.size()>0){ //if the discard isn't empty, it replaces the image with the last card on the discard stack
            ImageIcon original = new ImageIcon("src/images/"+ discardPile.peek().getFile());
            Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
            ImageIcon icon = new ImageIcon(img);
            discard.setIcon(icon);
        }
        else{ //otherwise, just put an empty kitten
            ImageIcon original = new ImageIcon("src/images/empty.jpg");
            Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
            ImageIcon icon = new ImageIcon(img);
            discard.setIcon(icon);
        }
        for (JButton j : reinsert) { //turn off the reinsert buttons
            j.setVisible(false);
        }
    }

    /**
     * checks if the hand is stuck and can't play any more cards, this will allow the user to click on their defuse to draw another card
     * @param playerHand h1
     * @param playerHand h2
     * @return
     */
    public boolean handStuck(playerHand h1, playerHand h2){
        int fav = 0; //set counts for each card
        int fut = 0;
        int att = 0;
        int shuf = 0;
        int def = 0;
        int emp = 0;
        for (card c : h1.getHand()){ //add the count of each card in the hand
            String type = c.getType();
            switch (type){
                case "favour":
                    fav +=1;
                    break;
                case "future":
                    fut +=1;
                    break;
                case "attack":
                    att +=1;
                    break;
                case "shuffle":
                    shuf +=1;
                    break;
                case "defuse":
                    def +=1;
                    break;
                case "empty":
                    emp +=1;
                    break;
            }
        }
        if (def + emp ==5){ //if the only cards left are defuses, then the hand can't play any cards, so it return true
            return true;
        }
        if(def+att+emp == 5 && h2.getHand().size()==5){ //if the only cards left are defuse and attack and the other player can't be attacked, it is stuck, so it returns true
            return true;
        }
        else{
            return false; //else then the hand is not stuck and can play a card then draw
        }
    }

    /**
     * close the form
     */
    public void close(){ //close this form
        WindowEvent closeWindow = new WindowEvent(this,WindowEvent.WINDOW_CLOSING);
        Toolkit.getDefaultToolkit().getSystemEventQueue().postEvent(closeWindow);
    }
}