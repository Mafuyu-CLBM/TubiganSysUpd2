
package com.template;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class OrderMainController {

    @FXML
    private Button logoutButton;

    @FXML
    private ImageView profileImage;

    private int userId;

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @FXML
    private void openNewOrder(ActionEvent event) {
        navigateTo(event, "/com/template/neworder.fxml",
                "Tubigan - New Order", "neworder");
    }

    @FXML
    private void goHome(ActionEvent event) {
        // Already on Order Main.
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
    private void openOrderChoice(ActionEvent event) {
        navigateTo(event, "/com/template/orderchoice.fxml",
                "Tubigan - Order Choice", "orderchoice");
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
                case "neworder":
                    NewOrderController order = loader.getController();
                    order.setUserId(userId);
                    break;

                case "about":
                    AboutUsController about = loader.getController();
                    about.setUserId(userId);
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

                case "orderchoice":
                    OrderChoiceController choice = loader.getController();
                    choice.setUserId(userId);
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
                    "Unable to open page: " + path +
                            "\n\n" + e.getMessage());
        }
    }

    private void showMessage(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Tubigan System");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
