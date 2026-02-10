package models;

import entities.Knight;
import entities.Position;
import views.ChessBoardView;

import java.util.*;

public class Situation {

    private Knight knight;
    private List<Situation> currentPath;
    private static final int MAX_LEVEL = 50;
    private static final int[][] KNIGHT_MOVES = {
            {1, 2}, {2, 1}, {2, -1}, {1, -2},
            {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}
    };
    private static int currentMoveIndex;

    // Конструктор класса
    public Situation(Knight knight) {
        this.knight = knight;
        this.currentPath = new ArrayList<>();
        this.currentPath.add(this);
    }

    private Situation copy() {
        return new Situation(knight);
    }

    // геттер для поля конь
    public Knight getKnight() {
        return knight;
    }

    // Метод для инициализации ситуации
    public static Situation initSituation(int x, int y) {
        Knight knight = new Knight(x, y);
        return new Situation(knight);
    }

    // Метод перебора в глубину для поиска пути до целевой позиции
    public List<Situation> findDepthPath(Situation target) {

        // проверка входных данных - позиции коня на поле
        if (target == null || !target.knight.getPosition().isValid(ChessBoardView.BOARD_SIZE)) {
            // если пустое значение или значение невалидно, то возвращаем пустой список
            return Collections.emptyList();
        }

        // поиск пути
        Stack<PathNode> stack = new Stack<>();
        Set<Situation> visited = new HashSet<>();

        stack.push(new PathNode(new Situation(knight), null, 0));
        visited.add(new Situation(knight));

        while (!stack.isEmpty()) {
            //System.out.println(stack);
            PathNode currentNode = stack.pop();
            Situation currentSit = currentNode.situation;

            System.out.println("Target: "+target.knight.getPosition().toString());
            System.out.println("Current: "+currentSit.knight.getPosition().toString());

            // Проверка ограничения по глубине
//            if (currentNode.depth >= MAX_LEVEL) {
//                currentNode = currentNode.parent;
//                currentSit = currentNode.situation;
//                //continue;
//            }

            // Если достигли цели, восстанавливаем путь
            if (isTargetReached(target,currentSit)) {
                List<Situation> path = reconstructPath(currentNode);
                setCurrentPath(path);
                return path;
            }

            // Генерируем следующие ситуации, пока не вернется null
            currentMoveIndex = 0;
            while (currentMoveIndex < KNIGHT_MOVES.length) {
                Situation nextSituation;
                if ((nextSituation = generateSituation(currentSit)) != null) {
                    System.out.println("Next situation: "+nextSituation.knight.getPosition().toString());
                    if (!visited.contains(nextSituation)) {
                        visited.add(nextSituation);
                        stack.push(new PathNode(nextSituation, currentNode, currentNode.depth + 1));
                        //findDepthPath(nextSituation);
                        break;
                    }
                }
                currentMoveIndex++;
            }

        }

        return Collections.emptyList();
    }

    // Метод перебора в ширину для поиска пути до целевой позиции
    public List<Situation> findBreadthPath(Situation target) {
        // Проверка валидности входных параметров
        if (target == null || !target.knight.getPosition().isValid(ChessBoardView.BOARD_SIZE)) {
            return Collections.emptyList();
        }

        // Очередь - хранит позиции коня
        Queue<PathNode> queue = new LinkedList<>();
        Set<Situation> visited = new HashSet<>(); // посещенные позиции

        // Добавление начальной позиции в очередь
        PathNode startNode = new PathNode(this, null, 0);
        queue.offer(startNode);
        visited.add(this);

        // Основной цикл
        while (!queue.isEmpty()) {

            // Извлечение узла из начала очереди
            PathNode currentNode = queue.poll();
            Situation currentPos = currentNode.situation;

            // Проверка достижения целевой позиции
            if (isTargetReached(target,currentPos)) {
                // Если достигли цели, восстанавливаем путь
                List<Situation> path = reconstructPath(currentNode);
                setCurrentPath(path);

                return path;
            }

            // Генерируем следующий уровень ситуаций
            List<Situation> possibleMoves = new ArrayList<>();
            currentMoveIndex = 0;
            while (currentMoveIndex < KNIGHT_MOVES.length) {
                Situation nextSituation;
                if ((nextSituation = generateSituation(currentPos)) != null) {
                    possibleMoves.add(nextSituation);
                }
                currentMoveIndex++;
            }

            for (Situation nextSituation : possibleMoves) {
                if (nextSituation != null) {
                    System.out.println("Next position: "+nextSituation);
                    if (!visited.contains(nextSituation)) {
                        visited.add(nextSituation);
                        queue.offer(new PathNode(nextSituation, currentNode, currentNode.depth + 1));
                    }
                }
            }

        }

        // Путь не найден
        setCurrentPath(Collections.emptyList());
        return Collections.emptyList();
    }

    // Метод поиска пути по градиенту до целевой позиции
    public List<Situation> findGradientAscentPath(Situation target) {

        // проверка входных данных - позиции коня на поле
        if (target == null || !target.knight.getPosition().isValid(ChessBoardView.BOARD_SIZE)) {
            // если пустое значение или значение невалидно, то возвращаем пустой список
            return Collections.emptyList();
        }

        // Если достигли цели, восстанавливаем путь
        if (isTargetReached(target,this)) {
            List<Situation> path = new ArrayList<>();
            path.add(this);
            setCurrentPath(path);
            return path;
        }

        // поиск пути
        Queue<PathNode> pathNodes = new LinkedList<>();
        Set<Situation> visited = new HashSet<>();

        Situation currentPosition = this;
        pathNodes.offer(new PathNode(currentPosition, null, 0));
        visited.add(currentPosition);

        int moveIndex = 0;

        while (moveIndex < MAX_LEVEL) {

            moveIndex++;

            PathNode currentNode = pathNodes.poll();
            Situation currentPos = currentNode.situation;

            // Если достигли цели, восстанавливаем путь
            if (isTargetReached(target,currentPos)) {
                List<Situation> path = reconstructPath(currentNode);
                setCurrentPath(path);
                return path;
            }

            // Получаем все возможные ходы из текущей позиции
            List<Situation> possibleMoves = getPossibleSituations(currentPos);

            // Отфильтровать уже посещенные позиции
            List<Situation> unvisitedMoves = new ArrayList<>();
            for (Situation move : possibleMoves) {
                if (!visited.contains(move)) {
                    unvisitedMoves.add(move);
                }
            }

            // Если нет непосещенных ходов - откат
            if (unvisitedMoves.isEmpty()) {
                //System.out.println("Тупик на позиции " + currentPosition + ", выполняется откат");

                // Удаляем текущую позицию из пути (откат)
                if (pathNodes.size() > 1) {
                    pathNodes.remove(currentNode);
                } else {
                    //System.out.println("Путь не найден - невозможно выйти из тупика");
                    break;
                }
            }

            // Переместиться на наилучшую позицию по эвристике
            currentPosition = selectBestMoveByHeuristic(unvisitedMoves, target);
            pathNodes.offer(new PathNode(currentPosition, currentNode, currentNode.depth + 1));
            visited.add(currentPosition);

        }

        setCurrentPath(Collections.emptyList());
        return Collections.emptyList();
    }

    // Метод поиска от наилучшего частичного пути до целевой позиции
    public List<Situation> findFromBestPartPath(Situation target) {

        // проверка входных данных - позиции коня на поле
        if (target == null || !target.knight.getPosition().isValid(ChessBoardView.BOARD_SIZE)) {
            // если пустое значение или значение невалидно, то возвращаем пустой список
            return Collections.emptyList();
        }

        // поиск пути
        Stack<PathNode> stack = new Stack<>();
        Set<Situation> visited = new HashSet<>();

        stack.push(new PathNode(this, null, 0));
        visited.add(this);

        while (!stack.isEmpty()) {
            PathNode currentNode = stack.pop();
            Situation currentPos = currentNode.situation;

            // Если достигли цели, восстанавливаем путь
            if (isTargetReached(target,currentPos)) {
                List<Situation> path = reconstructPath(currentNode);
                setCurrentPath(path);
                return path;
            }

            // Получаем все возможные ходы из текущей позиции
            List<Situation> possibleMoves = getPossibleSituations(currentPos);

            for (Situation move : possibleMoves) {
                if (!visited.contains(move)) {
                    visited.add(move);
                    stack.push(new PathNode(move, currentNode, currentNode.depth + 1));
                }
            }
        }

        return Collections.emptyList();
    }

    // Метод получения информации о пути
    public String getPathInfo() {
        if (currentPath.isEmpty()) {
            return "Путь не найден";
        }

        StringBuilder info = new StringBuilder();
        info.append("Путь (").append(getPathLength()).append(" ходов): ");

        for (int i = 0; i < currentPath.size(); i++) {
            Situation pos = currentPath.get(i);
            info.append(pos.knight.getPosition().toString());
            if (i < currentPath.size() - 1) {
                info.append(" → ");
            }
        }
        System.out.println(info);

        return info.toString();
    }

    // Метод сброса пути
    public void resetPath() {
        Situation current = this;
        currentPath.clear();
        currentPath.add(current);
    }

    // Метод проверки достижения цели
    public boolean isTargetReached(Situation target, Situation knightPosition) {
        return knightPosition.knight.getPosition().equals(target.knight.getPosition());
    }

    // Метод получения длины пути
    private int getPathLength() {
        return Math.max(0, currentPath.size() - 1);
    }

    // Метод установки текущего пути
    private void setCurrentPath(List<Situation> path) {
        if (path != null && !path.isEmpty()) {
            this.currentPath = new ArrayList<>(path);
            // Обновляем позицию коня на последнюю в пути
            Position lastPosition = path.get(path.size() - 1).knight.getPosition();
            knight.moveToWithNewPath(lastPosition.getX(), lastPosition.getY());
        }
    }

    // Метод генерации ситуации
    private static Situation generateSituation(Situation situation) {
        System.out.println("index: "+currentMoveIndex);
        if (currentMoveIndex >= KNIGHT_MOVES.length) {
            return null; // Все возможные ходы перебраны
        }

        int[] move = KNIGHT_MOVES[currentMoveIndex];
        int newX = situation.knight.getPosition().getX() + move[0];
        int newY = situation.knight.getPosition().getY() + move[1];

        System.out.println("newX: "+newX+" newY: "+newY);

        // Проверяем валидность новой позиции
        Situation newSit = new Situation(new Knight(newX, newY));

        if (newSit.knight.getPosition().isValid(ChessBoardView.BOARD_SIZE)) {
            System.out.println("New situation: "+newSit.knight.getPosition().toString());
            return newSit;
        }
        return null;
    }

    // Метод получения всех возможных ходов коня из заданной позиции
    private List<Situation> getPossibleSituations(Situation from) {
        List<Situation> moves = new ArrayList<>();

        for (int[] move : KNIGHT_MOVES) {
            int newX = from.knight.getPosition().getX() + move[0];
            int newY = from.knight.getPosition().getY() + move[1];
            Situation newSit = new Situation(new Knight(newX, newY));

            if (newSit.knight.getPosition().isValid(ChessBoardView.BOARD_SIZE)) {
                moves.add(newSit);
            }
        }

        return moves;
    }

    private Situation selectBestMoveByHeuristic(List<Situation> moves, Situation target) {
        Situation bestMove = moves.get(0);
        double bestScore = calculateHeuristicScore(bestMove.knight.getPosition(), target.knight.getPosition());

        for (int i = 1; i < moves.size(); i++) {
            Situation move = moves.get(i);
            double score = calculateHeuristicScore(move.knight.getPosition(), target.knight.getPosition());

            // Для наискорейшего подъема выбираем ход с наименьшим расстоянием
            if (score < bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        System.out.println("  Выбран ход: " + bestMove + " (оценка: " + bestScore + ")");
        return bestMove;
    }

    /**
     * Эвристическая функция оценки позиции
     */
    private double calculateHeuristicScore(Position position, Position target) {
        // Евклидово расстояние (простая эвристика)
        return calculateEuclideanDistance(position, target);
    }

    /**
     * Евклидово расстояние между двумя позициями
     */
    private double calculateEuclideanDistance(Position a, Position b) {
        int dx = a.getX() - b.getX();
        int dy = a.getY() - b.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    // Метод восстановления пути из конечного узла
    private List<Situation> reconstructPath(PathNode targetNode) {
        LinkedList<Situation> path = new LinkedList<>();
        PathNode currentNode = targetNode;

        while (currentNode != null) {
            path.addFirst(currentNode.situation);
            currentNode = currentNode.parent;
        }

        return path;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Situation situation = (Situation) o;
        return knight.getPosition().equals(situation.knight.getPosition());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(knight);
    }

    // Вложенный класс для узлов пути
    private static class PathNode {
        final Situation situation;
        final PathNode parent;
        final int depth;

        PathNode(Situation situation, PathNode parent, int depth) {
            this.situation = situation;
            this.parent = parent;
            this.depth = depth;
        }
    }}
