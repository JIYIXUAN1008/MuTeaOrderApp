package mis.muteaorderapp;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 沐茶時光 MuTea - 純手寫 JavaFX 手搖飲 POS 點餐系統主程式。
 */
public class App extends Application {

    // 菜單與購物車狀態
    private final List<Drink> menu = new ArrayList<>();
    private final List<VBox> drinkCards = new ArrayList<>();
    private final ObservableList<OrderItem> cartItems = FXCollections.observableArrayList();

    // 左側飲品選取與篩選元件
    private Drink selectedDrink;
    private Label selectedDrinkLabel;
    private Label selectedPriceLabel;
    private ImageView previewImageView;

    private GridPane menuGrid;
    private ComboBox<String> categoryCombo;
    private TextField searchField;

    // 客製化選項元件
    private ComboBox<String> sweetCombo;
    private ComboBox<String> iceCombo;
    private CheckBox cbLarge;
    private CheckBox cbPearl;
    private CheckBox cbCoconut;
    private CheckBox cbCream;
    private TextField qtyField;
    private Label formMsgLabel;

    // 右側購物車與結帳元件
    private ListView<OrderItem> cartListView;
    private RadioButton rbTakeout;
    private RadioButton rbDineIn;
    private CheckBox cbMember;
    private Label subtotalLabel;
    private Label totalLabel;

    private TextField cashField;
    private Label checkoutMsgLabel;

    @Override
    public void start(Stage stage) {
        initMenu();

        // 外層版面配置：上方標題列 + 中央可捲動主區域
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-pane");
        root.setPadding(new Insets(12));
        root.setTop(buildHeader());

        HBox mainContent = new HBox(16);
        mainContent.setPadding(new Insets(12, 0, 0, 0));

        VBox leftPane = buildLeftMenuPane();
        VBox rightPane = buildRightCartPane();
        HBox.setHgrow(leftPane, Priority.ALWAYS);
        rightPane.setPrefWidth(400);
        rightPane.setMinWidth(360);

        mainContent.getChildren().addAll(leftPane, rightPane);

        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("edge-to-edge");
        root.setCenter(scrollPane);

        // 載入外部 CSS 樣式表並顯示視窗
        Scene scene = new Scene(root, 1080, 700);
        URL cssUrl = getClass().getResource("/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("沐茶時光 MuTea - POS 點餐系統");
        stage.setScene(scene);
        stage.setMinWidth(940);
        stage.setMinHeight(600);
        stage.show();

        refreshMenuGrid();
        selectDrink(menu.get(0));
    }

    /** 初始化 6 款飲品資料 */
    private void initMenu() {
        menu.add(new Drink("日月潭紅茶", "純茶", "經典", 40, "/images/black_tea.jpeg", "溫潤蜜香，回甘不澀"));
        menu.add(new Drink("焦糖鮮奶茶", "奶茶", "熱銷", 55, "/images/milk_tea.jpeg", "香濃鮮奶搭配手炒焦糖"));
        menu.add(new Drink("四季春青茶", "純茶", "清爽", 35, "/images/oolong.jpeg", "清香淡雅，解膩首選"));
        menu.add(new Drink("靜岡抹茶拿鐵", "特調", "人氣", 70, "/images/matcha.jpeg", "日本抹茶粉現刷調和"));
        menu.add(new Drink("翡翠檸檬茶", "特調", "酸甜", 50, "/images/lemon.jpeg", "新鮮檸檬原汁微酸清爽"));
        menu.add(new Drink("黑糖珍珠鮮奶", "奶茶", "招牌", 65, "/images/boba_milk.jpeg", "手熬黑糖蜜漬珍珠搭配醇厚鮮乳"));
    }

    /** 建立上方品牌標題列 */
    private HBox buildHeader() {
        HBox header = new HBox(12);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);

        Label logo = new Label("沐茶時光 MuTea");
        logo.getStyleClass().add("header-title");

        Label subtitle = new Label("手搖飲客製化 POS 點餐系統");
        subtitle.getStyleClass().add("header-subtitle");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label badge = new Label("JavaFX · 純手寫介面");
        badge.getStyleClass().add("header-pill");

        header.getChildren().addAll(logo, subtitle, spacer, badge);
        return header;
    }

    /** 建立左側菜單篩選、飲品卡片網格與客製化面板 */
    private VBox buildLeftMenuPane() {
        VBox container = new VBox(12);

        HBox filterBar = new HBox(10);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        Label menuTitle = new Label("選擇飲品");
        menuTitle.getStyleClass().add("section-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        categoryCombo = new ComboBox<>(FXCollections.observableArrayList("全部", "純茶", "奶茶", "特調"));
        categoryCombo.setValue("全部");
        categoryCombo.setOnAction(e -> refreshMenuGrid());

        searchField = new TextField();
        searchField.setPromptText("搜尋飲品或口味...");
        searchField.setPrefWidth(175);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> refreshMenuGrid());

        filterBar.getChildren().addAll(menuTitle, spacer, categoryCombo, searchField);

        menuGrid = new GridPane();
        menuGrid.setHgap(10);
        menuGrid.setVgap(10);

        VBox customCard = buildCustomizeCard();

        container.getChildren().addAll(filterBar, menuGrid, customCard);
        return container;
    }

    /** 依目前分類與關鍵字重新渲染飲品卡片 */
    private void refreshMenuGrid() {
        menuGrid.getChildren().clear();
        drinkCards.clear();

        String category = categoryCombo == null ? "全部" : categoryCombo.getValue();
        String kw = searchField == null ? "" : searchField.getText().trim().toLowerCase();

        List<Drink> filtered = new ArrayList<>();
        for (Drink d : menu) {
            boolean matchCat = "全部".equals(category) || d.getCategory().equals(category);
            boolean matchKw = kw.isEmpty()
                    || d.getName().toLowerCase().contains(kw)
                    || d.getDescription().toLowerCase().contains(kw);
            if (matchCat && matchKw) {
                filtered.add(d);
            }
        }

        for (int i = 0; i < filtered.size(); i++) {
            Drink d = filtered.get(i);
            VBox card = createDrinkCard(d);
            drinkCards.add(card);
            menuGrid.add(card, i % 3, i / 3);
            GridPane.setHgrow(card, Priority.ALWAYS);
        }

        highlightSelectedCard();
    }

    /** 建立單張飲品卡片 */
    private VBox createDrinkCard(Drink drink) {
        VBox card = new VBox(4);
        card.setUserData(drink);
        card.getStyleClass().add("drink-card");
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(8));
        card.setPrefWidth(175);

        Label badge = new Label(drink.getBadge());
        badge.getStyleClass().add("badge-pill");

        ImageView iv = new ImageView();
        iv.setFitWidth(54);
        iv.setFitHeight(54);
        iv.setPreserveRatio(true);
        loadImageSafely(iv, drink.getImagePath());

        Label nameLbl = new Label(drink.getName());
        nameLbl.getStyleClass().add("drink-name");

        Label descLbl = new Label(drink.getDescription());
        descLbl.getStyleClass().add("drink-desc");
        descLbl.setWrapText(true);

        Label priceLbl = new Label("$" + drink.getBasePrice());
        priceLbl.getStyleClass().add("drink-price");

        card.getChildren().addAll(badge, iv, nameLbl, descLbl, priceLbl);
        card.setOnMouseClicked(e -> selectDrink(drink));
        return card;
    }

    /** 更新目前選取飲品卡片的高亮樣式 */
    private void highlightSelectedCard() {
        for (VBox card : drinkCards) {
            card.getStyleClass().remove("drink-card-selected");
            if (card.getUserData() == selectedDrink) {
                card.getStyleClass().add("drink-card-selected");
            }
        }
    }

    /** 建立甜度、冰塊、杯數與加料客製化卡片 */
    private VBox buildCustomizeCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("panel-card");
        card.setPadding(new Insets(12));

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        previewImageView = new ImageView();
        previewImageView.setFitWidth(44);
        previewImageView.setFitHeight(44);
        previewImageView.setPreserveRatio(true);

        VBox infoBox = new VBox(2);
        selectedDrinkLabel = new Label("尚未選擇飲品");
        selectedDrinkLabel.getStyleClass().add("selected-drink-title");
        selectedPriceLabel = new Label("");
        selectedPriceLabel.getStyleClass().add("drink-price");
        infoBox.getChildren().addAll(selectedDrinkLabel, selectedPriceLabel);
        topRow.getChildren().addAll(previewImageView, infoBox);

        GridPane optionsGrid = new GridPane();
        optionsGrid.setHgap(10);
        optionsGrid.setVgap(8);

        sweetCombo = new ComboBox<>(FXCollections.observableArrayList("正常糖", "少糖", "半糖", "微糖", "無糖"));
        sweetCombo.setValue("微糖");
        sweetCombo.setMaxWidth(Double.MAX_VALUE);

        iceCombo = new ComboBox<>(FXCollections.observableArrayList("正常冰", "少冰", "微冰", "去冰", "溫熱"));
        iceCombo.setValue("微冰");
        iceCombo.setMaxWidth(Double.MAX_VALUE);

        qtyField = new TextField("1");
        qtyField.setPrefWidth(76);
        qtyField.setOnAction(e -> handleAddToCart());

        optionsGrid.add(new Label("甜度："), 0, 0);
        optionsGrid.add(sweetCombo, 1, 0);
        optionsGrid.add(new Label("冰塊："), 2, 0);
        optionsGrid.add(iceCombo, 3, 0);
        optionsGrid.add(new Label("杯數："), 0, 1);
        optionsGrid.add(qtyField, 1, 1);

        FlowPane toppingsPane = new FlowPane(12, 6);
        toppingsPane.setAlignment(Pos.CENTER_LEFT);
        cbLarge = new CheckBox("大杯 (+$10)");
        cbPearl = new CheckBox("珍珠 (+$10)");
        cbCoconut = new CheckBox("椰果 (+$10)");
        cbCream = new CheckBox("奶蓋 (+$15)");
        toppingsPane.getChildren().addAll(cbLarge, cbPearl, cbCoconut, cbCream);

        HBox actionRow = new HBox(12);
        actionRow.setAlignment(Pos.CENTER_LEFT);
        Button addBtn = new Button("加入購物車");
        addBtn.getStyleClass().add("primary-btn");
        addBtn.setOnAction(e -> handleAddToCart());

        formMsgLabel = new Label("");
        formMsgLabel.getStyleClass().add("error-label");
        actionRow.getChildren().addAll(addBtn, formMsgLabel);

        card.getChildren().addAll(topRow, new Separator(), optionsGrid, toppingsPane, actionRow);
        return card;
    }

    /** 建立右側購物車清單、折扣與現金結帳面板 */
    private VBox buildRightCartPane() {
        VBox card = new VBox(10);
        card.getStyleClass().add("panel-card");
        card.setPadding(new Insets(12));

        Label cartTitle = new Label("我的點餐明細");
        cartTitle.getStyleClass().add("section-title");

        cartListView = new ListView<>(cartItems);
        cartListView.setPlaceholder(new Label("尚未加入任何飲品"));
        cartListView.setPrefHeight(160);
        cartListView.setMaxHeight(240);
        configureCartListView();
        VBox.setVgrow(cartListView, Priority.ALWAYS);

        HBox listBtnRow = new HBox(10);
        Button removeBtn = new Button("移除選取項目");
        removeBtn.getStyleClass().add("secondary-btn");
        removeBtn.setOnAction(e -> handleRemoveItem());

        Button clearBtn = new Button("清空全部");
        clearBtn.getStyleClass().add("secondary-btn");
        clearBtn.setOnAction(e -> handleClearCart());
        listBtnRow.getChildren().addAll(removeBtn, clearBtn);

        ToggleGroup orderTypeGroup = new ToggleGroup();
        rbTakeout = new RadioButton("外帶");
        rbDineIn = new RadioButton("內用");
        rbTakeout.setToggleGroup(orderTypeGroup);
        rbDineIn.setToggleGroup(orderTypeGroup);
        rbTakeout.setSelected(true);

        HBox typeRow = new HBox(16, new Label("取餐方式："), rbTakeout, rbDineIn);
        typeRow.setAlignment(Pos.CENTER_LEFT);

        cbMember = new CheckBox("會員優惠（整筆 9 折）");
        cbMember.setOnAction(e -> updateTotal());

        subtotalLabel = new Label("小計：$0");
        subtotalLabel.getStyleClass().add("subtotal-label");

        totalLabel = new Label("應付總金額：$0");
        totalLabel.getStyleClass().add("total-label");

        HBox cashRow = new HBox(8);
        cashRow.setAlignment(Pos.CENTER_LEFT);
        cashField = new TextField();
        cashField.setPromptText("輸入付款金額");
        cashField.setOnAction(e -> handleCheckout());
        HBox.setHgrow(cashField, Priority.ALWAYS);

        Button checkoutBtn = new Button("確認結帳");
        checkoutBtn.getStyleClass().add("primary-btn");
        checkoutBtn.setOnAction(e -> handleCheckout());
        cashRow.getChildren().addAll(new Label("實付："), cashField, checkoutBtn);

        checkoutMsgLabel = new Label("");
        checkoutMsgLabel.setWrapText(true);
        checkoutMsgLabel.getStyleClass().add("error-label");

        card.getChildren().addAll(
                cartTitle, cartListView, listBtnRow,
                new Separator(),
                typeRow, cbMember, subtotalLabel, totalLabel,
                cashRow, checkoutMsgLabel
        );
        return card;
    }

    /** 自訂購物車 ListCell 卡片外觀 */
    private void configureCartListView() {
        cartListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(OrderItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                VBox box = new VBox(3);
                box.getStyleClass().add("cart-cell");

                HBox top = new HBox();
                Label name = new Label(item.getDrink().getName() + "  x" + item.getQuantity());
                name.getStyleClass().add("cart-cell-title");

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label price = new Label("$" + item.getSubtotal());
                price.getStyleClass().add("drink-price");

                top.getChildren().addAll(name, spacer, price);

                Label spec = new Label(item.getSpecSummary());
                spec.getStyleClass().add("drink-desc");

                box.getChildren().addAll(top, spec);
                setGraphic(box);
            }
        });
    }

    /** 切換目前選取的飲品並更新預覽資訊 */
    private void selectDrink(Drink drink) {
        this.selectedDrink = drink;
        selectedDrinkLabel.setText(drink.getName());
        selectedPriceLabel.setText("[" + drink.getCategory() + "] 中杯原價 $" + drink.getBasePrice());
        loadImageSafely(previewImageView, drink.getImagePath());
        formMsgLabel.setText("");
        highlightSelectedCard();
    }

    /** 驗證杯數後將客製化飲品加入購物車，並重設表單 */
    private void handleAddToCart() {
        formMsgLabel.setText("");
        if (selectedDrink == null) {
            formMsgLabel.setText("請先點選一項飲品！");
            return;
        }

        int qty;
        try {
            qty = OrderCalculator.parsePositiveQuantity(qtyField.getText());
        } catch (NumberFormatException ex) {
            formMsgLabel.setText("錯誤：杯數請輸入正整數！");
            return;
        } catch (IllegalArgumentException ex) {
            formMsgLabel.setText("錯誤：" + ex.getMessage());
            return;
        }

        List<String> toppings = new ArrayList<>();
        if (cbPearl.isSelected()) toppings.add("珍珠");
        if (cbCoconut.isSelected()) toppings.add("椰果");
        if (cbCream.isSelected()) toppings.add("奶蓋");

        OrderItem item = new OrderItem(
                selectedDrink,
                sweetCombo.getValue(),
                iceCombo.getValue(),
                cbLarge.isSelected(),
                toppings,
                qty
        );

        cartItems.add(item);
        updateTotal();
        checkoutMsgLabel.setText("");

        cbLarge.setSelected(false);
        cbPearl.setSelected(false);
        cbCoconut.setSelected(false);
        cbCream.setSelected(false);
        qtyField.setText("1");
    }

    /** 移除購物車中目前選取的單筆項目 */
    private void handleRemoveItem() {
        int idx = cartListView.getSelectionModel().getSelectedIndex();
        if (idx >= 0) {
            cartItems.remove(idx);
            updateTotal();
            checkoutMsgLabel.setText("");
        } else {
            checkoutMsgLabel.getStyleClass().setAll("error-label");
            checkoutMsgLabel.setText("請先在清單中點選要移除的飲品。");
        }
    }

    /** 清空購物車與結帳輸入欄位 */
    private void handleClearCart() {
        cartItems.clear();
        updateTotal();
        cashField.clear();
        checkoutMsgLabel.setText("");
    }

    /** 重新計算小計、會員折扣與應付總金額 */
    private void updateTotal() {
        int rawSum = OrderCalculator.calculateSubtotalSum(cartItems);
        int finalTotal = OrderCalculator.applyMemberDiscount(rawSum, cbMember.isSelected());

        subtotalLabel.setText("小計：$" + rawSum);
        String discountNote = cbMember.isSelected() ? "（已享 9 折）" : "";
        totalLabel.setText("應付總金額：$" + finalTotal + " " + discountNote);
    }

    /** 驗證付款金額、計算找零並顯示結帳明細彈窗 */
    private void handleCheckout() {
        if (cartItems.isEmpty()) {
            checkoutMsgLabel.getStyleClass().setAll("error-label");
            checkoutMsgLabel.setText("購物車是空的，請先加入飲品！");
            return;
        }

        int rawSum = OrderCalculator.calculateSubtotalSum(cartItems);
        int total = OrderCalculator.applyMemberDiscount(rawSum, cbMember.isSelected());

        int paid;
        try {
            paid = OrderCalculator.parseCash(cashField.getText());
        } catch (NumberFormatException ex) {
            checkoutMsgLabel.getStyleClass().setAll("error-label");
            checkoutMsgLabel.setText("錯誤：實付金額請輸入整數數字！");
            return;
        } catch (IllegalArgumentException ex) {
            checkoutMsgLabel.getStyleClass().setAll("error-label");
            checkoutMsgLabel.setText("錯誤：" + ex.getMessage());
            return;
        }

        if (paid < total) {
            checkoutMsgLabel.getStyleClass().setAll("error-label");
            checkoutMsgLabel.setText("金額不足！還差 $" + (total - paid) + "。");
            return;
        }

        int change = paid - total;
        String mode = rbTakeout.isSelected() ? "外帶" : "內用";

        checkoutMsgLabel.getStyleClass().setAll("success-label");
        checkoutMsgLabel.setText(String.format("結帳成功（%s）！找零 $%d。", mode, change));

        showReceiptDialog(mode, rawSum, total, paid, change);
    }

    /** 跳出訂單完成明細視窗 */
    private void showReceiptDialog(String orderMode, int rawSum, int total, int paid, int change) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("結帳明細");
        alert.setHeaderText("沐茶時光 MuTea｜訂單完成");

        String timeText = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"));
        StringBuilder sb = new StringBuilder();
        sb.append("時間：").append(timeText).append("\n");
        sb.append("取餐方式：").append(orderMode).append("\n");
        sb.append("------------------------------------\n");
        for (OrderItem item : cartItems) {
            sb.append("• ").append(item).append("\n");
        }
        sb.append("------------------------------------\n");
        sb.append("商品小計：$").append(rawSum).append("\n");
        if (cbMember.isSelected()) {
            sb.append("會員折扣：9 折\n");
        }
        sb.append("應付金額：$").append(total).append("\n");
        sb.append("實付金額：$").append(paid).append("\n");
        sb.append("找零金額：$").append(change);

        TextArea area = new TextArea(sb.toString());
        area.setEditable(false);
        area.setPrefRowCount(11);
        area.setStyle("-fx-font-family: 'Microsoft JhengHei', monospace;");

        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    /** 安全載入圖片資源，找不到時避免拋出例外 */
    private void loadImageSafely(ImageView iv, String path) {
        URL url = getClass().getResource(path);
        if (url != null) {
            iv.setImage(new Image(url.toExternalForm()));
        } else {
            iv.setImage(null);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
