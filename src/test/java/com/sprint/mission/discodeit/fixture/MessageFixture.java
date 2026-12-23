package com.sprint.mission.discodeit.fixture;

import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.message.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.message.MessageFindAllRequest;
import com.sprint.mission.discodeit.dto.message.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class MessageFixture {
    public static Message createMessage() {
        UUID fixedId = UUID.randomUUID();

        return new Message(UserFixture.createUser(), ChannelFixture.createPublicChannel(), "안녕하세요!") {
            @Override
            public UUID getId() {
                return fixedId;
            }
        };
    }

    public static Message createMessage(User user, Channel channel) {
        UUID fixedId = UUID.randomUUID();

        return new Message(user, channel, "안녕하세요!") {
            @Override
            public UUID getId() {
                return fixedId;
            }
        };
    }

    public static MessageCreateRequest messageCreateRequest() {
        return new MessageCreateRequest(
                UUID.randomUUID(),
                "안녕하세요!",
                UUID.randomUUID()
        );
    }


    public static MessageCreateRequest messageCreateRequest(UUID userId, UUID channelId) {
        return new MessageCreateRequest(
                userId,
                "안녕하세요!",
                channelId
        );
    }

    public static MessageUpdateRequest messageUpdateRequest() {
        return new MessageUpdateRequest("수정된 메세지입니다.");
    }

    public static MessageFindAllRequest messageFindAllRequest(UUID channelId, Instant cursor) {
        return new MessageFindAllRequest(channelId, cursor);
    }

    public static MessageDto createMessageDto() {
        UserDto author = UserFixture.createUserDto();

        return new MessageDto(
                UUID.randomUUID(),
                Instant.now(),
                Instant.now(),
                "안녕하세요!",
                UUID.randomUUID(),
                author,
                List.of()
        );
    }

    public static MessageDto createMessageDto(User author, UUID channelId) {
        return new MessageDto(
                UUID.randomUUID(),
                Instant.now(),
                Instant.now(),
                "안녕하세요!",
                channelId,
                UserFixture.createUserDto(author),
                List.of()
        );
    }
}
