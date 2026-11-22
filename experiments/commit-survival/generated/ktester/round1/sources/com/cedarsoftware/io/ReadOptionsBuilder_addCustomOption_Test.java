package com.cedarsoftware.io;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addCustomOption_Test {

    private ReadOptionsBuilder builder;

    /**
     * Holds the options that will be transferred to the immutable {@link ReadOptions}.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Runtime exception used throughout json‑io to signal configuration errors.
     */
    class JsonIoException extends RuntimeException {

        JsonIoException(String message) {
            super(message);
        }
    }

    /**
     * Simple container for the mutable state used by the builder.
     */
    static class DefaultReadOptions {

        /**
         * The map that stores custom options; starts as an immutable empty map.
         */
        Map<String, Object> customOptions = Collections.emptyMap();
    }

    /**
     * Simple immutable holder that the builder returns.  Only the methods needed
     * for the tests are shown.
     */
    class ReadOptions {

        private final Map<String, Object> customOptions;

        ReadOptions(Map<String, Object> customOptions) {
            this.customOptions = customOptions;
        }

        /**
         * Retrieve a custom option that was stored via the builder.
         */
        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test.
        builder = new ReadOptionsBuilder();
    }

    /**
     * Provides a stream of arguments for the {@link #addCustomOption_FunctionalTests}
     * parameterized test. Each argument is an {@code Object[]} with the following elements:
     * <ol>
     *   <li>description – a short text used only for readability in the test output.</li>
     *   <li>initialKey – key to add before the main operation (may be {@code null} if no pre‑setup is needed).</li>
     *   <li>initialValue – value for the initial key (may be {@code null} to represent “no entry”).</li>
     *   <li>testKey – the key passed to the method under test.</li>
     *   <li>testValue – the value passed to the method under test (may be {@code null}).</li>
     *   <li>expectedValueAfter – the expected value retrieved via {@code getCustomOption(testKey)} after the call.</li>
     * </ol>
     */
    static Stream<Object[]> addCustomOptionParameters() {
        return Stream.of(new Object[] { "Add a brand‑new option", null, null, "myOption", 12345, 12345 }, new Object[] { "Overwrite existing option with a new value", "overwriteKey", "firstValue", "overwriteKey", "secondValue", "secondValue" }, new Object[] { "Remove existing option by passing null value", "toBeRemoved", "someValue", "toBeRemoved", null, null }, new Object[] { "Null value for a key that does not exist (no‑op)", null, null, "nonExistentKey", null, null }, new Object[] { "Empty string key should be accepted", null, null, "", Boolean.TRUE, Boolean.TRUE });
    }

    /**
     * Build an immutable {@link ReadOptions} instance based on the current state.
     */
    public ReadOptions build() {
        // Create a defensive copy so the resulting ReadOptions cannot be mutated
        // through the builder after it has been built.
        Map<String, Object> copy = Collections.unmodifiableMap(new HashMap<>(options.customOptions));
        return new ReadOptions(copy);
    }

    @Test
    void addCustomOption_WithNullKey_ShouldThrowJsonIoException() {
        // GIVEN
        String nullKey = null;
        String someValue = "value";
        // WHEN / THEN
        com.cedarsoftware.io.JsonIoException thrown = assertThrows(com.cedarsoftware.io.JsonIoException.class, () -> builder.addCustomOption(nullKey, someValue), "Calling addCustomOption with a null key must throw JsonIoException");
        assertTrue(thrown.getMessage().contains("Custom option key must not be null"), "Exception message should indicate that the key cannot be null");
    }

    @Test
    @DisplayName("addCustomOption(null, value) → throws JsonIoException")
    void addCustomOption_NullKey_ThrowsException() {
        // GIVEN
        String nullKey = null;
        String someValue = "any";
        // WHEN / THEN
        com.cedarsoftware.io.JsonIoException ex = assertThrows(com.cedarsoftware.io.JsonIoException.class, () -> builder.addCustomOption(nullKey, someValue), "A null key must cause JsonIoException");
        assertTrue(ex.getMessage().contains("Custom option key must not be null"), "Exception message should mention the null‑key restriction");
    }

    @Test
    @DisplayName("addCustomOption returns the same builder instance for chaining")
    void addCustomOption_ReturnsSameBuilder() {
        // GIVEN
        String key = "chainKey";
        String value = "chainValue";
        // WHEN
        ReadOptionsBuilder returned = builder.addCustomOption(key, value);
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for fluent chaining");
    }
}
