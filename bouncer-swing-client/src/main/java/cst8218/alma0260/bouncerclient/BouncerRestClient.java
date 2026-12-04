/**
 * Talks to the RESTful API of the bouncer-ayham web application over
 * HTTP. It is the only class of the Swing client that knows about URLs,
 * HTTP methods, status codes and the Basic login; the window
 * (BouncerClientApp) only calls its methods.
 *
 * Every request carries the header "Authorization: Basic base64(user:password)",
 * because the REST API is protected by Basic authentication and only
 * APIGroup and AdmGroup users may use it (web.xml + @RolesAllowed).
 *
 * Calls used (R = the root URL of the resource):
 *   GET    R          read all Bouncers   (200)
 *   POST   R          create a Bouncer    (201)
 *   PATCH  R/{id}     change some fields  (200)
 *   DELETE R/{id}     delete a Bouncer    (204)
 *
 * Uses java.net.http.HttpClient (Java 11+), which supports PATCH through
 * method("PATCH", ...).
 *
 * @author Sabit Naim
 */
package cst8218.alma0260.bouncerclient;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonReader;
import jakarta.json.JsonValue;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class BouncerRestClient {

    /** Root URL of the Bouncer resource (default value of the URL field). */
    public static final String DEFAULT_URL =
            "http://localhost:8080/bouncer-ayham/resources/cst8218.alma0260.bouncergame.entity.bouncer";

    /** One HttpClient for all requests (it is thread safe). */
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    /** Root URL without a "/" at the end. */
    private final String rootUrl;

    /** Ready-made value of the Authorization header: "Basic dXNlcjpwYXNz". */
    private final String authHeader;

    /**
     * @param rootUrl  root URL of the Bouncer REST resource
     * @param user     user name, for example apiuser
     * @param password password of that user
     */
    public BouncerRestClient(String rootUrl, String user, String password) {
        this.rootUrl = rootUrl.endsWith("/") ? rootUrl.substring(0, rootUrl.length() - 1) : rootUrl;
        String userAndPassword = user + ":" + password;
        this.authHeader = "Basic " + Base64.getEncoder()
                .encodeToString(userAndPassword.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * GET on the root: reads every Bouncer.
     *
     * @return the list of Bouncers from the server
     * @throws RestException if the server answers with an error status
     */
    public List<BouncerData> findAll() throws RestException {
        HttpResponse<String> response = send(request(rootUrl).GET().build(), 200);
        List<BouncerData> bouncers = new ArrayList<>();
        try (JsonReader reader = Json.createReader(new StringReader(response.body()))) {
            JsonArray array = reader.readArray();
            for (JsonValue value : array) {
                bouncers.add(BouncerData.fromJson(value.asJsonObject()));
            }
        }
        return bouncers;
    }

    /**
     * PATCH on /{id}: sends only the fields that are not null; the server
     * keeps the old values of the others.
     *
     * @param id      id of the Bouncer to change
     * @param changes the new values (null = do not change)
     * @throws RestException 400 for values out of range, 404 if the id does not exist
     */
    public void patch(long id, BouncerData changes) throws RestException {
        HttpRequest req = request(rootUrl + "/" + id)
                .header("Content-Type", "application/json")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(changes.toJson().toString()))
                .build();
        send(req, 200);
    }

    /**
     * POST on the root: creates a new Bouncer. The body must not have an
     * id (the server makes it), so the id is removed before sending.
     *
     * @param bouncer values of the new Bouncer
     * @return the new id, read from the Location header (or -1 if missing)
     * @throws RestException 400 for values out of range
     */
    public long create(BouncerData bouncer) throws RestException {
        BouncerData body = new BouncerData(null, bouncer.getX(), bouncer.getY(),
                bouncer.getSize(), bouncer.getySpeed());
        HttpRequest req = request(rootUrl)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body.toJson().toString()))
                .build();
        HttpResponse<String> response = send(req, 201);
        // Location: http://.../bouncer/7  -> 7
        String location = response.headers().firstValue("Location").orElse("");
        try {
            return Long.parseLong(location.substring(location.lastIndexOf('/') + 1));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * DELETE on /{id}: deletes the Bouncer.
     *
     * @param id id of the Bouncer to delete
     * @throws RestException 404 if the id does not exist
     */
    public void delete(long id) throws RestException {
        send(request(rootUrl + "/" + id).DELETE().build(), 204);
    }

    /** Starts a request to this URL with the login header and JSON answers. */
    private HttpRequest.Builder request(String url) {
        return HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", authHeader)
                .header("Accept", "application/json");
    }

    /**
     * Sends the request and checks the status code.
     *
     * @param expected the status code that means success
     * @return the response when the status is the expected one
     * @throws RestException with a clear message for any other status or
     *                       when the server cannot be reached
     */
    private HttpResponse<String> send(HttpRequest request, int expected) throws RestException {
        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new RestException(0, "Cannot reach the server (is the web app running?): " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RestException(0, "The request was interrupted");
        }
        if (response.statusCode() != expected) {
            throw new RestException(response.statusCode(), explain(response.statusCode()));
        }
        return response;
    }

    /**
     * Turns an HTTP error status into a message for the status bar.
     *
     * @param status HTTP status code from the server
     * @return what the status means for this application
     */
    static String explain(int status) {
        switch (status) {
            case 400:
                return "400 Bad Request: a value is out of range (x, y 0..500, size 1..500, ySpeed -100..100)";
            case 401:
                return "401 Unauthorized: wrong user name or password";
            case 403:
                return "403 Forbidden: this user is not in APIGroup or AdmGroup";
            case 404:
                return "404 Not Found: no Bouncer with this id (or wrong URL)";
            case 405:
                return "405 Method Not Allowed";
            default:
                return "HTTP " + status + " from the server";
        }
    }

    /** Error of a REST call: the HTTP status (0 = no answer) and a message. */
    public static class RestException extends Exception {

        private static final long serialVersionUID = 1L;
        private final int status;

        public RestException(int status, String message) {
            super(message);
            this.status = status;
        }

        /** @return the HTTP status code, or 0 if the server did not answer */
        public int getStatus() {
            return status;
        }
    }
}
