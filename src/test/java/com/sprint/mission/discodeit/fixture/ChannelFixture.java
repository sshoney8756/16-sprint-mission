package com.sprint.mission.discodeit.fixture;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.channel.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.channel.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.channel.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import java.util.List;
import java.util.UUID;

public class ChannelFixture {

    public static PublicChannelCreateRequest createPublicChannelCreateRequest() {
        return new PublicChannelCreateRequest(
                "위클리 페이퍼",
                "매주 위클리 페이퍼 토픽을 제공하는 채널입니다."
        );
    }

    public static PrivateChannelCreateRequest createPrivateChannelCreateRequest(List<UUID> participantIds) {
        return new PrivateChannelCreateRequest(participantIds);
    }

    public static PublicChannelUpdateRequest createPublicChannelUpdateRequest() {
        return new PublicChannelUpdateRequest(
                "QR 코드",
                "매일 출결을 위한 QR 코드를 제공하는 채널입니다."
        );
    }

    public static Channel createPublicChannel() {
        UUID fixedId = UUID.randomUUID();

        return new Channel(
                "위클리 페이퍼",
                "매주 위클리 페이퍼 토픽을 제공하는 채널입니다.",
                ChannelType.PUBLIC
        ) {
            @Override
            public UUID getId() {
                return fixedId;
            }
        };
    }

    public static Channel createPrivateChannel() {
        UUID fixedId = UUID.randomUUID();

        return new Channel(ChannelType.PRIVATE) {
            @Override
            public UUID getId() {
                return fixedId;
            }
        };
    }

    public static ChannelDto createPublicChannelDto() {
        return new ChannelDto(
                UUID.randomUUID(),
                ChannelType.PUBLIC,
                "위클리 페이퍼",
                "매주 위클리 페이퍼 토픽을 제공하는 채널입니다.",
                List.of(),
                null
        );
    }

    public static ChannelDto createPrivateChannelDto() {
        return new ChannelDto(
                UUID.randomUUID(),
                ChannelType.PRIVATE,
                null,
                null,
                List.of(),
                null
        );
    }
}