package com.lockroom.api.accounts.internal.controller;

import com.lockroom.api.accounts.internal.service.MemberProfile;
import com.lockroom.api.accounts.internal.service.MemberService;
import com.lockroom.api.accounts.internal.service.ProfileUpdate;
import com.lockroom.api.accounts.internal.service.VerifiedIdentity;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
public class MemberController {
    private final MemberService members;

    public MemberController(MemberService members) { this.members = members; }

    @PostMapping("/sync")
    public ResponseEntity<MemberProfile> synchronize(@AuthenticationPrincipal Jwt jwt) {
        return privateProfile(members.synchronize(VerifiedIdentity.from(jwt)));
    }

    @GetMapping("/me")
    public ResponseEntity<MemberProfile> me(@AuthenticationPrincipal Jwt jwt) {
        return privateProfile(members.me(VerifiedIdentity.from(jwt)));
    }

    @PutMapping("/me")
    public ResponseEntity<MemberProfile> update(@AuthenticationPrincipal Jwt jwt,
                                                @RequestBody ProfileUpdate profile) {
        return privateProfile(members.update(VerifiedIdentity.from(jwt), profile));
    }

    private static ResponseEntity<MemberProfile> privateProfile(MemberProfile profile) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(profile);
    }
}
