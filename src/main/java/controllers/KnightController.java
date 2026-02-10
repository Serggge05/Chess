package controllers;


import entities.Position;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;

import java.util.List;

import static views.ChessBoard.*;

public class KnightController {

    private static Situation thisSituation;
    private static final String letters = "abcdefgh";

    // Метод обновления положения коня на доске
    public static Situation updatePosition(Situation situation) {
        thisSituation = situation;
        GridPane board = thisSituation.getChessBoard();

        // Очищаем доску от предыдущего изображения коня
        clearBoard();

        // Передаём изображение коня переменной knightView
        ImageView knightView = new ImageView(thisSituation.getKnight().getImage());

        // Устанавливаем ширину и высоту картинки коня размером с клетку
        knightView.setFitWidth(CELL_SIZE);
        knightView.setFitHeight(CELL_SIZE);

        // Добавляем коня на новую позицию
        board.add(knightView, thisSituation.getKnight().getPosition().getX(),
                thisSituation.getKnight().getPosition().getY());

        situation.setChessBoard(board);

        return situation;
    }

    // Метод поиска в глубину пути до целевой позиции
    public static boolean findPathToTarget(TextField targetXField, TextField targetYField) {
        try {
            String targetX = targetXField.getText();

            int targetY = Integer.parseInt(targetYField.getText());
            int targetXInt = letters.contains(targetX) ? letters.indexOf(targetX) + 1 : -1;

            // Преобразуем координаты
            Position target = new Position(targetXInt, 9 - targetY);

            // Поиск пути
            List<Position> path = thisSituation.findDepthPath(target);

            if (!path.isEmpty()) {
                return true;
            }

        } catch (NumberFormatException e) {
            System.out.println("Ошибка ввода координат: " + e.getMessage());
        }

        return false;
    }

    // Метод поиска в ширину пути до целевой позиции
    public static boolean findWidthPath(TextField targetXField, TextField targetYField) {
        try {
            String targetX = targetXField.getText();

            int targetY = Integer.parseInt(targetYField.getText());
            int targetXInt = letters.contains(targetX) ? letters.indexOf(targetX) + 1 : -1;

            Position target = new Position(targetXInt, 9 - targetY); // преобразование координат

            // Вызов метода поиска пути
            List<Position> path = thisSituation.findWidthPath(target);

            if (!path.isEmpty()) {
                return true;
            }

        } catch (NumberFormatException e) {
            System.out.println("Ошибка ввода координат: " + e.getMessage());
        }

        return false;

    }

    // Метод получения информации о пути из Situation
    public static String getPathInfo() {
        return thisSituation.getPathInfo();
    }

    // Метод сброса пути с использованием Situation
    public static void resetToStart() {
        thisSituation.getKnight().moveToWithNewPath(1, 8);
        thisSituation.resetPath();
        updatePosition(thisSituation);
    }




}
