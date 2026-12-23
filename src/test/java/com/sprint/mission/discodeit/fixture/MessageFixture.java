package com.sprint.mission.discodeit.fixture;

import com.sprint.mission.discodeit.entity.Message;
import java.util.UUID;

public class MessageFixture {
    public static Message createMessage() {
        return new Message(UserFixture.createUser(), ChannelFixture.createPublicChannel(), "안녕하세요!") {
            @Override
            public UUID getId() {
                return UUID.randomUUID();
            }
        };
    }
}
