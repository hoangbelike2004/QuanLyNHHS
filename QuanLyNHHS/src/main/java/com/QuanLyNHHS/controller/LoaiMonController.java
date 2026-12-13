package com.QuanLyNHHS.controller;

import com.QuanLyNHHS.dto.LoaiMonForm;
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
@RequestMapping("/loai-mon")
public class LoaiMonController {
    private final LoaiMonService service;

    public LoaiMonController(LoaiMonService service) {
        this.service = service;
    }

    @InitBinder("form")
    void bind(WebDataBinder binder) {
        binder.setAllowedFields("tenLoai", "moTa", "trangThai");
    }

    @GetMapping
    public String index(Model model) {
        var categories = service.findAll();
        var dishCounts = service.demMonTheoLoai();
        model.addAttribute("categories", categories);
        model.addAttribute("dishCounts", dishCounts);
        model.addAttribute("totalCategories", categories.size());
        model.addAttribute("totalDishesInCategories", dishCounts.values().stream().mapToLong(Long::longValue).sum());
        model.addAttribute("activeMenu", "loaimon");
        if (!model.containsAttribute("form")) model.addAttribute("form", new LoaiMonForm());
        return "loaimon/index";
    }

    @GetMapping("/them")
    public String create(Model model) {
        model.addAttribute("form", new LoaiMonForm());
        return showForm(null, model);
    }

    @GetMapping("/sua/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("form", LoaiMonForm.from(service.getById(id)));
        return showForm(id, model);
    }

    @PostMapping({"/them", "/sua/{id}"})
    public String save(@PathVariable(required = false) Long id,
            @Valid @ModelAttribute("form") LoaiMonForm form, BindingResult errors,
            Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                service.save(id, form);
                redirect.addFlashAttribute("successMessage", "Đã lưu loại món.");
                return "redirect:/loai-mon";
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
            redirect.addFlashAttribute("successMessage", "Đã xóa loại món.");
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("errorMessage", "Dữ liệu đang được sử dụng, không thể xóa.");
        }
        return "redirect:/loai-mon";
    }

    private String showForm(Long id, Model model) {
        model.addAttribute("showForm", true);
        model.addAttribute("editingId", id);
        model.addAttribute("formAction", id == null ? "/loai-mon/them" : "/loai-mon/sua/" + id);
        return index(model);
    }
}
