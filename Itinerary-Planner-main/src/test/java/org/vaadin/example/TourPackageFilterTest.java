package org.vaadin.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vaadin.example.model.TourPackage;
import org.vaadin.example.model.UserPreferences;
import org.vaadin.example.service.TourPackageFilter;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TourPackageFilterTest {

    private UserPreferences preferences;
    private TourPackageFilter filter;

    @BeforeEach
    void setUp() {
        preferences = new UserPreferences("user1", 10000, 25000, LocalDate.now(), 5, "Hotel", "Goa");
        filter = new TourPackageFilter(preferences);
    }

    @Test
    void filterByBudget_includesPackagesWithinRange() {
        TourPackage inRange = createPackage("p1", "Goa", 12000, 20000, 3, "Hotel");
        TourPackage tooExpensive = createPackage("p2", "Manali", 30000, 50000, 3, "Hotel");
        TourPackage tooCheap = createPackage("p3", "Jaipur", 1000, 5000, 3, "Hotel");

        List<TourPackage> result = filter.filterByBudget(Arrays.asList(inRange, tooExpensive, tooCheap));

        assertEquals(1, result.size());
        assertEquals("p1", result.get(0).getId());
    }

    @Test
    void filterByBudget_allowsToleranceAboveMax() {
        // 10% tolerance: max 25000 -> allows package max up to 27500
        TourPackage atTolerance = createPackage("p1", "Goa", 15000, 27000, 3, "Hotel");
        List<TourPackage> result = filter.filterByBudget(Arrays.asList(atTolerance));
        assertEquals(1, result.size());
        assertEquals("p1", result.get(0).getId());
    }

    @Test
    void filterByTripDuration_returnsOnlyPackagesWithDurationWithinPreference() {
        TourPackage shortTrip = createPackage("p1", "Goa", 10000, 20000, 2, "Hotel");
        TourPackage exactMatch = createPackage("p2", "Manali", 10000, 20000, 5, "Hotel");
        TourPackage tooLong = createPackage("p3", "Leh", 10000, 20000, 7, "Hotel");

        List<TourPackage> result = filter.filterByTripDuration(Arrays.asList(shortTrip, exactMatch, tooLong));

        assertEquals(2, result.size());
        assertTrue(result.stream().map(TourPackage::getId).toList().contains("p1"));
        assertTrue(result.stream().map(TourPackage::getId).toList().contains("p2"));
    }

    @Test
    void filterByDestination_returnsOnlyMatchingDestination() {
        TourPackage goa = createPackage("p1", "Goa", 10000, 20000, 3, "Hotel");
        TourPackage manali = createPackage("p2", "Manali", 10000, 20000, 3, "Hotel");

        List<TourPackage> result = filter.filterByDestination(Arrays.asList(goa, manali));

        assertEquals(1, result.size());
        assertEquals("Goa", result.get(0).getDestination());
    }

    @Test
    void filterByAccommodation_returnsOnlyMatchingAccommodationType() {
        TourPackage hotel = createPackage("p1", "Goa", 10000, 20000, 3, "Hotel");
        TourPackage hostel = createPackage("p2", "Manali", 10000, 20000, 3, "Hostel");

        List<TourPackage> result = filter.filterByAccommodation(Arrays.asList(hotel, hostel));

        assertEquals(1, result.size());
        assertEquals("Hotel", result.get(0).getAccommodationType());
    }

    private static TourPackage createPackage(String id, String destination, int minBudget, int maxBudget, int duration, String accommodationType) {
        TourPackage pkg = new TourPackage();
        pkg.setId(id);
        pkg.setDestination(destination);
        pkg.setBudgetRange(Arrays.asList(minBudget, maxBudget));
        pkg.setDuration(duration);
        TourPackage.Accommodation acc = new TourPackage.Accommodation();
        acc.setType(accommodationType);
        pkg.setAccommodation(acc);
        return pkg;
    }
}
