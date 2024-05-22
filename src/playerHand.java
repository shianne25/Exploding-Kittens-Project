import java.util.*;

public class playerHand {
    private ArrayList<card> hand;
    public playerHand(){
        hand = new ArrayList<card>();
    }

    public ArrayList<card> getHand(){
        return hand;
    }

    public void addHand(card c){
        hand.add(c);
    }

    public void replaceCard(card c1, card c2){
        int index = hand.indexOf(c1);
        hand.set(index, c2);
    }

}
