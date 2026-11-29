package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests the {@code addAll} method of {@link SingletonSet}.
 * The method is expected to always throw {@link UnsupportedOperationException}
 * because a singleton set cannot be modified.
 */
public class SingletonSet_addAll_10_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Arrange: create a singleton set with a single element.
        SingletonSet<String> singleton = new SingletonSet<>("only");

        // Act: attempt to add a collection of elements.
        List<String> toAdd = Collections.singletonList("extra");
        singleton.addAll(toAdd);

        // The test will automatically pass if the expected exception is thrown.
        // No further assertions are required.
    }
}
