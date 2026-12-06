package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_STest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – a dummy class to register a non‑standard getter for
        class Dummy {}

        // Act – add a permanent non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "myField", "myMethod");

        // Use reflection to obtain the internal map that stores the registrations
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> internalMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        try {
            // Assert – the outer map contains an entry for Dummy.class
            assertThat(internalMap, hasKey(Dummy.class));

            // Assert – the inner map contains the field‑to‑method mapping we added
            Map<String, String> fieldMap = internalMap.get(Dummy.class);
            assertThat(fieldMap, notNullValue());
            assertThat(fieldMap, hasEntry("myField", "myMethod"));
        } finally {
            // Clean‑up – remove the test entry so it does not affect other tests
            internalMap.remove(Dummy.class);
        }
    }
}
