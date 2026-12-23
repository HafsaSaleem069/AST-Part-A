
package shop;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class Cart {

    private static final int MAX_QUANTITY = 10;

    private final Map<String, BigDecimal> catalogue = new HashMap<>();
    private final Map<String, Integer> items = new HashMap<>();
    private String discountCode;

    public Cart() {
        catalogue.put("Pen", new BigDecimal("2.00"));
        catalogue.put("Notebook", new BigDecimal("5.00"));
        catalogue.put("Backpack", new BigDecimal("40.00"));
        catalogue.put("Headphones", new BigDecimal("60.00"));
    }

    public void addItem(String item, int quantity) {

        if (quantity < 1) {
            throw new IllegalArgumentException(
                    "Quantity must be at least 1"
            );
        }

        if (!catalogue.containsKey(item)) {
            throw new IllegalArgumentException("Unknown item: " + item);
        }

        int currentQuantity = items.getOrDefault(item, 0);
        int newQuantity = currentQuantity + quantity;

        if (newQuantity > MAX_QUANTITY) {
            throw new IllegalArgumentException(
                    "Maximum quantity of 10 allowed for " + item
            );
        }

        items.put(item, newQuantity);
    }

//    public void removeItem(String item) {
//        items.remove(item);
//    }
    public void removeItem(String item) {
     if (!items.containsKey(item)) {
         throw new IllegalArgumentException("Item not found in cart");
    }

    items.remove(item);
    }

    public int getQuantity(String item) {
        return items.getOrDefault(item, 0);
    }

    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;

        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            BigDecimal price = catalogue.get(entry.getKey());

            subtotal = subtotal.add(
                    price.multiply(BigDecimal.valueOf(entry.getValue()))
            );
        }

        return subtotal;
    }
//task 01
//    public BigDecimal getShipping() {
//        if (getSubtotal().compareTo(new BigDecimal("50.00")) >= 0) {
//            return BigDecimal.ZERO;
//        }

//        return new BigDecimal("5.00");
//    }


    //Task 02
    public BigDecimal getShipping() {
        if (getDiscountedSubtotal().compareTo(new BigDecimal("50.00")) >= 0) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal("5.00");
    }
    //Task 01
//    public BigDecimal getTotal() {
//        if (isEmpty()) {
//            return BigDecimal.ZERO;
//        }
//
//        return getSubtotal().add(getShipping());
//    }

    //Task 02
    public BigDecimal getTotal() {
        if (isEmpty()) {
            return BigDecimal.ZERO;
        }

        return getDiscountedSubtotal().add(getShipping());
    }


    public boolean isEmpty() {
        return items.isEmpty();
    }

    //Task 2
    public void applyDiscount(String code) {
        if (!code.equals("SAVE10") && !code.equals("SAVE20")) {
            throw new IllegalArgumentException("Invalid code");
        }

        discountCode = code;
    }

    public BigDecimal getDiscountedSubtotal() {
        BigDecimal subtotal = getSubtotal();

        if ("SAVE10".equals(discountCode)) {
            return subtotal.multiply(new BigDecimal("0.90"));
        }

        if ("SAVE20".equals(discountCode)
                && subtotal.compareTo(new BigDecimal("100.00")) >= 0) {
            return subtotal.multiply(new BigDecimal("0.80"));
        }

        return subtotal;
    }

    public void clear() {
        items.clear();
    }
}
