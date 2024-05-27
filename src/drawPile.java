import java.util.*;

public class drawPile {
    private static ArrayList<card> fullDeck = new ArrayList<card>();
    public drawPile(){
        fullDeck = new ArrayList<>();
    }

    public static void addCard(card c){ //add card to the drawpile
        fullDeck.add(c);
    }

    public static void addBottom(card c){ //add card to the bottom of the pile
        fullDeck.add(fullDeck.size(), c);
    }

    public static void addMid(card c){ //add card to the middle of the pile
        fullDeck.add(fullDeck.size()/2, c);
    }

    public static ArrayList<card> getDrawPile(){ //return the drawpile
        return fullDeck;
    }

    public static card getTopCard(){ //return the top card
        return fullDeck.get(0);
    }

    public card[] getTopThree(){ //return an array of the top 3 cards
        card [] topThree = {fullDeck.get(0), fullDeck.get(1), fullDeck.get(2)};
        return topThree;
    }

    public static void removeCard(card c){ //remove card from pile
        fullDeck.remove(c);
    }

    public void shuffleDeck(){ //shuffle the deck
        Collections.shuffle(fullDeck);
    }


}
