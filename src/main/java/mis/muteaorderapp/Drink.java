package mis.muteaorderapp;

/**
 * 代表手搖飲菜單中的一項商品資料（不可變物件）。
 */
public class Drink {
    private final String name;        // 飲品名稱
    private final String category;    // 分類（純茶、奶茶、特調）
    private final String badge;       // 標籤（如經典、熱銷、招牌）
    private final int basePrice;      // 中杯原價
    private final String imagePath;   // 資源圖片路徑
    private final String description; // 風味簡介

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
