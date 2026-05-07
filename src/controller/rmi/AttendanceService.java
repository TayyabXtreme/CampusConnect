package controller.rmi;

import model.Attendance;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface AttendanceService extends Remote {
    List<Attendance> getAllAttendance() throws RemoteException;
    List<Attendance> getAttendanceByStudent(String studentId) throws RemoteException;
    List<Attendance> getAttendanceByCourse(String courseName) throws RemoteException;
    boolean markAttendance(Attendance attendance) throws RemoteException;
    boolean deleteAttendance(int id) throws RemoteException;
    int getTodayPresentCount() throws RemoteException;
    int bulkMarkAttendance(List<Attendance> records) throws RemoteException;
}
