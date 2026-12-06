package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonSet#removeAll(java.util.Collection)}.
 */
public class SingletonSet_removeAll_12_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveAll() {
        // Arrange: create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("element");

        // Act: attempt to remove all elements using a collection.
        List<String> toRemove = Collections.singletonList("element");
        set.removeAll(toRemove);

        // The test will pass if an UnsupportedOperationException is thrown.
    }
}
