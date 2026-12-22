package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserStatusDto;
import com.sprint.mission.discodeit.dto.userstatus.UserStatusCreateRequest;
import com.sprint.mission.discodeit.dto.userstatus.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.exception.user.UserNotFoundException;
import com.sprint.mission.discodeit.exception.userstatus.DuplicateUserStatusException;
import com.sprint.mission.discodeit.exception.userstatus.UserStatusNotFoundException;
import com.sprint.mission.discodeit.mapper.UserStatusMapper;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.UserStatusService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Transactional
public class BasicUserStatusService implements UserStatusService {
    private final UserStatusRepository userStatusRepository;
    private final UserRepository userRepository;
    private final UserStatusMapper mapper;

    @Override
    public UserStatusDto create(UserStatusCreateRequest createRequest) {
        UUID userId = createRequest.userId();
        Instant lastActiveTime = createRequest.lastActiveTime();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("사용자 접속 상태를 생성할 사용자가 존재하지 않습니다."));
        if (userStatusRepository.findByUserId(userId).isPresent()) {
            throw new IllegalStateException("사용자 접속 상태가 이미 존재합니다.");
        }

        UserStatus userStatus = new UserStatus(user, lastActiveTime);
        userStatusRepository.save(userStatus);
        return mapper.toDto(userStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public UserStatusDto findById(UUID id) {
        UserStatus userStatus = userStatusRepository.findById(id)
                .orElseThrow(() -> UserStatusNotFoundException.withId(id));

        return mapper.toDto(userStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public UserStatusDto findByUserId(UUID userId) {
        UserStatus userStatus = userStatusRepository.findByUserId(userId)
                .orElseThrow(() -> UserStatusNotFoundException.withUserId(userId));

        return mapper.toDto(userStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStatusDto> findAll() {
        return userStatusRepository.findAll()
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public UserStatusDto update(UUID id, UserStatusUpdateRequest updateRequest) {
        Instant lastActiveTime = updateRequest.newLastActiveAt();
        UserStatus userStatus = userStatusRepository.findById(id)
                .orElseThrow(() -> UserStatusNotFoundException.withId(id));

        userStatus.update(lastActiveTime);
        return mapper.toDto(userStatus);
    }

    @Override
    public UserStatusDto updateByUserId(UUID userId, UserStatusUpdateRequest updateRequest) {
        Instant lastActiveTime = updateRequest.newLastActiveAt();
        UserStatus userStatus = userStatusRepository.findByUserId(userId)
                .orElseThrow(() -> UserStatusNotFoundException.withUserId(userId));

        userStatus.update(lastActiveTime);
        return mapper.toDto(userStatus);
    }

    @Override
    public void delete(UUID id) {
        UserStatus userStatus = userStatusRepository.findById(id)
                .orElseThrow(() -> UserStatusNotFoundException.withId(id));

        userStatusRepository.delete(userStatus);
    }
}
