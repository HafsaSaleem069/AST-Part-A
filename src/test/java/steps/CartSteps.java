package steps;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class CartSteps {
    private final World world;
    private BigDecimal displayedTotal;
    private String caseResult;

    public CartSteps(World world) {
        this.world = world;
    }

    @ParameterType("\\$\\d+(?:\\.\\d{1,2})?")
    public BigDecimal money(String amount) {
        return new BigDecimal(amount.substring(1));
    }

    @Given("the customer has an empty cart")
    public void customerHasAnEmptyCart() {
        assertTrue(world.cart.isEmpty());
    }

    @When("the customer adds {int} {string} to the cart")
    public void customerAddsItem(int quantity, String item) {
        attempt(() -> world.cart.addItem(item, quantity));
    }

    @When("the customer tries to add {int} {string} to the cart")
    public void customerTriesToAddItem(int quantity, String item) {
        attempt(() -> world.cart.addItem(item, quantity));
    }

    @When("the customer adds these items")
    public void customerAddsTheseItems(DataTable table) {
        List<Map<String, String>> rows = table.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            attempt(() -> world.cart.addItem(row.get("item"), Integer.parseInt(row.get("quantity"))));
        }
    }

    @When("the customer removes {string} from the cart")
    public void customerRemovesItem(String item) {
        attempt(() -> world.cart.removeItem(item));
    }

    @When("the customer tries to remove {string} from the cart")
    public void customerTriesToRemoveItem(String item) {
        attempt(() -> world.cart.removeItem(item));
    }

    @When("the customer applies discount {string}")
    public void customerAppliesDiscount(String code) {
        attempt(() -> world.cart.applyDiscount(code));
    }

    @When("the customer evaluates {string} with item {string}, quantity {int}, and code {string}")
    public void evaluateCase(String kind, String item, int quantity, String code) {
        if (kind.equals("discount") && (item.equals("$99") || item.equals("$100"))) {
            world.cart.addItem("Backpack", 1);
            world.cart.addItem("Notebook", item.equals("$99") ? 9 : 10);
            world.cart.addItem("Pen", item.equals("$99") ? 7 : 5);
        } else if (kind.equals("shipping") && item.equals("$50")) {
            world.cart.addItem("Backpack", 1);
            world.cart.addItem("Notebook", 2);
        } else if (kind.equals("shipping") && item.equals("$49")) {
            world.cart.addItem("Notebook", 9);
            world.cart.addItem("Pen", 2);
        } else if (quantity > 0) {
            attempt(() -> world.cart.addItem(item, quantity));
        }
        if (kind.equals("shipping")) {
            caseResult = world.cart.getShipping().toPlainString();
        } else {
            try {
                world.cart.applyDiscount(code);
                caseResult = world.cart.getDiscountedSubtotal().toPlainString();
            } catch (IllegalArgumentException exception) {
                world.caughtException = exception;
                caseResult = exception.getMessage();
            }
        }
    }

    @Then("the case result should be {string}")
    public void caseResultShouldBe(String expected) {
        assertEquals(expected, caseResult);
    }

    @When("the customer views the cart total")
    public void customerViewsCartTotal() {
        displayedTotal = world.cart.getTotal();
    }

    @Then("the discounted subtotal should be {money}")
    public void discountedSubtotalShouldBe(BigDecimal expected) {
        assertMoney(expected, world.cart.getDiscountedSubtotal());
    }

    @Then("the cart subtotal should be {money}")
    public void cartSubtotalShouldBe(BigDecimal expected) {
        assertMoney(expected, world.cart.getSubtotal());
    }

    @Then("the cart total should be {money}")
    public void cartTotalShouldBe(BigDecimal expected) {
        assertNotNull(displayedTotal);
        assertMoney(expected, displayedTotal);
    }

    @Then("the shipping cost should be {money}")
    public void shippingCostShouldBe(BigDecimal expected) {
        assertMoney(expected, world.cart.getShipping());
    }

    @Then("the cart should contain {int} {string}")
    public void cartShouldContain(int quantity, String item) {
        assertEquals(quantity, world.cart.getQuantity(item));
    }

    @Then("the cart should be empty")
    public void cartShouldBeEmpty() {
        assertTrue(world.cart.isEmpty());
    }

    @Then("the error message should be {string}")
    public void errorMessageShouldBe(String expected) {
        assertNotNull(world.caughtException, "Expected a cart action to fail");
        assertEquals(expected, world.caughtException.getMessage());
    }

    private void attempt(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException exception) {
            world.caughtException = exception;
        }
    }

    private void assertMoney(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), "Expected $" + expected + " but was $" + actual);
    }
}
