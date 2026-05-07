package controller.rmi;

import model.Notice;
import model.dao.NoticeDAO;
import util.ThreadPoolManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class NoticeServiceImpl extends UnicastRemoteObject implements NoticeService {
    private static final long serialVersionUID = 102L;
    private NoticeDAO noticeDAO;
    private ExecutorService executor;

    public NoticeServiceImpl() throws RemoteException {
        super();
        this.noticeDAO = new NoticeDAO();
        this.executor = ThreadPoolManager.getInstance().getExecutorService();
    }

    @Override
    public List<Notice> getAllNotices() throws RemoteException {
        try {
            Future<List<Notice>> future = executor.submit(() -> noticeDAO.getAllNotices());
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error fetching notices", e);
        }
    }

    @Override
    public Notice getNoticeById(int id) throws RemoteException {
        try {
            Future<Notice> future = executor.submit(() -> noticeDAO.getNoticeById(id));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error fetching notice", e);
        }
    }

    @Override
    public boolean addNotice(Notice notice) throws RemoteException {
        try {
            Future<Boolean> future = executor.submit(() -> noticeDAO.addNotice(notice));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error adding notice", e);
        }
    }

    @Override
    public boolean updateNotice(Notice notice) throws RemoteException {
        try {
            Future<Boolean> future = executor.submit(() -> noticeDAO.updateNotice(notice));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error updating notice", e);
        }
    }

    @Override
    public boolean deleteNotice(int id) throws RemoteException {
        try {
            Future<Boolean> future = executor.submit(() -> noticeDAO.deleteNotice(id));
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error deleting notice", e);
        }
    }

    @Override
    public int getActiveNoticeCount() throws RemoteException {
        try {
            Future<Integer> future = executor.submit(() -> noticeDAO.getActiveNoticeCount());
            return future.get();
        } catch (Exception e) {
            throw new RemoteException("Error getting count", e);
        }
    }
}
