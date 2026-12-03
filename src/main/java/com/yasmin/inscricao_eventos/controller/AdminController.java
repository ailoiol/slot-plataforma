package com.yasmin.inscricao_eventos.controller;

import com.yasmin.inscricao_eventos.dto.ResumoPlataformaResponse;
import com.yasmin.inscricao_eventos.service.AdminService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService admin;

    public AdminController(AdminService admin) {
        this.admin = admin;
    }

    @GetMapping("/resumo")
    public ResumoPlataformaResponse resumo() {
        return admin.resumo();
    }
}
