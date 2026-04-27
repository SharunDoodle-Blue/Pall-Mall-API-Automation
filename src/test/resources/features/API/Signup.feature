@signup
Feature: Signup API Validation

# =========================================================
# 🔵 SMOKE TESTS (Critical path only)
# =========================================================

@smoke @regression
Scenario: TC_Signup_001 - Verify successful signup with valid data
Given user sends signup request
| email     | password        | role   | name     | phoneNumber | dob         |
| [random]  | StrongP@ssw0rd! | DOCTOR | [random] | [random]    | [random]    |
Then status code should be 201
And response should contain valid success data


# =========================================================
# 🟢 SANITY TESTS (Core validations)
# =========================================================

@sanity @regression 
Scenario: TC_Signup_002 - Verify signup fails with duplicate email
Given user sends signup request
| email              | password        | role   | name     | phoneNumber | dob         |
| duplicate@test.com | StrongP@ssw0rd! | DOCTOR | John     | 9876543210  | 2000-01-01  |
Then status code should be 409
And response should contain error message "User with this email already exists"


@sanity @regression
Scenario: TC_Signup_003 - Verify signup fails when email is missing
Given user sends signup request
| email | password        | role   | name | phoneNumber | dob         |
|       | StrongP@ssw0rd! | DOCTOR | John | 9876543210  | 2000-01-01  |
Then status code should be 400
And response should contain error message "Please provide a valid email address"


@sanity @regression
Scenario: TC_Signup_004 - Verify signup fails when password is missing
Given user sends signup request
| email           | password | role   | name | phoneNumber | dob         |
| test@gmail.com  | [EMPTY]  | DOCTOR | John | 9876543210  | 2000-01-01  |
Then status code should be 400
And response should contain error message "Password must be at least 8 characters long"


# =========================================================
# 🟠 REGRESSION TESTS (Full coverage)
# =========================================================

@regression
Scenario: TC_Signup_005 - Verify invalid email format
Given user sends signup request
| email        | password        | role   | name | phoneNumber | dob         |
| invalidemail | StrongP@ssw0rd! | DOCTOR | John | 9876543210  | 2000-01-01  |
Then status code should be 400
And response should contain error message "Please provide a valid email address"


@regression
Scenario: TC_Signup_006 - Verify weak password
Given user sends signup request
| email           | password | role   | name | phoneNumber | dob         |
| test@gmail.com  | 12345    | DOCTOR | John | 9876543210  | 2000-01-01  |
Then status code should be 400
And response should contain error message "Password must be at least 8 characters long"


@regression
Scenario: TC_Signup_007 - Verify invalid phone number (short)
Given user sends signup request
| email           | password        | role   | name | phoneNumber | dob         |
| test@gmail.com  | StrongP@ssw0rd! | DOCTOR | John | 123         | 2000-01-01  |
Then status code should be 400
And response should contain error message "Phone number must be exactly 10 digits"


@regression 
Scenario: TC_Signup_008 - Verify invalid phone number (alphabets)
Given user sends signup request
| email           | password        | role   | name | phoneNumber | dob         |
| test@gmail.com  | StrongP@ssw0rd! | DOCTOR | John | abcdefghij  | 2000-01-01  |
Then status code should be 400
And response should contain error message "Phone number must be exactly 10 digits"


@regression @test
Scenario: TC_Signup_009 - Verify invalid role
Given user sends signup request
| email     | password        | role   | name     | phoneNumber | dob         |
| [random]  | StrongP@ssw0rd! | invalid | [random] | [random]    | [random]    |
Then status code should be 400
And response should contain error messages
|role must be one of the following values: ADMIN, DOCTOR, NURSE, PATIENT, MANAGER, SURGEON, COORDINATOR, MARKETING|


@regression
Scenario: TC_Signup_010 - Verify SQL injection attempt
Given user sends signup request
| email         | password         | role   | name | phoneNumber | dob         |
| ' OR '1'='1   | StrongP@ssw0rd!  | DOCTOR | John | 9876543210  | 2000-01-01  |
Then status code should be 400
And response should contain error message "Please provide a valid email address"


# =========================================================
# 🔴 ADVANCED NEGATIVE TESTING
# =========================================================

@regression
Scenario: TC_Signup_011 - Verify empty string inputs
Given user sends signup request
| email | password | role | name | phoneNumber | dob |
| ""    | ""       | ""   | ""   | ""          | ""  |
Then status code should be 400
And response should contain error messages 
|Please provide a valid email address|
|Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character|
|Password must be at least 8 characters long|
|role must be one of the following values: ADMIN, DOCTOR, NURSE, PATIENT, MANAGER, SURGEON, COORDINATOR, MARKETING|
|Phone number must be exactly 10 digits|
|DOB must be in format YYYY-MM-DD  |

@regression 
Scenario: TC_Signup_012 - Verify extremely long input values
Given user sends signup request
| email               | password        | role   | name                                                                 | phoneNumber | dob         |
| [LONG_EMAIL]        | StrongP@ssw0rd! | DOCTOR | [LONG_NAME]| 9876543210  | 2000-01-01  |
Then status code should be 400


@regression
Scenario: TC_Signup_013 - Verify invalid DOB format
Given user sends signup request
| email           | password        | role   | name | phoneNumber | dob        |
| test@gmail.com  | StrongP@ssw0rd! | DOCTOR | John | 9876543210  | 15-08-2000 |
Then status code should be 400
And response should contain error message "DOB must be in format YYYY-MM-DD"


@regression
Scenario: TC_Signup_014 - Verify future DOB
Given user sends signup request
| email     | password        | role   | name     | phoneNumber | dob         |
| [random]  | StrongP@ssw0rd! | DOCTOR | [random] | [random]    | [FUTURE_DOB]   |
Then status code should be 400
And response should contain error message "dob cannot be in future"


@regression 
Scenario: TC_Signup_015 - Verify special characters in name
Given user sends signup request
| email           | password        | role   | name        | phoneNumber | dob         |
| test@gmail.com  | StrongP@ssw0rd! | DOCTOR | @@@###$$$   | 9876543210  | 2000-01-01  |
Then status code should be 400
And response should contain error message "Duplicate entry - record already exists"


@regression
Scenario: TC_Signup_016 - Verify API behavior with missing headers
Given user sends signup request without headers
| email          | password        | role   | name | phoneNumber | dob         |
| test@gmail.com | StrongP@ssw0rd! | DOCTOR | John | 9876543210  | 2000-01-01  |
Then status code should be 400