(() => {
    const menuToggle =
        document.getElementById("admin-menu-toggle");

    const sidebar =
        document.getElementById("admin-sidebar");

    if (!menuToggle || !sidebar) return;

    function setMenu(open) {
        sidebar.classList.toggle("is-open", open);

        menuToggle.setAttribute(
            "aria-expanded",
            String(open)
        );

        menuToggle.setAttribute(
            "aria-label",
            open ? "관리 메뉴 닫기" : "관리 메뉴 열기"
        );
    }

    menuToggle.addEventListener("click", () => {
        const open = !sidebar.classList.contains("is-open");

        setMenu(open);
    });

    document.addEventListener("keydown", (event) => {
        if (event.key === "Escape"
            && sidebar.classList.contains("is-open")) {

            setMenu(false);
            menuToggle.focus();
        }
    });

    const desktop =
        window.matchMedia("(min-width: 901px)");

    desktop.addEventListener("change", (event) => {
        if (event.matches) {
            setMenu(false);
        }
    });


    // 테이블 마우스 드래그 스크롤
    document.querySelectorAll(".admin-drag-scroll").forEach(container => {

        let isDragging = false;
        let startX = 0;
        let startScrollLeft = 0;

        container.addEventListener("mousedown", event => {

            if (event.button !== 0) return;

            // 버튼, 링크, 입력 요소의 기존 동작 유지
            if (event.target.closest(
                "button, a, input, select, textarea, label"
            )) {
                return;
            }

            // 가로 스크롤이 필요한 경우에만 작동
            if (container.scrollWidth <= container.clientWidth) {
                return;
            }

            isDragging = true;
            startX = event.clientX;
            startScrollLeft = container.scrollLeft;

            container.classList.add("is-dragging");

            event.preventDefault();
        });

        window.addEventListener("mousemove", event => {

            if (!isDragging) return;

            const distance = event.clientX - startX;

            container.scrollLeft = startScrollLeft - distance;
        });

        function stopDragging() {

            isDragging = false;

            container.classList.remove("is-dragging");
        }

        window.addEventListener("mouseup", stopDragging);
        window.addEventListener("blur", stopDragging);
    });

})();

