package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Resolver;
import com.cedarsoftware.util.io.ResolverImpl;
import com.cedarsoftware.util.io.JsonReader;
import com.cedarsoftware.util.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_push_9_STest {

    @Test
    public void testPush() {
        // Arrange: create a concrete Resolver and a JsonObject with a known $id
        Resolver resolver = new ResolverImpl();
        JsonObject json = new JsonObject();
        long expectedId = 42L;
        json.put(JsonReader.ID, expectedId);   // JsonReader.ID == "$id"

        // Act: push the JsonObject onto the resolver
        resolver.push(json);

        // Assert: the resolver must be able to retrieve the same JsonObject by its id
        Object retrieved = resolver.getObjectById(expectedId);
        assertNotNull("Resolver should return a non‑null object for the pushed id", retrieved);
        assertSame("Resolver should return the exact JsonObject that was pushed", json, retrieved);
    }
}
