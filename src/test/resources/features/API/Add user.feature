@adduser
Feature: Add-user API Tests

Scenario Outline: Verify successful POST request to Add-user 
    Given the user send post request to Add-user service endpoint
|email|firstName|lastName|role|department|password|phoneNumber|twoFaEnabled|sendWelcomeEmail|additionalNotes|
|<email>|<firstName>|<lastName>|<role>|<department>|<password>|<phoneNumber>|<twoFaEnabled>|<sendWelcomeEmail>|<additionalNotes>|
    Then the user should get status code for Add-user endpoint as 201
    And the user verify the success schema of the response returned as expected for Add-user service endpoint
    And the user verify the success response body should contain valid data for Add-user service endpoint
Examples:
|email|firstName|lastName|role|department|password|phoneNumber|twoFaEnabled|sendWelcomeEmail|additionalNotes|
|admin123@gmail.com|John|Doe|95|103|Password@123|+91 8015888091|true|true|He is a doctor with 3 years of experience|

Scenario Outline: Verify error response for POST request to Add-user
    Given the user send post request to Add-user service endpoint
|email|firstName|lastName|role|department|password|phoneNumber|twoFaEnabled|sendWelcomeEmail|additionalNotes|
|<email>|<firstName>|<lastName>|<role>|<department>|<password>|<phoneNumber>|<twoFaEnabled>|<sendWelcomeEmail>|<additionalNotes>|
   Then the user should get status code for Add-user endpoint as 401
    And the user verify the error schema of the response returned as expected for Add-user service endpoint
    And the user verify the error response body should contain valid data for Add-user service endpoint with <errorCode> and <errorMessage>
Examples:
|email|firstName|lastName|role|department|password|phoneNumber|twoFaEnabled|sendWelcomeEmail|additionalNotes|errorCode|errorMessage|
|admin123@gmail.com|John|Doe|95|103|Password@123|+91 8015888091|true|true|He is a doctor with 3 years of experience|ALREADY_EXISTS|An account with this email already exists|

