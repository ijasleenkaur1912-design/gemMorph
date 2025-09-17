@admin-report-controller
Feature: Automation for admin-report-controller

    Background: User Authentication
	    Given user sets "https://apiexamination.hartron.org.in/athena/authenticate" as base url
	    And user sets request body for "auth"
	    When user hits "post" request
	    Then user saves the value of "data.jwttoken" as "Authorization" variable

	  Scenario: post - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "postUsingPOST_base_path" as base path
	    When user sets path parameter "id" to "id"
	    When user hits "post" request
	    Then user verifies 200 is the response code
	    And user verifies "OK" is the response message

	  Scenario: post - Response 201
	    Given user sets "base_uri" as base uri
	    And user sets "postUsingPOST_base_path" as base path
	    When user sets path parameter "id" to "id"
	    When user hits "post" request
	    Then user verifies 201 is the response code
	    And user verifies "Created" is the response message

	  Scenario: post - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "postUsingPOST_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    When user sets path parameter "id" to "id"
	    When user hits "post" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: post - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "postUsingPOST_base_path" as base path
	    When user sets path parameter "id" to "id"
	    When user hits "post" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: post - Response 400 for required id
	    Given user sets "base_uri" as base uri
	    And user sets "postUsingPOST_base_path" as base path
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: post - Response 400 for "id" key changed to String
	    Given user sets "base_uri" as base uri
	    And user sets "postUsingPOST_base_path" as base path
	    When user sets path parameter "id" to abc
	    When user hits "post" request
	    Then user verifies 400 is the response code

	  Scenario: post - Response 400 for "id" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "postUsingPOST_base_path" as base path
	    When user sets path parameter "id" to true
	    When user hits "post" request
	    Then user verifies 400 is the response code
