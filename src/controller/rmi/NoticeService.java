package controller.rmi;

import model.Notice;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface NoticeService extends Remote {
    List<Notice> getAllNotices() throws RemoteException;
    Notice getNoticeById(int id) throws RemoteException;
    boolean addNotice(Notice notice) throws RemoteException;
    boolean updateNotice(Notice notice) throws RemoteException;
    boolean deleteNotice(int id) throws RemoteException;
    int getActiveNoticeCount() throws RemoteException;
}
