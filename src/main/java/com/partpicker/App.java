package com.partpicker;

import com.partpicker.db.Database;
import com.partpicker.db.PartDao;
import com.partpicker.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.SQLException;

public class App extends Application {

    private Connection connection;

    @Override
    public void start(Stage stage) throws Exception {
        connection = Database.open(Database.defaultPath());
        MainView view = new MainView(new PartDao(connection));

        Scene scene = new Scene(view.build(stage), 1150, 650);
        scene.getStylesheets().add(App.class.getResource("/style.css").toExternalForm());

        stage.setTitle("PartPicker Pro");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
