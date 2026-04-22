@assignment-master-controller
Feature: Automation for assignment-master-controller

    Background: User Authentication
	    Given user sets "https://apiexamination.hartron.org.in/athena/authenticate" as base url
	    And user sets request body for "auth"
	    When user hits "post" request
	    Then user saves the value of "data.jwttoken" as "Authorization" variable

	  Scenario: deleteAssignmentById - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "deleteAssignmentByIdUsingDELETE_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "delete" request
	    Then user verifies 200 is the response code
	    And user verifies "OK" is the response message

	  Scenario: deleteAssignmentById - Response 204
	    Given user sets "base_uri" as base uri
	    And user sets "deleteAssignmentByIdUsingDELETE_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "delete" request
	    Then user verifies 204 is the response code
	    And user verifies "No Content" is the response message

	  Scenario: deleteAssignmentById - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "deleteAssignmentByIdUsingDELETE_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "delete" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: deleteAssignmentById - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "deleteAssignmentByIdUsingDELETE_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "delete" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: getAllActiveAssignments - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "getAllActiveAssignmentsUsingGET_base_path" as base path
	    When user hits "get" request
	    Then user verifies 200 is the response code
	    And user verifies "OK" is the response message

	  Scenario: getAllActiveAssignments - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "getAllActiveAssignmentsUsingGET_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    When user hits "get" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: getAllActiveAssignments - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "getAllActiveAssignmentsUsingGET_base_path" as base path
	    When user hits "get" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: getAllActiveAssignments - Response 404
	    Given user sets "base_uri" as base uri
	    And user sets "getAllActiveAssignmentsUsingGET_base_path" as base path
	    When user hits "get" request
	    Then user verifies 404 is the response code
	    And user verifies "Not Found" is the response message

	  Scenario: getAllAssignment - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "getAllAssignmentUsingGET_base_path" as base path
	    When user hits "get" request
	    Then user verifies 200 is the response code
	    And user verifies "OK" is the response message

	  Scenario: getAllAssignment - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "getAllAssignmentUsingGET_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    When user hits "get" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: getAllAssignment - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "getAllAssignmentUsingGET_base_path" as base path
	    When user hits "get" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: getAllAssignment - Response 404
	    Given user sets "base_uri" as base uri
	    And user sets "getAllAssignmentUsingGET_base_path" as base path
	    When user hits "get" request
	    Then user verifies 404 is the response code
	    And user verifies "Not Found" is the response message

	  Scenario: getAllAssignmentCourses - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "getAllAssignmentCoursesUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "get" request
	    Then user verifies 200 is the response code
	    And user verifies "OK" is the response message

	  Scenario: getAllAssignmentCourses - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "getAllAssignmentCoursesUsingGET_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "get" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: getAllAssignmentCourses - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "getAllAssignmentCoursesUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "get" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: getAllAssignmentCourses - Response 400 for required assignmentMasterId
	    Given user sets "base_uri" as base uri
	    And user sets "getAllAssignmentCoursesUsingGET_base_path" as base path
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllAssignmentCourses - Response 400 for "assignmentMasterId" key changed to String
	    Given user sets "base_uri" as base uri
	    And user sets "getAllAssignmentCoursesUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to abc
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllAssignmentCourses - Response 400 for "assignmentMasterId" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "getAllAssignmentCoursesUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to true
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	    When user sets following query parameters: 
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 200 is the response code
	    And user verifies "OK" is the response message

	  Scenario: getAllPaginatedAssignments - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    When user sets following query parameters: 
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: getAllPaginatedAssignments - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	    When user sets following query parameters: 
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: getAllPaginatedAssignments - Response 400 for required isActive
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	    When user sets following query parameters: 
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for "isActive" key changed to Integer
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"isActive" |  1 |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for "isActive" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"isActive" |  true |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for required pageNumber
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	    When user sets following query parameters: 
	       |"isActive" |  "isActive" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for "pageNumber" key changed to String
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"pageNumber" |  abc |
	       |"isActive" |  "isActive" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for "pageNumber" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"pageNumber" |  true |
	       |"isActive" |  "isActive" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for required pageSize
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	    When user sets following query parameters: 
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for "pageSize" key changed to String
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"pageSize" |  abc |
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for "pageSize" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"pageSize" |  true |
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"searchParam" |  "searchParam" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for required searchParam
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	    When user sets following query parameters: 
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for "searchParam" key changed to Integer
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"searchParam" |  1 |
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for "searchParam" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"searchParam" |  true |
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"sectionTypeId" |  "sectionTypeId" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for required sectionTypeId
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	    When user sets following query parameters: 
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for "sectionTypeId" key changed to String
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"sectionTypeId" |  abc |
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAllPaginatedAssignments - Response 400 for "sectionTypeId" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "getAllPaginatedAssignmentsUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"sectionTypeId" |  true |
	       |"isActive" |  "isActive" |
	       |"pageNumber" |  "pageNumber" |
	       |"pageSize" |  "pageSize" |
	       |"searchParam" |  "searchParam" |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAssignmentById - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "getAssignmentByIdUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "get" request
	    Then user verifies 200 is the response code
	    And user verifies "OK" is the response message

	  Scenario: getAssignmentById - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "getAssignmentByIdUsingGET_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "get" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: getAssignmentById - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "getAssignmentByIdUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "get" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: getAssignmentById - Response 400 for required assignmentMasterId
	    Given user sets "base_uri" as base uri
	    And user sets "getAssignmentByIdUsingGET_base_path" as base path
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAssignmentById - Response 400 for "assignmentMasterId" key changed to String
	    Given user sets "base_uri" as base uri
	    And user sets "getAssignmentByIdUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to abc
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getAssignmentById - Response 400 for "assignmentMasterId" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "getAssignmentByIdUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to true
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getCourseAssociatedAssignments - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "getCourseAssociatedAssignmentsUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "get" request
	    Then user verifies 200 is the response code
	    And user verifies "OK" is the response message

	  Scenario: getCourseAssociatedAssignments - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "getCourseAssociatedAssignmentsUsingGET_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "get" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: getCourseAssociatedAssignments - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "getCourseAssociatedAssignmentsUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "get" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: getCourseAssociatedAssignments - Response 400 for required assignmentMasterId
	    Given user sets "base_uri" as base uri
	    And user sets "getCourseAssociatedAssignmentsUsingGET_base_path" as base path
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getCourseAssociatedAssignments - Response 400 for "assignmentMasterId" key changed to String
	    Given user sets "base_uri" as base uri
	    And user sets "getCourseAssociatedAssignmentsUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to abc
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: getCourseAssociatedAssignments - Response 400 for "assignmentMasterId" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "getCourseAssociatedAssignmentsUsingGET_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to true
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: checkAssignmentName - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "checkAssignmentNameUsingGET_base_path" as base path
	    When user sets following query parameters: 
	       |"assignmentName" |  "assignmentName" |
	    When user hits "get" request
	    Then user verifies 200 is the response code
	    And user verifies "OK" is the response message

	  Scenario: checkAssignmentName - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "checkAssignmentNameUsingGET_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    When user sets following query parameters: 
	       |"assignmentName" |  "assignmentName" |
	    When user hits "get" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: checkAssignmentName - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "checkAssignmentNameUsingGET_base_path" as base path
	    When user sets following query parameters: 
	       |"assignmentName" |  "assignmentName" |
	    When user hits "get" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: checkAssignmentName - Response 400 for required assignmentName
	    Given user sets "base_uri" as base uri
	    And user sets "checkAssignmentNameUsingGET_base_path" as base path
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: checkAssignmentName - Response 400 for "assignmentName" key changed to Integer
	    Given user sets "base_uri" as base uri
	    And user sets "checkAssignmentNameUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"assignmentName" |  1 |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: checkAssignmentName - Response 400 for "assignmentName" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "checkAssignmentNameUsingGET_base_path" as base path
	     When user sets following query parameters: 
	       |"assignmentName" |  true |
	    When user hits "get" request
	    Then user verifies 400 is the response code

	  Scenario: saveAssignmentDetails - Response 200 for AssignmentMasterDTO
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 200 is the response code

	  Scenario: saveAssignmentDetails - Response 201 for AssignmentMasterDTO
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 201 is the response code

	  Scenario: saveAssignmentDetails - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    And user sets request body for "AssignmentMasterDTO"
	    When user hits "post" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: saveAssignmentDetails - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO"
	    And user sets headers as:
	      | Authorization | "Authorization" |
	    When user hits "post" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_duration_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_duration_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_duration_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_duration_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_duration_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_duration_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentMasterId_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentMasterId_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionTypeId_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionTypeId_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentMasterId_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentMasterId_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentMasterId_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentMasterId_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_string
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_string"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionTypeId_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionTypeId_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_duration_data_type_changed_to_string
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_duration_data_type_changed_to_string"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionTypeId_data_type_changed_to_string
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionTypeId_data_type_changed_to_string"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentMasterId_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentMasterId_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_description_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedDateTime_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionTypeId_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionTypeId_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_statement_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_updatedBy_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_tags_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionTypeId_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionTypeId_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_boolean
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_boolean"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentMasterId_data_type_changed_to_string
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentMasterId_data_type_changed_to_string"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_number
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_number"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_sectionName_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_marks_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdBy_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_object
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentUrl_data_type_changed_to_object"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_integer
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_createdDateTime_data_type_changed_to_integer"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_assignmentName_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_null
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_sectionType_hexCode_data_type_changed_to_null"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: saveAssignmentDetails - Response 404 for assignmentDtoAssignmentMasterDTO_negative_invalid_data_type_for_duration_data_type_changed_to_array
	    Given user sets "base_uri" as base uri
	    And user sets "saveAssignmentDetailsUsingPOST_base_path" as base path
	    And user sets request body for "AssignmentMasterDTO_negative_invalid_data_type_for_duration_data_type_changed_to_array"
	    And user sets headers as:
	      | Content-Type | application/json |
	    When user hits "post" request
	    Then user verifies 404 is the response code

	  Scenario: updateIsAssignmentActive - Response 200
	    Given user sets "base_uri" as base uri
	    And user sets "updateIsAssignmentActiveUsingPUT_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user sets path parameter "isActive" to "isActive"
	    When user hits "put" request
	    Then user verifies 200 is the response code
	    And user verifies "OK" is the response message

	  Scenario: updateIsAssignmentActive - Response 201
	    Given user sets "base_uri" as base uri
	    And user sets "updateIsAssignmentActiveUsingPUT_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user sets path parameter "isActive" to "isActive"
	    When user hits "put" request
	    Then user verifies 201 is the response code
	    And user verifies "Created" is the response message

	  Scenario: updateIsAssignmentActive - Response 401
	    Given user sets "base_uri" as base uri
	    And user sets "updateIsAssignmentActiveUsingPUT_base_path" as base path
	    And user sets headers as:
	      | Authorization | abcd |
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user sets path parameter "isActive" to "isActive"
	    When user hits "put" request
	    Then user verifies 401 is the response code
	    And user verifies "Unauthorized" is the response message

	  Scenario: updateIsAssignmentActive - Response 403
	    Given user sets "base_uri" as base uri
	    And user sets "updateIsAssignmentActiveUsingPUT_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user sets path parameter "isActive" to "isActive"
	    When user hits "put" request
	    Then user verifies 403 is the response code
	    And user verifies "Forbidden" is the response message

	  Scenario: updateIsAssignmentActive - Response 400 for required assignmentMasterId
	    Given user sets "base_uri" as base uri
	    And user sets "updateIsAssignmentActiveUsingPUT_base_path" as base path
	    When user sets path parameter "isActive" to "isActive"
	    When user hits "put" request
	    Then user verifies 400 is the response code

	  Scenario: updateIsAssignmentActive - Response 400 for "assignmentMasterId" key changed to String
	    Given user sets "base_uri" as base uri
	    And user sets "updateIsAssignmentActiveUsingPUT_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to abc
	    When user sets path parameter "isActive" to "isActive"
	    When user hits "put" request
	    Then user verifies 400 is the response code

	  Scenario: updateIsAssignmentActive - Response 400 for "assignmentMasterId" key changed to Boolean
	    Given user sets "base_uri" as base uri
	    And user sets "updateIsAssignmentActiveUsingPUT_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to true
	    When user sets path parameter "isActive" to "isActive"
	    When user hits "put" request
	    Then user verifies 400 is the response code

	  Scenario: updateIsAssignmentActive - Response 400 for required isActive
	    Given user sets "base_uri" as base uri
	    And user sets "updateIsAssignmentActiveUsingPUT_base_path" as base path
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "put" request
	    Then user verifies 400 is the response code

	  Scenario: updateIsAssignmentActive - Response 400 for "isActive" key changed to String
	    Given user sets "base_uri" as base uri
	    And user sets "updateIsAssignmentActiveUsingPUT_base_path" as base path
	    When user sets path parameter "isActive" to abc
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "put" request
	    Then user verifies 400 is the response code

	  Scenario: updateIsAssignmentActive - Response 400 for "isActive" key changed to Integer
	    Given user sets "base_uri" as base uri
	    And user sets "updateIsAssignmentActiveUsingPUT_base_path" as base path
	    When user sets path parameter "isActive" to 1
	    When user sets path parameter "assignmentMasterId" to "assignmentMasterId"
	    When user hits "put" request
	    Then user verifies 400 is the response code
