package controller.rmi;

import model.Student;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface StudentService extends Remote {
    List<Student> getAllStudents() throws RemoteException;
    Student getStudentById(String studentId) throws RemoteException;
    boolean addStudent(Student student) throws RemoteException;
    boolean updateStudent(Student student) throws RemoteException;
    boolean deleteStudent(String studentId) throws RemoteException;
    List<Student> searchStudents(String query) throws RemoteException;
    int getStudentCount() throws RemoteException;
    int bulkAddStudents(List<Student> students) throws RemoteException;
}
