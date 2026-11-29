package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_setJavaType_12_SBTest {

    @Test
    public void testSetJavaType() throws Exception {
        // Create a fresh JsonValue instance using an anonymous subclass
        JsonValue jv = new JsonValue() {};

        // -----------------------------------------------------------------
        // Scenario 1: hintType is initially null – it should be set to the
        // same value as javaType after the call.
        // -----------------------------------------------------------------
        jv.setJavaType(String.class);

        // Access the private fields via reflection
        Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        Field hintTypeField = JsonValue.class.getDeclaredField("hintType");
        hintTypeField.setAccessible(true);

        // Verify both fields now hold String.class
        assertEquals("javaType should be set to String.class", String.class, javaTypeField.get(jv));
        assertEquals("hintType should be set to String.class when it was null", String.class, hintTypeField.get(jv));

        // -----------------------------------------------------------------
        // Scenario 2: hintType already has a value – it must stay unchanged.
        // -----------------------------------------------------------------
        // Manually set hintType to Integer.class
        hintTypeField.set(jv, Integer.class);

        // Call setJavaType with a different class
        jv.setJavaType(Double.class);

        // Verify javaType is now Double.class
        assertEquals("javaType should be updated to Double.class", Double.class, javaTypeField.get(jv));
        // Verify hintType is still Integer.class (unchanged)
        assertEquals("hintType should remain Integer.class when it was already set", Integer.class, hintTypeField.get(jv));
    }
}
