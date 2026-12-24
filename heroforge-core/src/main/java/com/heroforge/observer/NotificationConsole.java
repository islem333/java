package com.heroforge.observer;

import java.io.PrintStream;
import java.util.Objects;

public class NotificationConsole implements ObservateurJeu {

    private final PrintStream sortie;

    public NotificationConsole(PrintStream sortie) {
        this.sortie = Objects.requireNonNull(sortie, "Sortie null");
    }

    @Override
    public void notifier(EvenementJeu evenement) {
        sortie.println("  >> Notification " + evenement);
    }
}
