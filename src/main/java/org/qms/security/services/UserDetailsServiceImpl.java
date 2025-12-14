package org.qms.security.services;

import lombok.RequiredArgsConstructor;
import org.qms.model.QmsUser;
import org.qms.services.UserService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserService userService;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<QmsUser> optionalUser = userService.getUserByUsername(username);
        if(optionalUser.isPresent()) {
            QmsUser qmsUser = optionalUser.get();
            return UserDetailsImpl.build(qmsUser);
        } else {
            throw new UsernameNotFoundException("Username " + username + " not found");
        }
    }


}