package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Type;

/**
 * Tests the protected {@code readWithFactoryIfExists(Object, Type)} method of {@link ObjectResolver}.
 * The test verifies that when a target class does not declare any factory method,
 * the resolver returns {@code null}.
 */
public class ObjectResolver_readWithFactoryIfExists_6_SDTest {

    /** Simple POJO without any factory method. */
    static class NoFactory {
        public int x;
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // Arrange: create an ObjectResolver with the required constructor arguments
        // and a JSON‑like map that would represent the object to read.
        ObjectResolver resolver = new ObjectResolver(
                new ReadOptions(),
                new ReferenceTracker(),
                new Converter()
        );
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("x", 42);

        // Act: invoke the protected method (accessible because the test is in the same package).
        Type targetType = NoFactory.class;
        Object result = resolver.readWithFactoryIfExists(jsonMap, targetType);

        // Assert: no factory exists for NoFactory, so the result must be null.
        assertNull("Expected null when no factory method is defined for the target type", result);
    }
}
