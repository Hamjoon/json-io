package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReferenceTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Resolver_getReferences_2_SBTest {

    @Test
    public void testGetReferences() throws Exception {
        // Arrange – create a JsonReader that will initialise its internal Resolver
        String json = "{}";
        JsonReader reader = new JsonReader(json);
        // Trigger parsing so the Resolver is created
        reader.read();

        // Act – obtain the Resolver instance via reflection (JsonReader does not expose it publicly)
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        Resolver resolver = (Resolver) resolverField.get(reader);
        assertNotNull("Resolver should have been created by JsonReader", resolver);

        // Assert – getReferences() returns a non‑null ReferenceTracker and the same instance on repeated calls
        ReferenceTracker first = resolver.getReferences();
        assertNotNull("Resolver.getReferences() must not return null", first);

        ReferenceTracker second = resolver.getReferences();
        assertSame("Resolver.getReferences() should return the same ReferenceTracker instance each time",
                first, second);
    }
}
