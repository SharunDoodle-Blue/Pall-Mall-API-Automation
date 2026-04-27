package com.framework.services.baseservices;

import io.restassured.RestAssured;
import io.restassured.filter.session.SessionFilter;
import io.restassured.internal.RequestSpecificationImpl;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.net.URL;
import org.testng.Assert;

import com.framework.utils.FrameworkLogger;


public abstract class BaseWebService {


      protected URL hostAddress;
      protected SessionFilter sessionFilter = new SessionFilter();
     protected RequestSpecification requestSpecification;
      protected Response response;


//      public BaseWebService() {
//
//          if (runConfig == null) {
//              runConfig = new RunConfig();
//          }
//
//
//          if (appConfig == null) {
//             appConfig = new AppConfig(runConfig.env, runConfig.app);
//          }
//
//
//          if (resultAnalysisConfig == null) {
//              resultAnalysisConfig = new ResultAnalysisConfig();
//          }
//
//     }

     public RequestSpecification baseRequestSpec() {
          return RestAssured.given().filter(this.sessionFilter).baseUri(this.hostAddress.toString());
      }

     public void setResponse(Response response) { this.response = response; }



	public Response getResponse() { return this.response; }



	public RequestSpecification getRequestSpecification() { return this.requestSpecification; }



      public Response get(RequestSpecification requestSpecification) {
          FrameworkLogger.info("get " + String.valueOf(this.hostAddress));
         this.requestSpecification = requestSpecification;this.logRequestToReport();
          Response response = (Response) requestSpecification.get();
         this.response = response;
         this.logResponseToReport();
         return response;
      }

      public Response get(RequestSpecification requestSpecification, String endPointURL) {
          String var10000 = String.valueOf(this.hostAddress);
         FrameworkLogger.info("get " + var10000 + " " + endPointURL);
          this.requestSpecification = requestSpecification;
	    this.logRequestToReport(endPointURL);
          Response response = (Response) requestSpecification.get(endPointURL, new Object[0]);
          this.response = response;
          this.logResponseToReport();
      return response;
  }



  public Response getWithoutReport(RequestSpecification requestSpecification, String endPointURL) {
     String var10000 = String.valueOf(this.hostAddress);
      FrameworkLogger.info("get " + var10000 + " " + endPointURL);
      this.requestSpecification = requestSpecification;
      Response response = (Response) requestSpecification.get(endPointURL, new Object[0]);
      this.response = response;
      return response;
  }



 public Response post(RequestSpecification requestSpecification) {
     FrameworkLogger.info("post " + String.valueOf(this.hostAddress));
     this.requestSpecification = requestSpecification;
      this.logRequestToReport();
      Response response = (Response) requestSpecification.post();
     this.response = response;
      this.logResponseToReport();
      return response;
  }



 public Response post(RequestSpecification requestSpecification, String endPointURL) {
     String var10000 = String.valueOf(this.hostAddress);
     FrameworkLogger.info("post " + var10000 + " " + endPointURL);
     this.requestSpecification = requestSpecification;
     this.logRequestToReport(endPointURL);
     Response response = (Response) requestSpecification.post(endPointURL, new Object[0]);
     this.response = response;
	this.logResponseToReport();
     return response;
 }

 public void logResponseToReport() {
     this.assertResponseNotNull();
     String cookies = this.response.getDetailedCookies().toString();
     String statusLine = this.response.getStatusLine();
     String headers = this.response.getHeaders().toString();
     String responseString = this.response.getBody().asString();
     FrameworkLogger.insertFileToReport(("Response details: \n statusLine: " + statusLine + " \n Headers: \n " + headers + " \n cookies: \n " + 	cookies).getBytes(), "TXT");

     this.captureResponseToFile(responseString);
 }

 public void logRequestToReport() { this.logRequestToReport(""); }

 public void logRequestToReport(String endPointURL) {
     RequestSpecificationImpl requestSpecImpl = (RequestSpecificationImpl) this.requestSpecification;
     String var10000 = requestSpecImpl.getBaseUri();
     String requestString = "Request details: \n baseURI-endpoint: " + var10000 + endPointURL +
             " \n headers: " + requestSpecImpl.getHeaders().toString() +
             " \n requestParams: " + requestSpecImpl.getRequestParams().toString();
     FrameworkLogger.insertFileToReport(requestString.getBytes(), "TXT");
 }

 public void captureResponseToFile() {
     this.assertResponseNotNull();
     this.captureResponseToFile(this.response.getBody().asString());
 }

 public void captureResponseToFile(Response response) {
     this.response = response;
     this.captureResponseToFile();
 }


 public abstract void captureResponseToFile(String var1);

 public void clearSessionFilter() { this.sessionFilter = new SessionFilter(); }

 public void assertSuccess() { this.assertStatus(BaseWebService.ResponseStatus.SUCCESS); }

 public void assertCreated() { this.assertStatus(BaseWebService.ResponseStatus.CREATED); }

 public void assertFailure() { this.assertStatus(BaseWebService.ResponseStatus.INTERNAL_SERVER_ERROR); }

 public void assertUnauthorized() { this.assertStatus(BaseWebService.ResponseStatus.UNAUTHORIZED); }

 public void assertForbidden() { this.assertStatus(BaseWebService.ResponseStatus.FORBIDDEN); }

 public void assertNotFound() { this.assertStatus(BaseWebService.ResponseStatus.NOT_FOUND); }

 private void assertStatus(ResponseStatus responseStatus) {
     this.assertResponseNotNull();
     int expectedStatusCode = responseStatus.getStatusCode();
     int actualStatusCode = this.response.getStatusCode();
     String var10002 = String.valueOf(BaseWebService.ResponseStatus.getStatusByCode(actualStatusCode));
     Assert.assertEquals(actualStatusCode, expectedStatusCode,
         "Response status " + var10002 + " (" + actualStatusCode + ") is not same as expected (" + expectedStatusCode + ")");
     FrameworkLogger.info("Response status is " + responseStatus.toString() +
         " (status code: " + expectedStatusCode + ") for " + this.getClass().getSimpleName());
 }

 protected void assertResponseNotNull() {Assert.assertNotNull(this.response, "Response is null");}

 private static enum ResponseStatus {
     SUCCESS("200"),
     CREATED("201"),
     ACCEPTED("202"),
     MOVED_PERMANENTLY("301"),
     FOUND("302"),
     BAD_REQUEST("400"),
     UNAUTHORIZED("401"),
     FORBIDDEN("403"),
     NOT_FOUND("404"),
     METHOD_NOT_ALLOWED("405"),
     PROXY_AUTHENTICATION_REQUIRED("407"),
     REQUEST_TIMEOUT("408"),
     UNSUPPORTED_MEDIA_TYPE("415"),
     INTERNAL_SERVER_ERROR("500"),
     NOT_IMPLEMENTED("501"),
     BAD_GATEWAY("502"),
     SERVICE_UNAVAILABLE("503"),
     GATEWAY_TIMEOUT("504"),
     UNKNOWN("0");

     private final String statusCode;

     private ResponseStatus(String statusCode) { this.statusCode = statusCode; }

     public int getStatusCode() { return Integer.parseInt(this.statusCode); }

     public static ResponseStatus getStatusByCode(int statusCode) {
         for (ResponseStatus status : values()) {
             if (status.getStatusCode() == statusCode) {
                 return status;
             }
         }

	    FrameworkLogger.warn("Status code " + statusCode +" is ivalid / not mapped as ResponseStatus");
         return UNKNOWN;
     }
   }
 }






















