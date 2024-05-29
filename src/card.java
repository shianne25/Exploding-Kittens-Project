public class card {
    public String catType;
    private String imageFile;

    public card(){ //if nothing inputted, then it will make an empty card object
        catType = "empty";
        imageFile = "empty.jpg";
    }

    public card(String type, String file){ //create card object with specified type and image
        catType = type;
        imageFile = file;
    }

    public String getType(){ //get the type of card
        return catType;
    }

    public String getFile(){ //get the image file
        return imageFile;
    }

    @Override
    public String toString() { //used for testing to see the card when printing
        return "type=" + catType + ", file=" + imageFile + "]";
    }
}
