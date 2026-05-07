package controller.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AuthService extends Remote {
    String login(String username, String password) throws RemoteException;
    boolean validateSession(String token) throws RemoteException;
    void logout(String token) throws RemoteException;
    String getAdminName(String token) throws RemoteException;
}
