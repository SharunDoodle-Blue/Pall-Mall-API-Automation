@login
Feature: Login API Validation

# =========================================================
# 🔵 SMOKE TESTS (Critical path only)
# =========================================================

@smoke @regression
Scenario: TC_Login_001 - Verify successful login with valid credentials
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|[RANDOM]|StrongP@ssw0rd!|true|website|
Then the user should get status code for Login endpoint as 201
And the user verify the success schema of the response returned as expected for Login service endpoint
And the user verify the success response body should contain valid data for Login service endpoint

# =========================================================
# 🟢 SANITY TESTS (Core validations)
# =========================================================

@sanity @regression
Scenario: TC_Login_002 - Verify login fails with unregistered email
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|test@gmail.com|StrongP@ssw0rd!|true|website|
Then the user should get status code for Login endpoint as 409
And the user verify the error schema of the response returned as expected for Login service endpoint
And the user verify the error response body should contain error message "User not found"


@sanity @regression
Scenario: TC_Login_003 - Verify login fails when email is missing
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|[EMPTY]|StrongP@ssw0rd!|true|website|
Then the user should get status code for Login endpoint as 400
And the user verify the error schema of the response returned as expected for Login service endpoint
And the user verify the error response body should contain error messages
|email is required|


@sanity @regression
Scenario: TC_Login_004 - Verify login fails when password is missing
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|user739514700@gmail.com|[EMPTY]|true|website|
Then the user should get status code for Login endpoint as 400
And the user verify the error schema of the response returned as expected for Login service endpoint
And the user verify the error response body should contain error messages
|password is required|

# =========================================================
# 🟠 REGRESSION TESTS (Full coverage)
# =========================================================

@regression
Scenario: TC_Login_005 - Verify invalid email format
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|[INVALID_EMAIL]|StrongP@ssw0rd!|true|website|
Then the user should get status code for Login endpoint as 400
And the user verify the error schema of the response returned as expected for Login service endpoint
And the user verify the error response body should contain error message "Please provide a valid email address"


@regression
Scenario: TC_Login_006 - Verify special characters in email
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|[SPECIAL_CHAR_EMAIL]|StrongP@ssw0rd!|true|website|
Then the user should get status code for Login endpoint as 400
And the user verify the error schema of the response returned as expected for Login service endpoint
And the user verify the error response body should contain error message "Invalid email"

    
@regression
Scenario: TC_Login_007 - Verify invalid rememberMe value
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|user739514700@gmail.com|StrongP@ssw0rd!|invalid|website|
Then the user should get status code for Login endpoint as 400
And the user verify the error schema of the response returned as expected for Login service endpoint


@regression
Scenario: TC_Login_008 - Verify invalid device value
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|user739514700@gmail.com|StrongP@ssw0rd!|true|invalid-device|
Then the user should get status code for Login endpoint as 400
And the user verify the error schema of the response returned as expected for Login service endpoint


@regression
Scenario: TC_Login_009 - Verify weak password
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|user739514700@gmail.com|[WEAK_PASSWORD]|true|website|
Then the user should get status code for Login endpoint as 400
And the user verify the error schema of the response returned as expected for Login service endpoint
And the user verify the error response body should contain error message "weak password"


@regression
Scenario: TC_Login_010 - Verify API behavior with missing headers
Given the user send post request to Login service endpoint without headers
|email|password|rememberMe|device|
|user739514700@gmail.com|StrongP@ssw0rd!|true|website|
Then the user should get status code for Login endpoint as 400


# =========================================================
# 🔴 ADVANCED NEGATIVE TESTING
# =========================================================

@regression
Scenario: TC_Login_011 - Verify SQL injection attempt (OR condition)
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|' OR '1'='1|password|true|website|
Then the user should get status code for Login endpoint as 400


@regression
Scenario: TC_Login_012 - Verify SQL injection attempt (DROP TABLE)
Given the user send post request to Login service endpoint
|email|password|rememberMe|device|
|user@gmail.com|'; DROP TABLE users;--|true|website|
Then the user should get status code for Login endpoint as 409
