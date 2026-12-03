
package com.template;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class AboutUsController {

    @FXML
    private Button logoutButton;

    @FXML
    private ImageView profileImage;

    private int userId;

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @FXML
    private void goHome(ActionEvent event) {
        navigateTo(event, "/com/template/ordermain.fxml",
                "Tubigan - Order Main", "home");
    }

    @FXML
    private void goAbout(ActionEvent event) {
        // Already on About Us.
    }

    @FXML
    private void goContact(ActionEvent event) {
        navigateTo(event, "/com/template/contactUs.fxml",
                "Tubigan - Contact Us", "contact");
    }

    @FXML
    private void openCustomerAccount(ActionEvent event) {
        navigateTo(event, "/com/template/customerSetupAccount.fxml",
                "Tubigan - Customer Account", "account");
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
                showError("Customer ID not found. Please log in again.");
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

                case "contact":
                    ContactUsController contact = loader.getController();
                    contact.setUserId(userId);
                    break;

                case "account":
                    CustomerSetupAccountController account =
                            loader.getController();
                    account.setUserId(userId);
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
            showError("Unable to open page: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Tubigan System");
        alert.setHeaderText("Navigation Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
