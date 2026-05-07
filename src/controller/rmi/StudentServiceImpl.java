package controller.rmi;

import model.Student;
import model.dao.StudentDAO;
import util.ThreadPoolManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class StudentServiceImpl extends UnicastRemoteObject implements StudentService {
    private static final long serialVersionUID = 100L;
    private StudentDAO studentDAO;
    private ExecutorService executor;

    public StudentServiceImpl() throws RemoteException {
        super();
        this.studentDAO = new StudentDAO();
        this.executor = ThreadPoolManager.getInstance().getExecutorService();
    }

    @Override
    public List<Student> getAllStudents() throws RemoteException {
        try {
            Future<List<Student>> future = executor.submit(() -> studentDAO.getAllStudents());
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error fetching students", e);
        }
    }

    @Override
    public Student getStudentById(String studentId) throws RemoteException {
        try {
            Future<Student> future = executor.submit(() -> studentDAO.getStudentById(studentId));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error fetching student", e);
        }
    }

    @Override
    public boolean addStudent(Student student) throws RemoteException {
        try {
            Future<Boolean> future = executor.submit(() -> studentDAO.addStudent(student));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error adding student", e);
        }
    }

    @Override
    public boolean updateStudent(Student student) throws RemoteException {
        try {
            Future<Boolean> future = executor.submit(() -> studentDAO.updateStudent(student));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error updating student", e);
        }
    }

    @Override
    public boolean deleteStudent(String studentId) throws RemoteException {
        try {
            Future<Boolean> future = executor.submit(() -> studentDAO.deleteStudent(studentId));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error deleting student", e);
        }
    }

    @Override
    public List<Student> searchStudents(String query) throws RemoteException {
        try {
            Future<List<Student>> future = executor.submit(() -> studentDAO.searchStudents(query));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error searching students", e);
        }
    }

    @Override
    public int getStudentCount() throws RemoteException {
        try {
            Future<Integer> future = executor.submit(() -> studentDAO.getStudentCount());
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error getting count", e);
        }
    }

    @Override
    public int bulkAddStudents(List<Student> students) throws RemoteException {
        try {
            Future<Integer> future = executor.submit(() -> studentDAO.bulkAddStudents(students));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error bulk adding students", e);
        }
    }
}
