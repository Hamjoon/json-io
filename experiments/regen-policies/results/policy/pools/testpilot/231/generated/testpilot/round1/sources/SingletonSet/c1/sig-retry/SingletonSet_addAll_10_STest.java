package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_addAll_10_STest {

    @Test
    public void testAddAllThrowsUnsupportedOperationException() {
        // Prepare a fresh singleton set for each scenario
        SingletonSet<String> set1 = new SingletonSet<>();
        SingletonSet<String> set2 = new SingletonSet<>();
        SingletonSet<String> set3 = new SingletonSet<>();

        // 1. Adding from an empty collection should throw UnsupportedOperationException
        try {
            set1.addAll(Collections.emptyList());
            fail("addAll should throw UnsupportedOperationException when called on a SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // Expected path
        }
        assertTrue("Set should remain empty after failed addAll with empty collection", set1.isEmpty());

        // 2. Adding a collection that contains exactly one element should also throw UnsupportedOperationException
        List<String> oneElement = Collections.singletonList("alpha");
        try {
            set2.addAll(oneElement);
            fail("addAll should throw UnsupportedOperationException when adding a single element to a SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // Expected path
        }
        assertTrue("Set should remain empty after failed addAll with one element", set2.isEmpty());

        // 3. Adding a collection with more than one element must throw UnsupportedOperationException as well
        List<String> manyElements = new ArrayList<>();
        manyElements.add("first");
        manyElements.add("second");
        try {
            set3.addAll(manyElements);
            fail("addAll should throw UnsupportedOperationException when adding multiple elements to a SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // Expected path
        }
        assertTrue("Set should still be empty after a failed addAll with multiple elements", set3.isEmpty());
    }
}
