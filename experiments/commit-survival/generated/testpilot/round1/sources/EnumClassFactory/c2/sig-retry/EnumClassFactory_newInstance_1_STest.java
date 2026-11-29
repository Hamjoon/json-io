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
        EnumClassFactory factory = new EnumClassFactory();

        // ----- successful creation -----
        JsonObject goodObj = new JsonObject();
        // json‑io expects the fully‑qualified enum constant name (class + "." + constant)
        goodObj.put("$enum", SampleEnum.class.getName() + ".ALPHA");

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
        // use a non‑existent constant but keep the class part correct
        badObj.put("$enum", SampleEnum.class.getName() + ".GAMMA");
        try {
            factory.newInstance(SampleEnum.class, badObj, (Resolver) null);
            fail("Expected JsonIoException due to invalid enum constant");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("GAMMA"));
        }
    }
}
