import java.util.*;

/**
 * class that operates the drawpile of the game
 */
public class drawPile {
    private static ArrayList<card> fullDeck = new ArrayList<card>();

    /**
     * constructor to create an arraylist of card objects in the deck
     */
    public drawPile(){
        fullDeck = new ArrayList<>();
    }

    /**
     * add a card to the deck
     * @param c
     */
    public static void addCard(card c){ //add card to the drawpile
        fullDeck.add(c);
    }

    /**
     * add a card to the bottom of the deck
     * @param c
     */
    public static void addBottom(card c){ //add card to the bottom of the pile
        fullDeck.add(fullDeck.size(), c);
    }

    /**
     * add a card to the middle of the deck
     * @param c
     */
    public static void addMid(card c){ //add card to the middle of the pile
        fullDeck.add(fullDeck.size()/2, c); //use the middle index to insert the card
    }

    /**
     * return the drawpile arraylist
     * @return arraylist fullDeck
     */
    public static ArrayList<card> getDrawPile(){ //return the drawpile
        return fullDeck;
    }

    /**
     * return the top card of the drawpile, the card at index 0
     * @return card
     */
    public static card getTopCard(){ //return the top card
        return fullDeck.get(0);
    }

    /**
     * returns the top three cards in the deck
     * @return array topThree
     */
    public card[] getTopThree(){ //return an array of the top 3 cards
        card [] topThree = {fullDeck.get(0), fullDeck.get(1), fullDeck.get(2)};
        return topThree;
    }

    /**
     * removes a specified card in the deck
     * @param c
     */
    public static void removeCard(card c){ //remove card from pile
        fullDeck.remove(c);
    }

    /**
     * shuffles the deck
     */
    public void shuffleDeck(){ //shuffle the deck
        Collections.shuffle(fullDeck);
    }


}
