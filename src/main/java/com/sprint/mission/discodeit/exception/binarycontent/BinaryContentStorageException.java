package com.sprint.mission.discodeit.exception.binarycontent;

import com.sprint.mission.discodeit.exception.ErrorCode;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

public class BinaryContentStorageException extends BinaryContentException {
    public BinaryContentStorageException(Map<String, Object> details, Throwable cause) {
        super(ErrorCode.BINARY_CONTENT_STORAGE_ERROR, details, cause);
    }

    public static BinaryContentStorageException onSave(UUID binaryContentId, IOException cause) {
        return new BinaryContentStorageException(
                Map.of("operation", "save", "binaryContentId", binaryContentId),
                cause
        );
    }

    public static BinaryContentStorageException onRead(UUID binaryContentId, IOException cause) {
        return new BinaryContentStorageException(
                Map.of("operation", "read", "binaryContentId", binaryContentId),
                cause
        );
    }
}
