import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * The main class of the Fleet Management project for the Coconut Grove Sailing Club.
 * It does everything to do with the keyboard, menu and file handling.
 */


public class FleetManagement {
    // The only keyboard input
    private static final Scanner keyboard = new Scanner(System.in);

    //Name of the file the fleet is saved to and where it ends up being loaded from
    private static final String DB_FILE = "FleetData.db";

    //Menu option for printing fleet
    private static final String MENU_PRINT = "P";

    //Menu option for adding boat
    private static final String MENU_ADD = "A";

    //Menu option for removing boat
    private static final String MENU_REMOVE = "R";

    //Menu option for spending money on boat
    private static final String MENU_EXPENSE = "E";

    // Menu option to exit
    private static final String MENU_EXIT = "X";

    /**
     * Running program. Loading the fleet from the CSV file named on the command
     * line, or from FleetData.db if no command line parameter.
     * The fleet is saved to FleetData.db when exit.
     *
     * @param args optional name of the CSV file to load the fleet from
     * @throws IOException if a file cannot be read or written
     * @throws ClassNotFoundException if the saved fleet cannot be read back
     */

    public static void main(String[] args) throws IOException, ClassNotFoundException {

        System.out.println("Welcome to the Fleet Management System");
        System.out.println("--------------------------------------");

        //load fleet from correct place
        ArrayList<Boat> fleet;
        if (args.length > 0) {
            fleet = loadFromCsv(args[0]);
        } else {
            fleet = loadFromDb();
        }

        runMenu(fleet);

        saveToDb(fleet);
        System.out.println();
        System.out.println("Exiting The Fleet Management System");

    }//end of main method

    /**
     * Reading the fleet from a CSV text file, one boat per line.
     *
     * @param fileName the name of the CSV file
     * @return the boats read from the file
     * @throws IOException if the file cannot be read
     */

    private static ArrayList<Boat> loadFromCsv(String fileName) throws IOException {

        ArrayList<Boat> fleet = new ArrayList<Boat>();
        BufferedReader reader = new BufferedReader(new FileReader(fileName));

        //read until no more lines
        String line = reader.readLine();
        while (line != null) {
            if (!line.trim().isEmpty()) {
                fleet.add(new Boat(line));
            }
            line = reader.readLine();
        }
        reader.close();
        return fleet;

    }//end of loadFromCsv

    /**
     * Reading the whole fleet from the serialized FleetData.db file in one go
     *
     * @return the boats read from the file
     * @throws IOException if the file cannot be read
     * @throws ClassNotFoundException if the saved object is not a fleet
     */


    private static ArrayList<Boat> loadFromDb() throws IOException, ClassNotFoundException {

        ObjectInputStream in = new ObjectInputStream(new FileInputStream(DB_FILE));
        ArrayList<Boat> fleet = (ArrayList<Boat>) in.readObject();
        in.close();
        return fleet;

    }//end of loadFromDb

    /**
     * Writing the whole fleet to the FleetData.db file in one go
     *
     * @param fleet the boats to save
     * @throws IOException if the file cannot be written
     */

    private static void saveToDb(ArrayList<Boat> fleet) throws IOException {

        ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DB_FILE));
        out.writeObject(fleet);
        out.close();

    }//end of saveToDb

    /**
     * Showing the menu and doing user's choices until they exit
     * Accepting choices in upper or lower case
     *
     * @param fleet the boats being managed
     */

    private static void runMenu(ArrayList<Boat> fleet) {

        String choice = "";

        while (!choice.equals(MENU_EXIT)) {
            System.out.println();
            System.out.print("(P)rint, (A)dd, (R)emove, (E)xpense, e(X)it : ");
            choice = keyboard.nextLine().trim().toUpperCase();

            if (choice.equals(MENU_PRINT)) {
                printFleet(fleet);
            } else if (choice.equals(MENU_ADD)) {
                addBoat(fleet);
            } else if (choice.equals(MENU_REMOVE)) {
                removeBoat(fleet);
            } else if (choice.equals(MENU_EXPENSE)) {
                spendOnBoat(fleet);
            } else if (!choice.equals(MENU_EXIT)) {
                System.out.println("Invalid menu option, try again");
            }
        }

    }//end of runMenu

    /**
     * Printing the fleet report with one line per boat and a line of totals
     *
     * @param fleet the boats to print
     */

    private static void printFleet(ArrayList<Boat> fleet) {

        double totalPaid = 0;
        double totalSpent = 0;

        System.out.println();
        System.out.println("Fleet report:");

        //print each boat and add up totals
        for (Boat boat : fleet) {
            System.out.println(boat);
            totalPaid += boat.getPurchasePrice();
            totalSpent += boat.getExpenses();
        }
        System.out.println(String.format("    %-49s : Paid $ %8.2f : Spent $ %8.2f","Total", totalPaid, totalSpent));

    }//end of printFleet

    /**
     * Asking for one line of CSV data and adding that boat to fleet
     *
     * @param fleet the boats being managed
     */

    private static void addBoat(ArrayList<Boat> fleet) {

        System.out.print("Please enter the new boat CSV data        : ");
        String csvLine = keyboard.nextLine();
        fleet.add(new Boat(csvLine));

    }//end of addBoat

    /**
     * Asks for a boat name and removes that boat from fleet
     * The name matched with no regard to case
     *
     * @param fleet the boats being managed
     */

    private static void removeBoat(ArrayList<Boat> fleet) {

        System.out.print("Which boat do you want to remove?        : ");
        String name = keyboard.nextLine().trim();

        Boat boat = findBoat(fleet, name);
        if (boat == null) {
            System.out.println("Cannot find boat " + name);
        } else {
            fleet.remove(boat);
        }

    }//end of removeBoat

    /**
     * Asking for boat name and amount, then asking the boat to authorize the expense
     * under the Commodore's policy
     *
     * @param fleet the boats being managed
     */

    private static void spendOnBoat(ArrayList<Boat> fleet) {

        System.out.print("Which boat do you want to spend on?        : ");
        String name = keyboard.nextLine().trim();

        Boat boat = findBoat(fleet, name);
        if (boat == null) {
            System.out.println("Cannot find boat " + name);
            return;
        }

        System.out.print("How much do you want to spend?        : ");
        double amount = Double.parseDouble(keyboard.nextLine().trim());

        if (boat.spend(amount)) {
            System.out.println(String.format("Expense authorized, $%.2f spent.", boat.getExpenses()));
        } else {
            System.out.println(String.format("Expense not permitted, only $%.2f left to spend.",
                    boat.getAmountLeft()));
        }

    }//end of spendOnBoat

    /**
     * Looks for a boat by name while ignoring case
     *
     * @param fleet the boats to search
     * @param name the name to look for
     * @return the matching boat, or null if there is no such boat
     */

    private static Boat findBoat(ArrayList<Boat> fleet, String name) {

        for (Boat boat : fleet) {
            if (boat.getName().equalsIgnoreCase(name)) {
                return boat;
            }
        }
        return null;

    }//end of findBoat

}//end of FleetManagement class