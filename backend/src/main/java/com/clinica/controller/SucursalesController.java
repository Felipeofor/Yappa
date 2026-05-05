package com.clinica.controller;

import com.clinica.model.Sucursal;
import com.clinica.repository.SucursalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sucursales")
public class SucursalesController {

    @Autowired
    private SucursalRepository sucursalRepository;

    @GetMapping
    public List<Sucursal> getAll() {
        return sucursalRepository.findAll();
    }
}
