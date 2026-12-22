package com.sprint.mission.discodeit.exception.user;

import com.sprint.mission.discodeit.exception.ErrorCode;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class UserNotFoundException extends UserException {
    public UserNotFoundException(Map<String, Object> details) {
        super(ErrorCode.USER_NOT_FOUND, details);
    }

    public static UserNotFoundException withId(UUID id) {
        return new UserNotFoundException(Map.of("id", id));
    }

    public static UserNotFoundException withIds(List<UUID> ids) {
        return new UserNotFoundException(Map.of("ids", ids));
    }
}
