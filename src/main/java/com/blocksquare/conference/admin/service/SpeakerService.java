package com.blocksquare.conference.admin.service;

import com.blocksquare.conference.admin.dto.AdminSpeakerApplicationDetailResponse;
import com.blocksquare.conference.admin.dto.AdminSpeakerApplicationSummaryResponse;
import com.blocksquare.conference.admin.dto.AdminSpeakerCandidateResponse;
import com.blocksquare.conference.admin.dto.SpeakerApplicationApproveRequest;
import com.blocksquare.conference.domain.common.ApplicationStatus;
import com.blocksquare.conference.domain.conference.repository.ConferenceRepository;
import com.blocksquare.conference.domain.speaker.entity.ConferenceSpeaker;
import com.blocksquare.conference.domain.speaker.entity.Speaker;
import com.blocksquare.conference.domain.speaker.entity.SpeakerApplication;
import com.blocksquare.conference.domain.speaker.repository.ConferenceSpeakerRepository;
import com.blocksquare.conference.domain.speaker.repository.SpeakerApplicationRepository;
import com.blocksquare.conference.domain.speaker.repository.SpeakerRepository;
import com.blocksquare.conference.global.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SpeakerService {

    private final ConferenceRepository conferenceRepository;
    private final SpeakerApplicationRepository speakerApplicationRepository;
    private final SpeakerRepository speakerRepository;
    private final ConferenceSpeakerRepository conferenceSpeakerRepository;

    public PageResponse<AdminSpeakerApplicationSummaryResponse> getApplications(
            Long conferenceId,
            ApplicationStatus status,
            Pageable pageable
    ) {

        if (!conferenceRepository.existsById(conferenceId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "존재하지 않는 컨퍼런스입니다."
            );
        }

        Page<SpeakerApplication> applications;

        if (status == null) {

            applications = speakerApplicationRepository
                    .findAllByConference_IdOrderByCreatedAtDescIdDesc(
                            conferenceId,
                            pageable
                    );

        } else {

            applications = speakerApplicationRepository
                    .findAllByConference_IdAndStatusOrderByCreatedAtDescIdDesc(
                            conferenceId,
                            status,
                            pageable
                    );
        }

        return PageResponse.from(
                applications.map(
                        AdminSpeakerApplicationSummaryResponse::from
                )
        );
    }

    public AdminSpeakerApplicationDetailResponse getApplication(
            Long conferenceId,
            Long id
    ) {

        SpeakerApplication application =
                speakerApplicationRepository
                        .findByIdAndConference_Id(id, conferenceId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "존재하지 않는 연사 신청입니다."
                        ));

        return AdminSpeakerApplicationDetailResponse.from(application);
    }

    @Transactional
    public AdminSpeakerApplicationDetailResponse approve(
            Long conferenceId,
            Long id,
            SpeakerApplicationApproveRequest request
    ) {

        SpeakerApplication application =
                getPendingApplicationForUpdate(conferenceId, id);

        Speaker speaker = resolveSpeaker(
                application,
                request.speakerId()
        );

        ConferenceSpeaker conferenceSpeaker =
                conferenceSpeakerRepository
                        .findByConferenceIdAndSpeakerId(
                                conferenceId,
                                speaker.getId()
                        )
                        .orElseGet(() ->
                                conferenceSpeakerRepository.save(
                                        new ConferenceSpeaker(
                                                application.getConference(),
                                                speaker
                                        )
                                )
                        );

        application.approve(conferenceSpeaker);

        speakerApplicationRepository.flush();

        return AdminSpeakerApplicationDetailResponse.from(application);
    }

    private Speaker resolveSpeaker(
            SpeakerApplication application,
            Long speakerId
    ) {

        if (speakerId == null) {

            return speakerRepository.save(
                    new Speaker(application.getName())
            );
        }

        return speakerRepository.findByIdForUpdate(speakerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "존재하지 않는 연사입니다."
                ));
    }

    @Transactional
    public AdminSpeakerApplicationDetailResponse reject(
            Long conferenceId,
            Long id
    ) {

        SpeakerApplication application =
                getPendingApplicationForUpdate(conferenceId, id);

        application.reject();

        speakerApplicationRepository.flush();

        return AdminSpeakerApplicationDetailResponse.from(application);
    }

    private SpeakerApplication getPendingApplicationForUpdate(
            Long conferenceId,
            Long id
    ) {

        SpeakerApplication application =
                speakerApplicationRepository
                        .findByIdForUpdate(id, conferenceId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "존재하지 않는 연사 신청입니다."
                        ));

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이미 처리된 신청입니다."
            );
        }

        return application;
    }


    public List<AdminSpeakerCandidateResponse> getSpeakerCandidates(
            Long conferenceId,
            Long id
    ) {

        SpeakerApplication application =
                speakerApplicationRepository
                        .findByIdAndConference_Id(id, conferenceId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "존재하지 않는 연사 신청입니다."
                        ));

        return speakerApplicationRepository
                .findSpeakerCandidatesByEmail(
                        application.getEmail(),
                        ApplicationStatus.APPROVED
                )
                .stream()
                .map(AdminSpeakerCandidateResponse::from)
                .toList();
    }

    public List<AdminSpeakerCandidateResponse> searchSpeakers(
            String name
    ) {

        if (name == null || name.isBlank()) {
            return List.of();
        }

        return speakerRepository
                .findTop20ByNameContainingIgnoreCaseOrderByNameAscIdAsc(
                        name.trim()
                )
                .stream()
                .map(AdminSpeakerCandidateResponse::from)
                .toList();
    }

    public PageResponse<AdminSpeakerApplicationSummaryResponse> getAllApplications(
            ApplicationStatus status,
            Pageable pageable
    ) {

        Page<SpeakerApplication> applications =
                speakerApplicationRepository.findAllApplications(
                        status,
                        pageable
                );

        return PageResponse.from(
                applications.map(
                        AdminSpeakerApplicationSummaryResponse::from
                )
        );
    }


}
