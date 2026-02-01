package com.revconnect.service;

import com.revconnect.dao.ConnectionDao;
import com.revconnect.model.Connection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectionServiceTest {

    @Mock
    private ConnectionDao connectionDao;

    @Mock
    private NotificationService notificationService;

    @Mock
    private BlockService blockService;

    private ConnectionService connectionService;

    @BeforeEach
    void setUp() {
        connectionService = new ConnectionService(
                connectionDao,
                notificationService,
                blockService
        );
    }

    // ================= SEND REQUEST =================

    @Test
    void sendConnectionRequest_success() throws Exception {

        when(blockService.isBlocked(1, 2)).thenReturn(false);
        when(blockService.isBlocked(2, 1)).thenReturn(false);

        connectionService.sendConnectionRequest(1, 2);

        verify(connectionDao).sendConnectionRequest(1, 2);
        verify(notificationService).notifyUser(
                2,
                "CONNECTION",
                "You received a connection request"
        );
    }

    @Test
    void sendConnectionRequest_blockedUser() throws Exception {

        when(blockService.isBlocked(1, 2)).thenReturn(true);

        Exception ex = assertThrows(
                Exception.class,
                () -> connectionService.sendConnectionRequest(1, 2)
        );

        assertEquals(
                "You cannot send a connection request to this user",
                ex.getMessage()
        );

        verify(connectionDao, never()).sendConnectionRequest(anyInt(), anyInt());
    }

    @Test
    void sendConnectionRequest_selfConnection() {

        Exception ex = assertThrows(
                Exception.class,
                () -> connectionService.sendConnectionRequest(1, 1)
        );

        assertEquals("You cannot connect with yourself", ex.getMessage());
    }

    // ================= PENDING REQUESTS =================

    @Test
    void getPendingRequests_success() throws Exception {

        when(connectionDao.getPendingRequests(2))
                .thenReturn(List.of(new Connection()));

        List<Connection> result =
                connectionService.getPendingRequests(2);

        assertEquals(1, result.size());
    }

    @Test
    void getPendingRequests_invalidUser() {

        Exception ex = assertThrows(
                Exception.class,
                () -> connectionService.getPendingRequests(0)
        );

        assertEquals("Invalid user", ex.getMessage());
    }

    // ================= ACCEPT REQUEST =================

    @Test
    void acceptRequest_success() throws Exception {

        when(connectionDao.getSenderIdByConnectionId(10)).thenReturn(1);

        connectionService.acceptRequest(10);

        verify(connectionDao).updateRequestStatus(10, "ACCEPTED");
        verify(notificationService).notifyUser(
                1,
                "CONNECTION",
                "Your connection request was accepted"
        );
    }

    @Test
    void acceptRequest_invalidId() {

        Exception ex = assertThrows(
                Exception.class,
                () -> connectionService.acceptRequest(0)
        );

        assertEquals("Invalid request", ex.getMessage());
    }

    // ================= REJECT REQUEST =================

    @Test
    void rejectRequest_success() throws Exception {

        connectionService.rejectRequest(5);

        verify(connectionDao).updateRequestStatus(5, "REJECTED");
    }

    // ================= CONNECTION LIST =================

    @Test
    void getConnections_success() throws Exception {

        when(connectionDao.getConnections(1))
                .thenReturn(List.of(new Connection(), new Connection()));

        List<Connection> connections =
                connectionService.getConnections(1);

        assertEquals(2, connections.size());
    }

    @Test
    void getConnections_invalidUser() {

        Exception ex = assertThrows(
                Exception.class,
                () -> connectionService.getConnections(-1)
        );

        assertEquals("Invalid user", ex.getMessage());
    }

    // ================= REMOVE CONNECTION =================

    @Test
    void removeConnectionIfExists_success() throws Exception {

        connectionService.removeConnectionIfExists(1, 2);

        verify(connectionDao).removeConnection(1, 2);
    }
}