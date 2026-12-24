package com.heroforge;

import com.heroforge.ui.Application;

/**
 * Mode console autonome (données en mémoire, sans serveur).
 * L'interface graphique se trouve dans le module heroforge-client et
 * le serveur REST dans heroforge-backend.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        new Application(System.in, System.out).demarrer();
    }
}
