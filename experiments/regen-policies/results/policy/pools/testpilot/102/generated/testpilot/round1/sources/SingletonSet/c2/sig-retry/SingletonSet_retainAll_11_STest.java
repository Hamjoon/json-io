package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAllUnsupportedOperation() {
        // Case 1: retainAll should throw UnsupportedOperationException even when the element is present
        SingletonSet<String> set1 = new SingletonSet<>("x");
        try {
            set1.retainAll(Collections.singleton("x"));
            fail("retainAll should throw UnsupportedOperationException for immutable SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }

        // Case 2: retainAll should throw UnsupportedOperationException when the collection does NOT contain the element
        SingletonSet<String> set2 = new SingletonSet<>("y");
        try {
            set2.retainAll(Collections.emptySet());
            fail("retainAll should throw UnsupportedOperationException for immutable SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }

        // Case 3: passing a null collection should also result in UnsupportedOperationException
        SingletonSet<String> set3 = new SingletonSet<>("z");
        try {
            set3.retainAll(null);
            fail("retainAll should throw UnsupportedOperationException when the collection argument is null");
        } catch (UnsupportedOperationException expected) {
            // Expected exception
        }
    }
}
