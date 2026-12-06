// Use this package and copy the imports your test needs.
package com.cedarsoftware.io.util;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_17_SBTest {

    @Test
    public void testAdd() {
        // Arrange: create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("original");

        // Act & Assert: invoking add should throw UnsupportedOperationException with the expected message
        try {
            list.add(0, "newElement");
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot add items to SingletonList", e.getMessage());
        }
    }
}
