package com.sprint.mission.discodeit.fixture;

import com.sprint.mission.discodeit.entity.ReadStatus;
import java.util.UUID;

public class ReadStatusFixture {
    public static ReadStatus createReadStatus() {
        UUID fixedId = UUID.randomUUID();

        return new ReadStatus(UserFixture.createUser(), ChannelFixture.createPublicChannel()) {
            @Override
            public UUID getId() {
                return fixedId;
            }
        };
    }
}
