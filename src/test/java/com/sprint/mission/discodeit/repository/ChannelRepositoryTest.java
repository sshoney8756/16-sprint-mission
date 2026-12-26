package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@EnableJpaAuditing
public class ChannelRepositoryTest {
    @Autowired
    private ChannelRepository channelRepository;

    @Test
    @DisplayName("사용자가 조회할 수 있는 채널을 커서 기준으로 조회한다")
    void findAllByUserIdWithCursor_Success() {
        // given
        Channel channel1 = new Channel("channel1", "description1", ChannelType.PUBLIC);
        Channel channel2 = new Channel("channel2", "description2", ChannelType.PUBLIC);
        Channel channel3 = new Channel("channel3", "description3", ChannelType.PUBLIC);

        channelRepository.saveAll(List.of(channel1, channel2, channel3));
        channelRepository.flush();

        Instant cursor = Instant.now().plusSeconds(10);

        // when
        Slice<Channel> result = channelRepository.findAllByUserIdWithCursor(
                null,
                cursor,
                PageRequest.of(0, 2)
        );

        // then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent())
                .extracting(Channel::getType)
                .containsOnly(ChannelType.PUBLIC);

        assertThat(result.hasNext()).isTrue();
        assertThat(result.getNumberOfElements()).isEqualTo(2);
        assertThat(result.getSize()).isEqualTo(2);
    }

    @Test
    @DisplayName("커서 이전에 생성된 채널이 없으면 빈 슬라이스를 반환한다")
    void findAllByUserIdWithCursor_Empty() {
        // given
        Channel channel = new Channel("channel1", "description1", ChannelType.PUBLIC);
        channelRepository.save(channel);
        channelRepository.flush();

        Instant cursor = Instant.MIN;

        // when
        Slice<Channel> result = channelRepository.findAllByUserIdWithCursor(
                null,
                cursor,
                PageRequest.of(0, 10)
        );

        // then
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getNumberOfElements()).isZero();
        assertThat(result.hasNext()).isFalse();
    }
}
