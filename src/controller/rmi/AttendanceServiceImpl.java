package controller.rmi;

import model.Attendance;
import model.dao.AttendanceDAO;
import util.ThreadPoolManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class AttendanceServiceImpl extends UnicastRemoteObject implements AttendanceService {
    private static final long serialVersionUID = 101L;
    private AttendanceDAO attendanceDAO;
    private ExecutorService executor;

    public AttendanceServiceImpl() throws RemoteException {
        super();
        this.attendanceDAO = new AttendanceDAO();
        this.executor = ThreadPoolManager.getInstance().getExecutorService();
    }

    @Override
    public List<Attendance> getAllAttendance() throws RemoteException {
        try {
            Future<List<Attendance>> future = executor.submit(() -> attendanceDAO.getAllAttendance());
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error fetching attendance", e);
        }
    }

    @Override
    public List<Attendance> getAttendanceByStudent(String studentId) throws RemoteException {
        try {
            Future<List<Attendance>> future = executor.submit(() -> attendanceDAO.getAttendanceByStudent(studentId));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error fetching attendance", e);
        }
    }

    @Override
    public List<Attendance> getAttendanceByCourse(String courseName) throws RemoteException {
        try {
            Future<List<Attendance>> future = executor.submit(() -> attendanceDAO.getAttendanceByCourse(courseName));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error fetching attendance", e);
        }
    }

    @Override
    public boolean markAttendance(Attendance attendance) throws RemoteException {
        try {
            Future<Boolean> future = executor.submit(() -> attendanceDAO.markAttendance(attendance));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error marking attendance", e);
        }
    }

    @Override
    public boolean deleteAttendance(int id) throws RemoteException {
        try {
            Future<Boolean> future = executor.submit(() -> attendanceDAO.deleteAttendance(id));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error deleting attendance", e);
        }
    }

    @Override
    public int getTodayPresentCount() throws RemoteException {
        try {
            Future<Integer> future = executor.submit(() -> attendanceDAO.getTodayPresentCount());
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error getting count", e);
        }
    }

    @Override
    public int bulkMarkAttendance(List<Attendance> records) throws RemoteException {
        try {
            Future<Integer> future = executor.submit(() -> attendanceDAO.bulkMarkAttendance(records));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error bulk marking attendance", e);
        }
    }
}
