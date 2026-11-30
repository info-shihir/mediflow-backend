package com.example.secure.user;

import com.example.secure.user.UserDtos.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Thin: authorize, delegate, return. All rules live in UserAdminService. */
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserAdminController {

    private final UserAdminService service;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasPermission('User', 'read')")
    public PagedModel<UserView> list(Pageable pageable) {
        return new PagedModel<>(service.list(pageable));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') or hasPermission('User', 'create')")
    public UserView create(@Valid @RequestBody CreateUser req, Authentication actor) {
        return service.create(req.employeeId(), req.password(), req.roles(), actor);
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('User', 'update')")
    public UserView setRoles(@PathVariable Long id, @Valid @RequestBody SetRoles req, Authentication actor) {
        return service.setRoles(id, req.roles(), actor);
    }

    @PutMapping("/{id}/enabled")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('User', 'update')")
    public UserView setEnabled(@PathVariable Long id, @RequestBody SetEnabled req, Authentication actor) {
        return service.setEnabled(id, req.enabled(), actor);
    }

    @PutMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('User', 'update')")
    public UserView resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPassword req, Authentication actor) {
        return service.resetPassword(id, req.password(), actor);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasPermission('User', 'update')")
    public UserView update(@PathVariable Long id, @Valid @RequestBody UpdateUser req, Authentication actor) {
        return service.update(id, req.employeeId(), req.roles(), req.enabled(), req.password(), actor);
    }

    @DeleteMapping("/{id}/sessions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or hasPermission('Session', 'revoke')")
    public void revokeSessions(@PathVariable Long id, Authentication actor) {
        service.revokeSessions(id, actor);
    }
}
