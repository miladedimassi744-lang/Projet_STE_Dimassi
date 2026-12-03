package com.stedimassi.workspace.auth;

import java.util.Locale;

import com.stedimassi.workspace.security.SessionAuthentication;
import com.stedimassi.workspace.user.AppUser;
import com.stedimassi.workspace.user.AppUserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public UserIdentity signIn(
            @Valid @RequestBody SignInRequest request,
            HttpServletRequest servletRequest
    ) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        AppUser user = users.findByEmailIgnoreCase(email)
                .filter(account -> passwordEncoder.matches(request.password(), account.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password."
                ));

        HttpSession existingSession = servletRequest.getSession(false);
        if (existingSession != null) {
            existingSession.invalidate();
        }
        servletRequest.getSession(true).setAttribute(SessionAuthentication.USER_ID_ATTRIBUTE, user.getId());

        return new UserIdentity(user.getId(), user.getDisplayName(), user.getEmail());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> signOut(HttpServletRequest servletRequest) {
        HttpSession session = servletRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    public record SignInRequest(@NotBlank @Email String email, @NotBlank String password) {
    }

    public record UserIdentity(Long id, String displayName, String email) {
    }

    public record ErrorResponse(String message) {
    }
}

@RestControllerAdvice
class AuthExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AuthController.ErrorResponse> handleInvalidRequest() {
        return ResponseEntity.badRequest()
                .body(new AuthController.ErrorResponse("Enter a valid email address and password."));
    }
}
