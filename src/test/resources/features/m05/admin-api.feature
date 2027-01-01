Feature: Admin API test cases

  @m05 @api @m05-api-01
  Scenario: M05-API-01 Dashboard summary matches the category, plant, sales and client lists
    When I execute API case "M05-API-01"

  @m05 @api @m05-api-02
  Scenario: M05-API-02 Missing, invalid and Client tokens are rejected
    When I execute API case "M05-API-02"

  @m05 @api @m05-api-03
  Scenario: M05-API-03 Low stock count matches plant quantities below five
    When I execute API case "M05-API-03"

  @m05 @api @m05-api-04
  Scenario: M05-API-04 Sales total and revenue include the listed sales
    When I execute API case "M05-API-04"

  @m05 @api @m05-api-05
  Scenario: M05-API-05 Client user list excludes Admin accounts
    When I execute API case "M05-API-05"

  @m05 @api @m05-api-06
  Scenario: M05-API-06 Summary counts update when data changes
    When I execute API case "M05-API-06"

  @m05 @api @m05-api-07
  Scenario: M05-API-07 User list returns Client accounts with correct fields paging and order
    When I execute API case "M05-API-07"

  @m05 @api @m05-api-08
  Scenario: M05-API-08 Search is case-insensitive and treats special characters literally
    When I execute API case "M05-API-08"

  @m05 @api @m05-api-09
  Scenario: M05-API-09 User list can be filtered by status
    When I execute API case "M05-API-09"

  @m05 @api @m05-api-10
  Scenario: M05-API-10 Client list supports username and registration date sorting
    When I execute API case "M05-API-10"

  @m05 @api @m05-api-11
  Scenario: M05-API-11 Invalid paging and sorting values return validation errors
    When I execute API case "M05-API-11"

  @m05 @api @m05-api-12
  Scenario: M05-API-12 Deactivation blocks an existing Client session and login
    When I execute API case "M05-API-12"

  @m05 @api @m05-api-13
  Scenario: M05-API-13 Deactivating an inactive Client is rejected
    When I execute API case "M05-API-13"

  @m05 @api @m05-api-14
  Scenario: M05-API-14 Activation does not restore an old Client token
    When I execute API case "M05-API-14"

  @m05 @api @m05-api-15
  Scenario: M05-API-15 Admin and unknown accounts cannot be activated or deactivated
    When I execute API case "M05-API-15"
