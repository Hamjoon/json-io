package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;

public class Injector_create_2_STest {

    // Simple POJO used for the test
    public static class Dummy {
        private String name;

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the private field 'name' from Dummy
        Field nameField = Dummy.class.getDeclaredField("name");

        // -----------------------------------------------------------------
        // 1) Create an Injector that uses the public setter method "setName"
        // -----------------------------------------------------------------
        Injector setterInjector = Injector.create(nameField, "setName", "name");
        assertNotNull("Injector created with setter should not be null", setterInjector);

        Dummy withSetter = new Dummy();
        // Use the injector to set the value via the setter
        setterInjector.inject(withSetter, "valueViaSetter");
        assertEquals("valueViaSetter", withSetter.getName());

        // -----------------------------------------------------------------
        // 2) Create an Injector that writes directly to the field (no setter)
        // -----------------------------------------------------------------
        // Use an empty string for the setter name to avoid a NPE in Injector.create
        Injector fieldInjector = Injector.create(nameField, "", "name");
        assertNotNull("Injector created for direct field access should not be null", fieldInjector);

        Dummy directAccess = new Dummy();
        // Use the injector to set the value directly on the field
        fieldInjector.inject(directAccess, "valueDirect");
        assertEquals("valueDirect", directAccess.getName());

        // -----------------------------------------------------------------
        // 3) Verify that an attempt to create an Injector for a final field
        //    without a setter throws JsonIoException
        // -----------------------------------------------------------------
        class FinalFieldClass {
            public final String finalValue = "unchangeable";
        }
        Field finalField = FinalFieldClass.class.getDeclaredField("finalValue");
        try {
            // Again use an empty string for the setter name
            Injector.create(finalField, "", "finalValue");
            fail("Expected JsonIoException when creating injector for a final field without a setter");
        } catch (JsonIoException e) {
            // Expected exception – test passes
            assertThat(e.getMessage(), containsString("final"));
        }
    }
}
