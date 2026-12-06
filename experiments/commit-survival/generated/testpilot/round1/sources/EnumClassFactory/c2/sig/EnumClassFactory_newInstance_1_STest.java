package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EnumClassFactory_newInstance_1_STest {

    private enum SampleEnum { ALPHA, BETA }

    @Test
    public void testNewInstance() {
        // ----- successful creation -----
        JsonObject goodObj = new JsonObject();
        goodObj.put("$enum", "ALPHA");               // name of enum constant
        EnumClassFactory factory = new EnumClassFactory();

        Object result = factory.newInstance(SampleEnum.class, goodObj, (Resolver) null);
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of SampleEnum", result instanceof SampleEnum);
        assertEquals("Enum constant should match", SampleEnum.ALPHA, result);

        // ----- failure when enum name is missing -----
        JsonObject missingName = new JsonObject();   // no $enum entry
        try {
            factory.newInstance(SampleEnum.class, missingName, (Resolver) null);
            fail("Expected JsonIoException due to missing $enum field");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("$enum"));
        }

        // ----- failure when enum name is invalid -----
        JsonObject badObj = new JsonObject();
        badObj.put("$enum", "GAMMA");                // not a valid constant
        try {
            factory.newInstance(SampleEnum.class, badObj, (Resolver) null);
            fail("Expected JsonIoException due to invalid enum constant");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("GAMMA"));
        }
    }
}
