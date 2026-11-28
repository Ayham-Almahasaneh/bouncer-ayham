/**
 * Entity class for one Bouncer (one ball) in the game.
 * It is in the business layer and is mapped to the BOUNCER table,
 * so each Bouncer object is one row in the database.
 * It keeps the ball's size, x, y and ySpeed, the game constants
 * (frame size, gravity, decay rate, max speed), and validation
 * limits for each value. It is used by BouncerFacade, AdvanceTime,
 * the JSF pages and the REST API.
 */
package cst8218.alma0260.bouncergame.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.io.Serializable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 *
 * @author ayham
 */
@Entity
public class Bouncer implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    public static final int INITIAL_SIZE = 50;
    public static final int FRAME_WIDTH = 500;
    public static final int FRAME_HEIGHT = 500;

    public static final int GRAVITY_ACCEL = 1;
// Speed lost each time the bouncer hits the top or bottom wall
    public static final int DECAY_RATE = 1;
    public static final int MAX_SPEED = 100;
    /**
     * Integer is used instead of int because it can be null, so the REST API
     * can tell when a field was not sent
     *
     */
    @Max(value = MAX_SPEED, message = "ySpeed must be between -100 and 100")
    @Min(value = -MAX_SPEED, message = "ySpeed must be between -100 and 100")// FOR DEFFRENT DIRECTION
    private Integer ySpeed;

    @Max(value = FRAME_HEIGHT, message = "y must be between 0 and 500")
    @Min(value = 0, message = "y must be between 0 and 500")
    private Integer y;
    
    @Max(value = FRAME_WIDTH, message = "x must be between 0 and 500")
    @Min(value = 0, message = "x must be between 0 and 500")
    private Integer x;
    
    /**
     * Size of the ball in pixels; it cannot be smaller than 1 or bigger than
     * the frame *
     */
    @Min(value = 1, message = "size must be between 1 and 500")
    @Max(value = FRAME_WIDTH, message = "size must be between 1 and 500")
    private Integer size;

    public Integer getySpeed() {
        return ySpeed;
    }

    public void setySpeed(Integer ySpeed) {
        this.ySpeed = ySpeed;
    }

    public Integer getY() {
        return y;
    }

    public void setY(Integer y) {
        this.y = y;
    }

    public Integer getX() {
        return x;
    }

    public void setX(Integer x) {
        this.x = x;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Bouncer)) {
            return false;
        }
        Bouncer other = (Bouncer) object;
        return !((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id)));
    }

    @Override
    public String toString() {
        return "cst8218.alma0260.bouncergame.entity.Bouncer[ id=" + id + " ]";
    }
    
    
/**
 * Moves the Bouncer forward by one frame of time. It takes no
 * parameters and returns nothing. AdvanceTime calls it once every
 * second. Gravity makes the ball fall faster. When the ball hits the
 * top or bottom wall, it bounces back and loses speed (DECAY_RATE),
 * and its position is fixed so it never leaves the frame. A ball
 * resting on the bottom with zero speed does not move.
 */
    
    public void timeStep() {
        // If y or ySpeed has no value, do nothing
        if (y == null || ySpeed == null) {
            return;
        }
        // The ball is resting on the bottom wall with zero speed, so it stays still
        if (y == FRAME_HEIGHT && ySpeed == 0) {
            return;
        }
        // Gravity pulls the ball down, so the speed grows by 1
        ySpeed = ySpeed + GRAVITY_ACCEL;
        // Move the ball by its current speed
        y = y + ySpeed;

        // If the ball reached or passed the bottom wall
        if (y >= FRAME_HEIGHT) {
            // return the position to the  window frame 
            y = FRAME_HEIGHT;
            // Take the speed without its sign
            ySpeed = Math.abs(ySpeed);
            // The ball loses some speed when it bounces off any wall
            ySpeed = Math.max(0, ySpeed - DECAY_RATE);
            // make the value Negative for oppesit direction
            ySpeed = -ySpeed;
        }
        // If the ball reached or passed the top wall
        if (y <= 0) {
            // make the value positive for oppesit direction
            ySpeed = Math.abs(ySpeed);
// The ball loses some speed when it bounces off any wall
            ySpeed = Math.max(0, ySpeed - DECAY_RATE);

            //return y position =0 becuse may be goes -5
            y = 0;
        }
// Do not let the downward speed go above MAX_SPEED
        if (ySpeed > MAX_SPEED) {
            ySpeed = MAX_SPEED;
        }
// Do not let the upward speed go below -MAX_SPEED
        if (ySpeed < -MAX_SPEED) {
            ySpeed = -MAX_SPEED;
        }
    }
}
