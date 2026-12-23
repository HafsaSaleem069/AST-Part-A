@regression
Feature: Shopping Cart
  As a customer I want to manage cart items and discounts.

  Background:
    Given the customer has an empty cart

  @smoke
  Scenario: Add items from a data table
    When the customer adds these items
      | item     | quantity |
      | Pen      | 2        |
      | Notebook | 1        |
    Then the cart should contain 2 "Pen"
    And the cart subtotal should be $9.00

  @smoke
  Scenario: Empty cart total is zero
    When the customer views the cart total
    Then the cart total should be $0.00

  @regression
  Scenario: Remove an item
    When the customer adds 1 "Notebook" to the cart
    And the customer removes "Notebook" from the cart
    Then the cart should be empty

  @regression
  Scenario Outline: Discount eligibility and the shipping boundary
    When the customer evaluates "<kind>" with item "<item>", quantity <quantity>, and code "<code>"
    Then the case result should be "<result>"

    Examples:
      | kind     | item     | quantity | code    | result       |
      | discount | Backpack | 1        | SAVE10  | 36.0000      |
      | discount | $99      | 0        | SAVE20  | 99.00        |
      | discount | $100     | 0        | SAVE20  | 80.0000      |
      | discount | Backpack | 0        | BOGUS   | Invalid code |
      | shipping | $49      | 0        | -       | 5.00         |
      | shipping | $50      | 0        | -       | 0            |

  @negative
  Scenario: Reject zero quantity
    When the customer tries to add 0 "Pen" to the cart
    Then the error message should be "Quantity must be at least 1"

  @negative
  Scenario: Reject exceeding the item limit
    When the customer adds 10 "Pen" to the cart
    And the customer tries to add 1 "Pen" to the cart
    Then the error message should be "Maximum quantity of 10 allowed for Pen"

  @negative
  Scenario: Reject removing a missing item
    When the customer tries to remove "Pen" from the cart
    Then the error message should be "Item not found in cart"

  @negative
  Scenario: Reject invalid discount code
    When the customer applies discount "BOGUS"
    Then the error message should be "Invalid code"
