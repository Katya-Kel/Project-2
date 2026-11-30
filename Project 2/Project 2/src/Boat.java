import java.io.Serializable;

/**
 * One boat owned by Coconut Grove Sailing Club.
 * A boat holds it own data and makes sure the Commodore's spending policy is used.
 * The club cannot spend more on boat than it cost to buy it.
 * @author Katya Kelenina
 */

public class Boat implements Serializable {

    //Version number used when boat is serialized
    private static final long serialVersionUID = 1L;

    //Separator between values in a CSV line
    private static final String CSV_SEPARATOR = ",";

    // Spot of boat type in a CSV line
    private static final int TYPE_INDEX = 0;

    //Spot of boat name in a CSV line
    private static final int NAME_INDEX = 1;

    //Spot of the year of manufacture in a CSV line
    private static final int YEAR_INDEX = 2;

    //Spot of the model in a CSV line
    private static final int MODEL_INDEX = 3;

    //Spot of the length in feet in CSV line
    private static final int LENGTH_INDEX = 4;

    //Spot of the purchase price in CSV line
    private static final int PRICE_INDEX = 5;

    //if the boat is sailing or power
    private final BoatType type;

    //name of boat
    private final String name;

    //year of manufacture
    private final short year;

    // make/model of boat
    private final String makeModel;

    //length of boat in feet up to 100
    private final byte length;

    //price club paid for boat
    private final double purchasePrice;

    // money spent so far maintaining boat
    private double expenses;

    /**
     * Building a boat from one line of CSV data. A new boat has no expenses yet.
     *
     * @param csvLine the boat data
     */

    public Boat(String csvLine) {

        //split the line into values
        String[] parts = csvLine.split(CSV_SEPARATOR);

        type = BoatType.valueOf(parts[TYPE_INDEX].trim().toUpperCase());
        name = parts[NAME_INDEX].trim();
        year = Short.parseShort(parts[YEAR_INDEX].trim());
        makeModel = parts[MODEL_INDEX].trim();
        length = Byte.parseByte(parts[LENGTH_INDEX].trim());
        purchasePrice = Double.parseDouble(parts[PRICE_INDEX].trim());
        expenses = 0;

    }//end of constructor

    /**
     * Getting name of boat
     *
     * @return the boat name
     */

    public String getName() {
        return name;
    }//end of getName

    /**
     * Getting the price club paid for boat
     *
     * @return the purchase price in dollars
     */

    public double getPurchasePrice() {
        return purchasePrice;
    }//end of getPurchasePrice

    /**
     * Getting money spent so far maintaining boat
     *
     * @return the expenses in dollars
     */

    public double getExpenses() {
        return expenses;
    }//end of getExpenses

    /**
     * Working out how much more may be spent on boat
     *
     * @return the purchase price minus the expenses so far
     */

    public double getAmountLeft() {
        return purchasePrice - expenses;
    }//end of getAmountLeft

    /**
     * Spending money on boat if the Commodore's policy allows it
     * Nothing is spent if the total would pass the purchase price
     *
     * @param amount the amount of money to spend
     * @return true if the expense was authorized, false if it was refused
     */

    public boolean spend(double amount) {

        if (amount <= getAmountLeft()) {
            expenses += amount;
            return true;
        }
        return false;

    }//end of spend

    /**
     * Formats the boat as one line of the fleet report
     *
     * @return the boat details as a formatted string
     */

    public String toString() {
        return String.format("    %-7s %-20s %4d %-10s %3d' : Paid $ %8.2f : Spent $ %8.2f",
                type, name, year, makeModel, length, purchasePrice, expenses);
    }//end of toString

}//end of Boat class