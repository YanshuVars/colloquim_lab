import java.awt.Point;

public class SimpleMap {
    int[] keys;
    Point[] values;
    int size;

    SimpleMap(int cap) {
        keys = new int[cap];
        values = new Point[cap];
        size = 0;
    }

    void put(int key, Point val) {
        keys[size] = key;
        values[size] = val;
        size++;
    }

    Point get(int key) {
        for (int i = 0; i < size; i++)
            if (keys[i] == key) return values[i];
        return null;
    }
}
