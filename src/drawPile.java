import java.util.*;

public class drawPile {
    private static ArrayList<card> fullDeck = new ArrayList<card>();
    public drawPile(){
        fullDeck = new ArrayList<>();
    }

    public static void addCard(card c){
        fullDeck.add(c);
    }

    public static void addBottom(card c){
        fullDeck.add(fullDeck.size(), c);
    }

    public static void addMid(card c){
        fullDeck.add(fullDeck.size()/2, c);
    }

    public static ArrayList<card> getDrawPile(){
        return fullDeck;
    }

    public static card getTopCard(){
        return fullDeck.get(0);
    }

    public card[] getTopThree(){
        card [] topThree = {fullDeck.get(0), fullDeck.get(1), fullDeck.get(2)};
        return topThree;
    }

    public static void removeCard(card c){
        fullDeck.remove(c);
    }

    public void shuffleDeck(){
        Collections.shuffle(fullDeck);
    }


}
