package com.sprint.mission.discodeit.exception.userstatus;

import com.sprint.mission.discodeit.exception.ErrorCode;
import java.util.Map;
import java.util.UUID;

public class UserStatusNotFoundException extends UserStatusException {
    public UserStatusNotFoundException(Map<String, Object> details) {
        super(ErrorCode.USER_STATUS_NOT_FOUND, details);
    }

    public static UserStatusNotFoundException withId(UUID id) {
        return new UserStatusNotFoundException(Map.of("id", id));
    }

    public static UserStatusNotFoundException withUserId(UUID userId) {
        return new UserStatusNotFoundException(Map.of("userId", userId));
    }
}
