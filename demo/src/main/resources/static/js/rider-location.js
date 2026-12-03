document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll("[data-location-form]").forEach((form) => {
        form.addEventListener("submit", (event) => {
            if (form.dataset.ready === "true") {
                return;
            }
            event.preventDefault();
            if (!navigator.geolocation) {
                window.alert("Este navegador no permite compartir la ubicación.");
                return;
            }
            const button = form.querySelector("[data-location-button]");
            button.disabled = true;
            navigator.geolocation.getCurrentPosition(
                (position) => {
                    form.querySelector('[name="latitude"]').value = position.coords.latitude;
                    form.querySelector('[name="longitude"]').value = position.coords.longitude;
                    form.dataset.ready = "true";
                    form.requestSubmit();
                },
                () => {
                    button.disabled = false;
                    window.alert("No se pudo obtener la ubicación. Revisa los permisos del navegador.");
                },
                { enableHighAccuracy: true, timeout: 10000 }
            );
        });
    });
});
