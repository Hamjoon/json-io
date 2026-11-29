package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableMapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create a JsonObject with a couple of entries
        JsonObject jObj = new JsonObject();
        jObj.put("first", "alpha");
        jObj.put("second", 42);

        // Mock a Resolver that simply returns the supplied value unchanged
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.resolve(Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the factory
        SealableMapFactory factory = new SealableMapFactory();
        Object result = factory.newInstance(HashMap.class, jObj, resolver);

        // Assert – the result must be a Map containing the expected entries
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a Map", result instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // The map should contain exactly the same keys
        assertThat(map.keySet(), containsInAnyOrder("first", "second"));

        // Values should be the ones returned by the resolver (unchanged in this test)
        assertEquals("alpha", map.get("first"));
        assertEquals(42, map.get("second"));

        // The map should be a different instance than the JsonObject
        assertNotSame("Returned map should not be the same instance as the JsonObject",
                      jObj, map);
    }
}
