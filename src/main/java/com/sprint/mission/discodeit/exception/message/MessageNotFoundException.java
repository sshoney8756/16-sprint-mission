package com.sprint.mission.discodeit.exception.message;

import com.sprint.mission.discodeit.exception.ErrorCode;
import java.util.Map;
import java.util.UUID;

public class MessageNotFoundException extends MessageException {
    public MessageNotFoundException(Map<String, Object> details) {
        super(ErrorCode.MESSAGE_NOT_FOUND, details);
    }

    public static MessageNotFoundException withId(UUID id) {
        return new MessageNotFoundException(Map.of("id", id));
    }
}
