package day38.lsp;

// Violation: Square changes the behavior promised by Rectangle's independent dimensions.
class Rectangle {
    protected int width;
    protected int height;

    void setWidth(int width) { this.width = width; }
    void setHeight(int height) { this.height = height; }
    int area() { return width * height; }
}

class Square extends Rectangle {
    @Override
    void setWidth(int width) {
        this.width = width;
        this.height = width;
    }

    @Override
    void setHeight(int height) {
        this.width = height;
        this.height = height;
    }
}

class RectangleClient {
    static void resize(Rectangle rectangle) {
        rectangle.setWidth(5);
        rectangle.setHeight(4);
        // Expects 20; receives 16 when passed a Square.
        System.out.println("Expected area 20, actual area " + rectangle.area());
    }
}
