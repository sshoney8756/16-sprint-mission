package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.auth.AuthUserRequest;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.exception.auth.InvalidCredentialsException;
import com.sprint.mission.discodeit.mapper.UserMapper;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.AuthService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class BasicAuthService implements AuthService {
    private final UserRepository userRepository;
    private final UserMapper mapper;

    @Override
    @Transactional
    public UserDto login(AuthUserRequest authRequest) {
        String name = authRequest.username();
        String password = authRequest.password();

        User user = userRepository.findByUsername(name)
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.getPassword().equals(password)) {
            throw new InvalidCredentialsException();
        }

        user.getStatus().update(Instant.now());
        return mapper.toDto(user);
    }
}
