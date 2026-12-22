package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.PageResponse;
import com.sprint.mission.discodeit.dto.message.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.message.MessageFindAllRequest;
import com.sprint.mission.discodeit.dto.message.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.base.BaseEntity;
import com.sprint.mission.discodeit.exception.channel.ChannelNotFoundException;
import com.sprint.mission.discodeit.exception.message.MessageNotFoundException;
import com.sprint.mission.discodeit.exception.user.UserNotFoundException;
import com.sprint.mission.discodeit.mapper.MessageMapper;
import com.sprint.mission.discodeit.mapper.PageableMapper;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.BinaryContentService;
import com.sprint.mission.discodeit.service.MessageService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@Service
@Transactional
public class BasicMessageService implements MessageService {
    private final BinaryContentService binaryContentService;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;
    private final BinaryContentRepository binaryContentRepository;
    private final MessageMapper messageMapper;
    private final PageableMapper pageableMapper;

    @Override
    public MessageDto create(MessageCreateRequest createRequest,
                             List<MultipartFile> attachments) {
        UUID authorId = createRequest.authorId();
        UUID channelId = createRequest.channelId();
        String content = createRequest.content();

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> UserNotFoundException.withId(authorId));
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> ChannelNotFoundException.withId(channelId));

        Message message = new Message(author, channel, content);

        if (attachments != null && !attachments.isEmpty()) {
            List<BinaryContent> binaryContents = attachments.stream().map(binaryContentService::createAndSaveEntityFromMultipartFile).toList();
            binaryContents.forEach(message::addAttachment);
        }
        messageRepository.save(message);
        return messageMapper.toDto(message);
    }

    @Override
    public MessageDto update(UUID id, MessageUpdateRequest updateRequest) {
        String newContent = updateRequest.newContent();

        Message message = messageRepository.findById(id)
                .orElseThrow(() -> MessageNotFoundException.withId(id));

        message.update(newContent);
        return messageMapper.toDto(message);
    }

    @Transactional(readOnly = true)
    @Override
    public MessageDto findById(UUID id) {
        Message message = messageRepository.findById(id)
                .orElseThrow(() -> MessageNotFoundException.withId(id));
        return messageMapper.toDto(message);
    }

    @Transactional(readOnly = true)
    @Override
    public PageResponse<MessageDto> findMessagesByChannelIdWithCursor(MessageFindAllRequest pageRequest, Pageable pageable) {
        UUID channelId = pageRequest.channelId();
        Instant cursor = pageRequest.cursor() != null ? pageRequest.cursor() : Instant.now();
        Slice<Message> slice = messageRepository.findAllByChannelIdAndCreatedAtLessThanOrderByCreatedAtDesc(channelId, cursor, pageable);

        // 영속성 컨텍스트에 메세지의 첨부파일 데이터 영속화
        if (!slice.isEmpty()) {
            messageRepository.fetchAttachmentsByMessages(slice.getContent());
        }

        return pageableMapper.toPageResponse(slice, BaseEntity::getCreatedAt, messageMapper::toDto);
    }

    @Override
    public void delete(UUID id) {
        Message message = messageRepository.findById(id)
                .orElseThrow(() -> MessageNotFoundException.withId(id));

        List<BinaryContent> attachments = message.getAttachments();

        binaryContentRepository.deleteAll(attachments);
        messageRepository.delete(message);
    }
}
