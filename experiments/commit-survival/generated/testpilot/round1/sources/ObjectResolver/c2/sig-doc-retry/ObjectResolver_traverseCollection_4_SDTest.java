package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ObjectResolver_traverseCollection_4_SDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ------------------------------------------------------------
        // Build a JsonObject that represents a simple ArrayList<Integer>
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("$type", "java.util.ArrayList");   // type to instantiate
        json.put("$id", 1);                         // object id used by the resolver
        // the "$values" entry is the collection of elements to be added
        List<Integer> values = Arrays.asList(10, 20, 30);
        json.put("$values", values);

        // ------------------------------------------------------------
        // Create an ObjectResolver instance.
        // ObjectResolver does not have a public no‑arg constructor,
        // so we locate the first declared constructor (it may be package‑private)
        // and invoke it with default values for its parameters.
        // ------------------------------------------------------------
        Constructor<?>[] ctors = ObjectResolver.class.getDeclaredConstructors();
        assertTrue("ObjectResolver should have at least one constructor", ctors.length > 0);
        Constructor<?> ctor = ctors[0];
        ctor.setAccessible(true);

        // Build an argument array filled with sensible defaults (null for reference types,
        // zero/false for primitives). This works for the current json‑io implementation
        // where the constructor parameters are reference types (e.g., JsonReader, Map).
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> p = paramTypes[i];
            if (!p.isPrimitive()) {
                args[i] = null;
            } else if (p == boolean.class) {
                args[i] = false;
            } else if (p == byte.class) {
                args[i] = (byte) 0;
            } else if (p == short.class) {
                args[i] = (short) 0;
            } else if (p == int.class) {
                args[i] = 0;
            } else if (p == long.class) {
                args[i] = 0L;
            } else if (p == float.class) {
                args[i] = 0f;
            } else if (p == double.class) {
                args[i] = 0d;
            } else if (p == char.class) {
                args[i] = '\0';
            } else {
                args[i] = null; // fallback
            }
        }

        ObjectResolver resolver = (ObjectResolver) ctor.newInstance(args);

        // ------------------------------------------------------------
        // Invoke the protected traverseCollection method via reflection
        // ------------------------------------------------------------
        Method traverse = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // ------------------------------------------------------------
        // Retrieve the internal objects map to obtain the created collection
        // ------------------------------------------------------------
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> objects = (Map<Integer, Object>) objectsField.get(resolver);

        Object result = objects.get(1);
        assertNotNull("Resolver should have stored the collection under id 1", result);
        assertTrue("Result should be a Collection", result instanceof Collection);

        @SuppressWarnings("unchecked")
        Collection<Integer> collection = (Collection<Integer>) result;
        // Verify that the collection is an ArrayList (the concrete type requested)
        assertEquals("Collection class should be ArrayList", ArrayList.class, collection.getClass());

        // Verify that all values were added in the correct order
        List<Integer> expected = Arrays.asList(10, 20, 30);
        assertEquals("Collection should contain the expected elements", expected, new ArrayList<>(collection));
    }
}
