package com.sprint.mission.discodeit.fixture;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import java.time.Instant;
import java.util.UUID;

public class UserStatusFixture {
    public static UserStatus createUserStatus(User user) {
        UUID fixedId = UUID.randomUUID();
        return new UserStatus(user, Instant.now()) {
            @Override
            public UUID getId() {
                return fixedId;
            }
        };
    }
}
