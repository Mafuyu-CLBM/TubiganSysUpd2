
package com.template;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerSetupAccountController {

    @FXML
    private TextField Setup_Fullname;

    @FXML
    private TextField Setup_CompleteAddress;

    @FXML
    private TextField Setup_ContactNumber;

    @FXML
    private Button Setup_button;

    @FXML
    private Button logoutButton;

    @FXML
    private ImageView profileImage;

    private int userId;

    public void setUserId(int userId) {
        this.userId = userId;
        loadCustomerInfo();
    }

    private void loadCustomerInfo() {

        if (userId <= 0) {
            showMessage(Alert.AlertType.WARNING,
                    "Customer ID was not received. Please log in again.");
            return;
        }

        String sql = "SELECT fullname, complete_address, contact_number " +
                "FROM customer_setup WHERE login_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    Setup_Fullname.setText(rs.getString("fullname"));
                    Setup_CompleteAddress.setText(
                            rs.getString("complete_address"));
                    Setup_ContactNumber.setText(
                            rs.getString("contact_number"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage(Alert.AlertType.ERROR,
                    "Unable to load customer information: " + e.getMessage());
        }
    }

    @FXML
    private void handleSave(ActionEvent event) {

        if (userId <= 0) {
            showMessage(Alert.AlertType.WARNING,
                    "Customer ID was not received. Please log in again.");
            return;
        }

        String fullname = Setup_Fullname.getText().trim();
        String address = Setup_CompleteAddress.getText().trim();
        String contact = Setup_ContactNumber.getText().trim();

        if (fullname.isEmpty() || address.isEmpty() || contact.isEmpty()) {
            showMessage(Alert.AlertType.WARNING,
                    "Please fill in all fields.");
            return;
        }

        String sql = "INSERT INTO customer_setup " +
                "(login_id, fullname, complete_address, contact_number) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "fullname = VALUES(fullname), " +
                "complete_address = VALUES(complete_address), " +
                "contact_number = VALUES(contact_number)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, fullname);
            stmt.setString(3, address);
            stmt.setString(4, contact);

            stmt.executeUpdate();

            showMessage(Alert.AlertType.INFORMATION,
                    "Customer information successfully saved!");

            openOrderMain(event);

        } catch (SQLException e) {
            e.printStackTrace();
            showMessage(Alert.AlertType.ERROR,
                    "Database error: " + e.getMessage());
        }
    }

    @FXML
    private void openOrderMain(ActionEvent event) {
        navigateTo(event, "/com/template/ordermain.fxml",
                "Tubigan - Order Main", "home");
    }

    @FXML
    private void goHome(ActionEvent event) {
        openOrderMain(event);
    }

    @FXML
    private void goAbout(ActionEvent event) {
        navigateTo(event, "/com/template/aboutus.fxml",
                "Tubigan - About Us", "about");
    }

    @FXML
    private void goContact(ActionEvent event) {
        navigateTo(event, "/com/template/contactUs.fxml",
                "Tubigan - Contact Us", "contact");
    }

    @FXML
    private void openCustomerDashboard(ActionEvent event) {
        navigateTo(event, "/com/template/customerdashboard.fxml",
                "Tubigan - Customer Dashboard", "dashboard");
    }

    @FXML
    private void toggleLogout(MouseEvent event) {
        if (logoutButton != null) {
            boolean visible = !logoutButton.isVisible();
            logoutButton.setVisible(visible);
            logoutButton.setManaged(visible);
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        navigateTo(event, "/com/template/customerLogin.fxml",
                "Tubigan - Customer Login", "logout");
    }

    private void navigateTo(ActionEvent event, String path,
                            String title, String page) {
        try {
            if (!"logout".equals(page) && userId <= 0) {
                showMessage(Alert.AlertType.WARNING,
                        "Customer ID not found. Please log in again.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path));

            Parent root = loader.load();

            switch (page) {
                case "home":
                    OrderMainController home = loader.getController();
                    home.setUserId(userId);
                    break;

                case "about":
                    AboutUsController about = loader.getController();
                    about.setUserId(userId);
                    break;

                case "contact":
                    ContactUsController contact = loader.getController();
                    contact.setUserId(userId);
                    break;

                case "dashboard":
                    CustomerDashboardController dashboard =
                            loader.getController();
                    dashboard.setUserId(userId);
                    break;
            }

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle(title);
            stage.setResizable(false);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showMessage(Alert.AlertType.ERROR,
                    "Unable to open page: " + e.getMessage());
        }
    }

    private void showMessage(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Tubigan - Customer Setup Account");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
