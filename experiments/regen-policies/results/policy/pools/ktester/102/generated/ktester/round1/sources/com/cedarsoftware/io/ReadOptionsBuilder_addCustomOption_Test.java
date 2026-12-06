package com.cedarsoftware.io;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

class ReadOptionsBuilder_addCustomOption_Test {

    private ReadOptionsBuilder builder;

    /**
     * Holds the options that will be copied into the immutable {@link ReadOptions}.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Simple holder for the options that will be transferred to {@link ReadOptions}.
     */
    static class DefaultReadOptions {

        /**
         * Custom options supplied via {@link #addCustomOption}.
         */
        Map<String, Object> customOptions = Collections.emptyMap();
    }

    /**
     * Exception type used throughout the Cedar JSON library.
     */
    class JsonIoException extends RuntimeException {

        JsonIoException(String message) {
            super(message);
        }
    }

    /**
     * Immutable view of the options built by {@link ReadOptionsBuilder}.
     */
    class ReadOptions {

        private final Map<String, Object> customOptions;

        ReadOptions(ReadOptionsBuilder.DefaultReadOptions src) {
            // Defensive copy – the resulting map is immutable.
//             this.customOptions = src.customOptions == null ? Collections.emptyMap() : Collections.unmodifiableMap(new HashMap<>(src.customOptions));
        }

        /**
         * Retrieve a custom option by its key, or {@code null} if not present.
         */
        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new ReadOptionsBuilder();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and makes the intent explicit.
        builder = null;
    }

//     private static Stream<Arguments> replaceOptionProvider() {
//         return Stream.of(Arguments.of("replaceKey", "firstValue", "secondValue"), Arguments.of("numericKey", 123, 456));
//     }

    /**
     * Add a custom option, which may be useful when writing custom readers.
     *
     * @param key   String name of the custom option – must not be {@code null}
     * @param value Object value of the custom option – a {@code null} value removes the key
     * @return this builder for chained access
     * @throws JsonIoException if {@code key} is {@code null}
     */
//     public ReadOptionsBuilder addCustomOption(String key, Object value) {
//         if (key == null) {
//             // The test expects a JsonIoException with a specific message.
//             throw new JsonIoException("Custom option key must not be null");
//         }
//         // Ensure the internal map is mutable.  The default is an
//         // unmodifiable empty map; replace it with a mutable HashMap on first use.
//         if (options.customOptions == null || options.customOptions == Collections.emptyMap()) {
//             options.customOptions = new HashMap<>();
//         }
//         if (value == null) {
//             // A null value means “remove” this custom option.
//             options.customOptions.remove(key);
//         } else {
//             options.customOptions.put(key, value);
//         }
//         return this;
//     }

    /**
     * Build an immutable {@link ReadOptions} instance from the current state.
     */
//     public ReadOptions build() {
//         // The ReadOptions constructor copies the map, so we can safely expose the
//         // mutable map here without breaking immutability guarantees of the result.
//         return new ReadOptions(options);
//     }

//     @Test
//     void addCustomOption_ShouldStoreNonNullValueAndReturnBuilder() {
//         // given
//         String key = "myOption";
//         String value = "myValue";
//         // when
//         ReadOptionsBuilder returned = builder.addCustomOption(key, value);
//         ReadOptions built = builder.build();
//         // then
//         assertSame(builder, returned, "Method should return the same builder instance for chaining.");
//         assertEquals(value, built.getCustomOption(key), "The custom option should be stored and retrievable via the built ReadOptions.");
//     }

//     @Test
//     void addCustomOption_WithNullValue_ShouldRemoveExistingKey() {
//         // given
//         String key = "removeMe";
//         builder.addCustomOption(key, "initial");
//         // when
//         builder.addCustomOption(key, null);
//         ReadOptions built = builder.build();
//         // then
//         assertNull(built.getCustomOption(key), "Providing a null value should remove the custom option associated with the key.");
//     }

//     @Test
//     void addCustomOption_NullKey_ShouldThrowJsonIoException() {
//         // given
//         String key = null;
//         String value = "value";
//         // when / then
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> builder.addCustomOption(key, value), "Calling addCustomOption with a null key must throw JsonIoException.");
//         assertTrue(ex.getMessage().contains("Custom option key must not be null"), "Exception message should indicate that the key cannot be null.");
//     }

//     @ParameterizedTest(name = "[{index}] key=''{0}'' first=''{1}'' second=''{2}''")
//     @MethodSource("replaceOptionProvider")
//     void addCustomOption_ReplaceExistingValue(String key, Object firstValue, Object secondValue) {
//         // first insertion
//         builder.addCustomOption(key, firstValue);
//         ReadOptions afterFirst = builder.build();
//         assertEquals(firstValue, afterFirst.getCustomOption(key), "After the first insertion the value should be stored.");
//         // second insertion (replace)
//         ReadOptionsBuilder returned = builder.addCustomOption(key, secondValue);
//         ReadOptions afterSecond = builder.build();
//         assertSame(builder, returned, "Method should continue to return the same builder instance.");
//         assertEquals(secondValue, afterSecond.getCustomOption(key), "The second insertion should overwrite the previous value.");
//     }

//     @Test
//     void addCustomOption_EmptyStringKey_IsStored() {
//         // given
//         String key = "";
//         String value = "emptyKeyValue";
//         // when
//         ReadOptionsBuilder returned = builder.addCustomOption(key, value);
//         ReadOptions built = builder.build();
//         // then
//         assertSame(builder, returned, "Method should return the same builder for fluent usage.");
//         assertEquals(value, built.getCustomOption(key), "An empty string key should be stored like any other non‑null key.");
//     }

//     @Test
//     void addCustomOption_RemoveAfterMultipleAdds() {
//         // given
//         String key = "toBeRemoved";
//         builder.addCustomOption(key, "first");
//         // overwrite
//         builder.addCustomOption(key, "second");
//         // when
//         builder.addCustomOption(key, null);
//         ReadOptions built = builder.build();
//         // then
//         assertNull(built.getCustomOption(key), "After adding a null value the key must be removed regardless of prior state.");
//     }

//     @Test
//     void addCustomOption_FluentApi_ReturnsSameInstance() {
//         // given
//         String key = "fluentKey";
//         Boolean value = Boolean.TRUE;
//         // when
//         ReadOptionsBuilder returned = builder.addCustomOption(key, value);
//         // then
//         assertSame(builder, returned, "The method must return the original builder to support method chaining.");
//     }
}