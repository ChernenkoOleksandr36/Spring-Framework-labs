package org.example.springlab4.catalog.controller;

import org.example.springlab4.catalog.model.Category;
import org.example.springlab4.catalog.model.Product;
import org.example.springlab4.catalog.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // --- ГІСТЬ: перегляд каталогу ---
    @GetMapping({"/", "/catalog"})
    public String viewCatalog(@RequestParam(required = false) Long categoryId, Model model) {
        model.addAttribute("currentCategory",
                categoryId != null ? catalogService.getCategoryById(categoryId).orElse(null) : null);
        model.addAttribute("breadcrumbs", catalogService.getBreadcrumbs(categoryId));
        model.addAttribute("subcategories", catalogService.getSubcategories(categoryId));
        model.addAttribute("products",
                categoryId != null ? catalogService.getProductsByCategory(categoryId) : java.util.List.of());
        model.addAttribute("service", catalogService);
        return "catalog";
    }

    // --- АДМІНІСТРАТОР: панель керування ---
    @GetMapping("/admin")
    public String adminPanel(Model model) {
        model.addAttribute("categories", catalogService.getAllCategories());
        model.addAttribute("products", catalogService.getAllProducts());
        model.addAttribute("lastTrace", catalogService.getLastTrace());
        model.addAttribute("service", catalogService);
        return "admin";
    }

    @PostMapping("/admin/categories/save")
    public String saveCategory(@RequestParam(required = false) Long id,
                               @RequestParam String name,
                               @RequestParam(required = false) Long parentId) {
        catalogService.saveCategory(new Category(id, name, parentId));
        return "redirect:/admin";
    }

    @PostMapping("/admin/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        catalogService.deleteCategoryCascade(id);
        return "redirect:/admin";
    }

    @PostMapping("/admin/products/save")
    public String saveProduct(@RequestParam(required = false) Long id,
                              @RequestParam String name,
                              @RequestParam double price,
                              @RequestParam Long categoryId) {
        catalogService.saveProduct(new Product(id, name, price, categoryId));
        return "redirect:/admin";
    }

    @PostMapping("/admin/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        catalogService.deleteProduct(id);
        return "redirect:/admin";
    }
}
