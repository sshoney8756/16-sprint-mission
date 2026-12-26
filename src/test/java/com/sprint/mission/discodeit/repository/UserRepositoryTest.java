package com.sprint.mission.discodeit.repository;


import com.sprint.mission.discodeit.entity.User;
import java.time.Instant;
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
public class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("커서 이전에 생성된 사용자를 생성일 내림차순으로 조회한다")
    void findAllByCreatedAtLessThanOrderByCreatedAtDesc_Success() throws InterruptedException {
        // given
        userRepository.save(new User("user1", "user1@test.com", "password"));
        Thread.sleep(20);

        userRepository.save(new User("user2", "user2@test.com", "password"));
        Thread.sleep(20);

        userRepository.save(new User("user3", "user3@test.com", "password"));

        userRepository.flush();

        Instant cursor = Instant.now().plusSeconds(10);

        // when
        Slice<User> result = userRepository
                .findAllByCreatedAtLessThanOrderByCreatedAtDesc(cursor, PageRequest.of(0, 2));

        // then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent())
                .extracting(User::getUsername)
                .containsExactly("user3", "user2");

        assertThat(result.hasNext()).isTrue();
        assertThat(result.getNumberOfElements()).isEqualTo(2);
        assertThat(result.getSize()).isEqualTo(2);
    }

    @Test
    @DisplayName("커서 이전에 생성된 사용자가 없으면 빈 슬라이스를 반환한다")
    void findAllByCreatedAtLessThanOrderByCreatedAtDescIdDesc_Empty() {
        // given
        User user = new User("user1", "user1@test.com", "password");
        userRepository.save(user);
        userRepository.flush();

        Instant cursor = Instant.MIN;

        // when
        Slice<User> result = userRepository
                .findAllByCreatedAtLessThanOrderByCreatedAtDesc(cursor, PageRequest.of(0, 10));

        // then
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getNumberOfElements()).isZero();
        assertThat(result.hasNext()).isFalse();
    }
}
