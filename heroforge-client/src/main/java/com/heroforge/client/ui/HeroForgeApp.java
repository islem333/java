package com.heroforge.client.ui;

import com.heroforge.client.ApiClient;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Application JavaFX de HeroForge.
 * <p>
 * Lancement : {@code mvn -pl heroforge-client javafx:run}, ou via {@link com.heroforge.client.Main} (classe à
 * utiliser depuis un IDE ou un JAR, car elle n'hérite pas d'{@link Application}).
 */
public class HeroForgeApp extends Application {

    @Override
    public void start(Stage stage) {
        ContexteJeu ctx = new ContexteJeu(ApiClient.depuisConfiguration());
        VuePrincipale vue = new VuePrincipale(ctx);

        Scene scene = new Scene(vue, 1240, 780);
        URL css = HeroForgeApp.class.getResource("heroforge.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("HeroForge — " + ctx.getAdresseServeur());
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
        vue.connecter();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
