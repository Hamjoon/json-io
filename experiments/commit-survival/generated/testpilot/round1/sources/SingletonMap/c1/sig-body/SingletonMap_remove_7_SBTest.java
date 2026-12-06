package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code remove(Object)} method of {@link SingletonMap}.
 * The method is expected to always throw {@link UnsupportedOperationException}
 * because a {@code SingletonMap} cannot have its sole entry removed.
 */
public class SingletonMap_remove_7_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemove() {
        // Arrange: create a SingletonMap with a single entry.
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);

        // Act: attempt to remove the entry – should throw UnsupportedOperationException.
        map.remove("key");

        // No further assertions are required because the expected exception rule
        // will cause the test to fail if the exception is not thrown.
    }
}
