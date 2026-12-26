package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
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
import static org.hibernate.Hibernate.isInitialized;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@EnableJpaAuditing
public class MessageRepositoryTest {
    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChannelRepository channelRepository;

    @Autowired
    private EntityManager em;

    @Test
    @DisplayName("채널 ID와 커서 기준으로 메시지를 슬라이스 조회한다")
    void findAllByChannelIdAndCreatedAtLessThanOrderByCreatedAtDesc_Success() {
        // given
        User author = userRepository.save(new User("user1", "user1@test.com", "password"));
        Channel channel = channelRepository.save(new Channel("channel1", "description", ChannelType.PUBLIC));
        Channel otherChannel = channelRepository.save(new Channel("channel2", "description", ChannelType.PUBLIC));

        Message message1 = new Message(author, channel, "message1");
        Message message2 = new Message(author, channel, "message2");
        Message message3 = new Message(author, channel, "message3");
        Message otherMessage = new Message(author, otherChannel, "other message");

        messageRepository.saveAll(List.of(message1, message2, message3, otherMessage));
        messageRepository.flush();

        Instant cursor = Instant.now().plusSeconds(10);

        // when
        Slice<Message> result = messageRepository.findAllByChannelIdAndCreatedAtLessThanOrderByCreatedAtDesc(
                channel.getId(), cursor, PageRequest.of(0, 2));

        // then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).extracting(Message::getChannel)
                .extracting(Channel::getId)
                .containsOnly(channel.getId());

        assertThat(result.getNumberOfElements()).isEqualTo(2);
        assertThat(result.getSize()).isEqualTo(2); assertThat(result.hasNext()).isTrue();
    }

    @Test
    @DisplayName("커서 이전에 생성된 메시지가 없으면 빈 슬라이스를 반환한다")
    void findAllByChannelIdAndCreatedAtLessThanOrderByCreatedAtDesc_Empty() {
        // given
        User author = userRepository.save(new User("user1", "user1@test.com", "password"));
        Channel channel = channelRepository.save(new Channel("channel1", "description", ChannelType.PUBLIC));
        messageRepository.save(new Message(author, channel, "message1")); messageRepository.flush();

        Instant cursor = Instant.MIN;

        // when
        Slice<Message> result = messageRepository.findAllByChannelIdAndCreatedAtLessThanOrderByCreatedAtDesc(
                channel.getId(), cursor, PageRequest.of(0, 10));

        // then
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getNumberOfElements()).isZero(); assertThat(result.hasNext()).isFalse();
    }

    @Test
    @DisplayName("여러 채널의 최신 메시지를 조회한다")
    void findLatestMessagesByChannels_Success() throws InterruptedException {
        // given
        User author = userRepository.save(new User("user1", "user1@test.com", "password"));
        Channel channel1 = channelRepository.save(new Channel("channel1", "description", ChannelType.PUBLIC));
        Channel channel2 = channelRepository.save(new Channel("channel2", "description", ChannelType.PUBLIC));

        Message oldMessage1 = messageRepository.save(new Message(author, channel1, "old message1"));
        messageRepository.flush();

        Thread.sleep(20);

        Message latestMessage1 = messageRepository.save(new Message(author, channel1, "latest message1")); messageRepository.flush();

        Message oldMessage2 = messageRepository.save(new Message(author, channel2, "old message2"));
        messageRepository.flush();

        Thread.sleep(20);

        Message latestMessage2 = messageRepository.save(new Message(author, channel2, "latest message2")); messageRepository.flush();

        // when
        List<Message> result = messageRepository.findLatestMessagesByChannels(List.of(channel1, channel2));

        // then
        assertThat(result).hasSize(2); assertThat(result).extracting(Message::getContent)
                .containsExactlyInAnyOrder(latestMessage1.getContent(),
                        latestMessage2.getContent());

        assertThat(result).extracting(message -> message.getChannel().getId())
                .containsExactlyInAnyOrder(channel1.getId(), channel2.getId());

        assertThat(result).doesNotContain(oldMessage1, oldMessage2);
    }

    @Test
    @DisplayName("메시지가 없는 채널은 최신 메시지 조회 결과에 포함되지 않는다")
    void findLatestMessagesByChannels_Empty() {
        // given
        Channel channel = channelRepository.save(new Channel("channel1", "description", ChannelType.PUBLIC));

        // when
        List<Message> result = messageRepository.findLatestMessagesByChannels(List.of(channel));

        // then
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("메시지의 첨부파일을 Fetch Join으로 조회한다")
    void fetchAttachmentsByMessages_Success() {
        // given
        User author = userRepository.save(new User("user1", "user1@test.com", "password"));
        Channel channel = channelRepository.save(new Channel("channel1", "description", ChannelType.PUBLIC));

        Message message1 = new Message(author, channel, "message1");
        Message message2 = new Message(author, channel, "message2");

        BinaryContent attachment1 = new BinaryContent("file1.png", 1024L, "image/png");
        BinaryContent attachment2 = new BinaryContent("file2.pdf", 2048L, "application/pdf");
        BinaryContent attachment3 = new BinaryContent("file3.txt", 512L, "text/plain");

        em.persist(attachment1);
        em.persist(attachment2);
        em.persist(attachment3);

        message1.addAttachment(attachment1);
        message1.addAttachment(attachment2);
        message2.addAttachment(attachment3);

        messageRepository.saveAll(List.of(message1, message2)); messageRepository.flush();

        UUID message1Id = message1.getId(); UUID message2Id = message2.getId();

        em.clear();

        List<Message> messages = messageRepository.findAllById(List.of(message1Id, message2Id));

        // 연관관계가 지연 로딩 상태인지 확인
        assertThat(messages).allSatisfy(message -> assertThat(isInitialized(message.getAttachments())).isFalse());

        // when
        List<Message> result = messageRepository.fetchAttachmentsByMessages(messages);

        // then
        assertThat(result).hasSize(2);
        assertThat(result).allSatisfy(message -> assertThat(isInitialized(message.getAttachments())).isTrue());
        assertThat(result).filteredOn(message -> message.getId().equals(message1Id))
                .singleElement()
                .satisfies(message -> {
                    assertThat(message.getAttachments()).hasSize(2);
                    assertThat(message.getAttachments()).extracting(BinaryContent::getFileName)
                            .containsExactlyInAnyOrder("file1.png", "file2.pdf");
                });

        assertThat(result).filteredOn(message -> message.getId().equals(message2Id))
                .singleElement()
                .satisfies(message -> {
                    assertThat(message.getAttachments()).hasSize(1);
                    assertThat(message.getAttachments()).extracting(BinaryContent::getFileName)
                            .containsExactly("file3.txt");
                });
    }

    @Test
    @DisplayName("메시지 목록이 비어 있으면 빈 리스트를 반환한다")
    void fetchAttachmentsByMessages_Empty() {
        // given
        List<Message> messages = List.of();

        // when
        List<Message> result = messageRepository.fetchAttachmentsByMessages(messages);

        // then
        assertThat(result).isEmpty();
    }
}
