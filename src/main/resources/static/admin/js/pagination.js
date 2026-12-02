window.AdminPagination = {

    render(container, pageResponse, onPageChange, onSizeChange) {

        container.replaceChildren();
        container.hidden = false;

        const {
            page,
            size,
            totalElements,
            totalPages,
            first,
            last
        } = pageResponse;

        // 조회 건수
        const summary = document.createElement("div");

        summary.className = "admin-pagination-summary";

        const start = totalElements === 0
            ? 0
            : page * size + 1;

        const end = Math.min(
            (page + 1) * size,
            totalElements
        );

        summary.textContent =
            `총 ${totalElements}건 · ${start}~${end}건`;

        // 페이지 이동 버튼
        const buttons = document.createElement("div");

        buttons.className = "admin-pagination-buttons";

        function addButton(label, targetPage, disabled, active = false) {

            const button = document.createElement("button");

            button.type = "button";
            button.className = "admin-page-btn";
            button.textContent = label;
            button.disabled = disabled;

            if (active) {
                button.classList.add("active");
                button.setAttribute("aria-current", "page");
            }

            button.addEventListener("click", () => {
                onPageChange(targetPage);
            });

            buttons.appendChild(button);
        }

        addButton("«", 0, first || totalPages === 0);

        addButton("‹", page - 1, first || totalPages === 0);

        // 최대 5개의 페이지 번호 표시
        const startPage = Math.max(
            0,
            Math.min(page - 2, totalPages - 5)
        );

        const endPage = Math.min(
            totalPages,
            startPage + 5
        );

        for (let i = startPage; i < endPage; i++) {

            addButton(
                String(i + 1),
                i,
                i === page,
                i === page
            );
        }

        addButton("›", page + 1, last || totalPages === 0);

        addButton(
            "»",
            totalPages - 1,
            last || totalPages === 0
        );

        // 페이지당 조회 개수
        const sizeSelect = document.createElement("select");

        sizeSelect.className = "admin-input admin-page-size";

        sizeSelect.setAttribute(
            "aria-label",
            "페이지당 조회 개수"
        );

        [10, 20, 50, 100].forEach(value => {

            const option = document.createElement("option");

            option.value = String(value);
            option.textContent = `${value}개씩`;

            sizeSelect.appendChild(option);
        });

        sizeSelect.value = String(size);

        sizeSelect.addEventListener("change", () => {

            onSizeChange(Number(sizeSelect.value));
        });

        container.append(summary, buttons, sizeSelect);
    }
};