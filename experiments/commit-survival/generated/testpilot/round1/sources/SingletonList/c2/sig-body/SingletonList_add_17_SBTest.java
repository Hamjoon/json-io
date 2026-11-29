package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_17_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAdd() {
        // Arrange: create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("original");

        // Act: attempt to add a new element at any index (e.g., 0)
        // This should throw UnsupportedOperationException according to the implementation.
        list.add(0, "newElement");

        // No need for assertions because the expected exception is declared in the @Test annotation.
        // If the exception is not thrown, the test will fail.
    }
}
