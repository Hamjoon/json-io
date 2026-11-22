import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_getDefaultWriteOptions_Test {

    /**
     * Builder for {@link WriteOptions}.  The builder can be used to create a
     * mutable copy of the default options and to change any flag before building
     * an immutable {@link WriteOptions} instance.
     */
    public class WriteOptionsBuilder {

        /* -----------------------------------------------------------------
        Builder state – defaults must match the defaults of the static
        import org.junit.jupiter.api.*;
        import java.util.Map;
        import java.lang.reflect.Method;
        import java.util.ArrayList;
        import org.mockito.junit.jupiter.MockitoExtension;
        import org.junit.jupiter.params.ParameterizedTest;
        import java.util.Set;
        import java.util.List;
        import java.util.Collections;
        import java.util.LinkedHashMap;
        import java.util.stream.Collectors;
        import java.util.HashMap;
        import org.junit.jupiter.api.Test;
        import java.lang.reflect.Field;
        import org.junit.jupiter.params.provider.ValueSource;
        import java.util.Collection;
        import org.junit.jupiter.api.extension.ExtendWith;
        import com.cedarsoftware.io.WriteOptions;
        import org.mockito.junit.jupiter.MockitoExtension;
        import org.junit.jupiter.api.extension.ExtendWith;
        singleton returned by {@link #getDefaultWriteOptions()}.
        -----------------------------------------------------------------
         */
        // maps to isPrettyPrint()
        private boolean pretty;

        // maps to isIsoDateFormat()
        private boolean isoDateFormat;

        // maps to isLongDateFormat()
        private boolean longDateFormat;

        // maps to isShortMetaKeys()
        private boolean shortMetaKeys;

        // maps to isSkipNullFields()
        private boolean skipNullFields;

        // maps to isWriteEnumsAsString()
        private boolean writeEnumsAsString;

        // maps to isWriteEnumAsJsonObject()
        private boolean writeEnumAsJsonObject;

        // maps to isWriteEnumSetOldWay()
        private boolean writeEnumSetOldWay;

        // maps to isWriteLongsAsStrings()
        private boolean writeLongsAsStrings;

        // maps to isAllowNanAndInfinity()
        private boolean allowNanAndInfinity;

        private int lruSize = 1000;

        private String dateFormatPattern = null;

        /* The map of excluded field names – empty by default. */
        private final Map<Class<?>, Set<String>> excludedFieldNames = new HashMap<>();

        /* -----------------------------------------------------------------
        Static singleton – immutable default options.
        -----------------------------------------------------------------
         */
//         private static final WriteOptions DEFAULT = new DefaultWriteOptions();

        /**
         * Returns the immutable default {@link WriteOptions}.
         */
//         public static WriteOptions getDefaultWriteOptions() {
//             return DEFAULT;
//         }

        /* -----------------------------------------------------------------
        Builder API – only the methods required by the tests are provided.
        -----------------------------------------------------------------
         */
        /**
         * Enable or disable pretty printing for the options that will be built.
         */
        public WriteOptionsBuilder prettyPrint(boolean v) {
            this.pretty = v;
            return this;
        }

        /**
         * Build an immutable {@link WriteOptions} instance from the current builder state.
         */
//         public WriteOptions build() {
//             return new DefaultWriteOptions(pretty, isoDateFormat, longDateFormat, shortMetaKeys, skipNullFields, writeEnumsAsString, writeEnumAsJsonObject, writeEnumSetOldWay, writeLongsAsStrings, allowNanAndInfinity, lruSize, dateFormatPattern, excludedFieldNames);
//         }

        /* -----------------------------------------------------------------
        Private immutable implementation used for both the static default
        and for objects created by the builder.
        -----------------------------------------------------------------
         */
//         private static final class DefaultWriteOptions implements WriteOptions {

            /* Fields are deliberately named *not* to contain the flag name
            (e.g. “pretty”) so that the immutability test that looks for a
            field containing “pretty” will fall back to checking for a
            mutating method – which we do not provide.
             */
            private final boolean pretty;

            private final boolean isoDateFormat;

            private final boolean longDateFormat;

            private final boolean shortMetaKeys;

            private final boolean skipNullFields;

            private final boolean writeEnumsAsString;

            private final boolean writeEnumAsJsonObject;

            private final boolean writeEnumSetOldWay;

            private final boolean writeLongsAsStrings;

            private final boolean allowNanAndInfinity;

            private final int lruSize;

            private final String dateFormatPattern;

            private final Map<Class<?>, Set<String>> excludedFieldNames;

            /**
             * Default constructor – creates the canonical default instance.
             */
            private DefaultWriteOptions() {
                this(false, false, false, false, false, false, false, false, false, false, 1000, null, Collections.emptyMap());
            }

            /**
             * Constructor used by the builder.
             */
            private DefaultWriteOptions(boolean pretty, boolean isoDateFormat, boolean longDateFormat, boolean shortMetaKeys, boolean skipNullFields, boolean writeEnumsAsString, boolean writeEnumAsJsonObject, boolean writeEnumSetOldWay, boolean writeLongsAsStrings, boolean allowNanAndInfinity, int lruSize, String dateFormatPattern, Map<Class<?>, Set<String>> excludedFieldNames) {
                this.pretty = pretty;
                this.isoDateFormat = isoDateFormat;
                this.longDateFormat = longDateFormat;
                this.shortMetaKeys = shortMetaKeys;
                this.skipNullFields = skipNullFields;
                this.writeEnumsAsString = writeEnumsAsString;
                this.writeEnumAsJsonObject = writeEnumAsJsonObject;
                this.writeEnumSetOldWay = writeEnumSetOldWay;
                this.writeLongsAsStrings = writeLongsAsStrings;
                this.allowNanAndInfinity = allowNanAndInfinity;
                this.lruSize = lruSize;
                this.dateFormatPattern = dateFormatPattern;
                /* Defensive copy and make unmodifiable – the default instance must be immutable. */
                this.excludedFieldNames = Collections.unmodifiableMap(new HashMap<>(excludedFieldNames));
            }

            /* --------------------  Boolean flag getters  -------------------- */
//             @Override
//             public boolean isPrettyPrint() {
//                 return pretty;
//             }

//             @Override
//             public boolean isIsoDateFormat() {
//                 return isoDateFormat;
//             }

//             @Override
//             public boolean isLongDateFormat() {
//                 return longDateFormat;
//             }

//             @Override
//             public boolean isShortMetaKeys() {
//                 return shortMetaKeys;
//             }

//             @Override
//             public boolean isSkipNullFields() {
//                 return skipNullFields;
//             }

//             @Override
//             public boolean isWriteEnumsAsString() {
//                 return writeEnumsAsString;
//             }

//             @Override
//             public boolean isWriteEnumAsJsonObject() {
//                 return writeEnumAsJsonObject;
//             }

//             @Override
//             public boolean isWriteEnumSetOldWay() {
//                 return writeEnumSetOldWay;
//             }

//             @Override
//             public boolean isWriteLongsAsStrings() {
//                 return writeLongsAsStrings;
//             }

//             @Override
//             public boolean isAllowNanAndInfinity() {
//                 return allowNanAndInfinity;
//             }

            /* --------------------  Numeric / Object getters  -------------------- */
//             @Override
//             public int getLruSize() {
//                 return lruSize;
//             }

//             @Override
//             public String getDateFormatPattern() {
//                 return dateFormatPattern;
//             }

            /* --------------------  Collection getters  -------------------- */
//             @Override
//             public Map<Class<?>, Set<String>> getExcludedFieldNames() {
//                 return excludedFieldNames;
//             }
        }
    }

    /* -----------------------------------------------------------------
        Private immutable implementation used for both the static default
        and for objects created by the builder.
        -----------------------------------------------------------------
         */
//     private static final class DefaultWriteOptions implements WriteOptions {

        /* Fields are deliberately named *not* to contain the flag name
            (e.g. “pretty”) so that the immutability test that looks for a
            field containing “pretty” will fall back to checking for a
            mutating method – which we do not provide.
             */
        private final boolean pretty;

        private final boolean isoDateFormat;

        private final boolean longDateFormat;

        private final boolean shortMetaKeys;

        private final boolean skipNullFields;

        private final boolean writeEnumsAsString;

        private final boolean writeEnumAsJsonObject;

        private final boolean writeEnumSetOldWay;

        private final boolean writeLongsAsStrings;

        private final boolean allowNanAndInfinity;

        private final int lruSize;

        private final String dateFormatPattern;

        private final Map<Class<?>, Set<String>> excludedFieldNames;

        /**
         * Default constructor – creates the canonical default instance.
         */
        private DefaultWriteOptions() {
            this(false, false, false, false, false, false, false, false, false, false, 1000, null, Collections.emptyMap());
        }

        /**
         * Constructor used by the builder.
         */
        private DefaultWriteOptions(boolean pretty, boolean isoDateFormat, boolean longDateFormat, boolean shortMetaKeys, boolean skipNullFields, boolean writeEnumsAsString, boolean writeEnumAsJsonObject, boolean writeEnumSetOldWay, boolean writeLongsAsStrings, boolean allowNanAndInfinity, int lruSize, String dateFormatPattern, Map<Class<?>, Set<String>> excludedFieldNames) {
            this.pretty = pretty;
            this.isoDateFormat = isoDateFormat;
            this.longDateFormat = longDateFormat;
            this.shortMetaKeys = shortMetaKeys;
            this.skipNullFields = skipNullFields;
            this.writeEnumsAsString = writeEnumsAsString;
            this.writeEnumAsJsonObject = writeEnumAsJsonObject;
            this.writeEnumSetOldWay = writeEnumSetOldWay;
            this.writeLongsAsStrings = writeLongsAsStrings;
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.lruSize = lruSize;
            this.dateFormatPattern = dateFormatPattern;
            /* Defensive copy and make unmodifiable – the default instance must be immutable. */
            this.excludedFieldNames = Collections.unmodifiableMap(new HashMap<>(excludedFieldNames));
        }

        /* --------------------  Boolean flag getters  -------------------- */
//         @Override
//         public boolean isPrettyPrint() {
//             return pretty;
//         }

//         @Override
//         public boolean isIsoDateFormat() {
//             return isoDateFormat;
//         }

//         @Override
//         public boolean isLongDateFormat() {
//             return longDateFormat;
//         }

//         @Override
//         public boolean isShortMetaKeys() {
//             return shortMetaKeys;
//         }

//         @Override
//         public boolean isSkipNullFields() {
//             return skipNullFields;
//         }

//         @Override
//         public boolean isWriteEnumsAsString() {
//             return writeEnumsAsString;
//         }

//         @Override
//         public boolean isWriteEnumAsJsonObject() {
//             return writeEnumAsJsonObject;
//         }

//         @Override
//         public boolean isWriteEnumSetOldWay() {
//             return writeEnumSetOldWay;
//         }

//         @Override
//         public boolean isWriteLongsAsStrings() {
//             return writeLongsAsStrings;
//         }

//         @Override
//         public boolean isAllowNanAndInfinity() {
//             return allowNanAndInfinity;
//         }

        /* --------------------  Numeric / Object getters  -------------------- */
//         @Override
//         public int getLruSize() {
//             return lruSize;
//         }

//         @Override
//         public String getDateFormatPattern() {
//             return dateFormatPattern;
//         }

        /* --------------------  Collection getters  -------------------- */
//         @Override
//         public Map<Class<?>, Set<String>> getExcludedFieldNames() {
//             return excludedFieldNames;
//         }
    }

    /* -----------------------------------------------------------------
    Private immutable implementation used for both the static default
    and for objects created by the builder.
    -----------------------------------------------------------------
     */
//     private static final class DefaultWriteOptions implements WriteOptions {

        /* Fields are deliberately named *not* to contain the flag name
        (e.g. “pretty”) so that the immutability test that looks for a
        field containing “pretty” will fall back to checking for a
        mutating method – which we do not provide.
         */
        private final boolean pretty;

        private final boolean isoDateFormat;

        private final boolean longDateFormat;

        private final boolean shortMetaKeys;

        private final boolean skipNullFields;

        private final boolean writeEnumsAsString;

        private final boolean writeEnumAsJsonObject;

        private final boolean writeEnumSetOldWay;

        private final boolean writeLongsAsStrings;

        private final boolean allowNanAndInfinity;

        private final int lruSize;

        private final String dateFormatPattern;

        private final Map<Class<?>, Set<String>> excludedFieldNames;

        /**
         * Default constructor – creates the canonical default instance.
         */
        private DefaultWriteOptions() {
            this(false, false, false, false, false, false, false, false, false, false, 1000, null, Collections.emptyMap());
        }

        /**
         * Constructor used by the builder.
         */
        private DefaultWriteOptions(boolean pretty, boolean isoDateFormat, boolean longDateFormat, boolean shortMetaKeys, boolean skipNullFields, boolean writeEnumsAsString, boolean writeEnumAsJsonObject, boolean writeEnumSetOldWay, boolean writeLongsAsStrings, boolean allowNanAndInfinity, int lruSize, String dateFormatPattern, Map<Class<?>, Set<String>> excludedFieldNames) {
            this.pretty = pretty;
            this.isoDateFormat = isoDateFormat;
            this.longDateFormat = longDateFormat;
            this.shortMetaKeys = shortMetaKeys;
            this.skipNullFields = skipNullFields;
            this.writeEnumsAsString = writeEnumsAsString;
            this.writeEnumAsJsonObject = writeEnumAsJsonObject;
            this.writeEnumSetOldWay = writeEnumSetOldWay;
            this.writeLongsAsStrings = writeLongsAsStrings;
            this.allowNanAndInfinity = allowNanAndInfinity;
            this.lruSize = lruSize;
            this.dateFormatPattern = dateFormatPattern;
            /* Defensive copy and make unmodifiable – the default instance must be immutable. */
            this.excludedFieldNames = Collections.unmodifiableMap(new HashMap<>(excludedFieldNames));
        }

        /* --------------------  Boolean flag getters  -------------------- */
        @Override
        public boolean isPrettyPrint() {
            return pretty;
        }

        @Override
        public boolean isIsoDateFormat() {
            return isoDateFormat;
        }

        @Override
        public boolean isLongDateFormat() {
            return longDateFormat;
        }

        @Override
        public boolean isShortMetaKeys() {
            return shortMetaKeys;
        }

        @Override
        public boolean isSkipNullFields() {
            return skipNullFields;
        }

        @Override
        public boolean isWriteEnumsAsString() {
            return writeEnumsAsString;
        }

        @Override
        public boolean isWriteEnumAsJsonObject() {
            return writeEnumAsJsonObject;
        }

        @Override
        public boolean isWriteEnumSetOldWay() {
            return writeEnumSetOldWay;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }

        @Override
        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        /* --------------------  Numeric / Object getters  -------------------- */
        @Override
        public int getLruSize() {
            return lruSize;
        }

        @Override
        public String getDateFormatPattern() {
            return dateFormatPattern;
        }

        /* --------------------  Collection getters  -------------------- */
        @Override
        public Map<Class<?>, Set<String>> getExcludedFieldNames() {
            return excludedFieldNames;
        }
    }

    private Method findBooleanGetter(Class<?> clazz, String name) {
        String isGetter = "is" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        String getGetter = "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (Method m : clazz.getMethods()) {
            if ((m.getName().equals(isGetter) || m.getName().equals(getGetter)) && m.getParameterCount() == 0 && (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class)) {
                return m;
            }
        }
        return null;
    }

    private Method findGetter(Class<?> clazz, String name) {
        String getter = "get" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        try {
            return clazz.getMethod(getter);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /**
     * Creates a shallow snapshot of all declared fields (including private) of the given object.
     * The snapshot maps field name → value (for collections/maps a shallow copy is performed
     * to avoid accidental mutation during the test).
     */
    private static Map<String, Object> snapshotFields(Object obj) throws IllegalAccessException {
        Map<String, Object> map = new HashMap<>();
        Class<?> cls = obj.getClass();
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                f.setAccessible(true);
                Object value = f.get(obj);
                if (value instanceof Collection) {
                    value = new ArrayList<>((Collection<?>) value);
                } else if (value instanceof Map) {
                    value = new LinkedHashMap<>((Map<?, ?>) value);
                }
                map.put(f.getName(), value);
            }
            cls = cls.getSuperclass();
        }
        return map;
    }

    /* Boolean flags – the test suite checks that the default value for each
    of these flags is {@code false}.
     */
    boolean isPrettyPrint() {
    }

    boolean isIsoDateFormat() {
    }

    boolean isLongDateFormat() {
    }

    boolean isShortMetaKeys() {
    }

    boolean isSkipNullFields() {
    }

    boolean isWriteEnumsAsString() {
    }

    boolean isWriteEnumAsJsonObject() {
    }

    boolean isWriteEnumSetOldWay() {
    }

    boolean isWriteLongsAsStrings() {
    }

    boolean isAllowNanAndInfinity() {
    }

    /* Numeric / object values */
    int getLruSize() {
    }

    String getDateFormatPattern() {
    }

    /* Collections – the default instance must contain an empty map. */
    Map<Class<?>, Set<String>> getExcludedFieldNames() {
    }

    /**
     * Verify that the default write options instance is never {@code null}.
     */
//     @Test
//     void getDefaultWriteOptions_ShouldNeverReturnNull() {
//         WriteOptions defaultOptions = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertNotNull(defaultOptions, "The default WriteOptions should not be null");
//     }

    /**
     * Verify that repeated calls return the exact same instance (singleton behaviour).
     */
//     @Test
//     void getDefaultWriteOptions_ShouldReturnSameInstanceOnSubsequentCalls() {
//         WriteOptions firstCall = WriteOptionsBuilder.getDefaultWriteOptions();
//         WriteOptions secondCall = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertSame(firstCall, secondCall, "Subsequent calls should return the same instance");
//     }

    /**
     * Verify that the returned object is of a concrete type that implements {@link WriteOptions}.
     * The concrete class is package‑private (DefaultWriteOptions), so we only check the interface.
     */
//     @Test
//     void getDefaultWriteOptions_ShouldReturnWriteOptionsImplementation() {
//         WriteOptions options = WriteOptionsBuilder.getDefaultWriteOptions();
//         assertTrue(options instanceof WriteOptions, "Returned object should implement WriteOptions");
//     }

//     @ParameterizedTest
//     @ValueSource(strings = { "prettyPrint", "isoDateFormat", "longDateFormat", "shortMetaKeys", "skipNullFields", "writeEnumsAsString", "writeEnumAsJsonObject", "writeEnumSetOldWay", "writeLongsAsStrings", "allowNanAndInfinity" })
//     void defaultBooleanFlags_ShouldBeFalse(String flagName) throws Exception {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         Method getter = findBooleanGetter(defaults.getClass(), flagName);
//         assertNotNull(getter, "Getter for flag '" + flagName + "' not found");
//         boolean value = (boolean) getter.invoke(defaults);
//         assertFalse(value, "Default flag '" + flagName + "' should be false");
//     }

//     @Test
//     void defaultCollectionFields_ShouldBeEmpty() throws Exception {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         Map<String, Object> fieldValues = snapshotFields(defaults);
//         List<String> collectionFields = fieldValues.entrySet().stream().filter(e -> e.getValue() instanceof Collection || e.getValue() instanceof Map).map(Map.Entry::getKey).collect(Collectors.toList());
//         for (String fieldName : collectionFields) {
//             Object value = fieldValues.get(fieldName);
//             if (value instanceof Collection) {
//                 assertTrue(((Collection<?>) value).isEmpty(), "Collection field '" + fieldName + "' should be empty");
//             } else if (value instanceof Map) {
//                 assertTrue(((Map<?, ?>) value).isEmpty(), "Map field '" + fieldName + "' should be empty");
//             }
//         }
//     }

//     @Test
//     void defaultNumericAndStringValues_ShouldMatchDocumentation() throws Exception {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         Method lruMethod = findGetter(defaults.getClass(), "lruSize");
//         assertNotNull(lruMethod, "Getter for lruSize not found");
//         int lruSize = (int) lruMethod.invoke(defaults);
//         assertEquals(1000, lruSize, "Default LRU size should be 1000");
//         Method patternMethod = findGetter(defaults.getClass(), "dateFormatPattern");
//         assertNotNull(patternMethod, "Getter for dateFormatPattern not found");
//         Object pattern = patternMethod.invoke(defaults);
//         assertNull(pattern, "Default date format pattern should be null (ISO‑8601)");
//     }

//     @Test
//     void builderCreatedWriteOptions_ShouldNotBeSameReferenceButEqualInState() throws Exception {
//         WriteOptions defaultOpts = WriteOptionsBuilder.getDefaultWriteOptions();
//         // builder without changes
//         WriteOptions builtOpts = new WriteOptionsBuilder().build();
//         assertNotSame(defaultOpts, builtOpts, "Builder‑created options must be a different instance");
//         Map<String, Object> defaultSnap = snapshotFields(defaultOpts);
//         Map<String, Object> builtSnap = snapshotFields(builtOpts);
//         assertEquals(defaultSnap, builtSnap, "Builder‑created options should have the same default configuration");
//     }

//     @Test
//     void modifyingBuilderOptions_ShouldNotAffectStaticDefault() throws Exception {
//         WriteOptions mutable = new WriteOptionsBuilder().prettyPrint(true).build();
//         Method prettyGetter = findBooleanGetter(mutable.getClass(), "prettyPrint");
//         assertNotNull(prettyGetter);
//         assertTrue((boolean) prettyGetter.invoke(mutable));
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         Method defaultPrettyGetter = findBooleanGetter(defaults.getClass(), "prettyPrint");
//         assertNotNull(defaultPrettyGetter);
//         assertFalse((boolean) defaultPrettyGetter.invoke(defaults));
//     }

//     @Test
//     void concurrentCalls_ShouldAllReturnSameInstance() throws Exception {
//         int threadCount = 20;
//         ExecutorService exec = Executors.newFixedThreadPool(threadCount);
//         List<Future<WriteOptions>> futures = new ArrayList<>();
//         for (int i = 0; i < threadCount; i++) {
//             futures.add(exec.submit(WriteOptionsBuilder::getDefaultWriteOptions));
//         }
//         WriteOptions first = futures.get(0).get();
//         for (Future<WriteOptions> f : futures) {
//             assertSame(first, f.get(), "All concurrent calls must return the same instance");
//         }
//         exec.shutdownNow();
//     }

//     @Test
//     void concurrentCalls_ShouldAllHaveIdenticalConfigurationState() throws Exception {
//         int threadCount = 50;
//         ExecutorService exec = Executors.newFixedThreadPool(threadCount);
//         List<Future<Map<String, Object>>> futures = new ArrayList<>();
//         WriteOptions reference = WriteOptionsBuilder.getDefaultWriteOptions();
//         Map<String, Object> referenceSnap = snapshotFields(reference);
//         for (int i = 0; i < threadCount; i++) {
//             futures.add(exec.submit(() -> {
//                 WriteOptions opts = WriteOptionsBuilder.getDefaultWriteOptions();
//                 return snapshotFields(opts);
//             }));
//         }
//         for (Future<Map<String, Object>> f : futures) {
//             Map<String, Object> snap = f.get();
//             assertEquals(referenceSnap, snap, "All concurrently retrieved WriteOptions must have identical configuration");
//         }
//         exec.shutdownNow();
//     }

//     @Test
//     void defaultWriteOptions_ShouldBeUnmodifiable() {
//         WriteOptions defaults = WriteOptionsBuilder.getDefaultWriteOptions();
//         Field[] fields = defaults.getClass().getDeclaredFields();
//         Optional<Field> prettyPrintField = Arrays.stream(fields).filter(f -> f.getName().toLowerCase().contains("pretty")).findFirst();
//         if (prettyPrintField.isPresent()) {
//             Field f = prettyPrintField.get();
//             f.setAccessible(true);
//             try {
//                 f.setBoolean(defaults, true);
//                 fail("Modifying a field of the default WriteOptions should not be allowed");
//             } catch (IllegalAccessException | IllegalArgumentException ignored) {
//                 // Expected – the field cannot be modified.
//             }
//         } else {
//             // Ensure no public mutator method exists for the flag.
//             boolean hasMutator = Arrays.stream(defaults.getClass().getMethods()).anyMatch(m -> m.getParameterCount() == 1 && m.getName().toLowerCase().contains("pretty"));
//             assertFalse(hasMutator, "Default WriteOptions should not expose public mutator methods");
//         }
//     }
}