@GenerateAuthenticationToken
Feature: Automation for Generate Authentication Token

	  Scenario: Generate Authentication Token - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "authorizeUser_base_path" as base path
	   When user sets following query parameters: 
	   |username | TestUser |
	    When user sets header "token_valid" to "true"
	    When user hits "get" request
	    Then user verifies 200 is the response code
	    And user verifies "Successful operation" is the response message

	  Scenario: Generate Authentication Token - Response 400
	    Given user sets "base_uri" as base uri
	    And user sets "authorizeUser_base_path" as base path
	    When user hits "get" request
	    Then user verifies 400 is the response code
	    And user verifies "Failed operation" is the response message
