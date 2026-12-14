package edu.monmouth.hw4;

import java.util.Comparator;
import edu.monmouth.vehicle.Plane;

public class PlaneLength implements Comparator<Plane> {

    @Override
    public int compare(Plane plane1, Plane plane2) {
        return Integer.compare(
            plane2.getPlaneLength(),
            plane1.getPlaneLength()
        );
    }
}