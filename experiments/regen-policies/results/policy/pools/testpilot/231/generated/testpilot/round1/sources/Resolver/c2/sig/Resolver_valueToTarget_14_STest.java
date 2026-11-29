package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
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

        // create the Resolver that will write the value into the target field
        Resolver resolver = new Resolver(target, field, new JsonReader());

        // act – invoke the method under test
        boolean result = resolver.valueToTarget(json);

        // assert – the method should report success and the target field must be populated
        assertTrue("valueToTarget should return true when the value is applied", result);
        assertEquals("The target field should be set to the JSON value", 42, target.number);
    }
}
