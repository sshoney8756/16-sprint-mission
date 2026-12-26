package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.user.UserCreateRequest;
import com.sprint.mission.discodeit.dto.user.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.exception.user.DuplicateUserException;
import com.sprint.mission.discodeit.exception.user.UserNotFoundException;
import com.sprint.mission.discodeit.fixture.BinaryContentFixture;
import com.sprint.mission.discodeit.fixture.UserFixture;
import com.sprint.mission.discodeit.fixture.UserStatusFixture;
import com.sprint.mission.discodeit.mapper.BinaryContentMapperImpl;
import com.sprint.mission.discodeit.mapper.PageableMapper;
import com.sprint.mission.discodeit.mapper.PageableMapperImpl;
import com.sprint.mission.discodeit.mapper.UserMapper;
import com.sprint.mission.discodeit.mapper.UserMapperImpl;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.basic.BasicUserService;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private ReadStatusRepository readStatusRepository;

    @Mock
    private UserStatusRepository userStatusRepository;

    @Mock
    private BinaryContentService binaryContentService;

    @Spy
    private PageableMapper pageableMapper = new PageableMapperImpl();

    @Spy
    private UserMapper userMapper = new UserMapperImpl(new BinaryContentMapperImpl());

    @InjectMocks
    private BasicUserService userService;

    @Test
    @DisplayName("사용자가 프로필 이미지 없이 정상적으로 등록된다.")
    void createUser_without_profileImage_success() {
        // given
        UserCreateRequest request = UserFixture.createRequest();
        User user = UserFixture.createUser();
        UserStatus userStatus = UserStatusFixture.createUserStatus(user);

        given(userRepository.save(any(User.class)))
                .willReturn(user);
        given(userStatusRepository.save(any(UserStatus.class)))
                .willReturn(userStatus);

        //when
        UserDto userDto = userService.create(request, null);

        //then
        then(userStatusRepository).should().save(any(UserStatus.class));
        assertThat(userDto.username()).isEqualTo(request.username());
        assertThat(userDto.email()).isEqualTo(request.email());
        assertThat(userDto.online()).isTrue();
        assertThat(userDto.profile()).isNull();
    }

    @Test
    @DisplayName("사용자가 프로필 이미지와 함께 정상적으로 등록된다.")
    void createUser_with_profileImage_success() {
        // given
        UserCreateRequest request = UserFixture.createRequest();
        MockMultipartFile profileImage = BinaryContentFixture.createMultipartFile();
        BinaryContent binaryContent = BinaryContentFixture.createBinaryContent();
        User user = UserFixture.createUser();
        UserStatus userStatus = UserStatusFixture.createUserStatus(user);

        user.setProfile(binaryContent);

        given(binaryContentService.createAndSaveEntityFromMultipartFile(profileImage))
                .willReturn(binaryContent);
        given(userRepository.save(any(User.class)))
                .willReturn(user);
        given(userStatusRepository.save(any(UserStatus.class)))
                .willReturn(userStatus);

        //when
        UserDto userDto = userService.create(request, profileImage);

        //then
        then(userStatusRepository).should().save(any(UserStatus.class));
        assertThat(userDto.username()).isEqualTo(request.username());
        assertThat(userDto.email()).isEqualTo(request.email());
        assertThat(userDto.online()).isTrue();
        assertThat(userDto.profile()).isNotNull();
    }

    @Test
    @DisplayName("이미 존재하는 이메일로 가입 요청 시 예외가 발생하고 저장되지 않는다.")
    void createUser_fail_duplicateEmail() {
        // given
        UserCreateRequest request = UserFixture.createRequest();
        given(userRepository.existsByEmail(request.email())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> userService.create(request, null))
                .isInstanceOf(DuplicateUserException.class);

        then(binaryContentService).should(never()).createAndSaveEntityFromMultipartFile(any());
        then(userRepository).should(never()).save(any(User.class));
        then(userStatusRepository).should(never()).save(any(UserStatus.class));
    }

    @Test
    @DisplayName("이미 존재하는 유저네임으로 가입 요청 시 예외가 발생하고 저장되지 않는다.")
    void createUser_fail_duplicateUsername() {
        // given
        UserCreateRequest request = UserFixture.createRequest();
        given(userRepository.existsByUsername(request.username())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> userService.create(request, null))
                .isInstanceOf(DuplicateUserException.class);

        then(binaryContentService).should(never()).createAndSaveEntityFromMultipartFile(any());
        then(userRepository).should(never()).save(any(User.class));
        then(userStatusRepository).should(never()).save(any(UserStatus.class));
    }

    @Test
    @DisplayName("사용자 정보와 프로필 이미지가 정상적으로 수정된다.")
    void updateUser_success() {
        // given
        User user = UserFixture.createUser();
        UserStatus userStatus = UserStatusFixture.createUserStatus(user);

        UserUpdateRequest request = UserFixture.updateRequest();
        MockMultipartFile profileImage = BinaryContentFixture.createMultipartFile();
        BinaryContent binaryContent = BinaryContentFixture.createBinaryContent();

        given(userRepository.findById(user.getId())).willReturn(Optional.of(user));
        given(userRepository.findByUsername(request.newUsername())).willReturn(Optional.empty());
        given(userRepository.findByEmail(request.newEmail())).willReturn(Optional.empty());
        given(binaryContentService.createAndSaveEntityFromMultipartFile(profileImage))
                .willReturn(binaryContent);
        // when
        UserDto userDto = userService.update(user.getId(), request, profileImage);

        // then
        then(binaryContentService).should().createAndSaveEntityFromMultipartFile(profileImage);

        assertThat(userDto.username()).isEqualTo(request.newUsername());
        assertThat(userDto.email()).isEqualTo(user.getEmail());
        assertThat(userDto.profile()).isNotNull();
    }

    @Test
    @DisplayName("존재하지 않는 사용자 ID로 수정 요청 시 예외가 발생한다.")
    void updateUser_fail_userNotFound() {
        // given
        UUID userId = UUID.randomUUID();
        UserUpdateRequest request = UserFixture.updateRequest();

        given(userRepository.findById(userId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.update(userId, request, null))
                .isInstanceOf(UserNotFoundException.class);

        then(userRepository).should(never()).findByUsername(any());
        then(userRepository).should(never()).findByEmail(any());
        then(binaryContentService).should(never()).createAndSaveEntityFromMultipartFile(any());
    }

    @Test
    @DisplayName("사용자와 연관된 프로필 이미지 및 읽음 상태가 정상적으로 삭제된다.")
    void deleteUser_success() {
        // given
        User user = UserFixture.createUser();
        BinaryContent binaryContent = BinaryContentFixture.createBinaryContent();
        UserStatusFixture.createUserStatus(user);
        user.setProfile(binaryContent);

        UUID userId = user.getId();
        List<ReadStatus> readStatuses = List.of();

        given(userRepository.findById(userId)).willReturn(Optional.of(user));
        given(readStatusRepository.findAllByUserId(userId)).willReturn(readStatuses);

        // when
        userService.delete(userId);

        // then
        then(readStatusRepository).should().findAllByUserId(userId);
        then(readStatusRepository).should().deleteAll(readStatuses);
        then(userRepository).should().delete(user);

        assertThat(user.getProfile()).isNull();
    }

    @Test
    @DisplayName("존재하지 않는 사용자 ID로 삭제 요청 시 예외가 발생한다.")
    void deleteUser_fail_userNotFound() {
        // given
        UUID userId = UUID.randomUUID();

        given(userRepository.findById(userId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.delete(userId))
                .isInstanceOf(UserNotFoundException.class);

        then(readStatusRepository).should(never()).findAllByUserId(any());
        then(readStatusRepository).should(never()).deleteAll(anyList());
        then(userRepository).should(never()).delete(any(User.class));
    }

    @Test
    @DisplayName("사용자 ID로 사용자가 정상적으로 조회된다.")
    void findById_success() {
        // given
        User user = UserFixture.createUser();
        UserStatusFixture.createUserStatus(user);

        given(userRepository.findById(user.getId())).willReturn(Optional.of(user));

        // when
        UserDto userDto = userService.findById(user.getId());

        // then
        assertThat(userDto.id()).isEqualTo(user.getId());
        assertThat(userDto.username()).isEqualTo(user.getUsername());
        assertThat(userDto.email()).isEqualTo(user.getEmail());
    }

    @Test
    @DisplayName("존재하지 않는 사용자 ID로 조회하면 예외가 발생한다.")
    void findById_fail_userNotFound() {
        // given
        UUID userId = UUID.randomUUID();

        given(userRepository.findById(userId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.findById(userId))
                .isInstanceOf(UserNotFoundException.class);

        then(userMapper).should(never()).toDto(any(User.class));
    }

    @Test
    @DisplayName("본인의 이름과 이메일을 유지한 수정은 중복으로 처리되지 않는다.")
    void updateUser_success_keepOwnUsernameAndEmail() {
        // given
        User user = UserFixture.createUser();
        UserStatusFixture.createUserStatus(user);
        UserUpdateRequest request =
                new UserUpdateRequest(user.getUsername(), user.getEmail(), "newPassword123");

        given(userRepository.findById(user.getId())).willReturn(Optional.of(user));
        given(userRepository.findByUsername(request.newUsername())).willReturn(Optional.of(user));
        given(userRepository.findByEmail(request.newEmail())).willReturn(Optional.of(user));

        // when
        UserDto userDto = userService.update(user.getId(), request, null);

        // then
        assertThat(userDto.username()).isEqualTo(request.newUsername());
        assertThat(userDto.email()).isEqualTo(request.newEmail());
        assertThat(user.getPassword()).isEqualTo(request.newPassword());
        then(binaryContentService).should(never()).createAndSaveEntityFromMultipartFile(any());
    }

    @Test
    @DisplayName("다른 사용자가 사용 중인 이름으로 수정하면 예외가 발생한다.")
    void updateUser_fail_duplicateUsername() {
        // given
        User user = UserFixture.createUser();
        UserUpdateRequest request = UserFixture.updateRequest();
        User otherUser = UserFixture.createUserWithNameAndEmail(request.newUsername(), "other@codeit.com");

        given(userRepository.findById(user.getId())).willReturn(Optional.of(user));
        given(userRepository.findByUsername(request.newUsername())).willReturn(Optional.of(otherUser));

        // when & then
        assertThatThrownBy(() -> userService.update(user.getId(), request, null))
                .isInstanceOf(DuplicateUserException.class);

        then(userRepository).should(never()).findByEmail(any());
    }

    @Test
    @DisplayName("다른 사용자가 사용 중인 이메일로 수정하면 예외가 발생한다.")
    void updateUser_fail_duplicateEmail() {
        // given
        User user = UserFixture.createUser();
        String originalEmail = user.getEmail();
        UserUpdateRequest request = UserFixture.updateRequestWithEmail(user.getEmail());
        User otherUser = UserFixture.createUserWithNameAndEmail("다른사용자", request.newEmail());

        given(userRepository.findById(user.getId())).willReturn(Optional.of(user));
        given(userRepository.findByUsername(request.newUsername())).willReturn(Optional.empty());
        given(userRepository.findByEmail(request.newEmail())).willReturn(Optional.of(otherUser));

        // when & then
        assertThatThrownBy(() -> userService.update(user.getId(), request, null))
                .isInstanceOf(DuplicateUserException.class);

        assertThat(user.getEmail()).isEqualTo(originalEmail);
    }
}
