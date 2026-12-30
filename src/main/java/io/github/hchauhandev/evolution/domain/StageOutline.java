package io.github.hchauhandev.evolution.domain;

import java.util.List;

/** The first sketch of a plan: its title and the names of its stages, in the order they are done. */
public record StageOutline(String title, List<String> stageNames) {

    public StageOutline {
        if (isBlank(title)) {
            throw new IllegalArgumentException("an outline needs a title");
        }
        if (stageNames == null || stageNames.isEmpty()) {
            throw new IllegalArgumentException("an outline needs at least one stage");
        }
        if (stageNames.stream().anyMatch(StageOutline::isBlank)) {
            throw new IllegalArgumentException("every stage needs a name");
        }
        stageNames = List.copyOf(stageNames);
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
