
package edu.monmouth.hw4;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.io.IOException;
import java.util.Properties;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

import edu.monmouth.vehicle.*;

public class HW4 {

    public static void main(String[] args) {

        // Check command line arguments
        if (args.length != 1) {
            System.err.println("Error: Please provide one properties file.");
            System.exit(1);
        }

        // Load properties file
        Properties properties = new Properties();

        try {
            FileInputStream propertyFile = new FileInputStream(args[0]);
            properties.load(propertyFile);
            propertyFile.close();

        } catch (IOException e) {
            System.err.println("Error loading properties file: " + e.getMessage());
            System.exit(2);
        }

        // Print properties
        properties.list(System.out);

        // Get property values
        String logFileName = properties.getProperty("LogFileName");
        String dataFileName = properties.getProperty("DataFileName");
        String delimiter = properties.getProperty("Delimiter");
        String stage = properties.getProperty("Stage");

        // Check required properties
        if (logFileName == null || dataFileName == null
                || delimiter == null || delimiter.isEmpty()) {
            System.err.println("Error: Missing required properties.");
            System.exit(2);
        }

        // Redirect output unless in development
        if (!"development".equalsIgnoreCase(stage)) {
            try {
                PrintStream output = new PrintStream(logFileName);
                System.setOut(output);
                System.setErr(output);

            } catch (FileNotFoundException e) {
                System.err.println("Error creating log file: " + e.getMessage());
                System.exit(3);
            }
        }

        System.out.println("\nHW4 Assignment");

        // Test equals, compareTo, and hashCode
        testVehicles();

        // Create TreeSets using natural ordering
        Set<Boat> treeBoat = new TreeSet<Boat>();
        Set<Car> treeCar = new TreeSet<Car>();
        Set<Plane> treePlane = new TreeSet<Plane>();

        // Create TreeSets using custom comparators
        Set<Car> treeCarEngineSize =
                new TreeSet<Car>(new CarEngineSize());

        Set<Boat> treeBoatLength =
                new TreeSet<Boat>(new BoatLength());

        Set<Plane> treePlaneLength =
                new TreeSet<Plane>(new PlaneLength());

        // Read data file
        readDataFile(dataFileName, delimiter,
                treeBoat, treeCar, treePlane,
                treeCarEngineSize, treeBoatLength, treePlaneLength);

        // Print natural ordering
        System.out.println("\nBOATS - Ascending:");
        printSet(treeBoat);

        System.out.println("\nCARS - Ascending:");
        printSet(treeCar);

        System.out.println("\nPLANES - Ascending:");
        printSet(treePlane);

        // Print comparator ordering
        System.out.println("\nCARS - Descending by engine size:");
        printSet(treeCarEngineSize);

        System.out.println("\nBOATS - Descending by length:");
        printSet(treeBoatLength);

        System.out.println("\nPLANES - Descending by length:");
        printSet(treePlaneLength);

        System.out.println("\nHW4 Complete.");
    }

    // Test vehicle methods
    private static void testVehicles() {

        System.out.println("\nTesting vehicle methods:");

        try {
            Car car1 = new Car(PowerTypes.GASOLINE, 4);
            Car car2 = new Car(PowerTypes.GASOLINE, 4);

            System.out.println("Car equals: " + car1.equals(car2));
            System.out.println("Car compareTo: " + car1.compareTo(car2));
            System.out.println("Car hashCodes equal: "
                    + (car1.hashCode() == car2.hashCode()));

            Boat boat1 = new Boat(PowerTypes.GASOLINE, 50);
            Boat boat2 = new Boat(PowerTypes.GASOLINE, 50);

            System.out.println("Boat equals: " + boat1.equals(boat2));
            System.out.println("Boat compareTo: " + boat1.compareTo(boat2));
            System.out.println("Boat hashCodes equal: "
                    + (boat1.hashCode() == boat2.hashCode()));

            Plane plane1 = new Plane(PowerTypes.FUELOIL, 100);
            Plane plane2 = new Plane(PowerTypes.FUELOIL, 100);

            System.out.println("Plane equals: " + plane1.equals(plane2));
            System.out.println("Plane compareTo: " + plane1.compareTo(plane2));
            System.out.println("Plane hashCodes equal: "
                    + (plane1.hashCode() == plane2.hashCode()));

        } catch (CarException | BoatException | PlaneException e) {
            System.out.println("Testing error: " + e.getMessage());
        }
    }
    private static void readDataFile(String fileName, String delimiter,
            Set<Boat> boats, Set<Car> cars, Set<Plane> planes,
            Set<Car> carsBySize, Set<Boat> boatsByLength,
            Set<Plane> planesByLength) {

        try {
            Scanner input = new Scanner(new File(fileName));

            while (input.hasNextLine()) {

                String line = input.nextLine().trim();

                if (line.isEmpty()) {
                    continue;
                }

                try {
                    String[] values = line.split(
                            java.util.regex.Pattern.quote(delimiter));

                    if (values.length != 3) {
                        throw new IllegalArgumentException(
                                "Invalid number of fields.");
                    }

                    String type = values[0].trim().toLowerCase();

                    PowerTypes power;
                    int size;

                    try {
                        power = PowerTypes.valueOf(
                                values[1].trim().toUpperCase());
                        size = Integer.parseInt(values[2].trim());

                    } catch (IllegalArgumentException e) {
                        size = Integer.parseInt(values[1].trim());
                        power = PowerTypes.valueOf(
                                values[2].trim().toUpperCase());
                    }

                    if (type.equals("b") || type.equals("boat")) {

                        Boat boat = new Boat(power, size);
                        boats.add(boat);
                        boatsByLength.add(boat);

                    } else if (type.equals("c") || type.equals("car")) {

                        Car car = new Car(power, size);
                        cars.add(car);
                        carsBySize.add(car);

                    } else if (type.equals("p") || type.equals("plane")) {

                        Plane plane = new Plane(power, size);
                        planes.add(plane);
                        planesByLength.add(plane);

                    } else {
                        throw new IllegalArgumentException(
                                "Unknown vehicle type: " + type);
                    }

                } catch (Exception e) {
                    System.out.println("Invalid line discarded: " + line);
                    System.out.println("Reason: " + e.getMessage());
                }
            }

            input.close();

        } catch (FileNotFoundException e) {
            System.err.println("Unable to find data file: " + e.getMessage());
            System.exit(4);
        }
    }

    // Print TreeSet contents
    private static <T> void printSet(Set<T> set) {

        for (T item : set) {
            System.out.println(item);
        }
    }
}
