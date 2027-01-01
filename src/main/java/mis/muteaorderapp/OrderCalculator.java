
package mis.muteaorderapp;

import java.util.List;

/**
 * 負責訂單金額計算、折扣與輸入驗證
 */
public class OrderCalculator {

    public static int calculateSubtotalSum(List<OrderItem> items) {
        int sum = 0;
        for (OrderItem item : items) {
            sum += item.getSubtotal();
        }
        return sum;
    }

    public static int applyMemberDiscount(int subtotalSum, boolean isMember) {
        if (!isMember) {
            return subtotalSum;
        }
        return (int) Math.round(subtotalSum * 0.9);
    }

    public static int parsePositiveQuantity(String raw) {
        int qty = Integer.parseInt(raw.trim());
        if (qty <= 0 || qty > 50) {
            throw new IllegalArgumentException("杯數需介於 1 到 50 之間");
        }
        return qty;
    }

    public static int parseCash(String raw) {
        int cash = Integer.parseInt(raw.trim());
        if (cash < 0) {
            throw new IllegalArgumentException("付款金額不可為負數");
        }
        return cash;
    }
}