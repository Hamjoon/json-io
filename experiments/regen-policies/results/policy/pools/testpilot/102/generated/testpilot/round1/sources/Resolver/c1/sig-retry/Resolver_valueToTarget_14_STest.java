package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_valueToTarget_14_STest {

    @Test
    public void testValueToTarget() {
        // Arrange: create a JsonObject that contains a "$val" entry.
        JsonObject json = new JsonObject();
        json.put("$val", 42);

        // Act: invoke the method under test using an anonymous concrete Resolver.
        Resolver resolver = new Resolver() {
            @Override
            public Object resolve(Object o, String path, Object root,
                                  Class<?> targetClass, java.lang.reflect.Type targetType) {
                // Not needed for this test.
                return null;
            }

            @Override
            public Object resolve(Object o, String path, Object root,
                                  Class<?> targetClass, java.lang.reflect.Type targetType,
                                  boolean isMapKey) {
                // Not needed for this test.
                return null;
            }
        };
        Object result = resolver.valueToTarget(json);

        // Assert: the returned object should be the value stored under "$val".
        assertEquals("Resolver should return the value stored in $val", 42, result);
    }
}
