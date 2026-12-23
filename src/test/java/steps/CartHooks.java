package steps;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class CartHooks {
    private final World world;

    public CartHooks(World world) {
        this.world = world;
    }

    @Before
    public void createCart() {
        world.cart = new shop.Cart();
        world.caughtException = null;
    }

    @AfterStep
    public void reportFailedStep(Scenario scenario) {
        if (scenario.isFailed()) {
            scenario.attach("A cart scenario step failed.", "text/plain", "failure");
        }
    }

    @After
    public void cleanUp() {
        if (world.cart != null) world.cart.clear();
    }
}
