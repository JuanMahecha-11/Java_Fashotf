(() => {
    const productSelect = document.getElementById("productId");
    const quantityInput = document.getElementById("cantidad");
    if (!productSelect || !quantityInput) return;

    const productName = document.getElementById("summaryProduct");
    const restaurantName = document.getElementById("summaryRestaurant");
    const stockNote = document.getElementById("stockNote");
    const subtotalNode = document.getElementById("summarySubtotal");
    const taxNode = document.getElementById("summaryTax");
    const totalNode = document.getElementById("summaryTotal");
    const currency = new Intl.NumberFormat("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0
    });

    const updateSummary = () => {
        const option = productSelect.selectedOptions[0];
        const price = Number(option?.dataset.price || 0);
        const stock = Number(option?.dataset.stock || 0);
        const quantity = Math.max(1, Number(quantityInput.value) || 1);
        const subtotal = price * quantity;
        const tax = Math.round(subtotal * 0.19);

        productName.textContent = option?.dataset.price ? option.textContent.split(" · ")[0] : "Selecciona un producto";
        restaurantName.textContent = option?.dataset.restaurant || "Tu elección aparecerá aquí";
        stockNote.textContent = option?.dataset.stock ? `${stock} unidades disponibles` : "Selecciona un producto para ver su disponibilidad.";
        quantityInput.max = stock || "";
        subtotalNode.textContent = currency.format(subtotal);
        taxNode.textContent = currency.format(tax);
        totalNode.textContent = currency.format(subtotal + tax);
    };

    productSelect.addEventListener("change", updateSummary);
    quantityInput.addEventListener("input", updateSummary);
    updateSummary();
})();
