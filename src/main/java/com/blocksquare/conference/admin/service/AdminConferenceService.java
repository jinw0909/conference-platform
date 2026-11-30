package com.blocksquare.conference.admin.service;

import com.blocksquare.conference.admin.dto.AdminConferenceResponse;
import com.blocksquare.conference.admin.dto.ConferenceActiveRequest;
import com.blocksquare.conference.admin.dto.ConferenceCreateRequest;
import com.blocksquare.conference.admin.dto.ConferenceUpdateRequest;
import com.blocksquare.conference.domain.conference.entity.Conference;
import com.blocksquare.conference.domain.conference.repository.ConferenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminConferenceService {

    private final ConferenceRepository conferenceRepository;

    public List<AdminConferenceResponse> getConferences() {

        return conferenceRepository.findAll(
                        Sort.by(
                                Sort.Order.desc("year"),
                                Sort.Order.desc("id")
                        )
                )
                .stream()
                .map(AdminConferenceResponse::from)
                .toList();
    }


    public AdminConferenceResponse getConference(Long id) {
        return AdminConferenceResponse.from(findConference(id));
    }


    @Transactional
    public AdminConferenceResponse create(
            ConferenceCreateRequest request
    ) {

        if (conferenceRepository.existsBySlug(request.slug())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "이미 등록된 컨퍼런스 slug입니다."
            );
        }

        Conference conference = new Conference(
                request.name().trim(),
                request.slug(),
                request.year()
        );

        try {
            return AdminConferenceResponse.from(
                    conferenceRepository.saveAndFlush(conference)
            );
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "컨퍼런스 등록 정보가 DB 제약 조건과 충돌합니다."
            );
        }
    }

    @Transactional
    public AdminConferenceResponse changeActive(
            Long id,
            ConferenceActiveRequest request
    ) {
        Conference conference = findConference(id);

        conference.changeActive(request.active());

        return AdminConferenceResponse.from(conference);
    }

    @Transactional
    public AdminConferenceResponse update(
            Long id,
            ConferenceUpdateRequest request
    ) {
        Conference conference = findConference(id);

        conference.update(
                request.name().trim(),
                request.year()
        );

        return AdminConferenceResponse.from(conference);
    }







    private Conference findConference(Long id) {
        return conferenceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "존재하지 않는 컨퍼런스입니다."
                ));
    }

}
