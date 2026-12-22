package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PageResponse;
import com.sprint.mission.discodeit.dto.channel.FindAllChannelsRequest;
import com.sprint.mission.discodeit.dto.channel.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.channel.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.channel.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.base.BaseEntity;
import com.sprint.mission.discodeit.exception.channel.ChannelNotFoundException;
import com.sprint.mission.discodeit.exception.channel.PrivateChannelUpdateException;
import com.sprint.mission.discodeit.exception.user.UserNotFoundException;
import com.sprint.mission.discodeit.mapper.ChannelMapper;
import com.sprint.mission.discodeit.mapper.PageableMapper;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Transactional
public class BasicChannelService implements ChannelService {
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final ReadStatusRepository readStatusRepository;
    private final MessageRepository messageRepository;
    private final ChannelMapper channelMapper;
    private final PageableMapper pageableMapper;

    @Override
    public ChannelDto createPublic(PublicChannelCreateRequest createRequest) {
        String name = createRequest.name();
        String description = createRequest.description();

        Channel channel = new Channel(name, description, ChannelType.PUBLIC);
        channelRepository.save(channel);
        return channelMapper.toDto(channel, List.of(), List.of());
    }

    @Override
    public ChannelDto createPrivate(PrivateChannelCreateRequest createRequest) {
        List<UUID> userIds = createRequest.participantIds();
        Channel channel = new Channel(ChannelType.PRIVATE);
        List<UUID> distinctUserIds = new ArrayList<>(new LinkedHashSet<>(userIds));

        List<User> users = userRepository.findAllByIdIn(distinctUserIds);
        if (users.size() != distinctUserIds.size()) {
            throw UserNotFoundException.withIds(distinctUserIds);
        }

        channelRepository.save(channel);

        List<ReadStatus> readStatuses = users.stream().map(user -> new ReadStatus(user, channel)).toList();
        readStatusRepository.saveAll(readStatuses);

        return channelMapper.toDto(channel, readStatuses, List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ChannelDto> findAllByUserId(FindAllChannelsRequest findRequest, Pageable pageable) {
        UUID userId = findRequest.userId();
        Instant cursor = findRequest.cursor() != null ? findRequest.cursor() : Instant.now();
        Slice<Channel> slice = channelRepository.findAllByUserIdWithCursor(userId, cursor, pageable);
        List<ReadStatus> readStatuses = readStatusRepository.findAllByChannelIn(slice.getContent());
        List<Message> lastMessages = messageRepository.findLatestMessagesByChannels(slice.getContent());

        return pageableMapper.toPageResponse(
                slice,
                BaseEntity::getCreatedAt,
                channel -> channelMapper.toDto(channel, readStatuses, lastMessages));
    }

    @Override
    public ChannelDto update(UUID id, PublicChannelUpdateRequest updateRequest) {
        Channel channel = channelRepository.findById(id)
                .orElseThrow(() -> ChannelNotFoundException.withId(id));
        if (channel.getType() == ChannelType.PRIVATE) {
            throw PrivateChannelUpdateException.withId(id);
        }

        String newName = updateRequest.newName();
        String newDescription = updateRequest.newDescription();

        channel.update(newName, newDescription);

        List<ReadStatus> readStatuses = readStatusRepository.findAllByChannelIn(List.of(channel));
        List<Message> lastMessages = messageRepository.findLatestMessagesByChannels(List.of(channel));

        return channelMapper.toDto(channel, readStatuses, lastMessages);
    }

    @Override
    public void delete(UUID id) {
        Channel channel = channelRepository.findById(id)
                .orElseThrow(() -> ChannelNotFoundException.withId(id));

        messageRepository.deleteAll(messageRepository.findAllByChannelId(id));
        readStatusRepository.deleteAll(readStatusRepository.findAllByChannelId(id));
        channelRepository.delete(channel);
    }
}
