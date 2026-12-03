package com.example.demo.controller;

import com.example.demo.service.CatalogService;
import com.example.demo.service.BulkProductImportService;
import com.example.demo.service.ProductImportReport;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final CatalogService catalogService;
    private final BulkProductImportService bulkProductImportService;

    public ProductController(CatalogService catalogService, BulkProductImportService bulkProductImportService) {
        this.catalogService = catalogService;
        this.bulkProductImportService = bulkProductImportService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", catalogService.allProducts());
        return "products/list";
    }

    @GetMapping("/import")
    public String importForm() {
        return "products/import";
    }

    @PostMapping("/import")
    public String importProducts(@RequestParam("archivo") MultipartFile file, Model model) throws IOException {
        ProductImportReport report = bulkProductImportService.importProducts(file);
        model.addAttribute("report", report);
        return "products/import";
    }

    @GetMapping("/new")
    public String newProduct(Model model) {
        model.addAttribute("form", new ProductForm());
        addRestaurants(model);
        return "products/form";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        var product = catalogService.findProduct(id);
        ProductForm form = new ProductForm();
        form.setId(product.getId());
        form.setRestaurantId(product.getRestaurante().getId());
        form.setNombre(product.getNombre());
        form.setDescripcion(product.getDescripcion());
        form.setPrecio(product.getPrecio());
        form.setStock(product.getStock());
        form.setEstado(product.isEstado());
        model.addAttribute("form", form);
        addRestaurants(model);
        return "products/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") ProductForm form, BindingResult result,
                       Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addRestaurants(model);
            return "products/form";
        }
        try {
            catalogService.saveProduct(form.getId(), form.getRestaurantId(), form.getNombre(),
                    form.getDescripcion(), form.getPrecio(), form.getStock(), form.isEstado());
            redirectAttributes.addFlashAttribute("success", "Producto guardado.");
            return "redirect:/products";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("formError", ex.getMessage());
            addRestaurants(model);
            return "products/form";
        }
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        catalogService.deactivateProduct(id);
        redirectAttributes.addFlashAttribute("success", "Producto desactivado.");
        return "redirect:/products";
    }

    private void addRestaurants(Model model) {
        model.addAttribute("restaurants", catalogService.allRestaurants());
    }

    public static class ProductForm {
        private Long id;
        @NotNull
        private Long restaurantId;
        @NotBlank
        @Size(max = 150)
        private String nombre;
        @Size(max = 5000)
        private String descripcion;
        @NotNull
        @DecimalMin(value = "0.01")
        private BigDecimal precio;
        @Min(0)
        private int stock;
        private boolean estado = true;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getRestaurantId() { return restaurantId; }
        public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
        public BigDecimal getPrecio() { return precio; }
        public void setPrecio(BigDecimal precio) { this.precio = precio; }
        public int getStock() { return stock; }
        public void setStock(int stock) { this.stock = stock; }
        public boolean isEstado() { return estado; }
        public void setEstado(boolean estado) { this.estado = estado; }
    }
}
