package com.hotel;

import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Main.java
 * JavaFX entry point. Builds the tab-based UI.
 * Week 9: JavaFX Basics, Controls, Event Handling, Layouts
 */
public class Main extends Application {

    private final HotelService svc = new HotelService();
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // Observable lists for TableViews
    private final ObservableList<RoomRow>    roomRows    = FXCollections.observableArrayList();
    private final ObservableList<BookingRow> bookingRows = FXCollections.observableArrayList();
    private final ObservableList<OrderRow>   orderRows   = FXCollections.observableArrayList();

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) {
        stage.setTitle("🏨  Hotel Management System");

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-font-size: 13px;");

        tabs.getTabs().addAll(
            buildRoomsTab(),
            buildBookingTab(),
            buildCheckoutTab(),
            buildFoodTab(),
            buildReportsTab()
        );

        // Refresh table data when switching to tabs
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, old, nw) -> {
            refreshRooms();
            refreshBookings();
            refreshOrders();
        });

        Scene scene = new Scene(tabs, 900, 620);
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(560);
        stage.show();

        refreshAll();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // TAB 1 — ROOM MANAGEMENT
    // ══════════════════════════════════════════════════════════════════════════
    private Tab buildRoomsTab() {
        Tab tab = new Tab("🛏️ Rooms");

        // ── Add room form ────────────────────────────────────────────────────
        TextField txtRoomNum = new TextField(); txtRoomNum.setPromptText("e.g. 103");
        ComboBox<RoomType> cmbType = new ComboBox<>();
        cmbType.getItems().addAll(RoomType.values());
        cmbType.setValue(RoomType.SINGLE);
        cmbType.setMaxWidth(Double.MAX_VALUE);

        Button btnAdd = primaryButton("Add Room", "#2e7d32");
        btnAdd.setOnAction(e -> {
            try {
                int num = Integer.parseInt(txtRoomNum.getText().trim());
                String r = svc.addRoom(num, cmbType.getValue());
                showAlert(r.startsWith("SUCCESS") ? Alert.AlertType.INFORMATION
                         : Alert.AlertType.ERROR, "Add Room", r);
                if (r.startsWith("SUCCESS")) { txtRoomNum.clear(); refreshRooms(); }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid Input", "Room number must be an integer.");
            }
        });

        // ── Update status form ───────────────────────────────────────────────
        TextField txtStatusRoom = new TextField(); txtStatusRoom.setPromptText("Room #");
        ComboBox<RoomStatus> cmbStatus = new ComboBox<>();
        cmbStatus.getItems().addAll(RoomStatus.AVAILABLE, RoomStatus.UNDER_MAINTENANCE, RoomStatus.HOUSEKEEPING);
        cmbStatus.setValue(RoomStatus.AVAILABLE);
        cmbStatus.setMaxWidth(Double.MAX_VALUE);

        TextField txtNote = new TextField(); txtNote.setPromptText("Housekeeping note (optional)");

        Button btnUpdate = primaryButton("Update Status", "#1565c0");
        btnUpdate.setOnAction(e -> {
            try {
                int num = Integer.parseInt(txtStatusRoom.getText().trim());
                String r = svc.updateRoomStatus(num, cmbStatus.getValue(), txtNote.getText());
                showAlert(r.startsWith("SUCCESS") ? Alert.AlertType.INFORMATION
                         : Alert.AlertType.ERROR, "Update Status", r);
                if (r.startsWith("SUCCESS")) { txtStatusRoom.clear(); txtNote.clear(); refreshRooms(); }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid Input", "Room number must be an integer.");
            }
        });

        // ── Housekeeping log viewer ──────────────────────────────────────────
        TextField txtLogRoom = new TextField(); txtLogRoom.setPromptText("Room #");
        TextArea txaLog = new TextArea();
        txaLog.setEditable(false); txaLog.setPrefHeight(100);
        txaLog.setFont(Font.font("Monospaced", 12));

        Button btnViewLog = primaryButton("View Log", "#5d4037");
        btnViewLog.setOnAction(e -> {
            try {
                int num = Integer.parseInt(txtLogRoom.getText().trim());
                Room room = svc.findRoom(num);
                if (room == null) { txaLog.setText("Room not found."); return; }
                StringBuilder sb = new StringBuilder("Housekeeping Log — Room #" + num + "\n");
                if (room.getHousekeepingLog().isEmpty()) sb.append("  (No entries)");
                else room.getHousekeepingLog().forEach(l -> sb.append("  ").append(l).append("\n"));
                txaLog.setText(sb.toString());
            } catch (NumberFormatException ex) {
                txaLog.setText("Enter a valid room number.");
            }
        });

        // ── Room table ───────────────────────────────────────────────────────
        TableView<RoomRow> table = buildRoomTable();

        // ── Layout ───────────────────────────────────────────────────────────
        GridPane addForm = formGrid();
        addForm.add(heading("Add New Room"), 0, 0, 2, 1);
        addForm.add(lbl("Room Number:"), 0, 1); addForm.add(txtRoomNum, 1, 1);
        addForm.add(lbl("Room Type:"),   0, 2); addForm.add(cmbType,    1, 2);
        addForm.add(btnAdd, 0, 3, 2, 1);

        GridPane statusForm = formGrid();
        statusForm.add(heading("Update Room Status"), 0, 0, 2, 1);
        statusForm.add(lbl("Room #:"),     0, 1); statusForm.add(txtStatusRoom, 1, 1);
        statusForm.add(lbl("New Status:"), 0, 2); statusForm.add(cmbStatus,     1, 2);
        statusForm.add(lbl("Note:"),       0, 3); statusForm.add(txtNote,       1, 3);
        statusForm.add(btnUpdate, 0, 4, 2, 1);

        GridPane logForm = formGrid();
        logForm.add(heading("Housekeeping Log"), 0, 0, 2, 1);
        logForm.add(lbl("Room #:"), 0, 1); logForm.add(txtLogRoom, 1, 1);
        logForm.add(btnViewLog, 0, 2, 2, 1);
        logForm.add(txaLog, 0, 3, 2, 1);

        HBox forms = new HBox(16, addForm, statusForm, logForm);
        forms.setPadding(new Insets(12));

        VBox root = new VBox(10, forms, heading("  All Rooms"), table);
        root.setPadding(new Insets(8));
        VBox.setVgrow(table, Priority.ALWAYS);

        tab.setContent(root);
        return tab;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // TAB 2 — BOOKING / RESERVATION
    // ══════════════════════════════════════════════════════════════════════════
    private Tab buildBookingTab() {
        Tab tab = new Tab("📋 Bookings");

        // Availability checker
        ComboBox<RoomType> cmbAvailType = new ComboBox<>();
        cmbAvailType.getItems().add(null);
        cmbAvailType.getItems().addAll(RoomType.values());
        cmbAvailType.setPromptText("Any Type");
        cmbAvailType.setMaxWidth(Double.MAX_VALUE);

        TextArea txaAvail = new TextArea();
        txaAvail.setEditable(false); txaAvail.setPrefHeight(90);
        txaAvail.setFont(Font.font("Monospaced", 12));

        Button btnCheck = primaryButton("Check Availability", "#37474f");
        btnCheck.setOnAction(e -> {
            RoomType t = cmbAvailType.getValue();
            ArrayList<Room> list = (t == null) ? svc.getAvailableRooms()
                                               : svc.getAvailableRoomsByType(t);
            if (list.isEmpty()) { txaAvail.setText("No rooms available."); return; }
            StringBuilder sb = new StringBuilder();
            list.forEach(r -> sb.append("  Room #").append(r.getRoomNumber())
                .append(" [").append(r.getRoomType()).append("] ₹")
                .append(String.format("%.0f", r.getRoomType().getBasePrice())).append("/night\n"));
            txaAvail.setText(sb.toString());
        });

        // Booking form
        TextField txtRoom     = new TextField(); txtRoom.setPromptText("Room #");
        TextField txtGuest    = new TextField(); txtGuest.setPromptText("Full Name");
        TextField txtPhone    = new TextField(); txtPhone.setPromptText("Phone");
        DatePicker dpIn       = new DatePicker(LocalDate.now());
        DatePicker dpOut      = new DatePicker(LocalDate.now().plusDays(1));
        dpIn.setMaxWidth(Double.MAX_VALUE); dpOut.setMaxWidth(Double.MAX_VALUE);
        // Prevent selecting past dates
        dpIn.setDayCellFactory(picker -> new DateCell() {
            @Override public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });
        dpOut.setDayCellFactory(picker -> new DateCell() {
            @Override public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now().plusDays(1)));
            }
        });
        ComboBox<String> cmbBType = new ComboBox<>();
        cmbBType.getItems().addAll("WALK-IN", "ONLINE");
        cmbBType.setValue("WALK-IN"); cmbBType.setMaxWidth(Double.MAX_VALUE);
        CheckBox chkAdvance = new CheckBox("Advance Booking (future check-in)");

        Button btnBook = primaryButton("Confirm Booking", "#1565c0");
        btnBook.setOnAction(e -> {
            String r = svc.bookRoom(
                parseIntSafe(txtRoom.getText()), txtGuest.getText(), txtPhone.getText(),
                dpIn.getValue().format(DATE_FMT), dpOut.getValue().format(DATE_FMT),
                cmbBType.getValue(), chkAdvance.isSelected()
            );
            showAlert(r.startsWith("SUCCESS") ? Alert.AlertType.INFORMATION
                     : Alert.AlertType.ERROR, "Booking", r);
            if (r.startsWith("SUCCESS")) {
                txtRoom.clear(); txtGuest.clear(); txtPhone.clear();
                refreshRooms(); refreshBookings();
            }
        });

        // Cancel booking
        TextField txtCancelId = new TextField(); txtCancelId.setPromptText("Booking ID");
        Button btnCancel = primaryButton("Cancel Booking", "#b71c1c");
        btnCancel.setOnAction(e -> {
            String r = svc.cancelBooking(parseIntSafe(txtCancelId.getText()));
            showAlert(r.startsWith("SUCCESS") ? Alert.AlertType.INFORMATION
                     : Alert.AlertType.ERROR, "Cancellation", r);
            if (r.startsWith("SUCCESS")) { txtCancelId.clear(); refreshRooms(); refreshBookings(); }
        });

        // Bookings table
        TableView<BookingRow> table = buildBookingTable();

        // Layout
        GridPane availForm = formGrid();
        availForm.add(heading("Check Availability"), 0, 0, 2, 1);
        availForm.add(lbl("Room Type:"), 0, 1); availForm.add(cmbAvailType, 1, 1);
        availForm.add(btnCheck, 0, 2, 2, 1);
        availForm.add(txaAvail, 0, 3, 2, 1);

        GridPane bookForm = formGrid();
        bookForm.add(heading("New Booking"), 0, 0, 2, 1);
        bookForm.add(lbl("Room #:"),      0, 1); bookForm.add(txtRoom,    1, 1);
        bookForm.add(lbl("Guest Name:"),  0, 2); bookForm.add(txtGuest,   1, 2);
        bookForm.add(lbl("Phone:"),       0, 3); bookForm.add(txtPhone,   1, 3);
        bookForm.add(lbl("Check-In:"),    0, 4); bookForm.add(dpIn,       1, 4);
        bookForm.add(lbl("Check-Out:"),   0, 5); bookForm.add(dpOut,      1, 5);
        bookForm.add(lbl("Type:"),        0, 6); bookForm.add(cmbBType,   1, 6);
        bookForm.add(chkAdvance,          0, 7, 2, 1);
        bookForm.add(btnBook,             0, 8, 2, 1);

        GridPane cancelForm = formGrid();
        cancelForm.add(heading("Cancel Booking"), 0, 0, 2, 1);
        cancelForm.add(lbl("Booking ID:"), 0, 1); cancelForm.add(txtCancelId, 1, 1);
        cancelForm.add(btnCancel, 0, 2, 2, 1);

        HBox forms = new HBox(16, availForm, bookForm, cancelForm);
        forms.setPadding(new Insets(12));

        VBox root = new VBox(10, forms, heading("  All Bookings"), table);
        root.setPadding(new Insets(8));
        VBox.setVgrow(table, Priority.ALWAYS);

        tab.setContent(root);
        return tab;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // TAB 3 — CHECKOUT & BILLING
    // ══════════════════════════════════════════════════════════════════════════
    private Tab buildCheckoutTab() {
        Tab tab = new Tab("💳 Checkout & Billing");

        // Add extra charge
        TextField txtChargeRoom = new TextField(); txtChargeRoom.setPromptText("Room #");
        ComboBox<String> cmbChargeType = new ComboBox<>();
        cmbChargeType.getItems().addAll("LAUNDRY", "ROOM SERVICE");
        cmbChargeType.setValue("LAUNDRY"); cmbChargeType.setMaxWidth(Double.MAX_VALUE);
        TextField txtChargeDesc   = new TextField(); txtChargeDesc.setPromptText("Description");
        TextField txtChargeAmount = new TextField(); txtChargeAmount.setPromptText("Amount ₹");

        Button btnAddCharge = primaryButton("Add Charge", "#5d4037");
        btnAddCharge.setOnAction(e -> {
            try {
                int    room   = parseIntSafe(txtChargeRoom.getText());
                double amount = Double.parseDouble(txtChargeAmount.getText().trim());
                String r = svc.addExtraCharge(room, cmbChargeType.getValue(),
                                              txtChargeDesc.getText(), amount);
                showAlert(r.startsWith("SUCCESS") ? Alert.AlertType.INFORMATION
                         : Alert.AlertType.ERROR, "Extra Charge", r);
                if (r.startsWith("SUCCESS")) {
                    txtChargeRoom.clear(); txtChargeDesc.clear(); txtChargeAmount.clear();
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid", "Enter valid room # and amount.");
            }
        });

        // Remove extra charge
        TextField txtRemoveChargeRoom  = new TextField(); txtRemoveChargeRoom.setPromptText("Room #");
        TextArea  txaChargeList        = new TextArea();
        txaChargeList.setEditable(false); txaChargeList.setPrefHeight(100);
        txaChargeList.setFont(Font.font("Monospaced", 12));
        TextField txtRemoveChargeIndex = new TextField(); txtRemoveChargeIndex.setPromptText("Charge # to remove");

        Button btnListCharges = primaryButton("List Charges", "#37474f");
        btnListCharges.setOnAction(e -> {
            Room room = svc.findRoom(parseIntSafe(txtRemoveChargeRoom.getText()));
            if (room == null) { txaChargeList.setText("Room not found."); return; }
            if (room.getExtraCharges().isEmpty()) { txaChargeList.setText("No charges added."); return; }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < room.getExtraCharges().size(); i++) {
                sb.append(i + 1).append(". ").append(room.getExtraCharges().get(i).getPriceBreakdown()).append("\n");
            }
            txaChargeList.setText(sb.toString());
        });

        Button btnRemoveCharge = primaryButton("Remove Charge", "#b71c1c");
        btnRemoveCharge.setOnAction(e -> {
            try {
                int roomNum = parseIntSafe(txtRemoveChargeRoom.getText());
                int index   = Integer.parseInt(txtRemoveChargeIndex.getText().trim()) - 1;
                String r    = svc.removeExtraCharge(roomNum, index);
                showAlert(r.startsWith("SUCCESS") ? Alert.AlertType.INFORMATION
                         : Alert.AlertType.ERROR, "Remove Charge", r);
                if (r.startsWith("SUCCESS")) {
                    txtRemoveChargeIndex.clear();
                    btnListCharges.fire(); // refresh list
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid", "Enter a valid charge number.");
            }
        });

        // Checkout
        TextField txtCheckRoom = new TextField(); txtCheckRoom.setPromptText("Room #");
        Label lblCheckInInfo = new Label("Enter room # to see check-in date");
        lblCheckInInfo.setStyle("-fx-font-size:12px; -fx-text-fill:#555;");
        ComboBox<PaymentMethod> cmbPay = new ComboBox<>();
        cmbPay.getItems().addAll(PaymentMethod.values());
        cmbPay.setValue(PaymentMethod.CASH); cmbPay.setMaxWidth(Double.MAX_VALUE);

        // Auto-show check-in date when room number is typed
        txtCheckRoom.textProperty().addListener((obs, old, nw) -> {
            try {
                int num = Integer.parseInt(nw.trim());
                Room r = svc.findRoom(num);
                if (r != null && r.getStatus() == RoomStatus.OCCUPIED) {
                    String ci = r.getCheckInDate() != null ? r.getCheckInDate() : "unknown";
                    long nights = 0;
                    try {
                        java.time.LocalDate ciDate = java.time.LocalDate.parse(ci, DATE_FMT);
                        nights = java.time.temporal.ChronoUnit.DAYS.between(ciDate, java.time.LocalDate.now());
                        if (nights <= 0) nights = 1;
                    } catch (Exception ignored) {}
                    lblCheckInInfo.setStyle("-fx-font-size:12px; -fx-text-fill:#2e7d32; -fx-font-weight:bold;");
                    lblCheckInInfo.setText("Guest: " + r.getCurrentGuestName()
                        + "  |  Check-in: " + ci + "  |  Nights: " + nights);
                } else if (r != null) {
                    lblCheckInInfo.setStyle("-fx-font-size:12px; -fx-text-fill:#b71c1c;");
                    lblCheckInInfo.setText("Room #" + num + " is not occupied.");
                } else {
                    lblCheckInInfo.setStyle("-fx-font-size:12px; -fx-text-fill:#555;");
                    lblCheckInInfo.setText("Room not found.");
                }
            } catch (NumberFormatException ignored) {
                lblCheckInInfo.setStyle("-fx-font-size:12px; -fx-text-fill:#555;");
                lblCheckInInfo.setText("Enter room # to see check-in date");
            }
        });

        TextArea txaBill = new TextArea();
        txaBill.setEditable(false); txaBill.setPrefHeight(240);
        txaBill.setFont(Font.font("Monospaced", 13));
        txaBill.setStyle("-fx-control-inner-background:#f9f9f9;");

        Button btnCheckout = primaryButton("Checkout & Generate Bill", "#b71c1c");
        btnCheckout.setOnAction(e -> {
            String r = svc.checkout(parseIntSafe(txtCheckRoom.getText()), cmbPay.getValue());
            if (r.startsWith("══")) {
                txaBill.setText(r);
                txtCheckRoom.clear();
                lblCheckInInfo.setText("Enter room # to see check-in date");
                lblCheckInInfo.setStyle("-fx-font-size:12px; -fx-text-fill:#555;");
                refreshRooms(); refreshBookings();
            } else {
                txaBill.setText("");
                showAlert(Alert.AlertType.ERROR, "Checkout Failed", r);
            }
        });

        // View room charges
        TextField txtViewRoom = new TextField(); txtViewRoom.setPromptText("Room #");
        TextArea txaCharges   = new TextArea();
        txaCharges.setEditable(false); txaCharges.setPrefHeight(120);
        txaCharges.setFont(Font.font("Monospaced", 12));

        Button btnViewCharges = primaryButton("View Charges", "#37474f");
        btnViewCharges.setOnAction(e -> {
            Room room = svc.findRoom(parseIntSafe(txtViewRoom.getText()));
            if (room == null) { txaCharges.setText("Room not found."); return; }
            StringBuilder sb = new StringBuilder("Extra Charges — Room #" + room.getRoomNumber() + "\n");
            if (room.getExtraCharges().isEmpty()) sb.append("  (None)\n");
            else room.getExtraCharges().forEach(c ->
                sb.append("  ").append(c.getPriceBreakdown()).append("\n"));
            sb.append("Food Charges: ₹").append(String.format("%.2f", room.getTotalFoodCharges())).append("\n");
            sb.append("Total Extra:  ₹").append(String.format("%.2f",
                room.getTotalExtraCharges() + room.getTotalFoodCharges()));
            txaCharges.setText(sb.toString());
        });

        // Layout
        GridPane chargeForm = formGrid();
        chargeForm.add(heading("Add Extra Charge"), 0, 0, 2, 1);
        chargeForm.add(lbl("Room #:"),      0, 1); chargeForm.add(txtChargeRoom,   1, 1);
        chargeForm.add(lbl("Type:"),        0, 2); chargeForm.add(cmbChargeType,   1, 2);
        chargeForm.add(lbl("Description:"), 0, 3); chargeForm.add(txtChargeDesc,   1, 3);
        chargeForm.add(lbl("Amount ₹:"),    0, 4); chargeForm.add(txtChargeAmount, 1, 4);
        chargeForm.add(btnAddCharge, 0, 5, 2, 1);
        chargeForm.add(new Separator(), 0, 6, 2, 1);
        chargeForm.add(heading("Remove Extra Charge"), 0, 7, 2, 1);
        chargeForm.add(lbl("Room #:"),    0, 8); chargeForm.add(txtRemoveChargeRoom,  1, 8);
        chargeForm.add(btnListCharges,    0, 9, 2, 1);
        chargeForm.add(txaChargeList,     0, 10, 2, 1);
        chargeForm.add(lbl("Charge #:"),  0, 11); chargeForm.add(txtRemoveChargeIndex, 1, 11);
        chargeForm.add(btnRemoveCharge,   0, 12, 2, 1);

        GridPane viewForm = formGrid();
        viewForm.add(heading("View Charges"), 0, 0, 2, 1);
        viewForm.add(lbl("Room #:"), 0, 1); viewForm.add(txtViewRoom, 1, 1);
        viewForm.add(btnViewCharges, 0, 2, 2, 1);
        viewForm.add(txaCharges, 0, 3, 2, 1);

        GridPane checkoutForm = formGrid();
        checkoutForm.add(heading("Checkout"), 0, 0, 2, 1);
        checkoutForm.add(lbl("Room #:"),   0, 1); checkoutForm.add(txtCheckRoom,   1, 1);
        checkoutForm.add(lblCheckInInfo,   0, 2, 2, 1);
        checkoutForm.add(lbl("Payment:"),  0, 3); checkoutForm.add(cmbPay,         1, 3);
        checkoutForm.add(btnCheckout, 0, 4, 2, 1);
        checkoutForm.add(txaBill, 0, 5, 2, 1);

        HBox forms = new HBox(16, chargeForm, viewForm, checkoutForm);
        forms.setPadding(new Insets(12));

        ScrollPane sp = new ScrollPane(forms);
        sp.setFitToWidth(true);

        tab.setContent(sp);
        return tab;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // TAB 4 — FOOD / RESTAURANT
    // ══════════════════════════════════════════════════════════════════════════
    private Tab buildFoodTab() {
        Tab tab = new Tab("🍽️ Restaurant");

        // Add menu item
        TextField txtItemName = new TextField(); txtItemName.setPromptText("Item name");
        TextField txtItemPrice= new TextField(); txtItemPrice.setPromptText("Price ₹");
        ComboBox<MenuItem.Category> cmbCat = new ComboBox<>();
        cmbCat.getItems().addAll(MenuItem.Category.values());
        cmbCat.setValue(MenuItem.Category.SNACKS); cmbCat.setMaxWidth(Double.MAX_VALUE);

        Button btnAddItem = primaryButton("Add to Menu", "#2e7d32");
        btnAddItem.setOnAction(e -> {
            try {
                double price = Double.parseDouble(txtItemPrice.getText().trim());
                String r = svc.addMenuItem(txtItemName.getText(), price, cmbCat.getValue());
                showAlert(r.startsWith("SUCCESS") ? Alert.AlertType.INFORMATION
                         : Alert.AlertType.ERROR, "Menu", r);
                if (r.startsWith("SUCCESS")) { txtItemName.clear(); txtItemPrice.clear(); refreshMenu(null); }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid", "Enter a valid price.");
            }
        });

        // View menu
        TextArea txaMenu = new TextArea();
        txaMenu.setEditable(false); txaMenu.setPrefHeight(340);
        txaMenu.setPrefWidth(380);
        txaMenu.setFont(Font.font("Monospaced", 14));

        Button btnViewMenu = primaryButton("View Full Menu", "#37474f");
        btnViewMenu.setOnAction(e -> refreshMenu(txaMenu));
        refreshMenu(txaMenu);

        // Place order
        TextField txtOrderRoom = new TextField(); txtOrderRoom.setPromptText("Room # (-1 = dine-in)");
        TextField txtItems     = new TextField();
        txtItems.setPromptText("e.g. Samosa:2,Lassi:1");

        Button btnOrder = primaryButton("Place Order", "#1565c0");
        btnOrder.setOnAction(e -> {
            HashMap<String, Integer> map = new HashMap<>();
            try {
                for (String part : txtItems.getText().split(",")) {
                    String[] kv = part.trim().split(":");
                    if (kv.length == 2) map.put(kv[0].trim(), Integer.parseInt(kv[1].trim()));
                }
                String r = svc.placeOrder(parseIntSafe(txtOrderRoom.getText()), map);
                showAlert(r.startsWith("SUCCESS") ? Alert.AlertType.INFORMATION
                         : Alert.AlertType.ERROR, "Food Order", r);
                if (r.startsWith("SUCCESS")) { txtOrderRoom.clear(); txtItems.clear(); refreshOrders(); }
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid", "Check input format: ItemName:Qty,ItemName:Qty");
            }
        });

        // Remove menu item
        TextField txtRemoveItem = new TextField(); txtRemoveItem.setPromptText("Item name to remove");
        Button btnRemoveItem = primaryButton("Remove from Menu", "#b71c1c");
        btnRemoveItem.setOnAction(e -> {
            String r = svc.removeMenuItem(txtRemoveItem.getText().trim());
            showAlert(r.startsWith("SUCCESS") ? Alert.AlertType.INFORMATION
                     : Alert.AlertType.ERROR, "Remove Menu Item", r);
            if (r.startsWith("SUCCESS")) { txtRemoveItem.clear(); refreshMenu(txaMenu); }
        });

        // Update order status
        TextField txtOrderId = new TextField(); txtOrderId.setPromptText("Order ID");
        ComboBox<FoodOrder.OrderStatus> cmbOrderStatus = new ComboBox<>();
        cmbOrderStatus.getItems().addAll(FoodOrder.OrderStatus.values());
        cmbOrderStatus.setValue(FoodOrder.OrderStatus.PREPARING);
        cmbOrderStatus.setMaxWidth(Double.MAX_VALUE);

        Button btnUpdateOrder = primaryButton("Update Status", "#5d4037");
        btnUpdateOrder.setOnAction(e -> {
            String r = svc.updateOrderStatus(parseIntSafe(txtOrderId.getText()),
                                             cmbOrderStatus.getValue());
            showAlert(r.startsWith("SUCCESS") ? Alert.AlertType.INFORMATION
                     : Alert.AlertType.ERROR, "Order Status", r);
            if (r.startsWith("SUCCESS")) { txtOrderId.clear(); refreshOrders(); }
        });

        // Orders table
        TableView<OrderRow> table = buildOrderTable();

        // Layout
        GridPane menuForm = formGrid();
        menuForm.add(heading("Add Menu Item"), 0, 0, 2, 1);
        menuForm.add(lbl("Name:"),      0, 1); menuForm.add(txtItemName,  1, 1);
        menuForm.add(lbl("Price ₹:"),  0, 2); menuForm.add(txtItemPrice, 1, 2);
        menuForm.add(lbl("Category:"), 0, 3); menuForm.add(cmbCat,       1, 3);
        menuForm.add(btnAddItem, 0, 4, 2, 1);
        menuForm.add(new Separator(), 0, 5, 2, 1);
        menuForm.add(heading("Remove Menu Item"), 0, 6, 2, 1);
        menuForm.add(lbl("Item Name:"), 0, 7); menuForm.add(txtRemoveItem, 1, 7);
        menuForm.add(btnRemoveItem, 0, 8, 2, 1);
        menuForm.add(new Separator(), 0, 9, 2, 1);
        menuForm.add(btnViewMenu, 0, 10, 2, 1);
        menuForm.add(txaMenu, 0, 11, 2, 1);

        GridPane orderForm = formGrid();
        orderForm.add(heading("Place Order"), 0, 0, 2, 1);
        orderForm.add(lbl("Room #:"), 0, 1); orderForm.add(txtOrderRoom, 1, 1);
        orderForm.add(lbl("Items:"),  0, 2); orderForm.add(txtItems,     1, 2);
        Label hint = new Label("Format: ItemName:Qty, ItemName:Qty");
        hint.setStyle("-fx-font-size:11px; -fx-text-fill: gray;");
        orderForm.add(hint, 0, 3, 2, 1);
        orderForm.add(btnOrder, 0, 4, 2, 1);

        GridPane statusForm = formGrid();
        statusForm.add(heading("Update Order Status"), 0, 0, 2, 1);
        statusForm.add(lbl("Order ID:"), 0, 1); statusForm.add(txtOrderId,      1, 1);
        statusForm.add(lbl("Status:"),   0, 2); statusForm.add(cmbOrderStatus,  1, 2);
        statusForm.add(btnUpdateOrder, 0, 3, 2, 1);

        HBox forms = new HBox(16, menuForm, orderForm, statusForm);
        forms.setPadding(new Insets(12));

        VBox root = new VBox(10, forms, heading("  All Orders"), table);
        root.setPadding(new Insets(8));
        VBox.setVgrow(table, Priority.ALWAYS);

        tab.setContent(root);
        return tab;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // TAB 5 — REPORTS & ANALYTICS
    // ══════════════════════════════════════════════════════════════════════════
    private Tab buildReportsTab() {
        Tab tab = new Tab("📊 Reports");

        // Summary cards
        Label lblRevenue   = statCard("Total Revenue",   "₹0.00",     "#2e7d32");
        Label lblOccupancy = statCard("Occupancy Rate",  "0.0%",       "#1565c0");
        Label lblTopRoom   = statCard("Top Room Type",   "—",          "#5d4037");
        Label lblBookings  = statCard("Total Bookings",  "0",          "#b71c1c");

        Button btnRefresh = primaryButton("🔄 Refresh Report", "#37474f");
        btnRefresh.setOnAction(e -> {
            double rev    = svc.getTotalRevenue();
            double occ    = svc.getOccupancyRate();
            Pair<RoomType,Integer> top = svc.getMostBookedRoomType();
            int   total   = svc.getAllBookings().size();

            updateCard(lblRevenue,   "₹" + String.format("%,.2f", rev));
            updateCard(lblOccupancy, String.format("%.1f%%", occ));
            updateCard(lblTopRoom,   top.getKey() != null ? top.getKey().getDisplayName()
                                                           + " (" + top.getValue() + ")" : "—");
            updateCard(lblBookings,  String.valueOf(total));

            // Bar chart: Revenue by room type
        });

        // Revenue bar chart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis   yAxis = new NumberAxis();
        xAxis.setLabel("Room Type"); yAxis.setLabel("Revenue (₹)");
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Revenue by Room Type");
        barChart.setPrefHeight(220);
        barChart.setLegendVisible(false);

        // Monthly bookings text area
        TextArea txaMonthly = new TextArea();
        txaMonthly.setEditable(false); txaMonthly.setPrefHeight(150);
        txaMonthly.setFont(Font.font("Monospaced", 12));

        // Bookings table
        TableView<BookingRow> tblReport = buildBookingTable();

        Button btnFullRefresh = primaryButton("🔄 Refresh All", "#1565c0");
        btnFullRefresh.setOnAction(e -> {
            // Trigger summary
            btnRefresh.fire();

            // Update bar chart
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            svc.getRevenueByRoomType().forEach((rt, rev) ->
                series.getData().add(new XYChart.Data<>(rt.getDisplayName(), rev)));
            barChart.getData().clear();
            barChart.getData().add(series);

            // Monthly bookings
            StringBuilder sb = new StringBuilder("Monthly Bookings:\n");
            svc.getMonthlyBookings().entrySet().stream()
               .sorted(Map.Entry.comparingByKey())
               .forEach(en -> sb.append("  ").append(en.getKey())
                                .append(": ").append(en.getValue()).append(" booking(s)\n"));
            txaMonthly.setText(sb.toString());

            // Table
            refreshBookings(tblReport);
        });

        // Cards row
        HBox cards = new HBox(16, cardBox(lblRevenue), cardBox(lblOccupancy),
                                  cardBox(lblTopRoom),  cardBox(lblBookings));
        cards.setPadding(new Insets(12));

        VBox root = new VBox(10,
            new HBox(12, btnFullRefresh),
            cards,
            barChart,
            heading("  Monthly Bookings"),
            txaMonthly,
            heading("  Booking History (sorted by check-in)"),
            tblReport
        );
        root.setPadding(new Insets(10));
        VBox.setVgrow(tblReport, Priority.ALWAYS);

        ScrollPane sp = new ScrollPane(root);
        sp.setFitToWidth(true);
        tab.setContent(sp);
        return tab;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // TABLE BUILDERS
    // ══════════════════════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private TableView<RoomRow> buildRoomTable() {
        TableColumn<RoomRow, Integer> cNum  = col("Room #",        "roomNumber", 80);
        TableColumn<RoomRow, String>  cType = col("Type",          "roomType",   100);
        TableColumn<RoomRow, String>  cPric = col("Base Price",    "basePrice",  110);
        TableColumn<RoomRow, String>  cStat = col("Status",        "status",     130);
        TableColumn<RoomRow, String>  cGues = col("Current Guest", "guestName",  160);

        // Colour-code status column
        cStat.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "Available"         -> "-fx-text-fill:#2e7d32;-fx-font-weight:bold;";
                    case "Occupied"          -> "-fx-text-fill:#b71c1c;-fx-font-weight:bold;";
                    case "Under Maintenance" -> "-fx-text-fill:#e65100;-fx-font-weight:bold;";
                    default                  -> "-fx-text-fill:#5d4037;-fx-font-weight:bold;";
                });
            }
        });

        TableView<RoomRow> table = new TableView<>(roomRows);
        table.getColumns().addAll(cNum, cType, cPric, cStat, cGues);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No rooms yet."));
        return table;
    }

    @SuppressWarnings("unchecked")
    private TableView<BookingRow> buildBookingTable() {
        TableView<BookingRow> table = new TableView<>(bookingRows);
        table.getColumns().addAll(
            col("ID",       "bookingId",   60),
            col("Room #",   "roomNumber",  70),
            col("Guest",    "guestName",   140),
            col("Type",     "roomType",    90),
            col("Check-In", "checkIn",     100),
            col("Check-Out","checkOut",    100),
            col("Nights",   "nights",      60),
            col("Booking",  "bookingType", 80),
            col("Status",   "status",      110)
        );
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No bookings yet."));
        return table;
    }

    @SuppressWarnings("unchecked")
    private TableView<OrderRow> buildOrderTable() {
        TableView<OrderRow> table = new TableView<>(orderRows);
        table.getColumns().addAll(
            col("Order #",  "orderId",    70),
            col("Room #",   "roomNumber", 70),
            col("Items",    "items",      250),
            col("Total ₹",  "total",      90),
            col("Status",   "status",     110),
            col("Time",     "orderedAt",  130)
        );
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No orders yet."));
        return table;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // REFRESH HELPERS
    // ══════════════════════════════════════════════════════════════════════════
    private void refreshAll()      { refreshRooms(); refreshBookings(); refreshOrders(); }
    private void refreshRooms()    {
        roomRows.clear();
        svc.getAllRooms().forEach(r -> roomRows.add(new RoomRow(r)));
    }
    private void refreshBookings() { refreshBookings(null); }
    private void refreshBookings(TableView<BookingRow> target) {
        bookingRows.clear();
        svc.getSortedBookings().forEach(b -> bookingRows.add(new BookingRow(b)));
    }
    private void refreshOrders() {
        orderRows.clear();
        svc.getAllOrders().forEach(o -> orderRows.add(new OrderRow(o)));
    }
    private void refreshMenu(TextArea txa) {
        if (txa == null) return;
        StringBuilder sb = new StringBuilder();
        String cat = "";
        for (MenuItem m : svc.getMenu()) {
            if (!m.getCategory().name().equals(cat)) {
                cat = m.getCategory().name();
                sb.append("\n── ").append(cat).append(" ──\n");
            }
            sb.append("  ").append(m.getName())
              .append(" ........ ₹").append(String.format("%.0f", m.getPrice()))
              .append(m.isAvailable() ? "" : " [UNAVAILABLE]").append("\n");
        }
        txa.setText(sb.toString().trim());
    }

    // ══════════════════════════════════════════════════════════════════════════
    // UI HELPERS
    // ══════════════════════════════════════════════════════════════════════════
    private Button primaryButton(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color:" + color + ";-fx-text-fill:white;"
                  + "-fx-font-size:13px;-fx-padding:7 16;-fx-cursor:hand;");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }
    private Label heading(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-size:15px;-fx-font-weight:bold;-fx-text-fill:#1a237e;");
        return l;
    }
    private Label lbl(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-font-weight:bold;");
        return l;
    }
    private GridPane formGrid() {
        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10); g.setPadding(new Insets(10));
        ColumnConstraints c1 = new ColumnConstraints(120);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setHgrow(Priority.ALWAYS);
        g.getColumnConstraints().addAll(c1, c2);
        return g;
    }
    private <S,T> TableColumn<S,T> col(String title, String field, int width) {
        TableColumn<S,T> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(field));
        c.setMinWidth(width);
        return c;
    }
    private Label statCard(String title, String value, String color) {
        Label l = new Label(title + "\n" + value);
        l.setStyle("-fx-font-size:13px;-fx-font-weight:bold;-fx-text-fill:" + color + ";");
        l.setAlignment(Pos.CENTER);
        return l;
    }
    private VBox cardBox(Label l) {
        VBox box = new VBox(l);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(14));
        box.setStyle("-fx-background-color:#f5f5f5;-fx-border-color:#ddd;"
                    + "-fx-border-radius:8;-fx-background-radius:8;");
        box.setMinWidth(160);
        return box;
    }
    private void updateCard(Label card, String newValue) {
        String[] parts = card.getText().split("\n");
        card.setText(parts[0] + "\n" + newValue);
    }
    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg);
        a.showAndWait();
    }
    private int parseIntSafe(String s) {
        try { return Integer.parseInt(s == null ? "0" : s.trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // TABLEVIEW ROW WRAPPER CLASSES (JavaFX Property binding)
    // ══════════════════════════════════════════════════════════════════════════
    public static class RoomRow {
        private final SimpleIntegerProperty roomNumber;
        private final SimpleStringProperty  roomType, basePrice, status, guestName;
        public RoomRow(Room r) {
            roomNumber = new SimpleIntegerProperty(r.getRoomNumber());
            roomType   = new SimpleStringProperty(r.getRoomType().getDisplayName());
            basePrice  = new SimpleStringProperty("₹" + String.format("%.0f", r.getRoomType().getBasePrice()));
            status     = new SimpleStringProperty(r.getStatus().getDisplayName());
            guestName  = new SimpleStringProperty(r.getCurrentGuestName() != null ? r.getCurrentGuestName() : "—");
        }
        public int    getRoomNumber() { return roomNumber.get(); }
        public String getRoomType()   { return roomType.get();   }
        public String getBasePrice()  { return basePrice.get();  }
        public String getStatus()     { return status.get();     }
        public String getGuestName()  { return guestName.get();  }
        public IntegerProperty roomNumberProperty() { return roomNumber; }
        public StringProperty  roomTypeProperty()   { return roomType;   }
        public StringProperty  basePriceProperty()  { return basePrice;  }
        public StringProperty  statusProperty()     { return status;     }
        public StringProperty  guestNameProperty()  { return guestName;  }
    }

    public static class BookingRow {
        private final SimpleIntegerProperty bookingId, roomNumber, nights;
        private final SimpleStringProperty  guestName, roomType, checkIn,
                                            checkOut, bookingType, status;
        public BookingRow(Booking b) {
            bookingId   = new SimpleIntegerProperty(b.getBookingId());
            roomNumber  = new SimpleIntegerProperty(b.getRoomNumber());
            nights      = new SimpleIntegerProperty(b.getNights());
            guestName   = new SimpleStringProperty(b.getGuestName());
            roomType    = new SimpleStringProperty(b.getRoomType().getDisplayName());
            checkIn     = new SimpleStringProperty(b.getCheckInStr());
            checkOut    = new SimpleStringProperty(b.getCheckOutStr());
            bookingType = new SimpleStringProperty(b.getBookingType());
            status      = new SimpleStringProperty(b.getStatus().name());
        }
        public int    getBookingId()   { return bookingId.get();   }
        public int    getRoomNumber()  { return roomNumber.get();  }
        public int    getNights()      { return nights.get();      }
        public String getGuestName()   { return guestName.get();   }
        public String getRoomType()    { return roomType.get();    }
        public String getCheckIn()     { return checkIn.get();     }
        public String getCheckOut()    { return checkOut.get();    }
        public String getBookingType() { return bookingType.get(); }
        public String getStatus()      { return status.get();      }
        public IntegerProperty bookingIdProperty()   { return bookingId;   }
        public IntegerProperty roomNumberProperty()  { return roomNumber;  }
        public IntegerProperty nightsProperty()      { return nights;      }
        public StringProperty  guestNameProperty()   { return guestName;   }
        public StringProperty  roomTypeProperty()    { return roomType;    }
        public StringProperty  checkInProperty()     { return checkIn;     }
        public StringProperty  checkOutProperty()    { return checkOut;    }
        public StringProperty  bookingTypeProperty() { return bookingType; }
        public StringProperty  statusProperty()      { return status;      }
    }

    public static class OrderRow {
        private final SimpleIntegerProperty orderId, roomNumber;
        private final SimpleStringProperty  items, total, status, orderedAt;
        public OrderRow(FoodOrder o) {
            orderId    = new SimpleIntegerProperty(o.getOrderId());
            roomNumber = new SimpleIntegerProperty(o.getRoomNumber());
            items      = new SimpleStringProperty(
                o.getItems().entrySet().stream()
                 .map(e -> e.getKey().getName() + " x" + e.getValue())
                 .reduce((a, b) -> a + ", " + b).orElse(""));
            total      = new SimpleStringProperty("₹" + String.format("%.2f", o.getTotal()));
            status     = new SimpleStringProperty(o.getStatus().name());
            orderedAt  = new SimpleStringProperty(o.getOrderedAt());
        }
        public int    getOrderId()    { return orderId.get();    }
        public int    getRoomNumber() { return roomNumber.get(); }
        public String getItems()      { return items.get();      }
        public String getTotal()      { return total.get();      }
        public String getStatus()     { return status.get();     }
        public String getOrderedAt()  { return orderedAt.get();  }
        public IntegerProperty orderIdProperty()    { return orderId;    }
        public IntegerProperty roomNumberProperty() { return roomNumber; }
        public StringProperty  itemsProperty()      { return items;      }
        public StringProperty  totalProperty()      { return total;      }
        public StringProperty  statusProperty()     { return status;     }
        public StringProperty  orderedAtProperty()  { return orderedAt;  }
    }
}
