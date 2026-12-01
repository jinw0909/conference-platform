(() => {

    const table = document.querySelector(".conference-table");
    const tableBody = document.getElementById("conference-list");
    const errorBox = document.getElementById("conference-error");

    const dialog = document.getElementById("conference-dialog");
    const dialogTitle = document.getElementById("conference-dialog-title");

    const form = document.getElementById("conference-form");
    const formError = document.getElementById("conference-form-error");

    const nameInput = document.getElementById("conference-name");
    const slugInput = document.getElementById("conference-slug");
    const yearInput = document.getElementById("conference-year");

    const createBtn = document.getElementById("conference-create-btn");
    const cancelBtn = document.getElementById("conference-cancel-btn");
    const saveBtn = document.getElementById("conference-save-btn");

    const apiUrl = table.dataset.apiUrl;

    const csrfToken =
        document.querySelector('meta[name="_csrf"]')?.content;

    const csrfHeader =
        document.querySelector('meta[name="_csrf_header"]')?.content;

    let editingId = null;
    let saving = false;

    /* 목록 조회 */

    async function loadConferences() {

        try {

            errorBox.hidden = true;

            const response = await fetch(apiUrl, {
                headers: {
                    "Accept": "application/json"
                }
            });

            if (!response.ok || response.redirected) {
                throw new Error("컨퍼런스 목록 조회에 실패했습니다.");
            }

            const conferences = await response.json();

            renderConferences(conferences);

        } catch (error) {

            tableBody.replaceChildren();

            errorBox.textContent = error.message;
            errorBox.hidden = false;
        }
    }

    let changingActive = false;

    async function changeActive(conference) {

        if (changingActive) return;

        const nextActive = !conference.active;

        const action = nextActive
            ? "활성화"
            : "비활성화";

        if (!confirm(`${conference.name}을(를) ${action}하시겠습니까?`)) {
            return;
        }

        changingActive = true;
        errorBox.hidden = true;

        try {

            if (!csrfToken || !csrfHeader) {
                throw new Error("CSRF 토큰을 확인할 수 없습니다.");
            }

            const response = await fetch(
                `${apiUrl}/${conference.id}/active`,
                {
                    method: "PATCH",
                    headers: {
                        "Content-Type": "application/json",
                        "Accept": "application/json",
                        [csrfHeader]: csrfToken
                    },
                    body: JSON.stringify({
                        active: nextActive
                    })
                }
            );

            if (!response.ok || response.redirected) {
                throw new Error("컨퍼런스 상태 변경에 실패했습니다.");
            }

            await loadConferences();

        } catch (error) {

            errorBox.textContent = error.message;
            errorBox.hidden = false;

        } finally {

            changingActive = false;
        }
    }

    /* 목록 렌더링 */

    function renderConferences(conferences) {

        tableBody.replaceChildren();

        if (conferences.length === 0) {

            const row = tableBody.insertRow();
            const cell = row.insertCell();

            cell.colSpan = 6;
            cell.textContent = "등록된 컨퍼런스가 없습니다.";

            return;
        }

        conferences.forEach(conference => {

            const row = tableBody.insertRow();

            row.insertCell().textContent = conference.id;
            row.insertCell().textContent = conference.name;
            row.insertCell().textContent = conference.slug;
            row.insertCell().textContent = conference.year;

            const statusCell = row.insertCell();
            const status = document.createElement("span");

            status.className = conference.active
                ? "conference-status is-active"
                : "conference-status is-inactive";

            status.textContent = conference.active
                ? "활성"
                : "비활성";

            statusCell.appendChild(status);

            const actionCell = row.insertCell();

            const editBtn = document.createElement("button");

            editBtn.type = "button";
            editBtn.className = "conference-edit-btn";
            editBtn.textContent = "수정";

            editBtn.addEventListener("click", () => {
                openEditDialog(conference);
            });

            actionCell.appendChild(editBtn);

            const activeBtn = document.createElement("button");

            activeBtn.type = "button";

            activeBtn.className = conference.active
                ? "conference-active-btn deactivate"
                : "conference-active-btn activate";

            activeBtn.textContent = conference.active
                ? "비활성화"
                : "활성화";

            activeBtn.addEventListener("click", () => {
                changeActive(conference);
            });

            actionCell.appendChild(activeBtn);
        });
    }

    /* 등록 모달 */

    function openCreateDialog() {

        editingId = null;

        form.reset();
        formError.hidden = true;

        dialogTitle.textContent = "컨퍼런스 등록";
        saveBtn.textContent = "등록";

        slugInput.disabled = false;
        yearInput.value = new Date().getFullYear();

        dialog.showModal();
    }

    /* 수정 모달 */

    function openEditDialog(conference) {

        editingId = conference.id;

        form.reset();
        formError.hidden = true;

        dialogTitle.textContent = "컨퍼런스 수정";
        saveBtn.textContent = "저장";

        nameInput.value = conference.name;
        slugInput.value = conference.slug;
        yearInput.value = conference.year;

        slugInput.disabled = true;

        dialog.showModal();
    }

    /* 등록 및 수정 요청 */

    form.addEventListener("submit", async (event) => {

        event.preventDefault();

        if (saving) return;

        formError.hidden = true;

        const creating = editingId === null;

        const payload = {
            name: nameInput.value.trim(),
            year: Number(yearInput.value)
        };

        if (creating) {
            payload.slug = slugInput.value.trim();
        }

        if (!payload.name) {

            formError.textContent = "이름을 입력해주세요.";
            formError.hidden = false;

            return;
        }

        const url = creating
            ? apiUrl
            : `${apiUrl}/${editingId}`;

        saving = true;
        saveBtn.disabled = true;
        cancelBtn.disabled = true;

        try {

            if (!csrfToken || !csrfHeader) {
                throw new Error("CSRF 토큰을 확인할 수 없습니다.");
            }

            const response = await fetch(url, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json",
                    [csrfHeader]: csrfToken
                },
                body: JSON.stringify(payload)
            });

            if (response.redirected ||
                response.status === 401 ||
                response.status === 403) {

                throw new Error(
                    "인증 상태를 확인해주세요."
                );
            }

            if (!response.ok) {

                throw new Error(
                    creating
                        ? "컨퍼런스 등록에 실패했습니다."
                        : "컨퍼런스 수정에 실패했습니다."
                );
            }

            dialog.close();

            await loadConferences();

        } catch (error) {

            formError.textContent = error.message;
            formError.hidden = false;

        } finally {

            saving = false;
            saveBtn.disabled = false;
            cancelBtn.disabled = false;
        }
    });

    /* 이벤트 등록 */

    createBtn.addEventListener("click", openCreateDialog);

    cancelBtn.addEventListener("click", () => {
        dialog.close();
    });

    dialog.addEventListener("cancel", (event) => {
        if (saving) {
            event.preventDefault();
        }
    });

    loadConferences();

})();