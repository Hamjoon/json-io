package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_addAll_10_STest {

    @Test
    public void testAddAllThrowsUnsupportedOperationException() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // 1. Adding a collection with a single element should throw UnsupportedOperationException
        List<String> single = Collections.singletonList("first");
        assertThrows("addAll should throw UnsupportedOperationException when adding a single element",
                UnsupportedOperationException.class,
                () -> set.addAll(single));

        // 2. Adding another collection with a different single element should also throw
        List<String> anotherSingle = Collections.singletonList("second");
        assertThrows("addAll should throw UnsupportedOperationException when adding another single element",
                UnsupportedOperationException.class,
                () -> set.addAll(anotherSingle));

        // 3. Adding a collection with multiple elements should also throw
        List<String> multiple = Arrays.asList("third", "fourth");
        assertThrows("addAll should throw UnsupportedOperationException when adding multiple elements",
                UnsupportedOperationException.class,
                () -> set.addAll(multiple));

        // Verify that the set is still empty after the failed attempts
        assertEquals("Set should remain empty after all failed addAll attempts", 0, set.size());
    }
}
