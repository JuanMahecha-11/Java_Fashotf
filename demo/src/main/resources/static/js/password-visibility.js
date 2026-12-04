document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll('input[type="password"]').forEach((input, index) => {
        const wrapper = document.createElement("span");
        wrapper.className = "password-visibility-field";

        if (!input.id) {
            input.id = `password-field-${index + 1}`;
        }
        input.classList.add("password-toggle-input");

        const toggle = document.createElement("button");
        toggle.type = "button";
        toggle.className = "password-visibility-toggle";
        toggle.setAttribute("aria-label", "Mostrar contraseña");
        toggle.setAttribute("aria-controls", input.id);
        toggle.setAttribute("aria-pressed", "false");
        toggle.innerHTML = '<i class="bi bi-eye" aria-hidden="true"></i>';

        input.parentNode.insertBefore(wrapper, input);
        wrapper.append(input, toggle);

        toggle.addEventListener("click", () => {
            const showPassword = input.type === "password";
            input.type = showPassword ? "text" : "password";
            toggle.setAttribute("aria-label", showPassword ? "Ocultar contraseña" : "Mostrar contraseña");
            toggle.setAttribute("aria-pressed", String(showPassword));
            toggle.innerHTML = showPassword
                ? '<i class="bi bi-eye-slash" aria-hidden="true"></i>'
                : '<i class="bi bi-eye" aria-hidden="true"></i>';
        });
    });
});
