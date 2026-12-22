package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentDto;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.exception.binarycontent.BinaryContentNotFoundException;
import com.sprint.mission.discodeit.exception.binarycontent.BinaryContentReadException;
import com.sprint.mission.discodeit.mapper.BinaryContentMapper;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.BinaryContentService;
import com.sprint.mission.discodeit.storage.BinaryContentStorage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@Service
@Transactional
public class BasicBinaryContentService implements BinaryContentService {
    private final BinaryContentRepository binaryContentRepository;
    private final UserRepository userRepository;
    private final BinaryContentStorage storage;
    private final BinaryContentMapper mapper;

    @Override
    public BinaryContentDto create(MultipartFile createRequest) {
        BinaryContent binaryContent = createAndSaveEntityFromMultipartFile(createRequest);
        return mapper.toDto(binaryContent);
    }

    @Override
    public BinaryContent createAndSaveEntityFromMultipartFile(MultipartFile multipartFile) {
        String fileName = multipartFile.getOriginalFilename();
        Long size = multipartFile.getSize();
        String contentType = multipartFile.getContentType();
        BinaryContent binaryContent = new BinaryContent(fileName, size, contentType);
        binaryContentRepository.save(binaryContent);

        try {
            storage.put(binaryContent.getId(), multipartFile.getBytes());
        } catch (IOException e) {
            throw BinaryContentReadException.of(fileName, e);
        }
        return binaryContent;
    }

    @Override
    @Transactional(readOnly = true)
    public BinaryContentDto findById(UUID id) {
        BinaryContent binaryContent = binaryContentRepository.findById(id)
                .orElseThrow(() -> BinaryContentNotFoundException.withId(id));
        return mapper.toDto(binaryContent);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BinaryContentDto> findAll() {
        return binaryContentRepository.findAll()
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BinaryContentDto> findAllByIdIn(List<UUID> binaryContentIds) {
        List<UUID> distinctIds = new ArrayList<>(new LinkedHashSet<>(binaryContentIds));

        List<BinaryContent> binaryContents = binaryContentRepository.findAllById(distinctIds);
        if (binaryContents.size() != distinctIds.size()) {
            throw BinaryContentNotFoundException.withIds(distinctIds);
        }

        return binaryContents
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public void delete(UUID id) {
        BinaryContent binaryContent = binaryContentRepository.findById(id)
                .orElseThrow(() -> BinaryContentNotFoundException.withId(id));

        userRepository.findByProfileId(id).ifPresent(user -> {
            user.setProfile(null);
        });

        binaryContentRepository.delete(binaryContent);
    }
}
