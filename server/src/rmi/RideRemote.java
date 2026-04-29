package rmi;

import model.Ride;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface RideRemote extends Remote {

    void requestRide(Ride ride)                                throws RemoteException;
    Ride getMyRide(String passengerId)                         throws RemoteException;
    void updatePrice(String rideId, double newPrice)           throws RemoteException;
    void cancelRide(String rideId)                             throws RemoteException;

    List<Ride> getAvailableRides()                             throws RemoteException;
    boolean    acceptRide(String rideId, String driverName)    throws RemoteException;

    List<Ride> getAllRides()                                    throws RemoteException;
}