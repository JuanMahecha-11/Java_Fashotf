package com.example.demo.controller;

import com.example.demo.service.CatalogService;
import com.example.demo.repository.PedidoRepository;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CatalogService catalogService;
    private final PedidoRepository pedidoRepository;
    private final UsuarioRepository usuarioRepository;

    public HomeController(CatalogService catalogService, PedidoRepository pedidoRepository,
                          UsuarioRepository usuarioRepository) {
        this.catalogService = catalogService;
        this.pedidoRepository = pedidoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        var restaurants = catalogService.activeRestaurants();
        var products = catalogService.availableProducts();
        model.addAttribute("restaurants", restaurants);
        model.addAttribute("products", products);
        model.addAttribute("restaurantCount", restaurants.size());
        model.addAttribute("productCount", products.size());
        model.addAttribute("orderCount", pedidoRepository.count());
        model.addAttribute("customerCount", usuarioRepository.count());
        model.addAttribute("productImages", java.util.List.of(
                "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=600&q=80",
                "https://images.unsplash.com/photo-1579751626657-72bc17010498?auto=format&fit=crop&w=600&q=80",
                "https://images.unsplash.com/photo-1552332386-f8dd00dc2f85?auto=format&fit=crop&w=600&q=80",
                "https://images.unsplash.com/photo-1551024506-0bccd828d307?auto=format&fit=crop&w=600&q=80",
                "https://images.unsplash.com/photo-1540189549336-e6e99c3679fe?auto=format&fit=crop&w=600&q=80",
                "https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=600&q=80"));
        model.addAttribute("restaurantImages", java.util.List.of(
                "https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=700&q=80",
                "https://images.unsplash.com/photo-1550547660-d9450f859349?auto=format&fit=crop&w=700&q=80",
                "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=700&q=80",
                "https://images.unsplash.com/photo-1514933651103-005eec06c04b?auto=format&fit=crop&w=700&q=80",
                "https://images.unsplash.com/photo-1414235077428-338989a2e8c0?auto=format&fit=crop&w=700&q=80"));
        return "home";
    }
}
