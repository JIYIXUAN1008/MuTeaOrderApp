package mis.muteaorderapp;

import java.util.List;

/**
 * 負責訂單金額加總、會員折扣與杯數／付款金額防呆驗證。
 */
public class OrderCalculator {

    /** 計算購物車所有項目的未折扣小計總和 */
    public static int calculateSubtotalSum(List<OrderItem> items) {
        int sum = 0;
        for (OrderItem item : items) {
            sum += item.getSubtotal();
        }
        return sum;
    }

    /** 套用會員 9 折優惠（四捨五入至整數） */
    public static int applyMemberDiscount(int subtotalSum, boolean isMember) {
        if (!isMember) {
            return subtotalSum;
        }
        return (int) Math.round(subtotalSum * 0.9);
    }

    /** 解析並驗證杯數輸入（需為 1～50 的正整數） */
    public static int parsePositiveQuantity(String raw) {
        int qty = Integer.parseInt(raw.trim());
        if (qty <= 0 || qty > 50) {
            throw new IllegalArgumentException("杯數需介於 1 到 50 之間");
        }
        return qty;
    }

    /** 解析並驗證實付金額（不可為負數） */
    public static int parseCash(String raw) {
        int cash = Integer.parseInt(raw.trim());
        if (cash < 0) {
            throw new IllegalArgumentException("付款金額不可為負數");
        }
        return cash;
    }
}
