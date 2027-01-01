
package mis.muteaorderapp;

public class Drink {
    private final String name;
    private final String category;
    private final String badge;
    private final int basePrice;
    private final String imagePath;
    private final String description;

    public Drink(String name, String category, String badge, int basePrice,
                 String imagePath, String description) {
        this.name = name;
        this.category = category;
        this.badge = badge;
        this.basePrice = basePrice;
        this.imagePath = imagePath;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getBadge() {
        return badge;
    }

    public int getBasePrice() {
        return basePrice;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return name + " ($" + basePrice + ")";
    }
}