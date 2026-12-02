package com.blocksquare.conference.domain.speaker.repository;

import com.blocksquare.conference.domain.speaker.entity.Speaker;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpeakerRepository extends JpaRepository<Speaker, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT s FROM Speaker s WHERE s.id = :id
            """)
    Optional<Speaker> findByIdForUpdate(
            @Param("id") Long id
    );

    List<Speaker> findTop20ByNameContainingIgnoreCaseOrderByNameAscIdAsc(
            String name
    );
}
