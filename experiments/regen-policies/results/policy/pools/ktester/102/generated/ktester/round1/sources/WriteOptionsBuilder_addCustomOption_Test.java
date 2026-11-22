package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

class WriteOptionsBuilder_addCustomOption_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test to avoid cross‑test contamination
        builder = new WriteOptionsBuilder();
    }

    @Test
    void addCustomOption_nullKey_throwsException() {
        JsonIoException ex = assertThrows(JsonIoException.class, () -> builder.addCustomOption(null, "someValue"));
        assertEquals("Custom option key must not be null.", ex.getMessage());
    }

    @Test
    void addCustomOption_nullValue_removesExistingOption() {
        // Arrange – add a custom option first
        builder.addCustomOption("myKey", "initialValue");
        // Act – add the same key with a null value, which should remove it
        builder.addCustomOption("myKey", null);
        // Assert – the option is no longer present
        WriteOptions built = builder.build();
        assertNull(built.getCustomOption("myKey"));
        // internal map should be empty
        assertTrue(getCustomOptionsMap().isEmpty());
    }

    @Test
    void addCustomOption_nonNullValue_addsAndOverridesOption() {
        // First addition
        builder.addCustomOption("myKey", "firstValue");
        WriteOptions firstBuilt = builder.build();
        assertEquals("firstValue", firstBuilt.getCustomOption("myKey"));
        assertEquals(1, getCustomOptionsMap().size());
        // Override with a new value
        builder.addCustomOption("myKey", "secondValue");
        WriteOptions secondBuilt = builder.build();
        assertEquals("secondValue", secondBuilt.getCustomOption("myKey"));
        // map size stays 1 because the key was overwritten
        assertEquals(1, getCustomOptionsMap().size());
    }

    /**
     * Helper to obtain the internal customOptions map via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> getCustomOptionsMap() throws Exception {
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field mapField = defaultOptions.getClass().getDeclaredField("customOptions");
        mapField.setAccessible(true);
        return (Map<String, Object>) mapField.get(defaultOptions);
    }

    @Test
    void addCustomOption_emptyStringKey_isAccepted() throws Exception {
        builder.addCustomOption("", "emptyKeyValue");
        WriteOptions built = builder.build();
        assertEquals("emptyKeyValue", built.getCustomOption(""));
        assertEquals(1, getCustomOptionsMap().size());
    }

    @Test
    void addCustomOption_whitespaceKey_isAccepted() throws Exception {
        String wsKey = "   ";
        builder.addCustomOption(wsKey, "whitespaceValue");
        WriteOptions built = builder.build();
        assertEquals("whitespaceValue", built.getCustomOption(wsKey));
        assertEquals(1, getCustomOptionsMap().size());
    }

    @Test
    void addCustomOption_overwriteExistingKey_keepsMapSize() throws Exception {
        builder.addCustomOption("dupKey", "firstValue");
        assertEquals("firstValue", builder.build().getCustomOption("dupKey"));
        assertEquals(1, getCustomOptionsMap().size());
        // Overwrite with a different value
        builder.addCustomOption("dupKey", "secondValue");
        WriteOptions built = builder.build();
        assertEquals("secondValue", built.getCustomOption("dupKey"));
        assertEquals(1, getCustomOptionsMap().size());
    }

    @Test
    void addCustomOption_complexObjectValue_storesAsIs() throws Exception {
        List<Integer> list = Arrays.asList(1, 2, 3);
        builder.addCustomOption("listKey", list);
        WriteOptions built = builder.build();
        Object retrieved = built.getCustomOption("listKey");
        assertTrue(retrieved instanceof List, "Stored value should be a List");
        assertEquals(list, retrieved);
        assertEquals(1, getCustomOptionsMap().size());
    }

    @Test
    void addCustomOption_chainingReturnsSameBuilder() {
        WriteOptionsBuilder firstReturn = builder.addCustomOption("firstKey", "firstValue");
        WriteOptionsBuilder secondReturn = builder.addCustomOption("secondKey", "secondValue");
        // Both returned instances must be the same as the original builder
        assertSame(builder, firstReturn, "First call should return the same builder instance");
        assertSame(builder, secondReturn, "Second call should also return the same builder instance");
    }

    @Test
    void addCustomOption_multipleDistinctKeys_andOverwriteOne() throws Exception {
        // Add first distinct key
        builder.addCustomOption("keyOne", "valueOne");
        // Add second distinct key
        builder.addCustomOption("keyTwo", "valueTwo");
        WriteOptions built = builder.build();
        assertEquals("valueOne", built.getCustomOption("keyOne"));
        assertEquals("valueTwo", built.getCustomOption("keyTwo"));
        assertEquals(2, getCustomOptionsMap().size());
        // Overwrite one of the existing keys
        builder.addCustomOption("keyOne", "newValueOne");
        WriteOptions afterOverwrite = builder.build();
        assertEquals("newValueOne", afterOverwrite.getCustomOption("keyOne"));
        assertEquals("valueTwo", afterOverwrite.getCustomOption("keyTwo"));
        // Size must remain 2
        assertEquals(2, getCustomOptionsMap().size());
    }

    @Test
    void addCustomOption_caseSensitivityOfKeys() throws Exception {
        builder.addCustomOption("CaseKey", "upperCaseValue");
        builder.addCustomOption("casekey", "lowerCaseValue");
        WriteOptions built = builder.build();
        assertEquals("upperCaseValue", built.getCustomOption("CaseKey"));
        assertEquals("lowerCaseValue", built.getCustomOption("casekey"));
        // Two distinct entries because keys are case‑sensitive
        assertEquals(2, getCustomOptionsMap().size());
    }
}
