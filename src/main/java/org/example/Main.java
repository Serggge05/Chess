/** Программа перемещения шахматного коня в заданную клетку.
 * Автор: Лыкин Сергей*/

package org.example;

import views.ChessBoard;
import controllers.Situation;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Scene;

import static controllers.Situation.initSituation;
import static controllers.Situation.generateSituation;

/**Главный класс для запуска программы*/
public class Main extends Application{

    // Метод отображения формы приложения
    @Override
    public void start(Stage primaryStage) {
        // Инициализация ситуации
        Situation situation = initSituation();

        HBox board = new HBox(10);
        board.setPadding(new Insets(30));
        board.setAlignment(Pos.CENTER);
        board.getChildren().addAll(situation.getChessBoard());

        // Создание элементов управления
        VBox controlPanel = ChessBoard.createControlPanel();

        // Создание основного макета
        BorderPane root = new BorderPane();
        root.setCenter(board);
        root.setRight(controlPanel);

        // Переход к следующей ситуации
        generateSituation(situation);

        // Создание формы приложения с заданными элементами
        Scene scene = new Scene(root, 920, 640);
        primaryStage.setTitle("Задача о шахматном коне");
        primaryStage.setScene(scene);
        primaryStage.show();

    }

    // Метод запуска приложения
    public static void main(String[] args) {
        launch(args);
    }


}
