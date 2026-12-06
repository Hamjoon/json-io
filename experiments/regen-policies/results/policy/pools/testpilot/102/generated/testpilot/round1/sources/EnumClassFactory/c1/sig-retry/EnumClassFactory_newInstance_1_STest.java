package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factories.EnumClassFactory;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_newInstance_1_STest {

    // Simple enum used for the test
    private enum SampleEnum {
        FOO, BAR
    }

    @Test
    public void testNewInstance() {
        // -------------------------------------------------
        // 1) Successful creation of an enum constant
        // -------------------------------------------------
        JsonObject goodObj = new JsonObject();
        // The EnumClassFactory expects the enum name under the key "name"
        goodObj.put("name", SampleEnum.FOO.name());

        EnumClassFactory factory = new EnumClassFactory();
        Object created = factory.newInstance(SampleEnum.class, goodObj, (Resolver) null);

        // The factory must return the exact enum constant
        assertSame("Factory should return the enum constant matching the name", SampleEnum.FOO, created);

        // -------------------------------------------------
        // 2) Failure when the required 'name' property is missing
        // -------------------------------------------------
        JsonObject badObj = new JsonObject(); // no "name" entry

        try {
            factory.newInstance(SampleEnum.class, badObj, (Resolver) null);
            fail("Expected JsonIoException because the enum name is missing");
        } catch (JsonIoException e) {
            // Expected path – the exception message should mention the missing name
            assertTrue(e.getMessage().toLowerCase().contains("name"));
        }
    }
}
