package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;

/**
 * Tests for {@link Injector#inject(Object, Object)}.
 */
public class Injector_inject_3_SBTest {

    @Test
    public void testInject() throws Exception {
        // ----- Setup a simple target class with a public field -----
        class Target {
            public String name;
        }

        // Obtain the reflective Field object for the public field "name"
        Field field = Target.class.getField("name");

        // Create an Injector that will set the field value.
        // The Injector constructor requires: Field, MethodHandle, String, String.
        // For this simple test we do not need a MethodHandle or the extra String arguments,
        // so we pass null and empty strings respectively.
        Injector injector = new Injector(field, null, "", "");

        // ----- Normal injection path -----
        Target target = new Target();
        injector.inject(target, "hello world");
        assertEquals("hello world", target.name);

        // ----- Null‑object path: should throw JsonIoException with a clear message -----
        try {
            injector.inject(null, "any");
            fail("Expected JsonIoException when injecting into a null object");
        } catch (JsonIoException e) {
            // The message must contain the field name and the phrase "Attempting to set field"
            assertThat(e.getMessage(), Matchers.allOf(
                    Matchers.containsString("Attempting to set field"),
                    Matchers.containsString(field.getName())
            ));
        }
    }
}
