package steps;

import shop.Cart;

/** Scenario-scoped state shared by Cucumber step classes through PicoContainer. */
public class World {
    public Cart cart;
    public Throwable caughtException;
}
