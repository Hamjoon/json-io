package com.cedarsoftware.io;

class WriteOptionsBuilder_addCustomOption_Test extends RuntimeException {

    private WriteOptionsBuilder builder;

    /**
     * Immutable object that holds the options used when writing JSON.
     */
    class WriteOptions {

        private final Map<String, Object> customOptions;

        WriteOptions(Map<String, Object> customOptions) {
            // Defensive copy – the map must be immutable for callers of WriteOptions
            this.customOptions = Collections.unmodifiableMap(new HashMap<>(customOptions));
        }

        /**
         * @return the custom option associated with the given key, or {@code null}
         * if none exists.
         */
        Object getCustomOption(String key) {
            return customOptions.get(key);
        }
    }

    /**
     * Builder class for constructing {@link WriteOptions}.  Only the methods required
     * for the unit‑tests are fully implemented; the rest are present as stubs so that
     * the class compiles against the original library API.
     */
    public class WriteOptionsBuilder {

        /**
         * Holds the mutable state while the builder is being configured.
         */
        static class DefaultWriteOptions {

            /**
             * mutable map that stores custom options
             */
            final Map<String, Object> customOptions = new HashMap<>();
            // other option fields would be here in the real library
        }

        /**
         * the mutable options object used during building
         */
        private final DefaultWriteOptions options = new DefaultWriteOptions();

        /**
         * Adds a custom option.  If {@code value} is {@code null} the option is removed.
         *
         * @param key   the option name; must not be {@code null}
         * @param value the option value; {@code null} removes the entry
         * @return this builder, allowing call chaining
         */
        public WriteOptionsBuilder addCustomOption(String key, Object value) {
            if (key == null) {
                throw new JsonIoException("Custom option key must not be null.");
            }
            if (value == null) {
                // remove the entry if present – map.remove returns null if absent, which is fine
                options.customOptions.remove(key);
            } else {
                // put will add or replace the existing entry
                options.customOptions.put(key, value);
            }
            return this;
        }

        /**
         * Builds an immutable {@link WriteOptions} instance from the current state.
         *
         * @return a new {@link WriteOptions}
         */
        public WriteOptions build() {
            return new WriteOptions(options.customOptions);
        }

        // -------------------------------------------------------------------------
        // The following methods are present only to keep the public API compatible
        // with the original library.  They are not needed for the supplied tests,
        // so they simply return {@code this}.
        // -------------------------------------------------------------------------
        public WriteOptionsBuilder aliasTypeName(Class<?> type, String alias) {
            // stub – real implementation would store the alias
            return this;
        }

        public WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter customWriter) {
            // stub – real implementation would store the writer
            return this;
        }
        // other builder methods would be added here in the full library
    }

    /**
     * Holds the mutable state while the builder is being configured.
     */
    static class DefaultWriteOptions {

        /**
         * mutable map that stores custom options
         */
        final Map<String, Object> customOptions = new HashMap<>();
        // other option fields would be here in the real library
    }

    /**
     * Holds the mutable state while the builder is being configured.
     */
    static class DefaultWriteOptions {

        /**
         * mutable map that stores custom options
         */
        final Map<String, Object> customOptions = new HashMap<>();
        // other option fields would be here in the real library
    }

    /**
     * Minimal placeholder for the JsonWriter class hierarchy required by the stub
     * method {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}.
     * In the real library this class contains many more members.
     */
    class JsonWriter {

        interface JsonClassWriter {
            // stub interface – no members needed for the tests
        }
    }

    interface JsonClassWriter {
        // stub interface – no members needed for the tests
    }

    interface JsonClassWriter {
        // stub interface – no members needed for the tests
    }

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
    void addCustomOption_nullValue_removesExistingOption() throws Exception {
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
    void addCustomOption_nonNullValue_addsAndOverridesOption() throws Exception {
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
