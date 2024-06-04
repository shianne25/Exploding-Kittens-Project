import java.util.*;

/**
 * class to store the player's hand of cards
 */
public class playerHand {
    private ArrayList<card> hand;

    /**
     * constructor that creates an arraylist of the cards in hand
     */
    public playerHand(){
        hand = new ArrayList<card>();
    }

    /**
     * returns the arraylist of cards in hand
     * @return arrayList of cards in hand
     */
    public ArrayList<card> getHand(){
        return hand; //get the hand
    }

    /**
     * add card object to the player hand
     * @param c the card being added to the hand arraylist
     */
    public void addHand(card c){
        hand.add(c); //add card to hand
    }

    /**
     * replace card 1 with card 2 in the hand
     * @param c1 the card getting replaced
     * @param c2 the replacement card
     */
    public void replaceCard(card c1, card c2){
        int index = hand.indexOf(c1); //find the index of the card in the hand
        hand.set(index, c2); //replace that card with the c2 card
    }

}
