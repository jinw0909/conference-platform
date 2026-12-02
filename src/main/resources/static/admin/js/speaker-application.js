(() => {

    const panel =
        document.getElementById("application-panel");

    const conferenceSelect =
        document.getElementById("conference-select");

    const statusSelect =
        document.getElementById("status-select");

    const tableBody =
        document.getElementById("application-list");

    const paginationContainer =
        document.getElementById("application-pagination");

    const errorBox =
        document.getElementById("application-error");

    const dialog =
        document.getElementById("application-dialog");

    const detailContainer =
        document.getElementById("application-detail");

    const detailError =
        document.getElementById("application-detail-error");

    const closeBtn =
        document.getElementById("application-close-btn");

    const cancelBtn =
        document.getElementById("application-cancel-btn");

    const approvalPanel =
        document.getElementById("application-approval");

    const verificationWarning =
        document.getElementById("application-verification-warning");

    const existingSpeakerPanel =
        document.getElementById("existing-speaker-panel");

    const approvalModes =
        document.querySelectorAll('input[name="approval-mode"]');

    const candidateList =
        document.getElementById("speaker-candidates");

    const searchInput =
        document.getElementById("speaker-search-input");

    const searchBtn =
        document.getElementById("speaker-search-btn");

    const searchResults =
        document.getElementById("speaker-search-results");

    const selectedSpeakerLabel =
        document.getElementById("selected-speaker-label");

    const approveBtn =
        document.getElementById("application-approve-btn");

    const rejectBtn =
        document.getElementById("application-reject-btn");

    const csrfToken =
        document.querySelector('meta[name="_csrf"]')?.content;

    const csrfHeader =
        document.querySelector('meta[name="_csrf_header"]')?.content;

    const speakerApiUrl = panel.dataset.speakerApiUrl;

    let selectedSpeaker = null;
    let processing = false;
    let searchRequestId = 0;

    let selectedApplication = null;
    let detailRequestId = 0;

    const apiUrl = panel.dataset.apiUrl;
    const allApplicationsApiUrl =
        panel.dataset.allApplicationsApiUrl;

    let listRequestId = 0;

    let currentPage = 0;
    let pageSize = 20;

    const statuses = {
        PENDING: {
            label: "승인 대기",
            color: "warning"
        },
        APPROVED: {
            label: "승인",
            color: "success"
        },
        REJECTED: {
            label: "반려",
            color: "danger"
        }
    };

    /* 공통 GET 요청 */

    async function getJson(url) {

        const response = await fetch(url, {
            headers: {
                "Accept": "application/json"
            }
        });

        if (response.redirected ||
            response.status === 401 ||
            response.status === 403) {

            throw new Error("로그인 상태를 확인해주세요.");
        }

        if (!response.ok) {
            throw new Error("데이터 조회에 실패했습니다.");
        }

        return response.json();
    }

    /* 컨퍼런스 목록 조회 */

    async function loadConferences() {

        try {

            const conferences = await getJson(apiUrl);

            conferenceSelect.replaceChildren();

            const allOption = document.createElement("option");

            allOption.value = "";
            allOption.textContent = "전체 컨퍼런스";

            conferenceSelect.appendChild(allOption);

            conferences.forEach(conference => {

                const option = document.createElement("option");

                option.value = conference.id;
                option.textContent =
                    `${conference.name} (${conference.year})`;

                conferenceSelect.appendChild(option);
            });

            if (conferences.length === 0) {

                conferenceSelect.disabled = true;
                statusSelect.disabled = true;

                renderMessage("등록된 컨퍼런스가 없습니다.");

                return;
            }

            await loadApplications();

        } catch (error) {

            renderMessage("조회 실패");

            showError(error.message);
        }
    }

    /* 연사 신청 목록 조회 */

    async function loadApplications(page = currentPage) {

        const requestId = ++listRequestId;

        const conferenceId = conferenceSelect.value;
        const status = statusSelect.value;

        errorBox.hidden = true;
        paginationContainer.hidden = true;

        renderMessage("불러오는 중...");

        const baseUrl = conferenceId
            ? `${apiUrl}/${conferenceId}/speaker-applications`
            : allApplicationsApiUrl;

        const params = new URLSearchParams();

        params.set("page", String(page));
        params.set("size", String(pageSize));

        if (status) {
            params.set("status", status);
        }

        const url = `${baseUrl}?${params.toString()}`;

        try {

            const pageResponse = await getJson(url);

            if (requestId !== listRequestId) return;

            // 승인·반려 이후 현재 페이지가 사라진 경우
            const lastPage = Math.max(
                0,
                pageResponse.totalPages - 1
            );

            if (pageResponse.page > lastPage) {

                return loadApplications(lastPage);
            }

            currentPage = pageResponse.page;
            pageSize = pageResponse.size;

            renderApplications(pageResponse.content);

            AdminPagination.render(
                paginationContainer,
                pageResponse,

                // 페이지 번호 변경
                nextPage => {
                    loadApplications(nextPage);
                },

                // 페이지당 조회 개수 변경
                nextSize => {
                    pageSize = nextSize;
                    loadApplications(0);
                }
            );

        } catch (error) {

            if (requestId !== listRequestId) return;

            renderMessage("조회 실패");

            showError(error.message);
        }
    }

    /* 신청 목록 렌더링 */

    function renderApplications(applications) {

        tableBody.replaceChildren();

        if (applications.length === 0) {

            renderMessage("연사 신청 내역이 없습니다.");

            return;
        }

        applications.forEach(application => {

            const row = tableBody.insertRow();

            row.insertCell().textContent = application.id;
            row.insertCell().textContent = application.conferenceName;

            row.insertCell().textContent = application.name;
            row.insertCell().textContent = application.companyName;
            row.insertCell().textContent = application.email;

            const verifiedCell = row.insertCell();

            verifiedCell.appendChild(
                createBadge(
                    application.emailVerified ? "인증" : "미인증",
                    application.emailVerified ? "success" : "neutral"
                )
            );

            const statusCell = row.insertCell();

            const statusInfo = statuses[application.status] ?? {
                label: application.status,
                color: "neutral"
            };

            statusCell.appendChild(
                createBadge(
                    statusInfo.label,
                    statusInfo.color
                )
            );

            row.insertCell().textContent =
                formatDate(application.createdAt);

            const actionCell = row.insertCell();

            const detailBtn = document.createElement("button");

            detailBtn.type = "button";
            detailBtn.className = "application-detail-btn";
            detailBtn.textContent = "상세";

            detailBtn.addEventListener("click", () => {
                openDetailDialog(application);
            });

            actionCell.appendChild(detailBtn);
        });
    }

    /* 공통 UI 함수 */

    function createBadge(label, color) {

        const badge = document.createElement("span");

        badge.className = `application-badge ${color}`;
        badge.textContent = label;

        return badge;
    }

    function renderMessage(message) {

        tableBody.replaceChildren();

        const row = tableBody.insertRow();
        const cell = row.insertCell();

        cell.colSpan = 9;
        cell.textContent = message;
    }

    async function openDetailDialog(application) {

        const requestId = ++detailRequestId;

        selectedApplication = null;

        resetApproval();

        detailError.hidden = true;
        detailContainer.textContent = "불러오는 중...";

        dialog.showModal();

        const url =
            `${apiUrl}/${application.conferenceId}` +
            `/speaker-applications/${application.id}`;

        try {

            const detail = await getJson(url);

            if (requestId !== detailRequestId || !dialog.open) {
                return;
            }

            selectedApplication = detail;

            renderApplicationDetail(detail);

            initializeApproval(detail);

        } catch (error) {

            if (requestId !== detailRequestId || !dialog.open) {
                return;
            }

            detailContainer.replaceChildren();

            detailError.textContent = error.message;
            detailError.hidden = false;
        }
    }

    function renderApplicationDetail(application) {

        detailContainer.replaceChildren();

        const statusInfo = statuses[application.status] ?? {
            label: application.status,
            color: "neutral"
        };

        addDetailRow("신청 ID", application.id);

        addDetailRow("이름", application.name);

        addDetailRow("회사명", application.companyName);

        addDetailRow("이메일", application.email);

        addDetailRow("전화번호", application.phone);

        addDetailRow(
            "소셜 미디어",
            application.socialUrls?.join("\n") || "-"
        );

        addDetailRow(
            "발표 내용",
            application.presentationContent
        );

        addDetailRow(
            "개인정보 동의",
            application.privacyAgreed ? "동의" : "미동의"
        );

        addDetailRow(
            "이메일 인증",
            createBadge(
                application.emailVerified ? "인증" : "미인증",
                application.emailVerified ? "success" : "warning"
            )
        );

        addDetailRow(
            "이메일 인증 일시",
            formatDate(application.emailVerifiedAt)
        );

        addDetailRow(
            "신청 상태",
            createBadge(statusInfo.label, statusInfo.color)
        );

        addDetailRow(
            "신청 일시",
            formatDate(application.createdAt)
        );

        addDetailRow(
            "수정 일시",
            formatDate(application.updatedAt)
        );

        addDetailRow(
            "등록 연사 ID (ConferenceSpeaker)",
            application.conferenceSpeakerId ?? "-"
        );
    }

    function addDetailRow(label, value) {

        const row = document.createElement("div");
        row.className = "application-detail-row";

        const labelElement = document.createElement("div");
        labelElement.className = "application-detail-label";
        labelElement.textContent = label;

        const valueElement = document.createElement("div");
        valueElement.className = "application-detail-value";

        if (value instanceof Node) {

            valueElement.appendChild(value);

        } else {

            valueElement.textContent = value ?? "-";
        }

        row.appendChild(labelElement);
        row.appendChild(valueElement);

        detailContainer.appendChild(row);
    }

    function showError(message) {

        errorBox.textContent = message;
        errorBox.hidden = false;
    }

    function formatDate(value) {

        if (!value) return "-";

        return new Date(value).toLocaleString("ko-KR", {
            timeZone: "Asia/Seoul",
            hour12: false
        });
    }

    function resetApproval() {

        selectedSpeaker = null;
        searchRequestId++;

        approvalModes.forEach(mode => {
            mode.checked = false;
        });

        searchInput.value = "";

        candidateList.replaceChildren();
        searchResults.replaceChildren();

        selectedSpeakerLabel.textContent =
            "선택된 연사가 없습니다.";

        verificationWarning.hidden = true;
        existingSpeakerPanel.hidden = true;

        approvalPanel.hidden = true;
        approveBtn.hidden = true;
        rejectBtn.hidden = true;

        approveBtn.disabled = true;
    }

    function initializeApproval(application) {

        if (application.status !== "PENDING") return;

        approvalPanel.hidden = false;

        approveBtn.hidden = false;
        rejectBtn.hidden = false;

        verificationWarning.hidden =
            application.emailVerified;

        syncApprovalControls();

        loadSpeakerCandidates(application);
    }

    function getApprovalMode() {

        return document.querySelector(
            'input[name="approval-mode"]:checked'
        )?.value;
    }

    function syncApprovalControls() {

        const mode = getApprovalMode();

        existingSpeakerPanel.hidden =
            mode !== "existing";

        const canApprove =
            mode === "new" ||
            (mode === "existing" && selectedSpeaker !== null);

        const pending =
            selectedApplication?.status === "PENDING";

        approveBtn.disabled =
            processing || !pending || !canApprove;

        rejectBtn.disabled =
            processing || !pending;

        approvalPanel.disabled = processing;

        closeBtn.disabled = processing;
        cancelBtn.disabled = processing;
    }

    async function loadSpeakerCandidates(application) {

        const requestId = detailRequestId;

        candidateList.textContent = "불러오는 중...";

        try {

            const url =
                `${apiUrl}/${application.conferenceId}` +
                `/speaker-applications/${application.id}` +
                `/speaker-candidates`;

            const speakers = await getJson(url);

            if (requestId !== detailRequestId || !dialog.open) {
                return;
            }

            renderSpeakerCandidates(candidateList, speakers);

        } catch (error) {

            if (requestId !== detailRequestId || !dialog.open) {
                return;
            }

            candidateList.textContent = error.message;
        }
    }

    async function searchSpeakers() {

        const name = searchInput.value.trim();

        const requestId = ++searchRequestId;
        const currentDetailId = detailRequestId;

        if (!name) {

            searchResults.textContent =
                "검색할 이름을 입력해주세요.";

            return;
        }

        searchResults.textContent = "검색 중...";

        try {

            const url =
                `${speakerApiUrl}?name=${encodeURIComponent(name)}`;

            const speakers = await getJson(url);

            if (requestId !== searchRequestId ||
                currentDetailId !== detailRequestId ||
                !dialog.open) {
                return;
            }

            renderSpeakerCandidates(searchResults, speakers);

        } catch (error) {

            if (requestId !== searchRequestId ||
                currentDetailId !== detailRequestId ||
                !dialog.open) {
                return;
            }

            searchResults.textContent = error.message;
        }
    }

    function renderSpeakerCandidates(container, speakers) {

        container.replaceChildren();

        if (speakers.length === 0) {

            container.textContent =
                "검색된 연사가 없습니다.";

            return;
        }

        speakers.forEach(speaker => {

            const button = document.createElement("button");

            button.type = "button";
            button.className = "speaker-candidate";

            const name = document.createElement("span");

            name.textContent = speaker.englishName
                ? `${speaker.name} (${speaker.englishName})`
                : speaker.name;

            const id = document.createElement("span");

            id.textContent = `ID: ${speaker.id}`;

            button.appendChild(name);
            button.appendChild(id);

            button.addEventListener("click", () => {

                selectedSpeaker = speaker;

                selectedSpeakerLabel.textContent =
                    `선택된 연사: ${speaker.name} (ID: ${speaker.id})`;

                syncApprovalControls();
            });

            container.appendChild(button);
        });
    }

    async function processApplication(action) {

        if (processing ||
            !selectedApplication ||
            selectedApplication.status !== "PENDING") {
            return;
        }

        const application = selectedApplication;

        const approving = action === "approve";

        const actionLabel = approving
            ? "승인"
            : "반려";

        let payload;

        if (approving) {

            const mode = getApprovalMode();

            if (!mode) {
                return;
            }

            if (mode === "existing" && !selectedSpeaker) {
                return;
            }

            payload = {
                speakerId: mode === "existing"
                    ? selectedSpeaker.id
                    : null
            };
        }

        let message =
            `${application.name}님의 신청을 ${actionLabel}하시겠습니까?`;

        if (approving) {

            message += selectedSpeaker && payload.speakerId !== null
                ? `\n기존 연사: ${selectedSpeaker.name} (ID: ${selectedSpeaker.id})`
                : "\n신규 연사로 등록합니다.";

            if (!application.emailVerified) {
                message += "\n이메일 미인증 상태입니다.";
            }
        }

        if (!confirm(message)) return;

        processing = true;
        detailError.hidden = true;

        syncApprovalControls();

        try {

            if (!csrfToken || !csrfHeader) {
                throw new Error("CSRF 토큰을 확인할 수 없습니다.");
            }

            const url =
                `${apiUrl}/${application.conferenceId}` +
                `/speaker-applications/${application.id}/${action}`;

            const options = {
                method: "POST",
                headers: {
                    "Accept": "application/json",
                    [csrfHeader]: csrfToken
                }
            };

            if (approving) {

                options.headers["Content-Type"] =
                    "application/json";

                options.body = JSON.stringify(payload);
            }

            const response = await fetch(url, options);

            if (response.redirected ||
                response.status === 401 ||
                response.status === 403) {

                throw new Error("로그인 상태를 확인해주세요.");
            }

            if (!response.ok) {

                const error =
                    await response.json().catch(() => null);

                throw new Error(
                    error?.detail ||
                    `신청 ${actionLabel} 처리에 실패했습니다.`
                );
            }

            selectedApplication = null;

            dialog.close();

            await loadApplications();

        } catch (error) {

            detailError.textContent = error.message;
            detailError.hidden = false;

        } finally {

            processing = false;

            syncApprovalControls();
        }
    }

    /* Event */

    conferenceSelect.addEventListener("change", () => {
        loadApplications(0);
    });

    statusSelect.addEventListener("change", () => {
        loadApplications(0);
    });

    closeBtn.addEventListener("click", () => {
        dialog.close();
    });

    cancelBtn.addEventListener("click", () => {
        dialog.close();
    });

    dialog.addEventListener("close", () => {

        if (dialog.open) return;

        selectedApplication = null;

        detailRequestId++;

        detailContainer.replaceChildren();
    });

    approvalModes.forEach(mode => {

        mode.addEventListener("change", () => {
            syncApprovalControls();
        });
    });

    searchBtn.addEventListener("click", searchSpeakers);

    searchInput.addEventListener("keydown", event => {

        if (event.key === "Enter") {

            event.preventDefault();

            searchSpeakers();
        }
    });

    approveBtn.addEventListener("click", () => {
        processApplication("approve");
    });

    rejectBtn.addEventListener("click", () => {
        processApplication("reject");
    });

    dialog.addEventListener("cancel", event => {

        if (processing) {
            event.preventDefault();
        }
    });

    dialog.addEventListener("close", () => {

        if (dialog.open) return;

        selectedApplication = null;

        detailRequestId++;

        detailContainer.replaceChildren();

        resetApproval();
    });

    loadConferences();

})();