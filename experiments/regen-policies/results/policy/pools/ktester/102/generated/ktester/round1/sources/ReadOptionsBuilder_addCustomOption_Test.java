package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ReadOptionsBuilder_addCustomOption_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and makes the intent explicit.
        builder = null;
    }

    private static Stream<Arguments> replaceOptionProvider() {
        return Stream.of(Arguments.of("replaceKey", "firstValue", "secondValue"), // add more variations if desired
        Arguments.of("numericKey", 123, 456));
    }

    @Test
    void addCustomOption_ShouldStoreNonNullValueAndReturnBuilder() {
        // given
        String key = "myOption";
        String value = "myValue";
        // when
        ReadOptionsBuilder returned = builder.addCustomOption(key, value);
        ReadOptions built = builder.build();
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining.");
        assertEquals(value, built.getCustomOption(key), "The custom option should be stored and retrievable via the built ReadOptions.");
    }

    @Test
    void addCustomOption_WithNullValue_ShouldRemoveExistingKey() {
        // given
        String key = "removeMe";
        builder.addCustomOption(key, "initial");
        // when
        builder.addCustomOption(key, null);
        ReadOptions built = builder.build();
        // then
        assertNull(built.getCustomOption(key), "Providing a null value should remove the custom option associated with the key.");
    }

    @Test
    void addCustomOption_NullKey_ShouldThrowJsonIoException() {
        // given
        String key = null;
        String value = "value";
        // when / then
        JsonIoException ex = assertThrows(JsonIoException.class, () -> builder.addCustomOption(key, value), "Calling addCustomOption with a null key must throw JsonIoException.");
        assertTrue(ex.getMessage().contains("Custom option key must not be null"), "Exception message should indicate that the key cannot be null.");
    }

    /**
     * Verify that adding a custom option with a non‑null key/value stores the entry
     * and that a subsequent call with the same key overwrites the previous value.
     */
    @ParameterizedTest(name = "[{index}] key=''{0}'' first=''{1}'' second=''{2}''")
    @MethodSource("replaceOptionProvider")
    void addCustomOption_ReplaceExistingValue(String key, Object firstValue, Object secondValue) {
        // first insertion
        builder.addCustomOption(key, firstValue);
        ReadOptions afterFirst = builder.build();
        assertEquals(firstValue, afterFirst.getCustomOption(key), "After the first insertion the value should be stored.");
        // second insertion (replace)
        ReadOptionsBuilder returned = builder.addCustomOption(key, secondValue);
        ReadOptions afterSecond = builder.build();
        assertSame(builder, returned, "Method should continue to return the same builder instance.");
        assertEquals(secondValue, afterSecond.getCustomOption(key), "The second insertion should overwrite the previous value.");
    }

    /**
     * Verify that an empty string is accepted as a key.
     */
    @Test
    void addCustomOption_EmptyStringKey_IsStored() {
        // given
        String key = "";
        String value = "emptyKeyValue";
        // when
        ReadOptionsBuilder returned = builder.addCustomOption(key, value);
        ReadOptions built = builder.build();
        // then
        assertSame(builder, returned, "Method should return the same builder for fluent usage.");
        assertEquals(value, built.getCustomOption(key), "An empty string key should be stored like any other non‑null key.");
    }

    /**
     * Verify that removing a key with a {@code null} value works even after the key
     * has been added multiple times.
     */
    @Test
    void addCustomOption_RemoveAfterMultipleAdds() {
        // given
        String key = "toBeRemoved";
        builder.addCustomOption(key, "first");
        // overwrite
        builder.addCustomOption(key, "second");
        // when
        builder.addCustomOption(key, null);
        ReadOptions built = builder.build();
        // then
        assertNull(built.getCustomOption(key), "After adding a null value the key must be removed regardless of prior state.");
    }

    /**
     * Verify that the builder instance returned by {@code addCustomOption}
     * is the exact same instance that was used to invoke the method (fluent API).
     */
    @Test
    void addCustomOption_FluentApi_ReturnsSameInstance() {
        // given
        String key = "fluentKey";
        Boolean value = Boolean.TRUE;
        // when
        ReadOptionsBuilder returned = builder.addCustomOption(key, value);
        // then
        assertSame(builder, returned, "The method must return the original builder to support method chaining.");
    }
}
