package com.QuanLyNHHS.controller;

import com.QuanLyNHHS.dto.MonAnForm;
import com.QuanLyNHHS.model.TrangThai;
import com.QuanLyNHHS.service.MonAnService;
import com.QuanLyNHHS.service.LoaiMonService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mon-an")
public class MonAnController {
    private final MonAnService service;
    private final LoaiMonService loaiMonService;

    public MonAnController(MonAnService service, LoaiMonService loaiMonService) {
        this.service = service;
        this.loaiMonService = loaiMonService;
    }

    @InitBinder("form")
    void bind(WebDataBinder binder) {
        binder.setAllowedFields("maLoai", "tenMon", "donVi", "donGia", "trangThai", "hinhAnh", "moTa");
    }

    @GetMapping
    public String index(Model model) {
        var dishes = service.findAll();
        model.addAttribute("dishes", dishes);
        model.addAttribute("categories", loaiMonService.findAll());
        model.addAttribute("soldQuantities", service.tongSoLuongDaBan());
        model.addAttribute("totalDishes", dishes.size());
        model.addAttribute("servingDishes", dishes.stream().filter(d -> TrangThai.MON_DANG_PHUC_VU.equals(d.getTrangThai())).count());
        model.addAttribute("outOfStockDishes", dishes.stream().filter(d -> TrangThai.MON_TAM_HET.equals(d.getTrangThai())).count());
        model.addAttribute("activeMenu", "monan");
        if (!model.containsAttribute("form")) model.addAttribute("form", new MonAnForm());
        return "monan/index";
    }

    @GetMapping("/them")
    public String create(Model model) {
        model.addAttribute("form", new MonAnForm());
        return showForm(null, model);
    }

    @GetMapping("/sua/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("form", MonAnForm.from(service.getById(id)));
        return showForm(id, model);
    }

    @PostMapping({"/them", "/sua/{id}"})
    public String save(@PathVariable(required = false) Long id,
            @Valid @ModelAttribute("form") MonAnForm form, BindingResult errors,
            Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                service.save(id, form);
                redirect.addFlashAttribute("successMessage", "Đã lưu món ăn.");
                return "redirect:/mon-an";
            } catch (IllegalArgumentException | EntityNotFoundException e) {
                errors.reject("save", e.getMessage());
            } catch (DataIntegrityViolationException e) {
                errors.reject("save", "Dữ liệu liên quan vừa thay đổi hoặc không hợp lệ. Hãy kiểm tra lại.");
            }
        }
        return showForm(id, model);
    }

    @PostMapping("/xoa/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.delete(id);
            redirect.addFlashAttribute("successMessage", "Đã xóa món ăn.");
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("errorMessage", "Dữ liệu đang được sử dụng, không thể xóa.");
        }
        return "redirect:/mon-an";
    }

    private String showForm(Long id, Model model) {
        model.addAttribute("showForm", true);
        model.addAttribute("editingId", id);
        model.addAttribute("formAction", id == null ? "/mon-an/them" : "/mon-an/sua/" + id);
        return index(model);
    }
}
