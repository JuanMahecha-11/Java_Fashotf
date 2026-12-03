document.addEventListener("DOMContentLoaded", () => {
    const mapElement = document.getElementById("trackingMap");
    if (!mapElement) {
        return;
    }

    const orderId = window.location.pathname.match(/\/orders\/(\d+)\/tracking/)[1];
    const leafletStyles = document.createElement("link");
    leafletStyles.rel = "stylesheet";
    leafletStyles.href = "https://unpkg.com/leaflet@1.9.4/dist/leaflet.css";
    document.head.appendChild(leafletStyles);
    const leafletScript = document.createElement("script");
    leafletScript.src = "https://unpkg.com/leaflet@1.9.4/dist/leaflet.js";
    leafletScript.onload = () => initializeMap(orderId, mapElement);
    leafletScript.onerror = () => {
        document.querySelector("[data-map-message]").textContent = "No se pudo cargar el mapa. Puedes consultar el estado desde el detalle del pedido.";
    };
    document.head.appendChild(leafletScript);
});

function initializeMap(orderId, mapElement) {
    const map = L.map(mapElement).setView([4.711, -74.0721], 12);
    const riderMarker = L.marker([4.711, -74.0721]).bindPopup("Repartidor");
    const customerMarker = L.marker([4.711, -74.0721]).bindPopup("Dirección de entrega");

    const tileLayer = L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: "&copy; OpenStreetMap"
    });
    tileLayer.on("tileerror", () => {
        document.querySelector("[data-map-message]").textContent = "No se pudo cargar el mapa de calles; las coordenadas del seguimiento se mantienen disponibles.";
    });
    tileLayer.addTo(map);

    const updateMap = async () => {
        try {
            const response = await fetch(`/api/orders/${orderId}/tracking`, {
                headers: { Accept: "application/json" }
            });
            if (!response.ok) {
                throw new Error("No se pudo consultar el seguimiento.");
            }
            const data = await response.json();
            document.querySelector("[data-delivery-status]").textContent = data.status;
            const bounds = [];
            if (data.riderLatitude !== null && data.riderLongitude !== null) {
                riderMarker.setLatLng([data.riderLatitude, data.riderLongitude]).addTo(map);
                bounds.push([data.riderLatitude, data.riderLongitude]);
                document.querySelector("[data-location-updated]").textContent = data.locationUpdatedAt
                    ? `Última ubicación: ${new Date(data.locationUpdatedAt).toLocaleString()}`
                    : "El repartidor compartió su ubicación.";
            }
            if (data.customerLatitude !== null && data.customerLongitude !== null) {
                customerMarker.setLatLng([data.customerLatitude, data.customerLongitude]).addTo(map);
                bounds.push([data.customerLatitude, data.customerLongitude]);
            }
            if (bounds.length > 0) {
                map.fitBounds(bounds, { padding: [40, 40], maxZoom: 15 });
                document.querySelector("[data-map-message]").textContent = "Mapa actualizado con las ubicaciones compartidas.";
            }
        } catch (error) {
            document.querySelector("[data-map-message]").textContent = error.message;
        }
    };

    updateMap();
    window.setInterval(updateMap, 15000);

    document.querySelectorAll("[data-customer-location-form]").forEach((form) => {
        form.addEventListener("submit", (event) => {
            if (form.dataset.ready === "true") {
                return;
            }
            event.preventDefault();
            if (!navigator.geolocation) {
                window.alert("Este navegador no permite compartir la ubicación.");
                return;
            }
            const button = form.querySelector("[data-customer-location-button]");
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
}
