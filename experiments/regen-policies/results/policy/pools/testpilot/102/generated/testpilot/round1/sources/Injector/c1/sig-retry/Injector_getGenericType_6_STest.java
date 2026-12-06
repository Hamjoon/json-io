package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Tests for {@link Injector#getGenericType()}.
 */
public class Injector_getGenericType_6_STest {

    // Simple class with generic and non‑generic fields to exercise the Injector.
    private static class TestClass {
        List<String> stringList;
        int primitiveInt;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // ----- Generic field -------------------------------------------------
        Field listField = TestClass.class.getDeclaredField("stringList");
        // Use the constructor that accepts (Field, Object, String, String).
        // The additional arguments are not needed for getGenericType(), so we pass nulls.
        Injector listInjector = new Injector(listField, null, null, null);
        Type listGenericType = listInjector.getGenericType();

        // The generic type should be a ParameterizedType representing List<String>
        assertTrue("Expected a ParameterizedType for List<String>", listGenericType instanceof ParameterizedType);
        ParameterizedType listParamType = (ParameterizedType) listGenericType;
        assertEquals("Raw type should be java.util.List", List.class, listParamType.getRawType());
        assertEquals("Actual type argument should be java.lang.String", String.class, listParamType.getActualTypeArguments()[0]);

        // ----- Non‑generic field ---------------------------------------------
        Field intField = TestClass.class.getDeclaredField("primitiveInt");
        Injector intInjector = new Injector(intField, null, null, null);
        Type intGenericType = intInjector.getGenericType();

        // For a non‑generic primitive field the generic type is the raw class itself.
        assertEquals("Generic type for primitive int should be int.class", int.class, intGenericType);
    }
}
