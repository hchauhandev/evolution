package io.github.hchauhandev.evolution.web;

import io.github.hchauhandev.evolution.application.ai.StageOutlineService;
import io.github.hchauhandev.evolution.domain.StageOutline;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Lets a language model suggest the stages for a goal. Nothing is saved, neither the goal nor the stages. */
@RestController
class StageOutlineController {

    /** Until a person can choose a theme, whose story decides the number. */
    private static final int STAGES = 7;

    private final StageOutlineService service;

    StageOutlineController(StageOutlineService service) {
        this.service = service;
    }

    @PostMapping("/api/stage-outlines")
    StageOutline outline(@Valid @RequestBody Goal goal) {
        return service.outlineFor(goal.goal(), STAGES);
    }

    /** The length keeps a pasted book from using up the tokens of a whole day. */
    record Goal(@NotBlank @Size(max = 500) String goal) {}
}
