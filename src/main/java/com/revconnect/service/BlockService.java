package com.revconnect.service;

import com.revconnect.dao.BlockDao;
import com.revconnect.dao.ConnectionDao;
import com.revconnect.dao.UserDao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BlockService {

    private static final Logger logger =
            LogManager.getLogger(BlockService.class);

    private final BlockDao blockDao;
    private final ConnectionDao connectionDao;
    private final UserDao userDao;

    // ✅ DEFAULT CONSTRUCTOR (for real application)
    public BlockService() {
        this.blockDao = new BlockDao();
        this.connectionDao = new ConnectionDao();
        this.userDao = new UserDao();
    }

    // ✅ CONSTRUCTOR FOR JUNIT + MOCKITO
    public BlockService(BlockDao blockDao,
                        ConnectionDao connectionDao,
                        UserDao userDao) {
        this.blockDao = blockDao;
        this.connectionDao = connectionDao;
        this.userDao = userDao;
    }

    public void blockUser(int blockerId, int blockedId) throws Exception {

        logger.info("Block attempt: blockerId={}, blockedId={}",
                blockerId, blockedId);

        if (blockerId <= 0 || blockedId <= 0) {
            logger.warn("Block failed: invalid userId(s)");
            throw new Exception("Invalid user");
        }

        if (blockerId == blockedId) {
            logger.warn("Block failed: user tried to block themselves");
            throw new Exception("You cannot block yourself");
        }

        // ✅ CHECK USER EXISTS
        if (userDao.getUserById(blockedId) == null) {
            logger.warn("Block failed: user not found (blockedId={})",
                    blockedId);
            throw new Exception("User not found");
        }

        if (blockDao.isBlocked(blockerId, blockedId)) {
            logger.warn("Block failed: user already blocked ({} -> {})",
                    blockerId, blockedId);
            throw new Exception("User already blocked");
        }

        // 🔥 Remove existing connection safely
        connectionDao.removeConnectionIfExists(blockerId, blockedId);
        logger.info("Existing connection removed if present ({} <-> {})",
                blockerId, blockedId);

        blockDao.blockUser(blockerId, blockedId);

        logger.info("User blocked successfully ({} -> {})",
                blockerId, blockedId);
    }

    public void unblockUser(int blockerId, int blockedId) throws Exception {

        logger.info("Unblock attempt: blockerId={}, blockedId={}",
                blockerId, blockedId);

        if (blockerId <= 0 || blockedId <= 0) {
            logger.warn("Unblock failed: invalid userId(s)");
            throw new Exception("Invalid user");
        }

        // ✅ CHECK USER EXISTS
        if (userDao.getUserById(blockedId) == null) {
            logger.warn("Unblock failed: user not found (blockedId={})",
                    blockedId);
            throw new Exception("User not found");
        }

        if (!blockDao.isBlocked(blockerId, blockedId)) {
            logger.warn("Unblock failed: user is not blocked ({} -> {})",
                    blockerId, blockedId);
            throw new Exception("User is not blocked");
        }

        int rows = blockDao.unblockUser(blockerId, blockedId);

        if (rows == 0) {
            logger.error("Unblock failed at DB level ({} -> {})",
                    blockerId, blockedId);
            throw new Exception("Failed to unblock user");
        }

        logger.info("User unblocked successfully ({} -> {})",
                blockerId, blockedId);
    }

    public boolean isBlocked(int blockerId, int blockedId) throws Exception {

        boolean blocked = blockDao.isBlocked(blockerId, blockedId);

        logger.info("Block check: {} -> {} = {}",
                blockerId, blockedId, blocked);

        return blocked;
    }
}