package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – the class and the non‑standard getter we will register
        Class<?> targetClass = Instant.class;
        String fieldName = "second";
        String methodName = "getEpochSecond";

        // Act – register the permanent non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(targetClass, fieldName, methodName);

        // Use reflection to obtain the private static map that stores the registrations
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Accessor>> permanentMap =
                (Map<Class<?>, Map<String, Accessor>>) mapField.get(null);

        // Assert – the map contains an entry for the target class
        assertNotNull("Permanent map should not be null", permanentMap);
        Map<String, Accessor> classMap = permanentMap.get(targetClass);
        assertNotNull("Class map should be present for " + targetClass, classMap);

        // Assert – the class map contains the expected field name
        Accessor accessor = classMap.get(fieldName);
        assertNotNull("Accessor should be registered for field '" + fieldName + "'", accessor);

        // Verify that the accessor actually invokes the intended method.
        // The Accessor API may not expose a public `get(Object)` method in the
        // compiled version we are testing against, so we invoke it via reflection.
        Method getMethod = accessor.getClass().getMethod("get", Object.class);
        Instant now = Instant.now();
        Object value = getMethod.invoke(accessor, now);

        assertEquals("Accessor should return the same value as Instant.getEpochSecond()",
                now.getEpochSecond(), value);

        // Clean‑up – remove the registration so it does not affect other tests
        classMap.remove(fieldName);
        if (classMap.isEmpty()) {
            permanentMap.remove(targetClass);
        }
    }
}
