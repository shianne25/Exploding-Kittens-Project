import java.util.*;

public class playerHand {
    private ArrayList<card> hand;

    public playerHand(){
        hand = new ArrayList<card>();
    }

    public ArrayList<card> getHand(){
        return hand; //get the hand
    }

    public void addHand(card c){
        hand.add(c); //add card to hand
    }

    public void replaceCard(card c1, card c2){
        int index = hand.indexOf(c1); //find the index of the card in the hand
        hand.set(index, c2); //replace that card with the c2 card
    }

}
