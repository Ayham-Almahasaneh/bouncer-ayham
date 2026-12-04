/**
 * JUnit 5 unit tests for the Bouncer entity (Assignment 2, Testing).
 * Each test checks one rule of Bouncer.timeStep(), the method that moves
 * a ball forward by one frame: gravity, bouncing off the bottom and top
 * walls with speed loss, a resting ball, the speed limit, and missing
 * values. No server, browser or database is needed: the test makes a
 * plain Bouncer object, calls timeStep() once and checks the new values.
 *
 * Every test follows the same 3 steps:
 *   Arrange - make a Bouncer with known y and ySpeed
 *   Act     - call timeStep() once
 *   Assert  - compare y and ySpeed with values calculated by hand
 *
 * Run it: NetBeans right-click the project, Test (or Ctrl+F6 in this
 * file), or "mvn test -Dtest=BouncerTest". Expected: Tests run: 6, Failures: 0.
 *
 * @author Sabit Naim
 */
package cst8218.alma0260.bouncergame.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class BouncerTest {

    /**
     * Helper that builds a Bouncer for a test. x and size are not used by
     * timeStep(), but they get normal values so the object is complete.
     *
     * @param y      start position from the top (0 = top, 500 = bottom), may be null
     * @param ySpeed start vertical speed (positive = down), may be null
     * @return a new Bouncer with these values
     */
    private static Bouncer makeBouncer(Integer y, Integer ySpeed) {
        Bouncer bouncer = new Bouncer();
        bouncer.setX(100);
        bouncer.setSize(20);
        bouncer.setY(y);
        bouncer.setySpeed(ySpeed);
        return bouncer;
    }

    /**
     * Gravity: a ball in the middle of the frame with no speed.
     * ySpeed = 0 + GRAVITY_ACCEL(1) = 1, then y = 100 + 1 = 101.
     */
    @Test
    @DisplayName("Gravity adds 1 to ySpeed and moves the ball down")
    public void gravityAddsOneToSpeedAndMovesBall() {
        Bouncer bouncer = makeBouncer(100, 0);

        bouncer.timeStep();

        assertEquals(1, bouncer.getySpeed(), "gravity should add GRAVITY_ACCEL to ySpeed");
        assertEquals(101, bouncer.getY(), "the ball should move down by its new speed");
    }

    /**
     * Bottom wall: ySpeed = 10 + 1 = 11, y = 495 + 11 = 506 (past the wall).
     * y is put back to FRAME_HEIGHT (500); speed 11 loses DECAY_RATE (1) = 10
     * and turns upward, so ySpeed = -10.
     */
    @Test
    @DisplayName("Ball bounces off the bottom wall and loses speed")
    public void bouncesOffBottomWallAndLosesSpeed() {
        Bouncer bouncer = makeBouncer(495, 10);

        bouncer.timeStep();

        assertEquals(Bouncer.FRAME_HEIGHT, bouncer.getY(), "the ball must stay inside the frame");
        assertEquals(-10, bouncer.getySpeed(), "speed must turn upward and lose DECAY_RATE");
    }

    /**
     * Top wall: ySpeed = -10 + 1 = -9, y = 5 - 9 = -4 (past the top).
     * y is put back to 0; speed 9 loses DECAY_RATE (1) = 8 and turns
     * downward, so ySpeed = 8.
     */
    @Test
    @DisplayName("Ball bounces off the top wall and loses speed")
    public void bouncesOffTopWallAndLosesSpeed() {
        Bouncer bouncer = makeBouncer(5, -10);

        bouncer.timeStep();

        assertEquals(0, bouncer.getY(), "the ball must stay inside the frame");
        assertEquals(8, bouncer.getySpeed(), "speed must turn downward and lose DECAY_RATE");
    }

    /**
     * Resting ball: a ball lying on the bottom (y = 500) with ySpeed 0
     * must not move, otherwise gravity would push it out of the frame
     * and it would bounce for ever.
     */
    @Test
    @DisplayName("A ball resting on the bottom does not move")
    public void restingBallDoesNotMove() {
        Bouncer bouncer = makeBouncer(Bouncer.FRAME_HEIGHT, 0);

        bouncer.timeStep();

        assertEquals(Bouncer.FRAME_HEIGHT, bouncer.getY(), "a resting ball keeps its position");
        assertEquals(0, bouncer.getySpeed(), "a resting ball keeps speed 0");
    }

    /**
     * Speed limit: ySpeed = 100 + 1 = 101, y = 100 + 101 = 201 (no wall hit).
     * 101 is above MAX_SPEED, so ySpeed is cut back to 100.
     */
    @Test
    @DisplayName("ySpeed never goes above MAX_SPEED")
    public void speedIsLimitedToMaxSpeed() {
        Bouncer bouncer = makeBouncer(100, Bouncer.MAX_SPEED);

        bouncer.timeStep();

        assertEquals(201, bouncer.getY(), "the ball moves with the speed before the limit");
        assertEquals(Bouncer.MAX_SPEED, bouncer.getySpeed(), "ySpeed is limited to MAX_SPEED");
    }

    /**
     * Missing data: a Bouncer sent without y (for example a REST body
     * with only some fields) must not crash timeStep() with a
     * NullPointerException; nothing changes.
     */
    @Test
    @DisplayName("Missing y is ignored without an error")
    public void missingValuesAreIgnored() {
        Bouncer bouncer = makeBouncer(null, 5);

        bouncer.timeStep();

        assertNull(bouncer.getY(), "y stays empty");
        assertEquals(5, bouncer.getySpeed(), "ySpeed is not changed");
    }
}
