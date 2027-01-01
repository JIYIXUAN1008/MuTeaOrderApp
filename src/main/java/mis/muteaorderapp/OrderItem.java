package mis.muteaorderapp;

import java.util.List;

/**
 * 代表購物車中的一筆客製化飲品訂單，負責單價、小計與規格摘要計算。
 */
public class OrderItem {
    private final Drink drink;              // 對應的飲品
    private final String sweetness;         // 甜度設定
    private final String ice;               // 冰塊設定
    private final boolean isLarge;          // 是否升級大杯（+$10）
    private final List<String> toppings;    // 加料清單（奶蓋 +$15，其餘 +$10）
    private final int quantity;             // 杯數

    public OrderItem(Drink drink, String sweetness, String ice,
                     boolean isLarge, List<String> toppings, int quantity) {
        this.drink = drink;
        this.sweetness = sweetness;
        this.ice = ice;
        this.isLarge = isLarge;
        this.toppings = toppings;
        this.quantity = quantity;
    }

    public Drink getDrink() {
        return drink;
    }

    public String getSweetness() {
        return sweetness;
    }

    public String getIce() {
        return ice;
    }

    public boolean isLarge() {
        return isLarge;
    }

    public List<String> getToppings() {
        return toppings;
    }

    public int getQuantity() {
        return quantity;
    }

    /** 計算單杯含容量與加料後的售價 */
    public int calculateUnitPrice() {
        int price = drink.getBasePrice();
        if (isLarge) {
            price += 10;
        }
        for (String topping : toppings) {
            if (topping.contains("奶蓋")) {
                price += 15;
            } else {
                price += 10;
            }
        }
        return price;
    }

    /** 計算此筆訂單總小計 */
    public int getSubtotal() {
        return calculateUnitPrice() * quantity;
    }

    /** 產生購物車與明細顯示用的規格文字 */
    public String getSpecSummary() {
        String sizeText = isLarge ? "大杯" : "中杯";
        String toppingText = toppings.isEmpty() ? "無加料" : String.join("、", toppings);
        return sizeText + " · " + sweetness + " · " + ice + " · " + toppingText;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) x%d = $%d",
                drink.getName(), getSpecSummary(), quantity, getSubtotal());
    }
}
