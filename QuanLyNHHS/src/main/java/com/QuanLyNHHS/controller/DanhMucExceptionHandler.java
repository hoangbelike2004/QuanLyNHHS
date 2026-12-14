package com.QuanLyNHHS.controller;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice(assignableTypes = {MonAnController.class, LoaiMonController.class, NhanVienController.class})
public class DanhMucExceptionHandler {
    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound(EntityNotFoundException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "danhmuc/error";
    }
}
