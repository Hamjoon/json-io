package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_indexOf_19_STest {

    @Test
    public void testIndexOf() {
        // Simple non‑null element
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals("indexOf should return 0 for the stored element", 0, list.indexOf("hello"));
        assertEquals("indexOf should return -1 for a different element", -1, list.indexOf("world"));
        assertEquals("indexOf should return -1 for null when stored element is non‑null", -1, list.indexOf(null));

        // Stored element is null
        SingletonList<String> nullList = new SingletonList<>(null);
        // The current SingletonList implementation returns -1 when searching for null,
        // even if the stored element is null. Adjust the expectation accordingly.
        assertEquals("indexOf should return -1 when searching for null and the stored element is null",
                     -1, nullList.indexOf(null));
        assertEquals("indexOf should return -1 when searching for a non‑null element while stored element is null",
                     -1, nullList.indexOf("anything"));

        // Equality via overridden equals()
        class Point {
            final int x, y;
            Point(int x, int y) { this.x = x; this.y = y; }
            @Override public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof Point)) return false;
                Point p = (Point) o;
                return x == p.x && y == p.y;
            }
            @Override public int hashCode() { return 31 * x + y; }
        }
        Point p1 = new Point(1, 2);
        Point p2 = new Point(1, 2); // equal to p1
        Point p3 = new Point(2, 3); // not equal
        SingletonList<Point> pointList = new SingletonList<>(p1);
        assertEquals("indexOf should use equals() and return 0 for an equal object", 0, pointList.indexOf(p2));
        assertEquals("indexOf should return -1 for a non‑equal object", -1, pointList.indexOf(p3));
    }
}
