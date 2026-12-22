package io.github.hchauhandev.evolution.web;

import io.github.hchauhandev.evolution.application.DaysToGoService;
import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DaysToGoController {

    private final DaysToGoService service;

    DaysToGoController(DaysToGoService service) {
        this.service = service;
    }

    @GetMapping("/api/days-to-go")
    DaysToGoReply daysToGo(@RequestParam @Min(0) int minutesLeft, @RequestParam @Min(1) int minutesPerDay) {
        return new DaysToGoReply(service.daysToGo(minutesLeft, minutesPerDay));
    }

    record DaysToGoReply(int daysToGo) {}
}
