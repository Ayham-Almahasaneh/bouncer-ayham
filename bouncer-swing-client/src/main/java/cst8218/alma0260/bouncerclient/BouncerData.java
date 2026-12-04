/**
 * The client-side copy of one Bouncer, with the same fields as the
 * Bouncer entity on the server: id, x, y, size and ySpeed. It is only a
 * data holder for the Swing client (no JPA, no validation); the server
 * still checks every value. It can turn itself into JSON for a request
 * body and be built from the JSON the REST API sends back.
 *
 * Every field is an Integer/Long (not int) so it can be null. null means
 * "not set": toJson() leaves null fields out, which is what PATCH needs
 * (only the fields that are sent are changed on the server).
 *
 * @author Sabit Naim
 */
package cst8218.alma0260.bouncerclient;

import jakarta.json.Json;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;

public class BouncerData {

    /** Database id; null for a new Bouncer (the server makes the id). */
    private Long id;
    /** Horizontal position, 0..500. */
    private Integer x;
    /** Vertical position from the top, 0..500. */
    private Integer y;
    /** Size of the ball in pixels, 1..500. */
    private Integer size;
    /** Vertical speed, -100..100 (positive = down). */
    private Integer ySpeed;

    /** Makes an empty Bouncer (all fields null). */
    public BouncerData() {
    }

    /** Makes a Bouncer with all the values (any of them may be null). */
    public BouncerData(Long id, Integer x, Integer y, Integer size, Integer ySpeed) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.size = size;
        this.ySpeed = ySpeed;
    }

    /**
     * Builds a Bouncer from one JSON object sent by the server, for example
     * {"id":1,"size":40,"x":100,"y":50,"ySpeed":0}. Missing keys stay null.
     *
     * @param json one Bouncer as a JSON object
     * @return the Bouncer with the values from the JSON
     */
    public static BouncerData fromJson(JsonObject json) {
        BouncerData bouncer = new BouncerData();
        Integer id = readInt(json, "id");
        bouncer.id = id == null ? null : id.longValue();
        bouncer.x = readInt(json, "x");
        bouncer.y = readInt(json, "y");
        bouncer.size = readInt(json, "size");
        bouncer.ySpeed = readInt(json, "ySpeed");
        return bouncer;
    }

    /** Reads a whole number from the JSON object, or null if the key is missing or null. */
    private static Integer readInt(JsonObject json, String key) {
        JsonValue value = json.get(key);
        if (value == null || value.getValueType() != JsonValue.ValueType.NUMBER) {
            return null;
        }
        return ((JsonNumber) value).intValue();
    }

    /**
     * Turns this Bouncer into a JSON object for a request body. Only the
     * fields that are not null are written, so a PATCH body changes only
     * those fields on the server.
     *
     * @return the JSON object, for example {"x":50}
     */
    public JsonObject toJson() {
        JsonObjectBuilder builder = Json.createObjectBuilder();
        if (id != null) {
            builder.add("id", id);
        }
        if (x != null) {
            builder.add("x", x);
        }
        if (y != null) {
            builder.add("y", y);
        }
        if (size != null) {
            builder.add("size", size);
        }
        if (ySpeed != null) {
            builder.add("ySpeed", ySpeed);
        }
        return builder.build();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getX() {
        return x;
    }

    public void setX(Integer x) {
        this.x = x;
    }

    public Integer getY() {
        return y;
    }

    public void setY(Integer y) {
        this.y = y;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public Integer getySpeed() {
        return ySpeed;
    }

    public void setySpeed(Integer ySpeed) {
        this.ySpeed = ySpeed;
    }
}
