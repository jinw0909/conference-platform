package com.blocksquare.conference.user.service;

import com.blocksquare.conference.domain.conference.entity.Conference;
import com.blocksquare.conference.domain.conference.repository.ConferenceRepository;
import com.blocksquare.conference.domain.speaker.entity.SpeakerApplication;
import com.blocksquare.conference.domain.speaker.repository.ConferenceSpeakerRepository;
import com.blocksquare.conference.domain.speaker.repository.SpeakerApplicationRepository;
import com.blocksquare.conference.domain.verification.enums.ApplicationType;
import com.blocksquare.conference.domain.verification.event.ApplicationEmailVerificationEvent;
import com.blocksquare.conference.user.dto.ApplicationResponse;
import com.blocksquare.conference.user.dto.SpeakerApplicationRequest;
import com.blocksquare.conference.user.dto.SpeakerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserSpeakerService {

    private final ConferenceRepository conferenceRepository;
    private final ConferenceSpeakerRepository conferenceSpeakerRepository;
    private final SpeakerApplicationRepository speakerApplicationRepository;
    private final ApplicationEmailVerificationService verificationService;
    private final ApplicationEventPublisher eventPublisher;

    public List<SpeakerResponse> getSpeakers(Long conferenceId) {

        if (!conferenceRepository.existsById(conferenceId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "존재하지 않는 컨퍼런스입니다."
            );
        }

        return conferenceSpeakerRepository
                .findPublishedSpeakers(conferenceId)
                .stream()
                .map(SpeakerResponse::from)
                .toList();
    }

    @Transactional
    public ApplicationResponse apply(
            Long conferenceId,
            SpeakerApplicationRequest request
    ) {
        Conference conference = conferenceRepository.findById(conferenceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "존재하지 않는 컨퍼런스입니다."
                ));

        if (!conference.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "현재 신청을 받지 않는 컨퍼런스입니다."
            );
        }

        List<String> socialUrls = request.socialUrls() == null
                ? List.of()
                : request.socialUrls().stream()
                .map(String::trim)
                .toList();

        if (socialUrls.stream().distinct().count() != socialUrls.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "중복된 소셜 미디어 링크가 존재합니다."
            );
        }

        SpeakerApplication application = new SpeakerApplication(
                conference,
                request.name().trim(),
                request.companyName().trim(),
                request.email().trim().toLowerCase(Locale.ROOT),
                request.phone().trim(),
                socialUrls,
                request.presentationContent().trim(),
                request.privacyAgreed()
        );

        SpeakerApplication saved =
                speakerApplicationRepository.save(application);

        String rawToken = verificationService.issueInitialToken(
                ApplicationType.SPEAKER,
                saved.getId()
        );

        eventPublisher.publishEvent(
                new ApplicationEmailVerificationEvent(
                        ApplicationType.SPEAKER,
                        saved.getId(),
                        conference.getName(),
                        saved.getName(),
                        saved.getEmail(),
                        rawToken
                )
        );

        return new ApplicationResponse(
                saved.getId(),
                saved.getStatus()
        );

    }
}
