package com.blocksquare.conference.admin.service;

import com.blocksquare.conference.domain.admin.entity.Admin;
import com.blocksquare.conference.domain.admin.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminAuthService implements UserDetailsService {

    private final AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {

        String email = username.trim().toLowerCase(Locale.ROOT);

        Admin admin = adminRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("존재하지 않는 관리자입니다."));

        return User.builder()
                .username(admin.getEmail())
                .password(admin.getPasswordHash())
                .roles(admin.getRole().name())
                .disabled(!admin.isActive())
                .build();

    }
}
