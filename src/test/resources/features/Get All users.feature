@GetAllusers
Feature: Automation for Get All users

    Background: User Authentication
      Given the user is authenticated

	  Scenario: Get All users - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "getAllUsers_base_path" as base path
	    When user sets header "token" to "AuthToken"
	    When user hits "get" request
	    Then user verifies 200 is the response code
	    And user verifies "successful operation" is the response message

	  Scenario: Get All users - Response 400
	    Given user sets "base_uri" as base uri
	    And user sets "getAllUsers_base_path" as base path
	    When user hits "get" request
	    Then user verifies 400 is the response code
	    And user verifies "unsuccessful operation" is the response message

	  Scenario: Get All users - Response 415
	    Given user sets "base_uri" as base uri
	    And user sets "getAllUsers_base_path" as base path
	    And user sets headers as:
	      | Content-Type | video/x-msvideo |
	    When user hits "get" request
	    Then user verifies 415 is the response code
	    And user verifies "unsupported content-type" is the response message
