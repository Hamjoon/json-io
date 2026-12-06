package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_valueToTarget_14_STest {

    @Test
    public void testValueToTarget() {
        // Arrange: create a JsonObject that contains a "$val" entry.
        JsonObject json = new JsonObject();
        json.put("$val", 42);

        // Act: invoke the method under test.
        Resolver resolver = new Resolver();
        Object result = resolver.valueToTarget(json);

        // Assert: the returned object should be the value stored under "$val".
        assertEquals("Resolver should return the value stored in $val", 42, result);
    }
}
