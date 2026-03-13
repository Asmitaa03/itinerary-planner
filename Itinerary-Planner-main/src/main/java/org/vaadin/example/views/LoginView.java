package org.vaadin.example.views;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.UIScope;
import org.springframework.http.ResponseEntity;
import org.vaadin.example.service.AuthService;
import org.vaadin.example.service.UserService;

@Route("login")
@PageTitle("Login | Itinerary Planner")
@UIScope
public class LoginView extends VerticalLayout {

    private final UserService userService;

    public LoginView(UserService userService) {

        this.userService = userService;

        setAlignItems(Alignment.CENTER);
        addClassName("centered-content");

        Div card = new Div();
        card.addClassName("auth-card");

        H1 title = new H1("Welcome back");
        title.addClassName("auth-title");
        Span subtitle = new Span("Sign in to plan your next trip.");
        subtitle.addClassName("auth-subtitle");
        subtitle.getStyle().set("display", "block");

        TextField usernameField = new TextField("Username");
        PasswordField passwordField = new PasswordField("Password");
        Button loginButton = new Button("Sign in");
        loginButton.addClassName("primary");

        // Login Button Functionality
        loginButton.addClickListener(e -> {
            String username = usernameField.getValue().trim();
            String password = passwordField.getValue().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Notification.show("Username and password cannot be empty", 3000, Notification.Position.TOP_CENTER);
                return; // Stop further execution
            }

            ResponseEntity<String> response = userService.authenticateUser(username, password);
            if (response.getStatusCode().is2xxSuccessful()) {
                AuthService.login(username); // Store session
                Notification.show(response.getBody(), 3000, Notification.Position.TOP_CENTER);
                UI.getCurrent().navigate("dashboard"); // Redirects user to Dashboard
            } else {
                Notification.show(response.getBody(), 3000, Notification.Position.TOP_CENTER);
            }
        });

        loginButton.addClickShortcut(Key.ENTER); // Pressing Enter will trigger the button click

        Div divider = new Div();
        divider.addClassName("login-divider");
        Span text = new Span("Don't have an account? ");
        Anchor registerLink = new Anchor("register", "Create account");
        divider.add(text, registerLink);

        VerticalLayout formLayout = new VerticalLayout(usernameField, passwordField, loginButton, divider);
        formLayout.addClassName("login-form");
        formLayout.setAlignItems(Alignment.CENTER);
        formLayout.setSpacing(true);

        card.add(title, subtitle, formLayout);
        add(card);
    }
}
