package com.heroforge.competence;

public class CompetenceHeritee implements AncienneCompetence {

    private final int degats;

    public CompetenceHeritee(int degats) {
        this.degats = degats;
    }

    @Override
    public int executeSkill() {
        return degats;
    }
}
