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

    // ✅ constructor injection
    public ConnectionService(
            ConnectionDao connectionDao,
            NotificationService notificationService,
            BlockService blockService
    ) {
        this.connectionDao = connectionDao;
        this.notificationService = notificationService;
        this.blockService = blockService;
    }

    // ================= SEND CONNECTION REQUEST =================
    public void sendConnectionRequest(int senderId, int receiverId) throws Exception {

        logger.info("Send connection request: senderId={}, receiverId={}",
                senderId, receiverId);

        // 1️⃣ validation
        if (senderId <= 0 || receiverId <= 0)
            throw new Exception("Invalid user");

        if (senderId == receiverId)
            throw new Exception("You cannot connect with yourself");

        // 2️⃣ block check
        if (blockService.isBlocked(senderId, receiverId)
                || blockService.isBlocked(receiverId, senderId)) {
            throw new Exception("You cannot send a connection request to this user");
        }

        // 3️⃣ 🚨 MOST IMPORTANT FIX
        // check if ANY connection already exists (PENDING / ACCEPTED / REJECTED)
        if (connectionDao.connectionExists(senderId, receiverId)) {
            throw new Exception("Connection request already exists or users already connected");
        }

        // 4️⃣ create request
        connectionDao.sendConnectionRequest(senderId, receiverId);

        // 5️⃣ notify receiver (SAFE – only once)
        notificationService.notifyUserSafe(
                receiverId,
                "CONNECTION_REQUEST",
                "You received a connection request"
        );

        logger.info("Connection request sent successfully");
    }

    // ================= VIEW PENDING REQUESTS =================
    public List<Connection> getPendingRequests(int userId) throws Exception {

        if (userId <= 0)
            throw new Exception("Invalid user");

        return connectionDao.getPendingRequests(userId);
    }

    // ================= ACCEPT REQUEST =================
    public void acceptRequest(int connectionId) throws Exception {

        if (connectionId <= 0)
            throw new Exception("Invalid request");

        connectionDao.updateRequestStatus(connectionId, "ACCEPTED");

        int senderId = connectionDao.getSenderIdByConnectionId(connectionId);

        // 🔔 notify sender safely
        notificationService.notifyUserSafe(
                senderId,
                "CONNECTION_ACCEPTED",
                "Your connection request was accepted"
        );
    }

    // ================= REJECT REQUEST =================
    public void rejectRequest(int connectionId) throws Exception {

        if (connectionId <= 0)
            throw new Exception("Invalid request");

        connectionDao.updateRequestStatus(connectionId, "REJECTED");
    }

    // ================= VIEW CONNECTIONS =================
    public List<Connection> getConnections(int userId) throws Exception {

        if (userId <= 0)
            throw new Exception("Invalid user");

        return connectionDao.getConnections(userId);
    }

    // ================= REMOVE CONNECTION =================
    public void removeConnection(int userId, int otherUserId) throws Exception {

        if (userId <= 0 || otherUserId <= 0)
            throw new Exception("Invalid user");

        connectionDao.removeConnection(userId, otherUserId);

        logger.info("Connection removed between {} and {}", userId, otherUserId);
    }

    public void removeConnectionIfExists(int i, int i1) {
    }
}