package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link SingletonSet#retainAll(java.util.Collection)}.
 */
public class SingletonSet_retainAll_11_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRetainAll() {
        // Arrange: create a singleton set containing a single element.
        SingletonSet<String> singleton = new SingletonSet<>("element");

        // Act: attempt to retain elements from another collection.
        // This operation is not supported and must throw UnsupportedOperationException.
        singleton.retainAll(Collections.emptyList());

        // No further assertions are required because the expected exception rule
        // will cause the test to fail if the exception is not thrown.
    }
}
