package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonValue_getType_11_SBTest {

    @Test
    public void testGetType() {
        // JsonValue should return the exact Type that was supplied at construction.
        Type stringType = String.class;
        JsonValue stringValue = new JsonValue("hello", stringType);
        assertSame("The type returned should be the same instance supplied to the constructor",
                stringType, stringValue.getType());

        // Verify that a different type is correctly reported.
        Type integerType = Integer.class;
        JsonValue intValue = new JsonValue(42, integerType);
        assertSame("The type returned should match the Integer class type",
                integerType, intValue.getType());

        // When the type supplied is null, getType() should return null.
        JsonValue nullTypeValue = new JsonValue("null", null);
        assertNull("When constructed with a null type, getType() must return null",
                nullTypeValue.getType());
    }
}
