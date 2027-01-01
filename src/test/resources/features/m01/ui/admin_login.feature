@m01 @ui
  Feature: Admin login

    Scenario: Admin login in with valid credentials
      Given the Admin opens the login page
      When the Admin logs in with username "admin" and password "Admin@123"
      Then the Dashboard is displayed

    Scenario: Invalid credentials are rejected
      Given the Admin opens the login page
      When the Admin logs in with username "admin" and password "Wrong@123"
      Then the error "Invalid username or password." is displayed