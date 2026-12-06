package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * Tests for {@link Resolver#createInstance(JsonObject)}.
 */
public class Resolver_createInstance_11_SDTest {

    @Test
    public void testCreateInstance() throws Exception {
        // Resolver is abstract; obtain a concrete instance via the static factory method.
        Resolver resolver = Resolver.getResolver();

        // 1. When the JsonObject contains an explicit '@type' entry,
        //    the created instance must be of that type.
        JsonObject withType = new JsonObject();
        withType.put("@type", "java.util.ArrayList");
        Object arrayListInstance = resolver.createInstance(withType);
        assertNotNull("Instance should not be null when '@type' is supplied", arrayListInstance);
        assertTrue("Instance should be an ArrayList", arrayListInstance instanceof ArrayList);

        // 2. When the JsonObject does NOT contain an '@type' entry,
        //    the resolver falls back to a generic map implementation.
        JsonObject withoutType = new JsonObject(); // empty map, no '@type'
        Object genericInstance = resolver.createInstance(withoutType);
        assertNotNull("Instance should not be null when '@type' is missing", genericInstance);
        // The default concrete type used by Resolver is LinkedHashMap.
        assertThat("Instance should be a LinkedHashMap when no '@type' is present",
                genericInstance, Matchers.instanceOf(LinkedHashMap.class));
    }
}
