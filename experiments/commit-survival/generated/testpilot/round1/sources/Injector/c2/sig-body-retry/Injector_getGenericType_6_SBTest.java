package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.*;

public class Injector_getGenericType_6_SBTest {

    // Helper class containing fields with known generic signatures
    private static class Sample {
        // generic field to be inspected
        private Map<String, Integer> genericMap;
        // non‑generic field
        private int primitive;
    }

    @Test
    public void testGetGenericType() throws Exception {
        // ----- test generic field -----
        Field mapField = Sample.class.getDeclaredField("genericMap");
        // Injector now requires a MethodHandle and two String arguments.
        // For the purpose of this test we can safely pass null/empty values,
        // because getGenericType() only depends on the Field itself.
        Injector mapInjector = new Injector(mapField, (MethodHandle) null, "", "");

        Type mapGenericType = mapInjector.getGenericType();
        assertNotNull("Generic type should not be null", mapGenericType);
        assertTrue("Expected a ParameterizedType for a generic field",
                mapGenericType instanceof ParameterizedType);

        ParameterizedType pType = (ParameterizedType) mapGenericType;
        // raw type must be java.util.Map
        assertEquals("Raw type mismatch", Map.class, pType.getRawType());

        // verify actual type arguments
        Type[] args = pType.getActualTypeArguments();
        assertEquals("Map should have exactly two type arguments", 2, args.length);
        assertEquals("First type argument should be String", String.class, args[0]);
        assertEquals("Second type argument should be Integer", Integer.class, args[1]);

        // ----- test non‑generic field -----
        Field primField = Sample.class.getDeclaredField("primitive");
        Injector primInjector = new Injector(primField, (MethodHandle) null, "", "");

        Type primGenericType = primInjector.getGenericType();
        assertNotNull("Generic type for primitive field should not be null", primGenericType);
        // For a non‑generic field the generic type is the raw class itself
        assertEquals("Primitive field generic type should be int.class", int.class, primGenericType);
    }
}
