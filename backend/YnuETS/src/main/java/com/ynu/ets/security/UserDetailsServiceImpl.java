package com.ynu.ets.security;

import com.ynu.ets.entity.SysUser;
import com.ynu.ets.repository.SysUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private SysUserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser sysUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();

        if (sysUser.getRoleId() != null) {
            if (sysUser.getRoleId() == 1L) {
                authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
            } else if (sysUser.getRoleId() == 2L) {
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
            } else if (sysUser.getRoleId() == 3L) {
                authorities.add(new SimpleGrantedAuthority("ROLE_HANDLER"));
            }
        }

        return new User(sysUser.getUsername(), sysUser.getPassword(), authorities);
    }
}