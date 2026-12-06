package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;

/**
 * Test for {@link ObjectResolver#traverseFields(JsonObject)}.
 */
public class ObjectResolver_traverseFields_1_SDTest {

    /** Simple POJO used for the test */
    public static class Simple {
        public int intField;
        public String strField;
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
        // 3) Create an ObjectResolver instance via reflection.
        //    The public constructors of ObjectResolver are package‑private
        //    and expect many internal arguments.  For the purpose of this
        //    unit test we only need the instance to have its private
        //    'object' field pointing at our target POJO; the rest of the
        //    state can stay null because traverseFields lazily obtains
        //    the ClassInfo it needs.
        // ------------------------------------------------------------
        Constructor<ObjectResolver> ctor = ObjectResolver.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ObjectResolver resolver = ctor.newInstance();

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
