package com.QuanLyNHHS.controller;

import com.QuanLyNHHS.dto.NhanVienForm;
import com.QuanLyNHHS.model.TrangThai;
import com.QuanLyNHHS.service.NhanVienService;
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
@RequestMapping("/nhan-vien")
public class NhanVienController {
    private final NhanVienService service;

    public NhanVienController(NhanVienService service) {
        this.service = service;
    }

    @InitBinder("form")
    void bind(WebDataBinder binder) {
        binder.setAllowedFields("hoTen", "gioiTinh", "sdt", "email", "chucVu", "caLamViec", "luong", "ngayVaoLam", "trangThai");
    }

    @GetMapping
    public String index(Model model) {
        var staffList = service.findAll();
        model.addAttribute("staffList", staffList);
        model.addAttribute("totalStaff", staffList.size());
        model.addAttribute("activeStaff", staffList.stream().filter(s -> TrangThai.NV_DANG_LAM_VIEC.equals(s.getTrangThai())).count());
        model.addAttribute("onLeaveStaff", staffList.stream().filter(s -> TrangThai.NV_NGHI_PHEP.equals(s.getTrangThai())).count());
        model.addAttribute("activeMenu", "nhanvien");
        if (!model.containsAttribute("form")) model.addAttribute("form", new NhanVienForm());
        return "nhanvien/index";
    }

    @GetMapping("/them")
    public String create(Model model) {
        model.addAttribute("form", new NhanVienForm());
        return showForm(null, model);
    }

    @GetMapping("/sua/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("form", NhanVienForm.from(service.getById(id)));
        return showForm(id, model);
    }

    @PostMapping({"/them", "/sua/{id}"})
    public String save(@PathVariable(required = false) Long id,
            @Valid @ModelAttribute("form") NhanVienForm form, BindingResult errors,
            Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                service.save(id, form);
                redirect.addFlashAttribute("successMessage", "Đã lưu nhân viên.");
                return "redirect:/nhan-vien";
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
            redirect.addFlashAttribute("successMessage", "Đã xóa nhân viên.");
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            redirect.addFlashAttribute("errorMessage", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("errorMessage", "Dữ liệu đang được sử dụng, không thể xóa.");
        }
        return "redirect:/nhan-vien";
    }

    private String showForm(Long id, Model model) {
        model.addAttribute("showForm", true);
        model.addAttribute("editingId", id);
        model.addAttribute("formAction", id == null ? "/nhan-vien/them" : "/nhan-vien/sua/" + id);
        return index(model);
    }
}
