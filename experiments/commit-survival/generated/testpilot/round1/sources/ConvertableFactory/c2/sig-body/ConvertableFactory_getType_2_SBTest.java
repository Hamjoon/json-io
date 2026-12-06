package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConvertableFactory_getType_2_SBTest {

    // a simple dummy class to use as a generic type argument
    private static class Dummy {}

    @Test
    public void testGetType() {
        // Create a ConvertableFactory for java.lang.String
        ConvertableFactory<String> stringFactory = new ConvertableFactory<String>(String.class) {
            @Override
            public String create(JsonReader reader, JsonObject jsonObject, Resolver resolver) {
                // Not needed for this test
                return null;
            }
        };

        // Verify that getType returns the exact class supplied to the constructor
        assertEquals("Factory should return the String class", String.class, stringFactory.getType());

        // Create a ConvertableFactory for a custom Dummy class
        ConvertableFactory<Dummy> dummyFactory = new ConvertableFactory<Dummy>(Dummy.class) {
            @Override
            public Dummy create(JsonReader reader, JsonObject jsonObject, Resolver resolver) {
                // Not needed for this test
                return null;
            }
        };

        // Verify that getType returns the Dummy class
        assertEquals("Factory should return the Dummy class", Dummy.class, dummyFactory.getType());
    }
}
