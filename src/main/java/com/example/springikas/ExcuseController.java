package com.example.springikas;

import java.util.Random;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExcuseController {
    // http valismaailmaga suhtlemiseks
    // service layer - loogika

    private final ExcuseService service;

    public ExcuseController(ExcuseService service) {
        this.service = service;
    }


    @GetMapping("/excuse")
    public Excuse getExcuse() {
        return new Excuse(service.generateExcuse());
    }
}

// controller kysib

// spring annab

// service teeb tood rabotaet..
