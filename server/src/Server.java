import rmi.RideImplementation;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class Server {
    private static final int    PORT= 9002;
    private static final String BIND_NAME= "ride";

    public static void main(String[] args) {
        try {
            LocateRegistry.createRegistry(PORT);
            System.out.println("[SERVER] RMI Registry started on port " + PORT);
            RideImplementation impl = new RideImplementation();

            String url = "rmi://localhost:" + PORT + "/" + BIND_NAME;
            Naming.rebind(url, impl);

            System.out.println("[SERVER] RideService bound at " + url);
            System.out.println("[SERVER] Waiting for connections...");
        } catch (Exception e) {
            System.err.println("[SERVER] Startup error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}