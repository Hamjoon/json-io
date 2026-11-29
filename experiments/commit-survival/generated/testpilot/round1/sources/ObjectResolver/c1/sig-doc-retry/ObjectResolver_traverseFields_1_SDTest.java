package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import sun.misc.Unsafe;

/**
 * Test for {@link ObjectResolver#traverseFields(JsonObject)}.
 */
public class ObjectResolver_traverseFields_1_SDTest {

    /** Simple POJO used for the test */
    public static class Simple {
        public int intField;
        public String strField;
    }

    /**
     * Obtain the {@link Unsafe} instance via reflection.
     */
    private static Unsafe getUnsafe() throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (Unsafe) f.get(null);
    }

    @Test
    public void testTraverseFields() throws Exception {
        // ------------------------------------------------------------
        // 1) Prepare a target object (the instance whose fields will be set)
        // ------------------------------------------------------------
        Simple target = new Simple();               // default values: 0 and null

        // ------------------------------------------------------------
        // 2) Build a JsonObject that mimics the JSON representation
        //    of the object.  JsonObject is essentially a Map<String,Object>.
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("intField", 42);
        json.put("strField", "hello world");

        // ------------------------------------------------------------
        // 3) Create an ObjectResolver instance without invoking its constructor.
        //    ObjectResolver does not have a public no‑arg constructor, so we
        //    allocate the instance directly via Unsafe.
        // ------------------------------------------------------------
        Unsafe unsafe = getUnsafe();
        ObjectResolver resolver = (ObjectResolver) unsafe.allocateInstance(ObjectResolver.class);

        // inject the target object into the resolver (the field is named "object")
        Field objectField = ObjectResolver.class.getDeclaredField("object");
        objectField.setAccessible(true);
        objectField.set(resolver, target);

        // ------------------------------------------------------------
        // 4) Invoke the method under test
        // ------------------------------------------------------------
        resolver.traverseFields(json);

        // ------------------------------------------------------------
        // 5) Verify that the fields of the target object have been
        //    correctly populated from the JsonObject.
        // ------------------------------------------------------------
        assertEquals("intField should be set from JSON", 42, target.intField);
        assertEquals("strField should be set from JSON", "hello world", target.strField);
    }
}
