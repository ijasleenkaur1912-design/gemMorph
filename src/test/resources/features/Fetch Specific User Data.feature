@FetchSpecificUserData
Feature: Automation for Fetch Specific User Data

    Background: User Authentication
      Given the user is authenticated

	  Scenario: Fetch Specific User Data - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "fetchUserById_base_path" as base path
	    When user sets path parameter "userId" to "userId"
	    When user sets header "token" to "AuthToken"
	    When user hits "get" request
	    Then user verifies 200 is the response code
	    And user verifies "successful operation" is the response message

	  Scenario: Fetch Specific User Data - Response 400
	    Given user sets "base_uri" as base uri
	    And user sets "fetchUserById_base_path" as base path
	    When user hits "get" request
	    Then user verifies 400 is the response code
	    And user verifies "unsuccessful operation" is the response message
