package com.sprint.mission.discodeit.fixture;

import com.sprint.mission.discodeit.entity.ReadStatus;
import java.util.UUID;

public class ReadStatusFixture {
    public static ReadStatus createReadStatus() {
        return new ReadStatus(UserFixture.createUser(), ChannelFixture.createPublicChannel()) {
            @Override
            public UUID getId() {
                return UUID.randomUUID();
            }
        };
    }
}
