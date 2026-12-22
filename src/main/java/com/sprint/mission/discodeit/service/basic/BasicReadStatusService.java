package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.PageResponse;
import com.sprint.mission.discodeit.dto.ReadStatusDto;
import com.sprint.mission.discodeit.dto.readstatus.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.readstatus.ReadStatusFindAllRequest;
import com.sprint.mission.discodeit.dto.readstatus.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.base.BaseEntity;
import com.sprint.mission.discodeit.exception.channel.ChannelNotFoundException;
import com.sprint.mission.discodeit.exception.readstatus.DuplicateReadStatusException;
import com.sprint.mission.discodeit.exception.readstatus.ReadStatusNotFoundException;
import com.sprint.mission.discodeit.exception.user.UserNotFoundException;
import com.sprint.mission.discodeit.mapper.PageableMapper;
import com.sprint.mission.discodeit.mapper.ReadStatusMapper;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ReadStatusService;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Transactional
public class BasicReadStatusService implements ReadStatusService {
    private final ReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;
    private final ReadStatusMapper readStatusMapper;
    private final PageableMapper pageableMapper;

    @Override
    public ReadStatusDto create(ReadStatusCreateRequest createRequest) {
        UUID userId = createRequest.userId();
        UUID channelId = createRequest.channelId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.withId(userId));
        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> ChannelNotFoundException.withId(channelId));

        if (readStatusRepository.findByChannelIdAndUserId(channelId, userId).isPresent()) {
            throw DuplicateReadStatusException.of(userId, channelId);
        }

        ReadStatus readStatus = new ReadStatus(user, channel);
        readStatusRepository.save(readStatus);
        return readStatusMapper.toDto(readStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public ReadStatusDto findById(UUID id) {
        ReadStatus readStatus = readStatusRepository.findById(id)
                .orElseThrow(() -> ReadStatusNotFoundException.withId(id));

        return readStatusMapper.toDto(readStatus);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReadStatusDto> findAllByUserId(ReadStatusFindAllRequest findRequest, Pageable pageable) {
        UUID userId = findRequest.userId();
        Instant cursor = findRequest.cursor() != null ? findRequest.cursor() : Instant.now();
        Slice<ReadStatus> slice = readStatusRepository
                .findAllByUserIdAndCreatedAtLessThanOrderByCreatedAtDesc(userId, cursor, pageable);

        return pageableMapper.toPageResponse(slice, BaseEntity::getCreatedAt, readStatusMapper::toDto);
    }

    @Override
    public ReadStatusDto update(UUID id, ReadStatusUpdateRequest updateRequest) {
        Instant lastReadTime = updateRequest.newLastReadAt();

        ReadStatus readStatus = readStatusRepository.findById(id)
                .orElseThrow(() -> ReadStatusNotFoundException.withId(id));

        readStatus.update(lastReadTime);
        return readStatusMapper.toDto(readStatus);
    }

    @Override
    public void delete(UUID id) {
        ReadStatus readStatus = readStatusRepository.findById(id)
                .orElseThrow(() -> ReadStatusNotFoundException.withId(id));
        
        readStatusRepository.delete(readStatus);
    }
}
