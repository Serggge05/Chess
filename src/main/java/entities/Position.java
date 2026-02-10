package entities;

import java.util.Objects;

public class Position {

    // координата Х коня
    private int x;
    // координата Y коня
    private int y;
    // массив хранения литер для координаты Х
    private static final String[] latinLiters = {"a", "b", "c", "d", "e", "f", "g", "h"};


    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    // Метод проверки валидности позиции
    public boolean isValid(int boardSize) {
        return x >= 1 && x <= boardSize && y >= 1 && y <= boardSize;
    }

//    // расчет расстояния по X
//    public int distanceX(Position other) {
//        return Math.abs(this.x - other.x);
//    }
//
//    // расчет расстояния по Y
//    public int distanceY(Position other) {
//        return Math.abs(this.y - other.y);
//    }

    // Метод создания копии позиции
    public Position copy() {
        return new Position(this.x, this.y);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Position position = (Position) o;
        return x == position.x && y == position.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return (latinLiters[x-1]) + (9 - y);
    }
}
