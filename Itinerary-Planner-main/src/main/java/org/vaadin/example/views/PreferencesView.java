package org.vaadin.example.views;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.vaadin.example.layout.MainLayout;
import org.vaadin.example.model.AIPreferenceSuggestion;
import org.vaadin.example.model.UserPreferences;
import org.vaadin.example.service.AISuggestService;
import org.vaadin.example.service.AuthService;
import org.vaadin.example.service.UserPreferencesService;

import java.util.Optional;

@PermitAll
@Route(value = "preferences", layout = MainLayout.class)
@PageTitle("User Preferences")
public class PreferencesView extends VerticalLayout {

    private final UserPreferencesService preferencesService;
    private final AISuggestService aiSuggestService;

    private NumberField minBudgetField = new NumberField("Min Budget");
    private NumberField maxBudgetField = new NumberField("Max Budget");
    private DatePicker startDatePicker = new DatePicker("Start Date");
    private NumberField daysField = new NumberField("Number of Days");
    private TextField accommodationField = new TextField("Accommodation Type");
    private TextField destinationField = new TextField("Destination");

    private TextArea aiPromptField = new TextArea("Describe your ideal trip");
    private Button aiSuggestButton = new Button("Get AI suggestions");
    private Button saveButton = new Button("Save Preferences");

    public PreferencesView(UserPreferencesService preferencesService, AISuggestService aiSuggestService) {
        this.preferencesService = preferencesService;
        this.aiSuggestService = aiSuggestService;

        loadUserPreferences();

        aiPromptField.setPlaceholder("e.g. Beach trip for 5 days, budget around 15k, prefer hotel");
        aiPromptField.setWidthFull();
        aiPromptField.setMaxHeight("80px");
        aiSuggestButton.addClickListener(e -> applyAISuggestions());

        saveButton.addClickListener(e -> savePreferences());

        addClassName("centered-content");

        add(minBudgetField, maxBudgetField, startDatePicker, daysField, accommodationField, destinationField, saveButton);

        add(new Hr());
        add(new Span("Not sure? Let AI suggest preferences from a short description:"));
        add(aiPromptField, aiSuggestButton);
    }

    private void loadUserPreferences() {
        String userId = AuthService.getLoggedInUser();
        if (userId == null) {
            Notification.show("User is not logged in");
            return;
        }

        Optional<UserPreferences> preferences = preferencesService.getUserPreferences(userId);

        if (preferences.isPresent()) {
            UserPreferences prefs = preferences.get();
            minBudgetField.setValue((double) ((double) prefs.getMinBudget() !=0 ? prefs.getMinBudget() : 5000));
            maxBudgetField.setValue((double) ((double) prefs.getMaxBudget() !=0 ? prefs.getMaxBudget() : 20000));
            startDatePicker.setValue(prefs.getStartDate());
            daysField.setValue((double) ((double) prefs.getDays() !=0 ? prefs.getDays() : 5));
            accommodationField.setValue(prefs.getAccommodationType() != null ? prefs.getAccommodationType() : "");
            destinationField.setValue(prefs.getDestination() != null ? prefs.getDestination() : "");
        } else {
            Notification.show("No preferences found. Using defaults.");
        }
    }

    private void savePreferences() {
        String userId = AuthService.getLoggedInUser();
        if (userId == null) {
            Notification.show("User is not logged in");
            return;
        }

        UserPreferences updatedPreferences = new UserPreferences(
                userId,
                minBudgetField.getValue() != null ? minBudgetField.getValue().intValue() : 0,
                maxBudgetField.getValue() != null ? maxBudgetField.getValue().intValue() : 0,
                startDatePicker.getValue(),
                daysField.getValue() != null ? daysField.getValue().intValue() : 0,
                accommodationField.getValue(),
                destinationField.getValue()
        );

        preferencesService.savePreferences(updatedPreferences);
        Notification.show("Preferences saved successfully!");
    }

    private void applyAISuggestions() {
        if (!aiSuggestService.isConfigured()) {
            Notification.show("AI suggest is disabled. Set OPENAI_API_KEY environment variable to enable.", 5000, Notification.Position.MIDDLE);
            return;
        }

        String description = aiPromptField.getValue();
        if (description == null || description.isBlank()) {
            Notification.show("Describe your ideal trip in the text area above.");
            return;
        }

        aiSuggestButton.setEnabled(false);
        Optional<AIPreferenceSuggestion> suggestion = aiSuggestService.suggestPreferences(description.trim());
        aiSuggestButton.setEnabled(true);

        if (suggestion.isEmpty()) {
            Notification.show("Could not get AI suggestions. Check your API key and try again.", 5000, Notification.Position.MIDDLE);
            return;
        }

        AIPreferenceSuggestion s = suggestion.get();
        if (s.getMinBudget() != null) {
            minBudgetField.setValue(s.getMinBudget().doubleValue());
        }
        if (s.getMaxBudget() != null) {
            maxBudgetField.setValue(s.getMaxBudget().doubleValue());
        }
        if (s.getDays() != null) {
            daysField.setValue(s.getDays().doubleValue());
        }
        if (s.getAccommodationType() != null) {
            accommodationField.setValue(s.getAccommodationType());
        }
        if (s.getDestination() != null) {
            destinationField.setValue(s.getDestination());
        }

        Notification.show("AI suggestions applied. Review and save if you like them.");
    }
}