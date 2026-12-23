# Shopping Cart Cucumber Suite

## Setup and run

Requires Java 17 and Maven.

```sh
mvn clean test
```

The default Cucumber configuration is in `src/test/resources/junit-platform.properties`. The suite creates `src/test/resources/reports/cucumber.html` and `target/cucumber.json`.

## Run by tag

```sh
mvn test -Dcucumber.filter.tags="@smoke"
mvn test -Dcucumber.filter.tags="@regression"
mvn test -Dcucumber.filter.tags="@negative"
mvn test -Dcucumber.filter.tags="not @negative"
```

Tags can be combined with Cucumber expressions, for example `@smoke or @negative`.

## Project layout

- `src/main/java/shop/Cart.java`: cart rules and calculations
- `src/test/resources/features/cart.feature`: scenarios, outline, tags and data table
- `src/test/java/steps`: PicoContainer shared World, hooks and step definitions
- `src/test/java/runner/RunCucumberTest.java`: JUnit Platform suite
- `src/test/resources/junit-platform.properties`: Cucumber defaults and reports
- `src/test/resources/reports/cucumber.html`: generated HTML report
