package rmi;

import database.RideDAO;
import database.UserDAO;
import model.Ride;
import model.User;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;


public class RideImplementation extends UnicastRemoteObject implements RideRemote {

    //In memory cache — avoids DB hit on every 2-second poll
    private final ArrayList<Ride> rides;
    //Persistence layer
    private final RideDAO rideDao;

    public RideImplementation() throws RemoteException {
        rides=new ArrayList<>();
        rideDao=new RideDAO();
    }

    @Override
    public void requestRide(Ride ride) throws RemoteException {
        synchronized (rides) {
            rides.add(ride);
        }//out of the sync cause slow
        rideDao.insert(ride);
        System.out.println("[SERVER] New ride requested: " + ride);
        UserDAO userDao = new UserDAO();
        if (!userDao.exists(ride.getPassengerId())) {
            User user = new User(ride.getPassengerId(), ride.getPassengerName(), "passenger");
            userDao.insert(user);
            System.out.println("[SERVER] New user saved: " + ride.getPassengerName());
        }
    }

    @Override
    public Ride getMyRide(String passengerId) throws RemoteException {
        synchronized (rides) {
            // Search backwards — return the most recent ride for this passenger
            for (int i = rides.size() - 1; i >= 0; i--) {
                if (rides.get(i).getPassengerId().equals(passengerId)) {
                    return rides.get(i);
                }
            }
        }
        return null;
    }

    @Override
    public void updatePrice(String rideId, double newPrice) throws RemoteException {
        synchronized (rides) {
            for (Ride r : rides) {
                if (r.getRideId().equals(rideId)) {
                    r.setPrice(newPrice);
                    rideDao.updatePrice(rideId, newPrice);
                    System.out.println("[SERVER] Price updated for ride " + rideId + ": " + newPrice + " DT");
                    return;
                }
            }
        }
        System.out.println("[SERVER] updatePrice: ride not found — " + rideId);
    }

    @Override
    public void cancelRide(String rideId) throws RemoteException {
        synchronized (rides) {
            for (Ride r : rides) {
                if (r.getRideId().equals(rideId)) {
                    r.setStatus("CANCELLED");
                    rideDao.updateStatus(rideId, "CANCELLED", "");
                    System.out.println("[SERVER] Ride cancelled: " + rideId);
                    return;
                }
            }
        }
        System.out.println("[SERVER] cancelRide: ride not found — " + rideId);
    }

    @Override
    public List<Ride> getAvailableRides() throws RemoteException {
        List<Ride> available = new ArrayList<>();
        synchronized (rides) {
            for (Ride r : rides) {
                if ("WAITING".equals(r.getStatus())) {
                    available.add(r);
                }
            }
        }
        return available;
    }

    @Override
    public synchronized boolean acceptRide(String rideId, String driverName) throws RemoteException {
        for (Ride r : rides) {
            if (r.getRideId().equals(rideId)) {
                if ("WAITING".equals(r.getStatus())) {
                    r.setStatus("ACCEPTED");
                    r.setDriverName(driverName);
                    rideDao.updateStatus(rideId, "ACCEPTED", driverName);
                    System.out.println("[SERVER] Ride " + rideId + " accepted by " + driverName);
                    return true;
                } else {
                    System.out.println("[SERVER] Ride " + rideId + " already taken — rejected: " + driverName);
                    return false;
                }
            }
        }
        System.out.println("[SERVER] acceptRide: ride not found — " + rideId);
        return false;
    }

    @Override
    public List<Ride> getAllRides() throws RemoteException {
        return rideDao.getAllRides();
    }
}