package com.cedarsoftware.io;

import com.cedarsoftware.io.FieldResolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link Resolver#valueToTarget(JsonObject)}.
 */
public class Resolver_valueToTarget_14_STest {

    /** Simple POJO used as the target of the resolver. */
    public static class Simple {
        // the field that the resolver will try to populate
        public int number;
    }

    @Test
    public void testValueToTarget() throws Exception {
        // arrange – create a target object and the field that will receive the value
        Simple target = new Simple();
        Field field = Simple.class.getDeclaredField("number");
        field.setAccessible(true);

        // create a JsonObject that mimics the JSON representation of the value
        JsonObject json = new JsonObject();
        json.put("value", 42);               // the key used by Resolver internally for primitive values

        // create a JsonReader with default options (no actual input needed for this test)
        JsonReader reader = new JsonReader(new ReadOptions());

        // use a concrete Resolver implementation (FieldResolver) to set the field value
        Resolver resolver = new FieldResolver(target, field, reader);

        // act – invoke the method under test
        boolean result = resolver.valueToTarget(json);

        // assert – the method should report success and the target field must be populated
        assertTrue("valueToTarget should return true when the value is applied", result);
        assertEquals("The target field should be set to the JSON value", 42, target.number);
    }
}
