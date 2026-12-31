@m06 @api
Feature: Plant Catalog and Plant Details API (Guest)
  Member 06 API test cases M06-API-01 to M06-API-09 (SRS v2.2 sections 4.6, 4.8, 7.3 and 7.4).
  Every scenario creates its own plants through the Admin API, with a short random code in the
  names, because the application has no reset endpoint. Searching for that code keeps other
  members' data out of the counts. In a search text, {code} is this scenario's code and {CODE}
  is the same code in capitals.

  @M06-API-01
  Scenario: Verify Guest receives 12 plants sorted by name A to Z with two-decimal prices when requesting the plant list with no parameters
    Given 14 plants exist for this test and one of them is priced 12.5
    When a Guest requests the plant list with only this test's search code
    Then the response status is 200
    And the response has 12 plants sorted by name from A to Z
    And every plant has a name, category path, price and stock label
    And the plant priced 12.5 is returned with the price "12.50"

  @M06-API-02
  Scenario: Verify Guest sees the exact stock quantity only for 1 to 4 when requesting the plant list with stock 0, 1, 4, 5 and 50
    Given these plants exist:
      | name       | category       | price | quantity |
      | Zero Fern  | Indoor > Ferns | 10.00 | 0        |
      | One Fern   | Indoor > Ferns | 10.00 | 1        |
      | Four Fern  | Indoor > Ferns | 10.00 | 4        |
      | Five Fern  | Indoor > Ferns | 10.00 | 5        |
      | Fifty Fern | Indoor > Ferns | 10.00 | 50       |
    When a Guest requests the plant list with only this test's search code
    Then the stock shown for each plant is:
      | name       | stockLabel   | availableQuantity |
      | Zero Fern  | Out of Stock |                   |
      | One Fern   | Only 1 left  | 1                 |
      | Four Fern  | Only 4 left  | 4                 |
      | Five Fern  | In Stock     |                   |
      | Fifty Fern | In Stock     |                   |

  @M06-API-03
  Scenario Outline: Verify Guest gets case-insensitive partial name matches when searching the plant list
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.50 | 10       |
      | Areca Palm  | Indoor > Palms | 20.00 | 10       |
    When a Guest searches the plant list for "<search>"
    Then the response status is 200
    And <result>

    Examples:
      | search      | result                                                 |
      | FERN {CODE} | the results include "Boston Fern" but not "Areca Palm" |
      | palm {code} | the results include "Areca Palm" but not "Boston Fern" |
      | zzz         | the results are empty                                  |
      | %           | the results are empty                                  |

  @M06-API-04
  Scenario Outline: Verify Guest gets only the matching plants when filtering the plant list by a sub-category or a main category
    Given these plants exist:
      | name        | category         | price | quantity |
      | Boston Fern | Indoor > Ferns   | 12.50 | 10       |
      | Areca Palm  | Indoor > Palms   | 20.00 | 10       |
      | Cactus      | Outdoor > Desert | 8.00  | 10       |
    When a Guest filters the plant list by the category "<category>"
    Then the response status is 200
    And the plant names are exactly "<plants>"

    Examples:
      | category       | plants                  |
      | Indoor > Ferns | Boston Fern             |
      | Indoor         | Areca Palm, Boston Fern |
      | Outdoor        | Cactus                  |

  @M06-API-05
  Scenario Outline: Verify Guest gets plants in the requested order, or a 400 for unsupported values, when sorting the plant list
    Given these plants exist:
      | name   | category       | price | quantity |
      | Bamboo | Indoor > Palms | 30.00 | 10       |
      | Daisy  | Indoor > Ferns | 5.00  | 10       |
      | Agave  | Indoor > Palms | 15.00 | 10       |
      | Cedar  | Indoor > Ferns | 45.00 | 10       |
      | Elm    | Indoor > Ferns | 25.00 | 10       |
    When a Guest requests this test's plants sorted by "<sortBy>" "<sortDir>"
    Then the response status is 200
    And the plant names in order are "<order>"

    Examples:
      | sortBy | sortDir | order                              |
      | name   | asc     | Agave, Bamboo, Cedar, Daisy, Elm   |
      | name   | desc    | Elm, Daisy, Cedar, Bamboo, Agave   |
      | price  | asc     | Daisy, Agave, Elm, Bamboo, Cedar   |
      | price  | desc    | Cedar, Bamboo, Elm, Agave, Daisy   |

  @M06-API-05
  Scenario Outline: Verify Guest gets a 400 for unsupported sort values when sorting the plant list
    When a Guest requests the plant list with "<query>"
    Then the response status is 400
    And the response message is "<message>"

    Examples:
      | query          | message                                    |
      | sortBy=quantity | Invalid sortBy value. Allowed: name, price |
      | sortDir=up     | Invalid sortDir value. Allowed: asc, desc  |

  @M06-API-06
  Scenario Outline: Verify Guest gets a 400 for out-of-range page or size, and an empty list past the last page, when paging the plant list
    Given these plants exist:
      | name   | category       | price | quantity |
      | Agave  | Indoor > Palms | 15.00 | 10       |
      | Bamboo | Indoor > Palms | 30.00 | 10       |
      | Cedar  | Indoor > Ferns | 45.00 | 10       |
    When a Guest requests the plant list with "<query>"
    Then the response status is <status>
    And <check>

    Examples:
      | query    | status | check                                                  |
      | page=0   | 400    | the response message is "Page must be 1 or greater"     |
      | size=0   | 400    | the response message is "Size must be between 1 and 100" |
      | size=101 | 400    | the response message is "Size must be between 1 and 100" |
      | size=100 | 200    | the response message is "Plants retrieved successfully" |
      | page=999 | 200    | the results are empty                                  |

  @M06-API-07
  Scenario: Verify Guest sees the category path, price and stock status when requesting one plant by ID
    Given these plants exist:
      | name        | category       | price | quantity |
      | Boston Fern | Indoor > Ferns | 12.5  | 3        |
    When a Guest requests the plant "Boston Fern" by its ID
    Then the response status is 200
    And the plant details are name "Boston Fern", category path "Indoor > Ferns", price "12.50", stock label "Only 3 left" and available quantity 3

  @M06-API-08
  Scenario: Verify Guest gets 404 "Plant not found" when requesting a plant ID that does not exist
    When a Guest requests the plant with ID 99999
    Then the response status is 404
    And the response is not successful with the message "Plant not found"

  @M06-API-09
  Scenario: Verify Guest gets main categories with their sub-categories when requesting the public category list
    Given these categories exist: "Indoor > Ferns", "Indoor > Palms" and "Outdoor > Desert"
    When a Guest requests the public category list
    Then the response status is 200
    And "Indoor" is listed with the sub-categories "Ferns, Palms"
    And "Outdoor" is listed with the sub-categories "Desert"
    And no sub-category is listed as a main category
