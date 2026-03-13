package org.vaadin.example.service;

import org.vaadin.example.model.TourPackage;
import org.vaadin.example.model.UserPreferences;

import java.util.List;
import java.util.stream.Collectors;

public class TourPackageFilter {

    private UserPreferences userPreferences;

    public TourPackageFilter(UserPreferences userPreferences) {
        this.userPreferences = userPreferences;
    }

    // Function to filter packages based on the user's budget
    public List<TourPackage> filterByBudget(List<TourPackage> tourPackages) {
        double budgetTolerance = 0.10;  // Allow 10% above max budget
        double minAllowedBudget = userPreferences.getMinBudget() * (1 - budgetTolerance);
        double maxAllowedBudget = userPreferences.getMaxBudget() * (1 + budgetTolerance);

        return tourPackages.stream()
                .filter(pkg -> pkg.getBudgetRange().get(0) >= minAllowedBudget
                        && pkg.getBudgetRange().get(1) <= maxAllowedBudget)
                .collect(Collectors.toList());

    }

    // Filter by Trip Duration
    public List<TourPackage> filterByTripDuration(List<TourPackage> tourPackages) {
        Integer days =  userPreferences.getDays();
        return tourPackages.stream()
                .filter(pkg -> pkg.getDuration() <= userPreferences.getDays())
                .collect(Collectors.toList());
    }

    // Add other filters (e.g., destination, accommodation) as needed
    public List<TourPackage> filterByDestination(List<TourPackage> tourPackages) {
        return tourPackages.stream()
                .filter(pkg -> pkg.getDestination().equals(userPreferences.getDestination()))
                .collect(Collectors.toList());
    }

    public List<TourPackage> filterByAccommodation(List<TourPackage> tourPackages) {
        return tourPackages.stream()
                .filter(pkg -> pkg.getAccommodationType().equals(userPreferences.getAccommodationType()))
                .collect(Collectors.toList());
    }
}
