package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Resolver_createInstance_12_STest {

    // Simple POJO used for the test
    public static class TestBean {
        public int value = 42;   // just a field to prove the class is instantiated
        public TestBean() { }
    }

    @Test
    public void testCreateInstance() {
        // Build a JsonObject that mimics the structure json‑io would pass to Resolver
        JsonReader.JsonObject json = new JsonReader.JsonObject();
        json.put("$type", TestBean.class.getName());   // tell Resolver which class to instantiate

        // Resolve and create the instance
        Resolver resolver = new Resolver();
        Object result = resolver.createInstance(json);

        // Verify that an instance of the expected type was created
        assertNotNull("Resolver should not return null", result);
        assertThat("Created instance should be of type TestBean", result, instanceOf(TestBean.class));

        // Cast to the concrete type and perform a simple sanity check on a field
        TestBean bean = (TestBean) result;
        assertEquals("Field 'value' should retain its default value", 42, bean.value);
    }
}
