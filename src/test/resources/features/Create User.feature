@CreateUser
Feature: Automation for Create User

    Background: User Authentication
      Given the user is authenticated

	  Scenario: Create User - Response 200 for CreateUserFullSchema
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_firstName
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_firstName"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_boolean_as_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_boolean_as_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_address_geo_lat
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_address_geo_lat"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_address_geo_lng
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_address_geo_lng"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_above_minLength_limit_for_username
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_above_minLength_limit_for_username"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_null_as_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_null_as_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_address_geo
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_address_geo"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_below_maxLength_limit_for_address_suite
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_below_maxLength_limit_for_address_suite"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_above_minimum_limit_for_address_geo_lat
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_above_minimum_limit_for_address_geo_lat"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_below_maxLength_limit_for_username
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_below_maxLength_limit_for_username"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_age
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_age"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_password
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_password"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_invalid_as_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_invalid_as_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_at_minimum_limit_for_address_geo_lat
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_at_minimum_limit_for_address_geo_lat"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_above_minimum_limit_for_address_geo_lng
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_above_minimum_limit_for_address_geo_lng"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_below_minLength_limit_for_address_zipcode
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_below_minLength_limit_for_address_zipcode"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_below_minLength_limit_for_username
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_below_minLength_limit_for_username"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_above_minLength_limit_for_address_zipcode
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_above_minLength_limit_for_address_zipcode"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_above_minimum_limit_for_age
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_above_minimum_limit_for_age"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_long_as_email_address
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_long_as_email_address"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_below_minimum_limit_for_address_geo_lng
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_below_minimum_limit_for_address_geo_lng"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_at_maximum_limit_for_address_geo_lng
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_at_maximum_limit_for_address_geo_lng"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_below_minimum_limit_for_age
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_below_minimum_limit_for_age"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_below_minimum_limit_for_address_geo_lat
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_below_minimum_limit_for_address_geo_lat"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_address_zipcode
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_address_zipcode"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_at_minLength_limit_for_address_zipcode
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_at_minLength_limit_for_address_zipcode"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_at_minimum_limit_for_age
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_at_minimum_limit_for_age"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_above_maximum_limit_for_address_geo_lng
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_above_maximum_limit_for_address_geo_lng"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_above_maxLength_limit_for_address_zipcode
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_above_maxLength_limit_for_address_zipcode"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_at_maxLength_limit_for_username
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_at_maxLength_limit_for_username"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_at_minLength_limit_for_address_suite
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_at_minLength_limit_for_address_suite"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_at_maximum_limit_for_age
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_at_maximum_limit_for_age"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_address_street
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_address_street"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_lastName
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_lastName"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_above_maximum_limit_for_address_geo_lat
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_above_maximum_limit_for_address_geo_lat"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_below_maximum_limit_for_age
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_below_maximum_limit_for_age"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_username
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_username"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_below_minLength_limit_for_address_suite
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_below_minLength_limit_for_address_suite"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_at_maxLength_limit_for_address_suite
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_at_maxLength_limit_for_address_suite"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_at_minimum_limit_for_address_geo_lng
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_at_minimum_limit_for_address_geo_lng"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_below_maximum_limit_for_address_geo_lng
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_below_maximum_limit_for_address_geo_lng"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_number_as_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_number_as_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_above_maximum_limit_for_age
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_above_maximum_limit_for_age"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_below_maxLength_limit_for_address_zipcode
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_below_maxLength_limit_for_address_zipcode"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_at_maxLength_limit_for_address_zipcode
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_at_maxLength_limit_for_address_zipcode"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_address_city
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_address_city"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_below_maximum_limit_for_address_geo_lat
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_below_maximum_limit_for_address_geo_lat"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_at_maximum_limit_for_address_geo_lat
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_at_maximum_limit_for_address_geo_lat"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_empty_as_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_empty_as_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_above_minLength_limit_for_address_suite
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_above_minLength_limit_for_address_suite"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_address_suite
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_address_suite"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserFullSchema_positive_corner_case_at_minLength_limit_for_username
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_positive_corner_case_at_minLength_limit_for_username"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_above_maxLength_limit_for_username
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_above_maxLength_limit_for_username"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_mandatory_key_removed_address
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_mandatory_key_removed_address"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserFullSchema_negative_corner_case_above_maxLength_limit_for_address_suite
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserFullSchema_negative_corner_case_above_maxLength_limit_for_address_suite"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 200 for CreateUserPartialSchema
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserPartialSchema"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: Create User - Response 400 for CreateUserPartialSchema_number_as_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserPartialSchema_number_as_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserPartialSchema_long_as_email_address
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserPartialSchema_long_as_email_address"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserPartialSchema_empty_as_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserPartialSchema_empty_as_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserPartialSchema_mandatory_key_removed_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserPartialSchema_mandatory_key_removed_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserPartialSchema_mandatory_key_removed_username
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserPartialSchema_mandatory_key_removed_username"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserPartialSchema_boolean_as_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserPartialSchema_boolean_as_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserPartialSchema_mandatory_key_removed_password
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserPartialSchema_mandatory_key_removed_password"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserPartialSchema_invalid_as_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserPartialSchema_invalid_as_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: Create User - Response 400 for CreateUserPartialSchema_null_as_email
	    Given user sets "base_uri" as base uri
	    And user sets "createUser_base_path" as base path
	    And user sets request body for "CreateUserPartialSchema_null_as_email"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user sets header "token" to "AuthToken"
	    When user hits "post" request
	    Then user verifies 400 is the response code
