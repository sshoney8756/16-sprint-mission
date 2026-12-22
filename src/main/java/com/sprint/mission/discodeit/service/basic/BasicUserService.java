package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.PageResponse;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.user.UserCreateRequest;
import com.sprint.mission.discodeit.dto.user.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.entity.base.BaseEntity;
import com.sprint.mission.discodeit.exception.user.DuplicateUserException;
import com.sprint.mission.discodeit.exception.user.UserNotFoundException;
import com.sprint.mission.discodeit.mapper.PageableMapper;
import com.sprint.mission.discodeit.mapper.UserMapper;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.BinaryContentService;
import com.sprint.mission.discodeit.service.UserService;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@Service
@Transactional
public class BasicUserService implements UserService {
    private final BinaryContentService binaryContentService;
    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;
    private final ReadStatusRepository readStatusRepository;
    private final UserMapper userMapper;
    private final PageableMapper pageableMapper;

    @Override
    public UserDto create(UserCreateRequest createRequest, MultipartFile profileImage) {
        String username = createRequest.username();
        String email = createRequest.email();
        String password = createRequest.password();

        if (userRepository.existsByUsername(username)) {
            throw DuplicateUserException.withUsername(username);
        }

        if (userRepository.existsByEmail(email)) {
            throw DuplicateUserException.withEmail(email);
        }

        User user = new User(username, email, password);

        if (profileImage != null && !profileImage.isEmpty()) {
            BinaryContent binaryContent = binaryContentService.createAndSaveEntityFromMultipartFile(profileImage);
            user.setProfile(binaryContent);
        }
        userRepository.save(user);

        UserStatus userStatus = new UserStatus(user, Instant.now());
        userStatusRepository.save(userStatus);

        return userMapper.toDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> UserNotFoundException.withId(id));

        return userMapper.toDto(user);
    }

    @Transactional(readOnly = true)
    @Override
    public PageResponse<UserDto> findAll(Instant requestCursor, Pageable pageable) {
        Instant cursor = requestCursor != null ? requestCursor : Instant.now();
        Slice<User> slice = userRepository.findAllByCreatedAtLessThanOrderByCreatedAtDesc(cursor, pageable);

        return pageableMapper.toPageResponse(slice, BaseEntity::getCreatedAt, userMapper::toDto);
    }

    @Override
    public UserDto update(UUID userId, UserUpdateRequest updateRequest, MultipartFile profileImage) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.withId(userId));
        String newName = updateRequest.newUsername();
        String newEmail = updateRequest.newEmail();
        String newPassword = updateRequest.newPassword();

        userRepository.findByUsername(newName).ifPresent((existingUser) -> {
            if (!existingUser.getId().equals(userId)) {
                throw DuplicateUserException.withUsername(newName);
            }
        });
        userRepository.findByEmail(newEmail).ifPresent((existingUser) -> {
            if (!existingUser.getId().equals(userId)) {
                throw DuplicateUserException.withEmail(newEmail);
            }
        });

        user.update(newName, newEmail, newPassword);

        if (profileImage != null && !profileImage.isEmpty()) {
            BinaryContent binaryContent = binaryContentService.createAndSaveEntityFromMultipartFile(profileImage);
            user.setProfile(binaryContent);
        }
        return userMapper.toDto(user);
    }

    @Override
    public void delete(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> UserNotFoundException.withId(id));

        if (user.getProfile() != null) {
            user.setProfile(null);
        }

        readStatusRepository.deleteAll(readStatusRepository.findAllByUserId(id));
        userRepository.delete(user);
    }
}
