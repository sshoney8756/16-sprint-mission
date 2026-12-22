package com.sprint.mission.discodeit.exception.storage;

import com.sprint.mission.discodeit.exception.DiscodeitException;
import com.sprint.mission.discodeit.exception.ErrorCode;
import java.util.Map;

public class StorageException extends DiscodeitException {
    public StorageException(ErrorCode errorCode, Map<String, Object> details, Throwable cause) {
        super(errorCode, details, cause);
    }

    public StorageException(ErrorCode errorCode, Map<String, Object> details) {
        super(errorCode, details);
    }
}
