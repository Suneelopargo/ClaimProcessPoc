package com.healsphere.billingdemo.controller;

import com.healsphere.billingdemo.dto.CommandCenterWorkqueueDto;
import com.healsphere.billingdemo.service.CommandCenterService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/command-center")
@CrossOrigin
public class CommandCenterController {

    private final CommandCenterService commandCenterService;

    public CommandCenterController(CommandCenterService commandCenterService) {
        this.commandCenterService = commandCenterService;
    }

    @GetMapping("/workqueue")
    public List<CommandCenterWorkqueueDto> getWorkqueue() {
        return commandCenterService.getWorkqueue();
    }
}