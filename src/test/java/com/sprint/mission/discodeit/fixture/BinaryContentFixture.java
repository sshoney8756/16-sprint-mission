package com.sprint.mission.discodeit.fixture;

import com.sprint.mission.discodeit.entity.BinaryContent;
import java.nio.charset.StandardCharsets;
import org.springframework.mock.web.MockMultipartFile;

public class BinaryContentFixture {
    public static MockMultipartFile createMultipartFile() {
        return new MockMultipartFile(
                "file",
                "profile.png",
                "image/png",
                "mockImageData".getBytes(StandardCharsets.UTF_8)
        );
    }

    public static BinaryContent createBinaryContent() {
        return new BinaryContent("profile.png", 3554L, "image/png");
    }
}
