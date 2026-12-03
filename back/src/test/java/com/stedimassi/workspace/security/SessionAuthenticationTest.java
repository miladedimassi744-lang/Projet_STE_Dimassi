package com.stedimassi.workspace.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class SessionAuthenticationTest {
    @Test
    void returnsTheAuthenticatedUserIdFromTheSession() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute(SessionAuthentication.USER_ID_ATTRIBUTE)).thenReturn(42L);

        assertEquals(42L, SessionAuthentication.requireUserId(session));
    }

    @Test
    void rejectsSessionsWithoutAnAuthenticatedUser() {
        HttpSession session = mock(HttpSession.class);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> SessionAuthentication.requireUserId(session)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
    }
}
