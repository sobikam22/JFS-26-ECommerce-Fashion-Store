package day38.lsp;

// Refactor: model the shared capability rather than forcing Square into Rectangle's contract.
interface Shape {
    int area();
}

final class Rectangle implements Shape {
    private final int width;
    private final int height;

    Rectangle(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int area() {
        return width * height;
    }
}

final class Square implements Shape {
    private final int side;

    Square(int side) {
        this.side = side;
    }

    public int area() {
        return side * side;
    }
}
