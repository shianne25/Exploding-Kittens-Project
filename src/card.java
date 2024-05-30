/**
 * class to create card objects of every card in the game
 */
public class card {
    public String catType;
    private String imageFile;

    /**
     * default constructor, creates an empty card
     */
    public card(){ //if nothing inputted, then it will make an empty card object
        catType = "empty";
        imageFile = "empty.jpg";
    }

    /**
     * constructor to create objects of the card with given parameters
     * @param type of card
     * @param file image file of card
     */
    public card(String type, String file){ //create card object with specified type and image
        catType = type;
        imageFile = file;
    }

    /**
     * return the type of card
     * @return card type string
     */
    public String getType(){ //get the type of card
        return catType;
    }

    /**
     * returns the image file of the card object
     * @return image file string
     */
    public String getFile(){ //get the image file
        return imageFile;
    }

    /**
     * used to test to print out the types clearly
     * @return
     */
    @Override
    public String toString() { //used for testing to see the card when printing
        return "type=" + catType + ", file=" + imageFile + "]";
    }
}
