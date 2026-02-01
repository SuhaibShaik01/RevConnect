package com.revconnect.service;

import com.revconnect.dao.ConnectionDao;
import com.revconnect.model.Connection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class ConnectionService {

    private static final Logger logger =
            LogManager.getLogger(ConnectionService.class);

    private final ConnectionDao connectionDao;
    private final NotificationService notificationService;
    private final BlockService blockService;

    // ✅ Constructor injection (IMPORTANT)
    public ConnectionService(
            ConnectionDao connectionDao,
            NotificationService notificationService,
            BlockService blockService
    ) {
        this.connectionDao = connectionDao;
        this.notificationService = notificationService;
        this.blockService = blockService;
    }

    public void sendConnectionRequest(int senderId, int receiverId)
            throws Exception {

        logger.info("Send connection request attempt: senderId={}, receiverId={}",
                senderId, receiverId);

        if (senderId <= 0 || receiverId <= 0) {
            throw new Exception("Invalid user");
        }

        if (senderId == receiverId) {
            throw new Exception("You cannot connect with yourself");
        }

        if (blockService.isBlocked(senderId, receiverId)
                || blockService.isBlocked(receiverId, senderId)) {
            throw new Exception("You cannot send a connection request to this user");
        }

        connectionDao.sendConnectionRequest(senderId, receiverId);

        notificationService.notifyUser(
                receiverId,
                "CONNECTION",
                "You received a connection request"
        );
    }

    public List<Connection> getPendingRequests(int userId) throws Exception {

        if (userId <= 0) {
            throw new Exception("Invalid user");
        }

        return connectionDao.getPendingRequests(userId);
    }

    public void acceptRequest(int connectionId) throws Exception {

        if (connectionId <= 0) {
            throw new Exception("Invalid request");
        }

        connectionDao.updateRequestStatus(connectionId, "ACCEPTED");

        int senderId = connectionDao.getSenderIdByConnectionId(connectionId);

        notificationService.notifyUser(
                senderId,
                "CONNECTION",
                "Your connection request was accepted"
        );
    }

    public void rejectRequest(int connectionId) throws Exception {

        if (connectionId <= 0) {
            throw new Exception("Invalid request");
        }

        connectionDao.updateRequestStatus(connectionId, "REJECTED");
    }

    public List<Connection> getConnections(int userId) throws Exception {

        if (userId <= 0) {
            throw new Exception("Invalid user");
        }

        return connectionDao.getConnections(userId);
    }

    public void removeConnectionIfExists(int userId1, int userId2)
            throws Exception {

        connectionDao.removeConnection(userId1, userId2);
    }
}