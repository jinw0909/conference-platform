(() => {
    const password = document.getElementById("password");
    const toggle = document.getElementById("password-toggle");

    if (!password || !toggle) return;

    toggle.addEventListener("click", () => {
        const visible = password.type === "password";

        password.type = visible ? "text" : "password";

        toggle.textContent = visible ? "숨기기" : "표시";

        toggle.setAttribute(
            "aria-pressed",
            String(visible)
        );

        toggle.setAttribute(
            "aria-label",
            visible ? "비밀번호 숨기기" : "비밀번호 표시"
        );
    });
})();