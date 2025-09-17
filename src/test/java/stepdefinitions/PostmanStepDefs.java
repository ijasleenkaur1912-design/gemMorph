package stepdefinitions;

import com.gemini.postman.runner.Run;
import com.gemini.postman.utils.PostmanToRestAssured;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.cucumber.java.en.Given;
import io.restassured.specification.RequestSpecification;
import net.serenitybdd.core.Serenity;
import net.serenitybdd.core.annotations.events.BeforeScenario;
import net.serenitybdd.core.environment.EnvironmentSpecificConfiguration;
import net.serenitybdd.rest.SerenityRest;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import net.thucydides.core.environment.SystemEnvironmentVariables;
import net.thucydides.core.util.EnvironmentVariables;
import org.junit.Assert;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static net.serenitybdd.rest.SerenityRest.given;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.lessThan;

public class PostmanStepDefs {

    static final EnvironmentVariables variables = SystemEnvironmentVariables.createEnvironmentVariables();

    public Map<String,String> tokenHeader = new HashMap<>();
    static Map<String,String> requestValues = new HashMap<>();

    private RequestSpecification request = SerenityRest.given();
    private Response response;
    public static String filePath = "C:\\Users\\jasleen.multani\\Downloads\\GemMorph\\poc-gemmorph-master\\src\\test\\resources\\requestbodies\\integ_data.json";

    @BeforeScenario
    public void resetRequest()
    {
        request = SerenityRest.given();
        System.out.println(request.log().all());
    }
    @When("user sets headers as:$")
    public void userSetsHeadersAs(DataTable headersTable) {
        request = request.headers(headersTable.asMap());
//        request = SerenityRest.given().headers(headersTable.asMap());
        System.out.println("Headers " + headersTable.asMap());
    }

    @Given("the user is authenticated")
    public void authorization() {
        // Load properties
        Properties properties = new Properties();
        InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");
        try {
            properties.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Authenticate and get the token
        String baseUri = EnvironmentSpecificConfiguration.from(variables).getProperty("base_uri");
        String authUrl = properties.getProperty("authUrl");
        String tokenPath = properties.getProperty("tokenPath");

        response = SerenityRest.given()
                .baseUri(baseUri)
                .basePath(authUrl)
                .queryParam("username", "TestUser")
                .header("token_valid", true)
                .log().all()
                .when().get();

        // Check response
        response.prettyPrint();
        if (response.getStatusCode() != 200) {
            throw new RuntimeException("Authentication failed with status code: " + response.getStatusCode());
        }

        // Retrieve auth token
        String authToken = response.jsonPath().getString(tokenPath);
        if (authToken == null || authToken.isEmpty()) {
            throw new RuntimeException("Failed to retrieve auth token from response.");
        }
        tokenHeader.put("AuthToken", authToken);

        // Ensure the request is reset with the token header
        resetRequest();
        request.header("AuthToken", authToken);
    }

    @Given("^user sets \"([^\"]*)\" as base uri$")
    public void setBaseURI(String baseURI) {
        // Use the existing request object
        String uri = EnvironmentSpecificConfiguration.from(variables).getProperty(baseURI);
        request.baseUri(uri);
        System.out.println("base URI " + uri);
    }

    @Given("^user sets \"([^\"]*)\" as base url$")
    public void setBaseURL(String baseURI) {
        // Use the existing request object
        request.baseUri(baseURI);
        System.out.println("base URI " + baseURI);
    }

    @And("^user sets \"([^\"]*)\" as base path$")
    public void setPath(String path) {
        String resolvedPath = EnvironmentSpecificConfiguration.from(variables).getProperty(path);
        // Handle dynamic path resolution
        request.basePath(resolvedPath);
        System.out.println("Path " + resolvedPath);
    }

// Further request manipulation methods remain unchanged...

    @And("^user sets path parameter \"([^\"]*)\" to \"([^\"]*)\"$")
    public void userSetsPathParameter(String paramName, String paramValue) {
        try {
            Properties properties = new Properties();
            InputStream inputStream = Run.class.getClassLoader().getResourceAsStream("config.properties");
            properties.load(inputStream);
            if(properties.containsKey(paramValue)) {
                paramValue = properties.getProperty(paramValue);
            }
        }
        catch (Exception e)
        {
        }
        if (request == null) {
            request = request.pathParam(paramName,paramValue);
      //      request = SerenityRest.given().pathParam(paramName, paramValue);
        } else {
            request = request.pathParam(paramName,paramValue);
     //       request.pathParam(paramName, paramValue);
        }
        System.out.println("Path parameter set: " + paramName + " = " + paramValue);
    }

    @When("user sets header {string} to {string}")
    public void userSetsHeader(String headerName, String headerValue) {
        if(tokenHeader.containsKey(headerValue))
        {
            request = request.header(headerName,tokenHeader.get(headerValue));
            //request = SerenityRest.given().header(headerName, tokenHeader.get(headerValue));
        }
        else if (request == null) {
            request = request.header(headerName,tokenHeader.get(headerValue));
        //    request = SerenityRest.given().header(headerName, headerValue);
        } else {
            request = request.header(headerName,tokenHeader.get(headerValue));
        //    request.header(headerName, headerValue);
        }
        System.out.println("Header set: " + headerName + " = " + headerValue);
    }

    @And("user sets following query parameters:")
    public void userSetsFollowingQueryParameters(DataTable queryParam) {
        if (request == null) {
            request = request.queryParams(queryParam.asMap());
       //     request = SerenityRest.given().queryParams(queryParam.asMap());
        } else {
            request = request.queryParams(queryParam.asMap());
       //     request.queryParams(queryParam.asMap());
        }
        System.out.println("Query parameters set: " + queryParam.asMap());
    }

    @And("user sets following form data parameters:")
    public void userSetsFollowingFormDataParameters(DataTable formData) {
        if (request == null) {
            request = RestAssured.given().formParams(formData.asMap(String.class, String.class));
        } else {
            request = request.formParams(formData.asMap(String.class, String.class));
        }
        System.out.println("Form data parameters set: " + formData.asMap(String.class, String.class));
    }
    @And("user sets query parameter {string} to {string}")
    public void userSetsQueryParameter(String paramName, String paramValue) {
        if (request == null) {
            request = request.queryParam(paramName,paramValue);
      //      request = SerenityRest.given().queryParam(paramName, paramValue);
        } else {
            request = request.queryParam(paramName,paramValue);
      //      request.queryParam(paramName, paramValue);
        }
        System.out.println("Query parameter set: " + paramName + " = " + paramValue);
    }

    @When("^user hits \"([^\"]*)\" request$")
    public void userSendsGETRequest(String method) {
        switch (method) {
            case "get":
                response = request.log().all().when().get();
                System.out.println("Response " + response.prettyPrint());
                break;
            case "post":
                response = request.when().post();
                System.out.println("Response " + response.prettyPrint());
                break;
            case "patch":
                response = request.when().patch();
                System.out.println("Response " + response.prettyPrint());
                break;
            case "delete":
                response = request.when().delete();
                System.out.println("Response " + response.prettyPrint());
                break;
        }
    }

    @And("sets payload as")
    public void setsPayloadAs(String docString) {
        if (request == null) {
            request = request.body(docString);
    //        request = SerenityRest.given().body(docString);
        } else {
            request = request.body(docString);
    //        request.body(docString);
        }
        System.out.println(docString);
    }

    @And("^user sets request body for \"(.*)\"$")
    public void setsRequestBody(String requestName) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            // Read the JSON data from the file
            StringBuilder jsonStringBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonStringBuilder.append(line);
            }

            // Parse the JSON data
            String jsonString = jsonStringBuilder.toString();
            JsonParser parser = new JsonParser();
            JsonObject jsonObject = parser.parse(jsonString).getAsJsonObject();

            // Extract the request body for the provided requestName
            JsonObject requestBodyObject = jsonObject.getAsJsonObject(requestName);

            // Set the extracted request body
            String requestBody = requestBodyObject.toString();
            if (request == null) {
                request = request.body(requestBody);
      //          request = SerenityRest.given().body(requestBody);
            } else {
                request = request.body(requestBody);
     //           request.body(requestBody);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Then("user verifies {int} is the response code")
    public void theResponseStatusCodeShouldBe(int expectedStatusCode) {
        response.then().statusCode(expectedStatusCode);
    }

    @Then("user verifies {string} is the response message")
    public void responseMessage(String expectedMsg) {
        response.body().toString().contains(expectedMsg);
    }

    @Then("the response time should be less than {long} milliseconds")
    public void theResponseTimeShouldBeLessThanMilliseconds(long time) {
        long actualResponseTime = response.time();
        Assert.assertTrue("Response time is not less than " + time + " milliseconds",
                actualResponseTime < time);
    }

    @Then("the response should contain the property {string}")
    public void theResponseShouldContainTheProperty(String propertyName) {
        Assert.assertTrue("Response does not contain the property: " + propertyName,
                response.prettyPrint().contains(propertyName));
    }

    @Then("^user verifies response is of type \"(.*)\" and contains \"(.*)\" property$")
    public void theResponseShouldBeOfTypeAndContainsAProperty(String objectType, String propertyName) {
        response.then().assertThat().body("instanceOf", equalTo(objectType));
        response.then().assertThat().body("$", hasKey(propertyName));
    }

    @Then("the response should contain a non-empty {string} property {string}")
    public void theResponseShouldContainANonEmptyProperty(String propertyType, String propertyName) {
        response.then().assertThat().body("$", hasKey(propertyName));
        response.then().assertThat().body(propertyName, not(isEmptyOrNullString()));
    }

    @Then("the response should contain a {string} property {string}")
    public void theResponseShouldContainAProperty(String propertyType, String propertyName) {
        response.then().assertThat().body("$", hasKey(propertyName));
    }

    @Then("the authentication token is set to {string}")
    public void theAuthenticationTokenIsSetTo(String expectedToken) {
        // Assuming you have stored the auth token in a variable
        String actualToken = response.jsonPath().getString("authToken");
        assertThat(actualToken, equalTo(expectedToken));
    }

    @Then("the Content-Type header should be {string}")
    public void verifyContentTypeHeaderIsPresent(String contentType) {
        Assert.assertTrue("Content-Type header is not present in the response",
                response.getContentType().contains(contentType));
    }

    @Then("user verifies {string} property is not null")
    public void verifyIdInResponseIsNotNull(String key) {
        Assert.assertNotNull("ID in the response is null",
                response.getBody().jsonPath().get(key));
    }

    @Then("the response should not contain sensitive information like {string}")
    public void verifyResponseDoesNotContainSensitiveInformation(String key) {
        String responseBody = response.getBody().asString();
        Assert.assertFalse("Response contains sensitive information",
                responseBody.contains("password") || responseBody.contains("secret"));
    }

    @Then("user saves the value of {string} as {string} variable")
    public void storeKey(String value, String key) {
        String valueOfKey = response.jsonPath().get(value).toString();
        requestValues.put(key, valueOfKey);
        Serenity.setSessionVariable(key).to(valueOfKey);
    }
}
