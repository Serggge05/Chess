package views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

import static controllers.KnightController.*;


public class ChessBoard {

    // размер доски
    public static final int BOARD_SIZE = 8;
    // размер одной клетки (в пикселях)
    public static final int CELL_SIZE = 65;
    // текстовое поля ввода координаты Х
    private static TextField targetXField;
    // текстовое поля ввода координаты Y
    private static TextField targetYField;
    // панель отрисовки доски
    private static GridPane board;
    // метка для отображения информации о пути
    private static Label pathInfoLabel;
    // метка для отображения статуса цели
    private static Label targetStatusLabel;

    // массив хранения литер для координаты Х
    public static final String[] latinLiters = {"a", "b", "c", "d", "e", "f", "g", "h"};


    // Метод создания доски
    public static GridPane createChessBoard() {
        board = new GridPane();
        Rectangle cell00 = new Rectangle((double) CELL_SIZE /2, (double) CELL_SIZE /2);
        cell00.setFill(Color.CADETBLUE);
        cell00.setStroke(Color.BLACK);

        // Создаем контейнер StackPane для наложения элементов
        StackPane cellPane = new StackPane();
        Label imageLabel = new Label("♞");
        imageLabel.setFont(Font.font(20));

        cellPane.getChildren().addAll(cell00, imageLabel);
        board.add(cellPane, 0, 0);


        for (int row = 1; row < BOARD_SIZE+1; row++) {
            Rectangle cell0 = new Rectangle((double) CELL_SIZE /2, CELL_SIZE);
            cell0.setFill(Color.CADETBLUE);
            cell0.setStroke(Color.BLACK);

            // Создаем метку с координатами
            Label coordLabel = new Label(String.valueOf(9-row));
            coordLabel.setFont(Font.font(20));
            coordLabel.setTextFill(Color.BLACK);
            coordLabel.setAlignment(Pos.TOP_LEFT);
            coordLabel.setPadding(new Insets(2));

            // Создаем контейнер StackPane для наложения элементов
            StackPane cellPane0 = new StackPane();
            cellPane0.getChildren().addAll(cell0, coordLabel);

            //cellPanes[row][col] = cellPane;
            board.add(cellPane0, 0, row);

            for (int col = 1; col < BOARD_SIZE+1; col++) {
                Rectangle cell1 = new Rectangle(CELL_SIZE, (double) CELL_SIZE /2);
                cell1.setFill(Color.CADETBLUE);
                cell1.setStroke(Color.BLACK);

                // Создаем метку с координатами
                Label literLabel = new Label(latinLiters[col-1]);
                literLabel.setFont(Font.font(20));
                literLabel.setTextFill(Color.BLACK);
                literLabel.setAlignment(Pos.TOP_LEFT);
                literLabel.setPadding(new Insets(2));

                // Создаем контейнер StackPane для наложения элементов
                StackPane cellPane1 = new StackPane();
                cellPane1.getChildren().addAll(cell1, literLabel);

                board.add(cellPane1, col, 0);
            }

            for (int col = 1; col < BOARD_SIZE+1; col++) {
                Rectangle cell = new Rectangle(CELL_SIZE, CELL_SIZE);

                // Чередование цветов клеток
                if ((row + col) % 2 == 0) {
                    cell.setFill(Color.WHITE);
                } else {
                    cell.setFill(Color.GRAY);
                }

                cell.setStroke(Color.BLACK);
                board.add(cell, col, row);
            }
        }

        return board;
    }

    // Метод создания панели управления с использованием Situation
    public static VBox createControlPanel() {
        VBox inputPanel = new VBox(10);
        inputPanel.setPadding(new Insets(30));
        inputPanel.setAlignment(Pos.CENTER);

        Label targetLabel = new Label("Целевая позиция:");
        targetXField = new TextField();
        //targetXField.setPromptText("X (1-8)");
        targetXField.setPrefWidth(50);

        targetYField = new TextField();
        //targetYField.setPromptText("Y (1-8)");
        targetYField.setPrefWidth(50);

        // Метка для отображения информации о пути
        pathInfoLabel = new Label();
        pathInfoLabel.setWrapText(true);
        pathInfoLabel.setMaxWidth(200);
        pathInfoLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #0066cc;");

        // Метка для отображения статуса цели
        targetStatusLabel = new Label();
        targetStatusLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        // Кнопка для поиска пути перебором в глубину
        Button findDepthPathButton = new Button("Найти путь перебором в глубину");
        findDepthPathButton.setOnAction(e -> {
            if (findPathToTarget(targetXField, targetYField)) {
                pathInfoLabel.setText(getPathInfo());

            } else {
                pathInfoLabel.setText("Путь не найден!");
            }
        });

        // Кнопка для поиска пути перебором в ширину
        Button findWidthPathButton = new Button("Найти путь перебором в ширину");
        findWidthPathButton.setOnAction(e -> {
            if (findWidthPath(targetXField, targetYField)) {
                pathInfoLabel.setText(getPathInfo());

            } else {
                pathInfoLabel.setText("Путь не найден!");
            }
        });

//        Button nextStepButton = new Button("Следующий ход");
//        nextStepButton.setOnAction(e -> {
//            if (moveToNextPosition()) {
//                pathInfoLabel.setText(getPathInfo());
//                updateTargetStatus();
//            }
//        });
//
//        Button prevStepButton = new Button("Предыдущий ход");
//        prevStepButton.setOnAction(e -> {
//            if (moveToPreviousPosition()) {
//                pathInfoLabel.setText(getPathInfo());
//                updateTargetStatus();
//            }
//        });

        Button resetButton = new Button("Сбросить");
        resetButton.setOnAction(e -> {
            resetToStart();
            pathInfoLabel.setText("Путь сброшен");
            targetStatusLabel.setText("");
            targetXField.setText("");
            targetYField.setText("");
        });

//        Button moveButton = new Button("Переместить коня");
//        moveButton.setOnAction(e -> {
//            moveKnightToTarget(targetXField, targetYField);
//            updateTargetStatus();
//        });
//
//        Button checkTargetButton = new Button("Проверить цель");
//        checkTargetButton.setOnAction(e -> updateTargetStatus());

        Button exitButton = new Button("Выйти");
        exitButton.setOnAction(e -> System.exit(0));

        inputPanel.getChildren().addAll(
                targetLabel, targetXField, targetYField,
                findDepthPathButton, findWidthPathButton,
                resetButton, exitButton,
                pathInfoLabel, targetStatusLabel
        );

        return inputPanel;
    }

    // Метод очистки доски от всех картинок
    public static void clearBoard() {
        board.getChildren().removeIf(node -> node instanceof ImageView);
    }

}
