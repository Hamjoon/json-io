package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#traverseJsonObject(JsonObject)}.
 */
public class Resolver_traverseJsonObject_5_SDTest {

    /** Simple POJO used for the test – fields are public so json‑io can set them directly. */
    public static class SimpleBean {
        public int id;
        public String name;
    }

    @Test
    public void testTraverseJsonObject() {
        // ----- arrange -------------------------------------------------------
        // Build a JsonObject that mimics the internal representation json‑io uses.
        JsonObject json = new JsonObject();
        json.put("@type", SimpleBean.class.getName()); // type hint for Resolver
        json.put("id", 123);
        json.put("name", "Alice");

        // Create a mock Resolver that calls real methods for concrete logic.
        // Stub the abstract resolveClass(...) method so the resolver can instantiate SimpleBean.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        Mockito.when(resolver.resolveClass(SimpleBean.class.getName()))
               .thenReturn(SimpleBean.class);

        // ----- act -----------------------------------------------------------
        Object result = resolver.traverseJsonObject(json);

        // ----- assert --------------------------------------------------------
        assertTrue("Result should be an instance of SimpleBean", result instanceof SimpleBean);
        SimpleBean bean = (SimpleBean) result;
        assertEquals("Field 'id' should be populated", 123, bean.id);
        assertEquals("Field 'name' should be populated", "Alice", bean.name);
    }
}
