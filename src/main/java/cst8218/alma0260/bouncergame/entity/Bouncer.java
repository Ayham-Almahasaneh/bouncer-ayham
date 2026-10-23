/*
* Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
* Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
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
    @Max(MAX_SPEED)
    @Min(-MAX_SPEED)// FOR DEFFRENT DIRECTION
    private Integer ySpeed;

    @Max(FRAME_HEIGHT)
    @Min(0)
    private Integer y;
    @Max(FRAME_WIDTH)
    @Min(0)
    private Integer x;
    @Min(1)
    @Max(FRAME_WIDTH)
    /**
     * Size of the ball in pixels; it cannot be smaller than 1 or bigger than
     * the frame *
     */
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
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "cst8218.alma0260.bouncergame.entity.Bouncer[ id=" + id + " ]";
    }
    
    
/**
* Updates the properties to simulate the passing of one unit of time.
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
