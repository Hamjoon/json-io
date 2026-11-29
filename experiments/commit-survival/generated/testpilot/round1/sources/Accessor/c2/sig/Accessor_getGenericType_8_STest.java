package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class Accessor_getGenericType_8_STest {

    // Sample class with generic and non‑generic fields for testing
    private static class Sample {
        List<String> stringList;
        int primitiveInt;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // ----- Test generic field -----
        Field genericField = Sample.class.getDeclaredField("stringList");
        Accessor genericAccessor = new Accessor(genericField);
        Type genericType = genericAccessor.getGenericType();

        // The generic type should be a ParameterizedType representing List<String>
        assertTrue("Expected a ParameterizedType for generic field", genericType instanceof ParameterizedType);
        ParameterizedType pt = (ParameterizedType) genericType;
        assertEquals("Raw type should be List", List.class, pt.getRawType());
        assertEquals("Actual type argument should be String", String.class, pt.getActualTypeArguments()[0]);

        // ----- Test non‑generic (primitive) field -----
        Field primitiveField = Sample.class.getDeclaredField("primitiveInt");
        Accessor primitiveAccessor = new Accessor(primitiveField);
        Type primitiveType = primitiveAccessor.getGenericType();

        // For a primitive field the generic type is the primitive class itself (int.class)
        assertEquals("Generic type for primitive field should be int.class", int.class, primitiveType);
    }
}
