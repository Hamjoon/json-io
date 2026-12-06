package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addCustomOption_Test {

    @Test
    void addCustomOptionAddsAndRetrievesValue() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("myKey", "myValue");
        // builder should be returned for method chaining
        assertNotNull(builder);
        ReadOptions options = builder.build();
        assertEquals("myValue", options.getCustomOption("myKey"));
    }

    @Test
    void addCustomOptionReplacesExistingValue() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("dupKey", "first").addCustomOption("dupKey", "second");
        ReadOptions options = builder.build();
        assertEquals("second", options.getCustomOption("dupKey"));
    }

    @Test
    void addCustomOptionWithNullValueRemovesKey() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("toRemove", "present").addCustomOption("toRemove", // should remove
        null);
        ReadOptions options = builder.build();
        assertNull(options.getCustomOption("toRemove"));
    }

    @Test
    void addCustomOptionWithNullKeyThrowsException() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonIoException ex = assertThrows(JsonIoException.class, () -> builder.addCustomOption(null, "value"));
        assertTrue(ex.getMessage().contains("Custom option key must not be null"));
    }

    /* --------------------------------------------------------------------- *
     *  Group 1 – key null throws exception
     * --------------------------------------------------------------------- */
    @Test
    void addCustomOption_keyNull_throwsJsonIoException() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonIoException ex = assertThrows(JsonIoException.class, () -> builder.addCustomOption(null, "anyValue"));
        assertTrue(ex.getMessage().contains("Custom option key must not be null"), "Exception message should mention null key");
    }

    /* --------------------------------------------------------------------- *
     *  Group 2 – add new key/value
     * --------------------------------------------------------------------- */
    @Test
    void addCustomOption_addsNewEntry() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("myOption", "myValue");
        // builder should be returned for chaining
        assertNotNull(builder, "Builder must not be null (method chaining)");
        ReadOptions options = builder.build();
        assertEquals("myValue", options.getCustomOption("myOption"), "Custom option should be stored and retrievable");
    }

    /* --------------------------------------------------------------------- *
     *  Group 3 – replace existing key with new value
     * --------------------------------------------------------------------- */
    @Test
    void addCustomOption_replacesExistingEntry() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("myOption", "first").addCustomOption("myOption", "second");
        ReadOptions options = builder.build();
        assertEquals("second", options.getCustomOption("myOption"), "Second call should overwrite the previous value");
    }

    /* --------------------------------------------------------------------- *
     *  Group 4 – remove existing key with null value
     * --------------------------------------------------------------------- */
    @Test
    void addCustomOption_nullValueRemovesExistingKey() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("toRemove", "present").addCustomOption("toRemove", // removal
        null);
        ReadOptions options = builder.build();
        assertNull(options.getCustomOption("toRemove"), "Key should be removed when null value is supplied");
    }

    /* --------------------------------------------------------------------- *
     *  Group 5 – remove non‑existing key with null value (no effect)
     * --------------------------------------------------------------------- */
    @Test
    void addCustomOption_nullValueOnMissingKeyLeavesMapUnchanged() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Capture internal customOptions map before the call
        Map<String, Object> beforeMap = getCustomOptionsMap(builder);
        assertTrue(beforeMap.isEmpty(), "Map should start empty");
        // Attempt to remove a key that does not exist
        builder.addCustomOption("unknownOption", null);
        // Capture map after the call
        Map<String, Object> afterMap = getCustomOptionsMap(builder);
        assertTrue(afterMap.isEmpty(), "Map must remain empty after trying to remove a non‑existing key");
    }

    /* --------------------------------------------------------------------- *
     *  Group 6 – returns builder instance for chaining
     * --------------------------------------------------------------------- */
    @Test
    void addCustomOption_returnsSameBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.addCustomOption("chainOption", "chainValue");
        assertSame(builder, returned, "Method should return the same builder instance to allow chaining");
    }

    /* --------------------------------------------------------------------- *
     *  Helper – reflectively obtain the private customOptions map from the builder.
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> getCustomOptionsMap(ReadOptionsBuilder builder) throws Exception {
        // Access the private 'options' field of ReadOptionsBuilder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultReadOptions = optionsField.get(builder);
        // Access the private 'customOptions' field of DefaultReadOptions
        Field customMapField = defaultReadOptions.getClass().getDeclaredField("customOptions");
        customMapField.setAccessible(true);
        return (Map<String, Object>) customMapField.get(defaultReadOptions);
    }
}
