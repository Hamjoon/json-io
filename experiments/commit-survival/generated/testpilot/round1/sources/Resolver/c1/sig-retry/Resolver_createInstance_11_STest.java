package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createInstance_11_STest {

    // Simple POJO used for the test
    public static class TestBean {
        public int x;
        public String y;

        public TestBean() {
            // default constructor
        }
    }

    /**
     * Minimal concrete Resolver implementation required for the test.
     * The real library provides a default implementation, but for the
     * purpose of this unit test we supply the two abstract methods.
     */
    private static class TestResolver extends Resolver {
        @Override
        public Class<?> resolveClass(String className) {
            try {
                return Class.forName(className);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public Object resolveObject(Object obj) {
            // No special handling – just return the object as‑is.
            return obj;
        }
    }

    @Test
    public void testCreateInstance() {
        // Arrange: build a JsonObject that mimics the JSON‑IO representation of a TestBean
        JsonObject json = new JsonObject();
        json.put("$type", TestBean.class.getName()); // fully‑qualified class name
        json.put("$id", 1);                         // optional id, not required for creation

        Resolver resolver = new TestResolver();

        // Act: ask the resolver to create an instance from the JsonObject
        Object result = resolver.createInstance(json);

        // Assert: the resolver must have instantiated the correct class
        assertNotNull("Resolver returned null", result);
        assertTrue("Result is not an instance of TestBean", result instanceof TestBean);

        // Verify that the newly created bean has default field values (no population yet)
        TestBean bean = (TestBean) result;
        assertEquals("Default int field should be 0", 0, bean.x);
        assertNull("Default String field should be null", bean.y);
    }
}
