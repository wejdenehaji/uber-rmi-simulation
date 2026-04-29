package rmi;

import model.Ride;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * RMI Remote interface for the MiniUber ride service.
 */
public interface RideRemote extends Remote {

    // ── Passenger operations ──────────────────────────────────
    void requestRide(Ride ride)                                throws RemoteException;
    Ride getMyRide(String passengerId)                         throws RemoteException;
    void updatePrice(String rideId, double newPrice)           throws RemoteException;
    void cancelRide(String rideId)                             throws RemoteException;

    // ── Driver operations ─────────────────────────────────────
    List<Ride> getAvailableRides()                             throws RemoteException;
    boolean    acceptRide(String rideId, String driverName)    throws RemoteException;

    // ── History / Admin ───────────────────────────────────────
    List<Ride> getAllRides()                                    throws RemoteException;
}