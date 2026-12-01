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
})();