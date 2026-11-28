package com.pcmonitor.agent.controller;

import com.pcmonitor.agent.dto.RamDto;
import com.pcmonitor.agent.service.RamService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pc/ram")
public class RamController {

    private final RamService service;

    public RamController(RamService service) {
        this.service = service;
    }

    @GetMapping
    public RamDto getRamService() {
        return service.buscarMemoriaRam();
    }
}
