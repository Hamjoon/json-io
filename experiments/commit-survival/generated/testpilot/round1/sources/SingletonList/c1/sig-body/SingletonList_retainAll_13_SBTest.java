package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

public class SingletonList_retainAll_13_SBTest {

    @Test
    public void testRetainAll() {
        // Arrange: create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");
        // Act & Assert: retainAll should throw UnsupportedOperationException
        try {
            boolean result = list.retainAll(Collections.singletonList("element"));
            fail("Expected UnsupportedOperationException to be thrown, but method returned " + result);
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot remove items from SingletonList", e.getMessage());
        }
    }
}
