package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_resolveObjects_4_SDTest {

    /** Simple POJO used for the test */
    public static class MyBean {
        public int x;
        public String y;

        // default constructor required by JsonReader
        public MyBean() {}
    }

    @Test
    public void testResolveObjects() throws Exception {
        // Build a JsonObject that mimics the JSON produced by Json-io for MyBean
        JsonObject root = new JsonObject();
        root.put("@type", MyBean.class.getName()); // type hint
        root.put("x", 42);
        root.put("y", "answer");

        // JsonReader needs a Resolver – we provide a no‑op implementation because the
        // resolveObjects method does not use the Resolver for this test.
        Resolver dummyResolver = new Resolver() {
            @Override
            public Object resolve(Object o) {
                return null;
            }
        };
        JsonReader reader = new JsonReader(dummyResolver);

        // Resolve the protected method via reflection
        Method resolveMethod = JsonReader.class.getDeclaredMethod(
                "resolveObjects", JsonObject.class, Type.class);
        resolveMethod.setAccessible(true);

        // Invoke with root object and a null rootType (type should be inferred from @type)
        Object result = resolveMethod.invoke(reader, root, null);

        // Verify the result
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of MyBean", result instanceof MyBean);
        MyBean bean = (MyBean) result;
        assertEquals("Field x should be deserialized correctly", 42, bean.x);
        assertEquals("Field y should be deserialized correctly", "answer", bean.y);
    }
}
