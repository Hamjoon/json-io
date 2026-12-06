package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link SingletonMap}.
 * The method is expected to always throw {@link UnsupportedOperationException}
 * because a {@code SingletonMap} cannot be modified after creation.
 */
public class SingletonMap_putAll_8_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testPutAll() {
        // Arrange: create a SingletonMap with a single entry.
        SingletonMap<String, Integer> singleton = new SingletonMap<>("one", 1);

        // Act: attempt to add a collection of entries via putAll.
        Map<String, Integer> other = new HashMap<>();
        other.put("two", 2);
        other.put("three", 3);

        // This call must throw UnsupportedOperationException.
        singleton.putAll(other);

        // No further assertions are needed; the expected exception rule handles verification.
    }
}
