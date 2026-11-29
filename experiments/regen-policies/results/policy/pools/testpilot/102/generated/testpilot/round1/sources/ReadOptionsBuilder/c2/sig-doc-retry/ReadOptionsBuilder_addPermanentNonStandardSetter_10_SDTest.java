package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SDTest {

    // Simple dummy class used for the test
    private static class Dummy {
        private String field;
    }

    @Test
    public void testAddPermanentNonStandardSetter() {
        // Arrange: create a builder and add a non‑standard setter mapping
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentNonStandardSetter(Dummy.class, "field", "setFieldCustom");

        // Act: build the ReadOptions instance and obtain the internal map that stores the mappings
        ReadOptions options = builder.build();

        // The ReadOptions class exposes the map via a getter (added in newer versions of json‑io)
        Map<Class<?>, Map<String, String>> permanentMap = options.getPermanentNonStandardSetters();

        // Assert: the map contains an entry for Dummy.class with the expected field‑to‑setter mapping
        assertNotNull("The permanentNonStandardSetters map should not be null", permanentMap);
        Map<String, String> dummyMap = permanentMap.get(Dummy.class);
        assertNotNull("There should be a mapping entry for Dummy.class", dummyMap);
        assertEquals("The setter alias for field 'field' is incorrect",
                "setFieldCustom", dummyMap.get("field"));
    }
}
