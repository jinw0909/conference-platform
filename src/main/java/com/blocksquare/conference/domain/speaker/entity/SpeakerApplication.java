package com.blocksquare.conference.domain.speaker.entity;

import com.blocksquare.conference.domain.common.ApplicationStatus;
import com.blocksquare.conference.domain.conference.entity.Conference;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "speaker_application")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SpeakerApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conference_id", nullable = false)
    private Conference conference;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 200)
    private String companyName;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(nullable = false, length = 30)
    private String phone;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "social_urls", columnDefinition = "json")
    private List<String> socialUrls = new ArrayList<>();

    @Column(nullable = false, columnDefinition = "TEXT")
    private String presentationContent;

    @Column(nullable = false)
    private boolean privacyAgreed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    private Instant emailVerifiedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conference_speaker_id")
    private ConferenceSpeaker conferenceSpeaker;

    public SpeakerApplication(
            Conference conference,
            String name,
            String companyName,
            String email,
            String phone,
            List<String> socialUrls,
            String presentationContent,
            boolean privacyAgreed
    ) {
        this.conference = conference;
        this.name = name;
        this.companyName = companyName;
        this.email = email;
        this.phone = phone;
        this.socialUrls = new ArrayList<>(socialUrls);
        this.presentationContent = presentationContent;
        this.privacyAgreed = privacyAgreed;
    }

    public boolean isEmailVerified() {
        return emailVerifiedAt != null;
    }

    public void verifyEmail(Instant now) {
        if (!isEmailVerified()) {
            this.emailVerifiedAt = now;
        }
    }

    public void approve(ConferenceSpeaker conferenceSpeaker) {

        this.conferenceSpeaker = conferenceSpeaker;
        this.status = ApplicationStatus.APPROVED;
    }

    public void reject() {

        this.status = ApplicationStatus.REJECTED;
    }
}
