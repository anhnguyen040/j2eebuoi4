package com.example.demo.controller;

import com.example.demo.model.Product;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {
    private List<Product> list = new ArrayList<>();
    private static String UPLOAD_DIR = System.getProperty("user.dir") + "/src/main/resources/static/uploads/";

    @GetMapping
    public String index(Model model) {
        model.addAttribute("list", list);
        return "products";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        return "create";
    }
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
    // Tìm sản phẩm trong danh sách theo ID
    Product product = list.stream()
            .filter(p -> p.getId() == id)
            .findFirst()
            .orElse(null);
            
    if (product != null) {
        model.addAttribute("product", product); // Đổ dữ liệu cũ vào form
        return "create"; // Dùng chung trang create để sửa
    }
    return "redirect:/products";
}
    @PostMapping("/store")
public String store(@Valid @ModelAttribute("product") Product product, 
                    BindingResult result, 
                    @RequestParam("imageFile") MultipartFile file) throws IOException {
    
    // Validation tên file < 200 ký tự
    if (!file.isEmpty() && file.getOriginalFilename().length() > 200) {
        result.rejectValue("image", "error.product", "Tên hình ảnh không quá 200 kí tự");
    }

    if (result.hasErrors()) return "create";

    // Xử lý upload file
    if (!file.isEmpty()) {
        String fileName = file.getOriginalFilename();
        Path path = Paths.get(UPLOAD_DIR + fileName);
        Files.write(path, file.getBytes());
        product.setImage(fileName);
    }

    // --- LOGIC PHÂN BIỆT ADD VÀ EDIT ---
    if (product.getId() > 0) {
        // Trường hợp EDIT: Tìm sản phẩm cũ trong list dựa trên ID
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == product.getId()) {
                // Nếu người dùng không upload ảnh mới, giữ lại tên ảnh cũ
                if (file.isEmpty()) {
                    product.setImage(list.get(i).getImage());
                }
                list.set(i, product); // Cập nhật lại sản phẩm tại vị trí đó
                break;
            }
        }
    } else {
        // Trường hợp ADD: Cấp ID mới và thêm vào list
        product.setId(list.size() + 1);
        list.add(product);
    }

    return "redirect:/products";
}

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        list.removeIf(p -> p.getId() == id);
        return "redirect:/products";
    }
}