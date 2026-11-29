package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBDUTest {

    /** Simple POJO used for the conversion test. */
    public static class Employee {
        public String name;
        // default constructor required by JsonIo
        public Employee() {}
    }

    @Test
    public void testToJava() {
        // ----- 1. Normal conversion from a JsonObject (JsonObject) to a Java object -----
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("@type", Employee.class.getName()); // JsonIo uses @type for type hinting
        jsonObj.put("name", "John Doe");

        ReadOptions options = new ReadOptionsBuilder().build();

        // Perform the two‑phase conversion
        Employee result = JsonIo.toJava(jsonObj, options).asClass(Employee.class);

        // Verify the conversion succeeded
        assertNotNull("Resulting Employee should not be null", result);
        assertEquals("Employee name should be populated from JSON", "John Doe", result.name);

        // ----- 2. Verify that a null JsonObject triggers the documented exception -----
        try {
            // Cast null to JsonObject to disambiguate the overloaded method
            JsonIo.toJava((JsonObject) null, options);
            fail("Calling toJava with a null JsonObject should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected path – nothing to do
        }
    }
}
