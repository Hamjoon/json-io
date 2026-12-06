package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: create a SingletonSet containing a single element
        String element = "sample";
        SingletonSet<String> set = new SingletonSet<>(element);

        // Act & Assert: size() should always return 1
        assertEquals("SingletonSet should report size 1", 1, set.size());

        // Re‑assert to ensure the value is stable across multiple calls
        assertEquals(1, set.size());
    }
}
