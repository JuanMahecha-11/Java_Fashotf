document.addEventListener("DOMContentLoaded", () => {
    const buttons = document.querySelectorAll(".fashot-chip[data-category]");
    const products = document.querySelectorAll(".fashot-product-card[data-category]");

    buttons.forEach((button) => {
        button.addEventListener("click", () => {
            const category = button.dataset.category;
            buttons.forEach((item) => {
                const isActive = item === button;
                item.classList.toggle("active", isActive);
                item.setAttribute("aria-pressed", String(isActive));
            });
            products.forEach((product) => {
                product.hidden = category !== "all" && !product.dataset.category.includes(category);
            });
        });
    });
});
