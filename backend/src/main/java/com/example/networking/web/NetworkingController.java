package com.example.networking.web;

import com.example.auth.SupabaseProperties;
import com.example.auth.security.AuthGuard;
import com.example.auth.security.JwtProperties;
import com.example.networking.config.NetworkingTablesProperties;
import com.example.networking.domain.Connection;
import com.example.networking.domain.Profile;
import com.example.networking.domain.Role;
import com.example.networking.service.NetworkingFacade;
import com.example.networking.web.dto.ConnectionRequestDto;
import com.example.networking.web.dto.ProfileUpdateDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/networking")
public class NetworkingController {
  private final NetworkingFacade facade;
  private final AuthGuard guard;

  public NetworkingController(SupabaseProperties props, JwtProperties jwtProps, NetworkingTablesProperties tables) {
    this.facade = new NetworkingFacade(props, tables);
    this.guard = new AuthGuard(jwtProps, props);
  }

  @GetMapping("/profile/me")
  public ResponseEntity<Profile> myProfile(@RequestHeader(value = "Authorization", required = false) String auth,
                                           @RequestParam(required = false) String userEmail) {
    String subject = guard.require(auth);
    String user = subject != null ? subject : userEmail;
    var res = facade.getOrCreateProfile(user);
    return ResponseEntity.ok(res);
  }

  @PostMapping("/profile")
  public ResponseEntity<Profile> updateProfile(@RequestHeader(value = "Authorization", required = false) String auth,
                                               @Valid @RequestBody ProfileUpdateDto dto) {
    String subject = guard.require(auth);
    String user = subject != null ? subject : dto.getUserEmail();
    Role role = dto.getRole();
    var res = facade.updateProfile(user, role, dto.getSkills(), dto.getBio());
    return ResponseEntity.ok(res);
  }

  @GetMapping("/connections")
  public ResponseEntity<List<Connection>> listConnections(@RequestHeader(value = "Authorization", required = false) String auth,
                                                          @RequestParam(required = false) String userEmail) {
    String subject = guard.require(auth);
    String user = subject != null ? subject : userEmail;
    var res = facade.listConnections(user);
    return ResponseEntity.ok(res);
  }

  @PostMapping("/connections")
  public ResponseEntity<Connection> request(@RequestHeader(value = "Authorization", required = false) String auth,
                                            @Valid @RequestBody ConnectionRequestDto dto) {
    String subject = guard.require(auth);
    String requester = subject != null ? subject : dto.getUserEmail();
    var res = facade.requestConnection(requester, dto.getTargetUserId(), dto.getMessage());
    return ResponseEntity.status(201).body(res);
  }

  @PostMapping("/connections/{id}/accept")
  public ResponseEntity<Connection> accept(@RequestHeader(value = "Authorization", required = false) String auth,
                                           @PathVariable String id,
                                           @RequestParam(required = false) String userEmail) {
    String subject = guard.require(auth);
    String user = subject != null ? subject : userEmail;
    var res = facade.acceptConnection(user, java.util.UUID.fromString(id));
    return ResponseEntity.ok(res);
  }

  @PostMapping("/connections/{id}/reject")
  public ResponseEntity<Connection> reject(@RequestHeader(value = "Authorization", required = false) String auth,
                                           @PathVariable String id,
                                           @RequestParam(required = false) String userEmail) {
    String subject = guard.require(auth);
    String user = subject != null ? subject : userEmail;
    var res = facade.rejectConnection(user, java.util.UUID.fromString(id));
    return ResponseEntity.ok(res);
  }
}
