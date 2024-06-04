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
    private Stack <card> discardPile = new Stack<>(); //discard pile stack
    private card replaceKitten; //the exploding kitten card that is reinserted into the deck
    private int playerNum = 1; //player number keeps track of who's turn it is
    private boolean reinserted = false; //boolean for checking if the exploding kitten has been reinserted into the deck or not
    private boolean deckClicked = false; //boolean for instructions text timing for see the future
    private boolean attackPlayed = false; //boolean for revealing hand, will change if attack is played
    private boolean cardPlayed = false; //boolean to check if a card has already been played in that turn

    //GUI buttons and labels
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

    private JButton [] oneButtons = {button1, button2, button3, button4, button5}; //array of card buttons in hand 1
    private JButton [] twoButtons = {button6, button7, button8, button9, button10}; //array of card buttons in hand 2
    private JButton [] reinsert = {top, mid, bottom}; //the buttons that prompt player to reinsert the exploding kitten

    /**
     * constructor to make the GUI form look beautiful and make this whole game run, sets action listeners for all of the buttons
     */
    public Main() {
        //beautify the look and feel
        try {
            UIManager.setLookAndFeel("com.sun.java.swing.plaf.windows.WindowsLookAndFeel");  // Windows Look and feel
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        setTitle("EXPLODING KITTENS");
        setDefaultCloseOperation(startScreen.DISPOSE_ON_CLOSE);
        setExtendedState(Frame.MAXIMIZED_BOTH); //fills the entire monitor screen
        setVisible(true);
        setContentPane(mainPanel);

        label.setText("<html> 1. Reveal your hand <br/> 2. Click as many cards to play <br/> as you wish <br/> 3. Draw from pile to <br/> end your turn </html>");
        instructions.setText("Click to reveal player 1's hand!");

        //beautifying the screen
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Serif", Font.PLAIN, 15));
        instructions.setFont(new Font("Serif", Font.PLAIN, 18));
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

        for(JButton j : oneButtons){ //disable player 1 cards
            j.setEnabled(false);
        }
        for(JButton j : twoButtons){ //disable player 2 cards
            j.setEnabled(false);
        }
        deck.setEnabled(false); //player must play card before drawing card, so deck is disabled first

        //listens for when a card in either the hand is clicked
        ActionListener listener = new ActionListener(){
            public void actionPerformed (ActionEvent e){
                SoundPlayer.playSound("src/meow.wav"); //cats meow when you click the card
                JButton btn = (JButton) e.getSource();
                if(playerNum == 1){ //if it's the first player's turn, play card with player 1
                    playCard(h1, h2, oneButtons, btn, d, 1, 2); //1 is the player who loses, 2 is the player number to change to
                }
                else{ //else it's the second player is playing a card, and the logic is all the same for the second hand
                    playCard(h2, h1, twoButtons, btn, d, 2, 1);
                }
            }
        };

        //add buttons from hand 1 to the action listener
        for (JButton button : oneButtons){
            button.addActionListener(listener);
        }
        //add buttons from hand 2 to the action listener
        for (JButton button : twoButtons){
            button.addActionListener(listener);
        }

        //action listener on the drawpile deck to wait for it to be clicked
        deck.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                reinserted = false; //kitten is not reinserted because exploding kitten hasn't even been drawn yet
                deckClicked = true; //deck is clicked
                instructions.setText("");
                if (playerNum == 1) { //if it's player 1's turn, then the card drawn will go to player 1's hand
                    drawCard(h1, oneButtons, d, 1, 2); //1 is the player who loses, 2 is the player number to change to
                    }
                else if (playerNum == 2) { //else it will go to player 2, the logic is the same as player 1, just switched the hand
                    drawCard(h2, twoButtons, d, 2, 1);
                    }
                    deck.setEnabled(false);
            }
        });

        //reveals player 1's hand and gives instructions
        changePlayer1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                if(playerNum == 1){ //only works if it is the player's turn
                    switchPlayer(oneButtons, h1, h2);
                }
            }
        });
        //reveals player 2's hand and gives instructions, exact same logic as changePlayer1 button
        changePlayer2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                if (playerNum == 2){ //only works if it's player 2's turn
                    switchPlayer(twoButtons, h2, h1);
                }

            }
        });

        //reinsert the kitten to the top of the drawpile
        top.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                reinsertKitten(); //don't need to remove the kitten since it is already at the top of the drawpile, just need to update discard stack
            }
        });
        //reinsert to middle of deck
        mid.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                d.addMid(replaceKitten); //add the exploding kitten to the middle
                d.removeCard(replaceKitten); //remove the exploding kitten from the top of drawpile
                reinsertKitten(); //updates discard pile
            }
        });
        //reinsert to bottom of deck, exact same logic as middle, just placing it to the bottom
        bottom.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent actionEvent) {
                d.addBottom(replaceKitten); //add kitten to bottom
                d.removeCard(replaceKitten); //remove the kitten from the top
                reinsertKitten(); //updates discard pile
            }
        });
    }

    /**
     * method to run the game
     * @param args
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new Main();
            }
        });
    }

    /**
     * reads in the list of card types and their image files -> makes card object of each line, associate card type and image file
     * @param deck the drawpile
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
     * checks whether the playerHand's arraylist has a defuse card
     * @param h the playerHand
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
     * checks for an empty slot/empty card type in the playerHand's arraylist
     * @param h the playerHand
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
     * deals the inital 5 cards to the playerHand's arraylist, the defuse is included automatically and the other 4 are randomly selected from the drawpile
     * @param d the drawpile
     * @param h the playerhand that the cards are being dealt into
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
     * @param d the drawpile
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
        Timer timer = new Timer(10000, new ActionListener() {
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
     * @param take playerHand that takes a card from the gives playerHand
     * @param gives playerHand that gives a card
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
     * remove the specified card from the hand's arraylist
     * @param c the card
     * @param h the playerHand
     */
    public static void removeHand(card c, playerHand h){
        card empty = new card(); //make a new object of card that is empty
        h.replaceCard(c, empty); //replace the card in the hand with the empty card
    }

    /**
     * remove the defuse from the specified hand's arraylist
     * @param h the playerHand that the defuse is removed from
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
     * @param btn the button that's image is changing
     * @param file the image file
     */
    public static void setImage(JButton btn, String file){
        ImageIcon original = new ImageIcon("src/images/"+ file);
        Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        btn.setIcon(icon);
    }

    /**
     * updates the card images in the specified hand, by associating the button in the arraylist to the card image file in the hand
     * @param btns the array of card buttons in the hand
     * @param h the playerHand that is being updated with the new cards in its arraylist
     */
    public static void updateCardImage(JButton [] btns, playerHand h){ //updates the images of the cards in hand
        for (int i = 0; i<5; i++){
            card c = h.getHand().get(i); //get the card in the hand
            setImage(btns[i], c.getFile()); //set the button at the same index to the card image
        }
    }

    /**
     * goes through the hand to find if it is all empty slots
     * @param h the playerHand that it is checking if its hand is empty or not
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
     * @param c the card that is added to the discard pile
     */
    public void updateDiscard(card c){ //add card to discard and change the image
        discardPile.push(c); //add the card to the discard stack
        ImageIcon original = new ImageIcon("src/images/"+ c.getFile()); //update the stack image
        Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
        ImageIcon icon = new ImageIcon(img);
        discard.setIcon(icon);
    }

    /**
     * turns all of the cards onto their backside by changing the image to an empty cat
     * @param hand1 the array of buttons in hand 1
     * @param hand2 the array of buttons in hand 2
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
     * the method that is called when the player loses by either dying to an exploding kitten or runs out of cards
     * @param x the player that loses
     */
    public void lose(int x){ //make the game end because a player lost
        SoundPlayer.playSound("src/womp.wav");
        instructions.setText(""); //display nothing on the instructions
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
     * reinsert the kitten back into the deck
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
     * @param h1 player 1 playerHand object
     * @param h2 player 2 playerHand object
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
     * method to play a card, when a card a clicked, this method is called and checks if that card can be played, then if it can, it plays the card
     * @param h1 the playerHand  object that is playing
     * @param h2 the other player's playerHand object
     * @param btns the array buttons in the hand
     * @param btn the singular button card clicked
     * @param d the drawpile
     * @param losePlayer the player that will lose on this turn
     * @param changePlayer the player number to change to
     */
    public void playCard(playerHand h1, playerHand h2, JButton [] btns, JButton btn, drawPile d, int losePlayer, int changePlayer){
        int index = 0; //index of the card in the hand, first default it to 0
        for (int i = 0; i<5; i++){ //find index of button in hand 1, btns is correlated to the hand arrayList
            if(btns[i]==btn){
                index = i;
            }
        }
        card c = h1.getHand().get(index); //associate button with card in hand 1 at the same index
        String type = c.getType(); //get the type of card
        if(handStuck(h1,h2)){ //if the hand is stuck, clicking a defuse will let the player draw
            if(haveDefuse(h1)){
                instructions.setText("<html>YOUR HAND IS STUCK! <br/>Click a defuse or empty slot <br/> to enable deck</html>");
                if(type.equals("defuse") || type.equals("empty")){ //only if the defuse or empty is clicked it can enable the deck
                    deck.setEnabled(true);
                }
            }
            else{ //the hand is only of attacks and the other player's hand is full
                instructions.setText("<html>YOUR HAND IS STUCK! <br/>Click an attack to enable deck</html>");
                if(type.equals("attack")){ //only if the attack is clicked it can enable the deck
                    deck.setEnabled(true);
                }
            }
        }
        else if(!handStuck(h1,h2)){ //the player can play a card, so they must play card that is not a defuse to enable the deck
            if(!type.equals("defuse")){ //if the type is not a defuse, the deck will be enabled
                instructions.setText("<html>Click on deck when you <br/> wish to draw a new card! </html>");
                deck.setEnabled(true); //enable the deck because a card has been played
            }
            else{
                instructions.setText("<html>NO DEFUSE<br/> Choose another card!</html>");
            }
        }
        if(!type.equals("defuse") && !type.equals("empty")){ //not allowed to play defuses or empty cards
            if(!type.equals("favour")){ //if it is not favour
                removeHand(c, h1); //remove card from hand, this prevents the game from ending if the favour is played then removed because the player should still receive another card in place
            }
            if(checkEmpty(h1)){
                lose(losePlayer); //if the whole hand is empty -> the losePlayer will lose, if it's player 1 turn, player 1 is losePlayer vice versa for player 2
            }
            else{ //else the game goes on
                switch (type){ //create different actions for each type played
                    case "future": //if a see the future card is played
                        updateCardImage(btns, h1); //update the images of cards in hand
                        updateDiscard(c); //adds card clicked to discard and updates the image of the discard pile
                        seeTheFuture(d); //shows to top 3 cards to the instructions
                        cardPlayed = true;
                        break;
                    case "shuffle": //if the shuffle card is played
                        updateCardImage(btns, h1);
                        updateDiscard(c);
                        d.shuffleDeck(); //shuffle the deck
                        cardPlayed = true;
                        break;
                    case "favour": //if a favour is played
                        removeHand(c, h1); //remove card from hand because you cannot lose if a favour is played last because the play receives a card back anyways
                        updateCardImage(btns, h1);
                        updateDiscard(c);
                        doFavour(h1, h2); //player 1 takes a card from player 2
                        if(!haveEmpty(h1)){ //if the player's hand is full, then they cannot draw another card, otherwise the game keeps going and the player can draw a card or play another card
                            for(JButton j : btns){  //then their turn is over
                                j.setEnabled(false);
                            }
                            Timer timer = new Timer(3000, new ActionListener() { //wait to see the new card
                                public void actionPerformed(ActionEvent e) {
                                    turnCard(oneButtons, twoButtons); //turn cards over to backside
                                    playerNum = changePlayer; //change players, if playerNum is 1, then the changePlayer is 2
                                    updateTurn(); //update player number on screen
                                    deck.setEnabled(false); //and they cannot draw another card from the pile
                                    instructions.setText("Click to reveal player " + changePlayer + "'s hand!");
                                }
                            });
                            timer.setRepeats(false);
                            timer.start();
                        }
                        cardPlayed = true;
                        break;
                    case "attack": //if an attack is played
                        if(haveEmpty(h2)){ //if hand 2 has space to draw another card
                            updateCardImage(btns, h1);
                            updateDiscard(c);
                            for(JButton j : btns){ //turn off the player's buttons immediately
                                j.setEnabled(false);
                            }
                            instructions.setText("<html>Player " + changePlayer +" must draw from the pile <br/> and their turn is skipped </html>");
                            Timer timer2 = new Timer(2000, new ActionListener() {
                                public void actionPerformed(ActionEvent e) {
                                    turnCard(oneButtons, twoButtons);
                                    playerNum = changePlayer; //change players
                                    updateTurn();
                                    attackPlayed = true; //this allows the reveal hand to display a different instruction of drawing a card than usual
                                }
                            });
                            timer2.setRepeats(false);
                            timer2.start();
                            cardPlayed = true;
                        }
                        else{ //else the other player has a full hand and cannot draw a card
                            instructions.setText("<html>Other player's hand is full!<br/> Cannot attack! <br/> Play another card! </html>");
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
                            if(!cardPlayed){ //if another card hasn't been already played before the attack, you cannot draw from deck
                                deck.setEnabled(false); //card is not actually played, must disable deck
                            }
                        }
                        break;
                    default:
                        System.out.println("Something probably broke");
                        break;
                }
                updateCardImage(btns, h1); //update the images of the cards in the hand
            }
        }
    }

    /**
     * method to draw a card, is called when the drawpile is clicked and it either adds the card to the specified hand, or if an exploding kitten is drawn, then it is defused or the player loses
     * @param h1 the playerHand object that is drawing the card
     * @param btns the array of card buttons in the player's hand
     * @param d the drawpile
     * @param losePlayer the player that loses on this turn
     * @param changePlayer the other player's number
     */
    public void drawCard(playerHand h1, JButton [] btns, drawPile d, int losePlayer, int changePlayer){
        cardPlayed = false;
        card c = d.getTopCard(); //take the top card on the drawpile
        if (c.getType().equals("kitten")) { //if the card is an exploding kitten
            for (JButton j : btns) { //disable the buttons in that hand
                j.setEnabled(false);
            }
            ImageIcon original = new ImageIcon("src/images/boom.png"); //update the stack image with an explosion animation
            Image img = original.getImage().getScaledInstance(130, 150, Image.SCALE_DEFAULT);
            ImageIcon icon = new ImageIcon(img);
            discard.setIcon(icon);
            SoundPlayer.playSound("src/explosion.wav"); //play boom sound
            Timer timer1 = new Timer(300, new ActionListener() { // 0.3 seconds for the explosion animation
                public void actionPerformed(ActionEvent e) {
                    updateDiscard(c); //shows the exploding kitten on the discard pile
                }
            });
            timer1.setRepeats(false);
            timer1.start();
            if (!haveDefuse(h1)) { //if player doesn't have defuse, they lose
                lose(losePlayer);
            }
            else { //else the card can be defused
                for (JButton j : reinsert) { //turn on the buttons to choose where to reinsert the exploding kitten
                    j.setVisible(true);
                }
                instructions.setText("<html> Choose where to <br>reinsert the card! </html>");
                replaceKitten = c; //set the exploding kitten to be the card to be reinserted
                Timer timer = new Timer(8000, new ActionListener() { //8 seconds to choose where to put the kitten
                    public void actionPerformed(ActionEvent e) {
                        if (!reinserted){ //if it hasn't been reinserted already after the 8 seconds
                            instructions.setText("<html> Ok I will put <br/> it back on top! </html>");
                            reinsertKitten(); //reinsert the kitten automatically to the top
                            removeDefuse(h1); //remove the defuse from hand
                            turnCard(oneButtons, twoButtons); //flip cards onto back
                            playerNum = changePlayer; //other play's turn
                            updateTurn(); //update the player turn on screen
                        }
                        else{ //otherwise, the player has already clicked one of the reinsert buttons, so no need to reinsert
                            removeDefuse(h1);
                            turnCard(oneButtons, twoButtons);
                            playerNum = changePlayer;
                            instructions.setText("Click to reveal player " + changePlayer + "'s hand!");
                            updateTurn();
                        }

                    }
                });
                timer.setRepeats(false);
                timer.start();
                if(checkEmpty(h1)){
                    lose(losePlayer);
                }
            }
        }
        else{ //the card is not an exploding kitten
            for (card x : h1.getHand()) { //go through hand
                if (x.getType().equals("empty")) { //if there's an empty slot
                    h1.replaceCard(x, c); //replace the empty card with the card drawn
                    updateCardImage(btns, h1);
                    d.removeCard(c); //remove the card from the drawpile
                    instructions.setText("<html> LOOK AT YOUR <br/> NEW CARD </html>");
                    break;
                }
            }
            for (JButton j : btns) { //disable the buttons in hand
                j.setEnabled(false);
            }
            Timer timer = new Timer(4000, new ActionListener() { //wait 4 seconds for the player to see the new card they drew
                public void actionPerformed(ActionEvent e) {
                    turnCard(oneButtons, twoButtons);
                    playerNum = changePlayer;
                    instructions.setText("Click to reveal player " + changePlayer + "'s hand!");
                    updateTurn();
                }
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    /**
     * reveals the cards of the specified player and if they weren't attacked, enables their cards, and shows different instructions depending on whether handstuck is true or not
     * @param btns the list of buttons in the player's hand
     * @param h1 the playerHand of the player whose turn it is
     * @param h2 the other player's playerHand object
     */
    public void switchPlayer(JButton [] btns, playerHand h1, playerHand h2){
        if(attackPlayed){ //if an attack was played by the other player
            deck.setEnabled(true); //enable the deck
            updateCardImage(btns, h1); //reveals cards
            instructions.setText("DRAW A CARD!"); //prompts them to draw a card, still can't play any cards
            attackPlayed = false;
        }
        else if(handStuck(h1,h2)){ //if the player's hand is stuck
            for(JButton j : btns){ //enables the buttons
                j.setEnabled(true);
            }
            updateCardImage(btns, h1); //shows cards
            instructions.setText("<html>Click on your defuse or empty slot <br/>to enable deck!</html>"); //prompts the player to click on the defuse to enable the deck
        }
        else{ //otherwise, enable the buttons
            for(JButton j : btns){
                j.setEnabled(true);
            }
            updateCardImage(btns, h1); //and update card image of the hand
            instructions.setText("Click a card to play!");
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