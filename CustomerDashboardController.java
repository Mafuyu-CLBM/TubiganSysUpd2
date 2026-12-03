
package com.template;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDashboardController {

    @FXML
    private TableView<OrderData> dashboardtable;

    @FXML
    private TableColumn<OrderData, String> orderNumberColumn;

    @FXML
    private TableColumn<OrderData, String> customerColumn;

    @FXML
    private TableColumn<OrderData, String> orderTypeColumn;

    @FXML
    private TableColumn<OrderData, String> orderStatusColumn;

    @FXML
    private TableColumn<OrderData, String> quantityColumn;

    @FXML
    private TableColumn<OrderData, String> feeColumn;

    @FXML
    private TableColumn<OrderData, String> refillColumn;

    @FXML
    private Button logoutButton;

    @FXML
    private ImageView profileImage;

    private int userId;

    private final ObservableList<OrderData> orderList =
            FXCollections.observableArrayList();

    private final ObservableList<String> statusOptions =
            FXCollections.observableArrayList("Cancelled");


    // RECEIVE LOGGED-IN CUSTOMER ID
    public void setUserId(int userId) {
        this.userId = userId;
        loadOrders();
    }


    // NAVIGATION METHODS

    @FXML
    private void openNewOrder(ActionEvent event) {
        navigateTo(event,
                "/com/template/neworder.fxml",
                "Tubigan - New Order",
                "neworder");
    }

    @FXML
    private void goHome(ActionEvent event) {
        navigateTo(event,
                "/com/template/ordermain.fxml",
                "Tubigan - Home",
                "home");
    }

    @FXML
    private void goAbout(ActionEvent event) {
        navigateTo(event,
                "/com/template/aboutus.fxml",
                "Tubigan - About Us",
                "about");
    }

    @FXML
    private void goContact(ActionEvent event) {
        navigateTo(event,
                "/com/template/contactUs.fxml",
                "Tubigan - Contact Us",
                "contact");
    }

    @FXML
    private void openCustomerAccount(ActionEvent event) {
        navigateTo(event,
                "/com/template/customerSetupAccount.fxml",
                "Tubigan - Customer Account",
                "account");
    }

    @FXML
    private void openCustomerDashboard(ActionEvent event) {
        // Already on the Customer Dashboard.
        loadOrders();
    }


    // LOGOUT BUTTON VISIBILITY

    @FXML
    private void toggleLogout(MouseEvent event) {

        if (logoutButton != null) {

            boolean visible = !logoutButton.isVisible();

            logoutButton.setVisible(visible);
            logoutButton.setManaged(visible);
        }
    }


    // LOGOUT

    @FXML
    private void handleLogout(ActionEvent event) {

        navigateTo(event,
                "/com/template/main.fxml",
                "Tubigan - Customer Login",
                "logout");
    }


    // PAGE NAVIGATION

    private void navigateTo(ActionEvent event,
                            String path,
                            String title,
                            String page) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path)
            );

            Parent root = loader.load();

            // Pass the logged-in customer's ID.
            switch (page) {

                case "home":
                    OrderMainController home =
                            loader.getController();
                    home.setUserId(userId);
                    break;

                case "neworder":
                    NewOrderController order =
                            loader.getController();
                    order.setUserId(userId);
                    break;

                case "about":
                    AboutUsController about =
                            loader.getController();
                    about.setUserId(userId);
                    break;

                case "contact":
                    ContactUsController contact =
                            loader.getController();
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

                case "logout":
                    // No need to pass the customer ID after logout.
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

            showMessage(
                    Alert.AlertType.ERROR,
                    "Unable to open page: " + e.getMessage()
            );
        }
    }


    // INITIALIZE TABLE

    @FXML
    public void initialize() {

        orderNumberColumn.setCellValueFactory(
                cell -> cell.getValue().orderNumberProperty());

        customerColumn.setCellValueFactory(
                cell -> cell.getValue().customerProperty());

        orderTypeColumn.setCellValueFactory(
                cell -> cell.getValue().orderTypeProperty());

        orderStatusColumn.setCellValueFactory(
                cell -> cell.getValue().orderStatusProperty());

        quantityColumn.setCellValueFactory(
                cell -> cell.getValue().quantityProperty());

        feeColumn.setCellValueFactory(
                cell -> cell.getValue().feeProperty());

        refillColumn.setCellValueFactory(
                cell -> cell.getValue().refillProperty());

        dashboardtable.setEditable(true);
        orderStatusColumn.setEditable(true);

        orderStatusColumn.setCellFactory(
                ComboBoxTableCell.forTableColumn(statusOptions)
        );

        // Only Pending and Processing orders can be cancelled.
        orderStatusColumn.setOnEditStart(event -> {

            OrderData selectedOrder = event.getRowValue();

            if (!canCancel(selectedOrder.getOrderStatus())) {

                event.consume();

                showMessage(
                        Alert.AlertType.WARNING,
                        "This order can no longer be cancelled."
                );
            }
        });

        orderStatusColumn.setOnEditCommit(event -> {

            OrderData selectedOrder = event.getRowValue();
            String newStatus = event.getNewValue();

            if (!"Cancelled".equalsIgnoreCase(newStatus)) {
                loadOrders();
                return;
            }

            if (!canCancel(selectedOrder.getOrderStatus())) {

                showMessage(
                        Alert.AlertType.WARNING,
                        "You cannot cancel this order because it is already being processed or completed."
                );

                loadOrders();
                return;
            }

            updateOrderStatus(selectedOrder);
        });

        dashboardtable.setItems(orderList);
    }


    // CHECK IF ORDER CAN BE CANCELLED

    private boolean canCancel(String status) {

        if (status == null) {
            return false;
        }

        return status.equalsIgnoreCase("Pending")
                || status.equalsIgnoreCase("Processing");
    }


    // LOAD ONLY THE LOGGED-IN CUSTOMER'S ORDERS

    private void loadOrders() {

        if (userId <= 0) {
            return;
        }

        orderList.clear();

        String sql =
                "SELECT n.order_id, " +
                        "COALESCE(c.fullname, l.username, 'Customer') AS customer_name, " +
                        "n.order_type, " +
                        "n.order_status, " +
                        "n.quantity, " +
                        "n.total_price " +
                        "FROM neworder n " +
                        "LEFT JOIN customer_setup c ON n.login_id = c.login_id " +
                        "LEFT JOIN login l ON n.login_id = l.id " +
                        "WHERE n.login_id = ? " +
                        "ORDER BY n.order_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    int orderId = rs.getInt("order_id");
                    String customerName =
                            rs.getString("customer_name");
                    String orderType =
                            rs.getString("order_type");
                    String orderStatus =
                            rs.getString("order_status");
                    int quantity = rs.getInt("quantity");
                    double totalPrice =
                            rs.getDouble("total_price");

                    double deliveryFee = 0;

                    if (orderType != null &&
                            orderType.toLowerCase().contains("delivery")) {
                        deliveryFee = 25;
                    }

                    double basePrice = totalPrice - deliveryFee;

                    String refill = "No";

                    if (quantity > 0) {

                        double pricePerGallon = basePrice / quantity;

                        if (Math.abs(pricePerGallon - 50) < 0.01) {
                            refill = "Yes";
                        }
                    }

                    OrderData order = new OrderData(
                            String.valueOf(orderId),
                            customerName,
                            orderType,
                            orderStatus,
                            String.valueOf(quantity),
                            String.format("₱%.2f", totalPrice),
                            refill
                    );

                    orderList.add(order);
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showMessage(
                    Alert.AlertType.ERROR,
                    "Unable to load your orders: " + e.getMessage()
            );
        }
    }


    // UPDATE ORDER STATUS IN DATABASE

    private void updateOrderStatus(OrderData selectedOrder) {

        String sql =
                "UPDATE neworder " +
                        "SET order_status = ? " +
                        "WHERE order_id = ? " +
                        "AND login_id = ? " +
                        "AND LOWER(order_status) IN ('pending', 'processing')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, "Cancelled");

            pst.setInt(
                    2,
                    Integer.parseInt(selectedOrder.getOrderNumber())
            );

            pst.setInt(3, userId);

            int rowsUpdated = pst.executeUpdate();

            if (rowsUpdated > 0) {

                selectedOrder.setOrderStatus("Cancelled");

                showMessage(
                        Alert.AlertType.INFORMATION,
                        "Your order has been cancelled successfully."
                );

            } else {

                showMessage(
                        Alert.AlertType.WARNING,
                        "This order can no longer be cancelled."
                );
            }

            loadOrders();

        } catch (SQLException e) {

            e.printStackTrace();

            showMessage(
                    Alert.AlertType.ERROR,
                    "Unable to cancel order: " + e.getMessage()
            );
        }
    }


    // REFRESH ORDERS

    @FXML
    private void refreshOrders() {
        loadOrders();
    }


    // ALERT MESSAGES

    private void showMessage(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Tubigan");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    // ORDER DATA CLASS

    public static class OrderData {

        private final StringProperty orderNumber =
                new SimpleStringProperty();

        private final StringProperty customer =
                new SimpleStringProperty();

        private final StringProperty orderType =
                new SimpleStringProperty();

        private final StringProperty orderStatus =
                new SimpleStringProperty();

        private final StringProperty quantity =
                new SimpleStringProperty();

        private final StringProperty fee =
                new SimpleStringProperty();

        private final StringProperty refill =
                new SimpleStringProperty();


        public OrderData(
                String orderNumber,
                String customer,
                String orderType,
                String orderStatus,
                String quantity,
                String fee,
                String refill) {

            this.orderNumber.set(orderNumber);
            this.customer.set(customer);
            this.orderType.set(orderType);
            this.orderStatus.set(orderStatus);
            this.quantity.set(quantity);
            this.fee.set(fee);
            this.refill.set(refill);
        }


        public String getOrderNumber() {
            return orderNumber.get();
        }

        public void setOrderNumber(String value) {
            orderNumber.set(value);
        }

        public StringProperty orderNumberProperty() {
            return orderNumber;
        }


        public String getCustomer() {
            return customer.get();
        }

        public void setCustomer(String value) {
            customer.set(value);
        }

        public StringProperty customerProperty() {
            return customer;
        }


        public String getOrderType() {
            return orderType.get();
        }

        public void setOrderType(String value) {
            orderType.set(value);
        }

        public StringProperty orderTypeProperty() {
            return orderType;
        }


        public String getOrderStatus() {
            return orderStatus.get();
        }

        public void setOrderStatus(String value) {
            orderStatus.set(value);
        }

        public StringProperty orderStatusProperty() {
            return orderStatus;
        }


        public String getQuantity() {
            return quantity.get();
        }

        public void setQuantity(String value) {
            quantity.set(value);
        }

        public StringProperty quantityProperty() {
            return quantity;
        }


        public String getFee() {
            return fee.get();
        }

        public void setFee(String value) {
            fee.set(value);
        }

        public StringProperty feeProperty() {
            return fee;
        }


        public String getRefill() {
            return refill.get();
        }

        public void setRefill(String value) {
            refill.set(value);
        }

        public StringProperty refillProperty() {
            return refill;
        }
    }
}
