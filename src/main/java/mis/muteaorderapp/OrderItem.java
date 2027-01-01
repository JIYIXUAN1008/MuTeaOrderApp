
package mis.muteaorderapp;

import java.util.List;

/**
 * 代表購物車中的一筆客製化飲品訂單
 */
public class OrderItem {
    private final Drink drink;
    private final String sweetness;
    private final String ice;
    private final boolean isLarge;
    private final List<String> toppings;
    private final int quantity;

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

    public int getSubtotal() {
        return calculateUnitPrice() * quantity;
    }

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