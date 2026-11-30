package com.pcmonitor.agent.controller;

import com.pcmonitor.agent.dto.RedeDTO;
import com.pcmonitor.agent.service.RedeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pc/rede")
public class RedeController {

    private final RedeService redeService;

    public RedeController(RedeService redeService) {
        this.redeService = redeService;
    }

    @GetMapping
    public RedeDTO consultarRede() {
        return redeService.consultarRede();
    }

}
