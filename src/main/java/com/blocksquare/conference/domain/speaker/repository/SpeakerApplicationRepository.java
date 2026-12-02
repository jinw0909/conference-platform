package com.blocksquare.conference.domain.speaker.repository;

import com.blocksquare.conference.domain.common.ApplicationStatus;
import com.blocksquare.conference.domain.speaker.entity.Speaker;
import com.blocksquare.conference.domain.speaker.entity.SpeakerApplication;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpeakerApplicationRepository extends JpaRepository<SpeakerApplication, Long> {

    List<SpeakerApplication> findAllByConference_IdOrderByCreatedAtDescIdDesc(Long conferenceId);

    List<SpeakerApplication> findAllByConference_IdAndStatusOrderByCreatedAtDescIdDesc(
            Long conferenceId,
            ApplicationStatus status
    );

    Optional<SpeakerApplication> findByIdAndConference_Id(Long id, Long conferenceId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT sa FROM SpeakerApplication sa
        WHERE sa.id = :id AND sa.conference.id = :conferenceId
    """)
    Optional<SpeakerApplication> findByIdForUpdate(
            @Param("id") Long id,
            @Param("conferenceId") Long conferenceId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT sa
    FROM SpeakerApplication sa
    WHERE sa.id = :id
    """)
    Optional<SpeakerApplication> findByIdForUpdate(
            @Param("id") Long id
    );

    @Query("""
    SELECT DISTINCT s
    FROM SpeakerApplication sa
    JOIN sa.conferenceSpeaker cs
    JOIN cs.speaker s
    WHERE sa.email = :email
      AND sa.status = :status
    ORDER BY s.name ASC, s.id ASC
    """)
    List<Speaker> findSpeakerCandidatesByEmail(
            @Param("email") String email,
            @Param("status") ApplicationStatus status
    );

    @Query("""
    SELECT sa
    FROM SpeakerApplication sa
    JOIN FETCH sa.conference
    WHERE (:status IS NULL OR sa.status = :status)
    ORDER BY sa.createdAt DESC, sa.id DESC
    """)
    List<SpeakerApplication> findAllApplications(
            @Param("status") ApplicationStatus status
    );

}
