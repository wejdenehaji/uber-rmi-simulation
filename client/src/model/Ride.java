package model;

import java.io.Serializable;

public class Ride implements Serializable {

    private String rideId;
    private String passengerId;
    private String passengerName;
    private String from;
    private String to;
    private double price;
    private double minPrice;
    private String status;       // "WAITING"  /  "ACCEPTED"  /  "CANCELLED"
    private String driverName;

    public Ride(String rideId, String passengerId, String passengerName,
                String from, String to, double price, double minPrice) {
        this.rideId        = rideId;
        this.passengerId   = passengerId;
        this.passengerName = passengerName;
        this.from          = from;
        this.to            = to;
        this.price         = price;
        this.minPrice      = minPrice;
        this.status        = "WAITING";
        this.driverName    = "";
    }

    public String getRideId()        { return rideId;        }
    public String getPassengerId()   { return passengerId;   }
    public String getPassengerName() { return passengerName; }
    public String getFrom()          { return from;          }
    public String getTo()            { return to;            }
    public double getPrice()         { return price;         }
    public double getMinPrice()      { return minPrice;      }
    public String getStatus()        { return status;        }
    public String getDriverName()    { return driverName;    }

    public void setPrice(double price)      { this.price      = price;  }
    public void setStatus(String status)    { this.status     = status; }
    public void setDriverName(String name)  { this.driverName = name;   }

    @Override
    public String toString() {
        return "[" + rideId + "] " + passengerName
                + " | " + from + " -> " + to
                + " | " + price + " DT | " + status;
    }
}