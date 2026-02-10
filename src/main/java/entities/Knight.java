package entities;

import javafx.scene.image.Image;
import java.util.*;

public class Knight {
    // позиция коня на доске (X,Y)
    private Position position;
    // изображение коня в приложении
    private Image image;

    // конструктор класса
    public Knight(int x, int y) {
        this.position = new Position(x, y);
        try {
            this.image = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/knight.png")));
        } catch (Exception e) {
            System.out.println("Ошибка загрузки изображения: " + e.getMessage());
        }
    }

    // геттер для позиции коня
    public Position getPosition() {
        return position;
    }

    // геттер для изображения
    public Image getImage() {
        return image;
    }

//    // Метод, отвечающий за проверку, может ли конь переместиться в указанную клетку
//    public boolean canMoveTo(int targetX, int targetY) {
//        int dx = Math.abs(targetX - position.getX());
//        int dy = Math.abs(targetY - position.getY());
//        return ((dx == 1 && dy == 2) || (dx == 2 && dy == 1)) && (targetX >= 1 && targetY >= 1);
//    }

//    // Метод перемещения коня в указанную клетку
//    public void moveTo(int targetX, int targetY) {
//        if (canMoveTo(targetX, targetY)) {
//            this.position.setX(targetX);
//            this.position.setY(targetY);
//        }
//    }

    // Метод перемещения коня с установкой новой позиции
    public void moveToWithNewPath(int targetX, int targetY) {
        this.position.setX(targetX);
        this.position.setY(targetY);
    }

    @Override
    public String toString() {
        return "Конь в " + position;
    }
}
