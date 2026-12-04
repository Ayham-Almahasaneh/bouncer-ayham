/**
 * JUnit 5 tests for the JSON conversion of the Swing client (BouncerData).
 * They check that the client reads the server's JSON correctly and that
 * a PATCH body contains ONLY the changed fields, which is what makes
 * PATCH keep the other values on the server. No server is needed.
 *
 * @author Sabit Naim
 */
package cst8218.alma0260.bouncerclient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import java.io.StringReader;
import org.junit.jupiter.api.Test;

public class BouncerDataTest {

    /** Parses a JSON text into a JsonObject (helper). */
    private static JsonObject parse(String json) {
        return Json.createReader(new StringReader(json)).readObject();
    }

    /** All 5 values of a Bouncer sent by the server are read. */
    @Test
    public void readsAllFieldsFromServerJson() {
        BouncerData b = BouncerData.fromJson(
                parse("{\"id\":7,\"size\":40,\"x\":100,\"y\":50,\"ySpeed\":-3}"));

        assertEquals(7L, b.getId());
        assertEquals(100, b.getX());
        assertEquals(50, b.getY());
        assertEquals(40, b.getSize());
        assertEquals(-3, b.getySpeed());
    }

    /** A missing key or a JSON null becomes null, without an exception. */
    @Test
    public void missingOrNullValuesBecomeNull() {
        BouncerData b = BouncerData.fromJson(parse("{\"id\":1,\"x\":null}"));

        assertNull(b.getX());
        assertNull(b.getY());
    }

    /** A PATCH body with only x changed contains only "x". */
    @Test
    public void patchBodyHasOnlyTheChangedFields() {
        JsonObject body = new BouncerData(null, 50, null, null, null).toJson();

        assertEquals(1, body.size());
        assertEquals(50, body.getInt("x"));
        assertFalse(body.containsKey("id"), "a body without id must not send one");
    }
}
