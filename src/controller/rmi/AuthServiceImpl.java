package controller.rmi;

import model.dao.AdminDAO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AuthServiceImpl extends UnicastRemoteObject implements AuthService {
    private static final long serialVersionUID = 103L;
    private AdminDAO adminDAO;
    private Map<String, String> sessions; // token -> username

    public AuthServiceImpl() throws RemoteException {
        super();
        this.adminDAO = new AdminDAO();
        this.sessions = new ConcurrentHashMap<>();
    }

    @Override
    public String login(String username, String password) throws RemoteException {
        if (adminDAO.authenticate(username, password)) {
            String token = UUID.randomUUID().toString();
            sessions.put(token, username);
            System.out.println("[AUTH] Login successful for: " + username);
            return token;
        }
        System.out.println("[AUTH] Login failed for: " + username);
        return null;
    }

    @Override
    public boolean validateSession(String token) throws RemoteException {
        return token != null && sessions.containsKey(token);
    }

    @Override
    public void logout(String token) throws RemoteException {
        if (token != null) {
            String user = sessions.remove(token);
            if (user != null) {
                System.out.println("[AUTH] Logout: " + user);
            }
        }
    }

    @Override
    public String getAdminName(String token) throws RemoteException {
        String username = sessions.get(token);
        if (username != null) {
            return adminDAO.getAdminName(username);
        }
        return null;
    }
}
