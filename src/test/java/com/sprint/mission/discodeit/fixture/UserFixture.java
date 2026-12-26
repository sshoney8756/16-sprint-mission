package com.sprint.mission.discodeit.fixture;

import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.user.UserCreateRequest;
import com.sprint.mission.discodeit.dto.user.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.User;
import java.util.UUID;

public class UserFixture {
    public static UserCreateRequest createRequest() {
        return new UserCreateRequest("김코드", "kimcode1234@codeit.com", "asdf1234!@");
    }

    public static UserUpdateRequest updateRequest() {
        return new UserUpdateRequest("이자바", null, "qwer123@!");
    }

    public static UserUpdateRequest updateRequestWithEmail(String email) {
        return new UserUpdateRequest("이자바", email, "qwer123@!");
    }


    public static User createUser() {
        UUID fixedId = UUID.randomUUID();
        UserCreateRequest createRequest = createRequest();

        return new User(createRequest.username(), createRequest.email(), createRequest.password()) {
            @Override
            public UUID getId() {
                return fixedId;
            }
        };
    }

    public static User createUserWithNameAndEmail(String name, String email) {
        UUID fixedId = UUID.randomUUID();

        return new User(name, email, "asdf1234!@") {
            @Override
            public UUID getId() {
                return fixedId;
            }
        };
    }

    public static UserDto createUserDto() {
        return new UserDto(
                UUID.randomUUID(),
                "김코드",
                "kimcode1234@codeit.com",
                BinaryContentFixture.createBinaryContentDto(),
                true
        );
    }

    public static UserDto createUserDto(User user) {
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                BinaryContentFixture.createBinaryContentDto(),
                true
        );
    }
}
