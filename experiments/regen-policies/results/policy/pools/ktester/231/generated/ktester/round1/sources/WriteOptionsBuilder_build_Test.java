package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static org.mockito.Mockito.*;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.jupiter.api.function.Executable;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_build_Test {

    @Mock
    private AccessorFactory mockAccessorFactory;

    @Mock
    private FieldFilter mockFieldFilter;

    @Mock
    private MethodFilter mockMethodFilter;

    @Mock
    private JsonWriter.JsonClassWriter mockWriter;

    /**
     * Simple POJO used for accessor tests.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Verify that the maps returned by {@link WriteOptions} are immutable.
     */
    @Test
    void buildReturnsUnmodifiableAliasMap() {
        WriteOptions opts = new WriteOptionsBuilder().aliasTypeName(String.class, "Str").build();
        // The map returned by aliases() must be unmodifiable.
        assertThrows(UnsupportedOperationException.class, () -> opts.aliases().put("X", "Y"));
    }

    /**
     * Verify that the {@code Set} returned by {@code getIncludedFields} is unmodifiable.
     */
    @Test
    void buildReturnsUnmodifiableIncludedFieldSet() {
        WriteOptions opts = new WriteOptionsBuilder().addIncludedField(Example.class, "value").build();
        Set<String> included = opts.getIncludedFields(Example.class);
        assertThrows(UnsupportedOperationException.class, () -> included.add("other"));
    }

    /**
     * Verify that the {@code Set} returned by {@code getExcludedFields} is unmodifiable.
     */
    @Test
    void buildReturnsUnmodifiableExcludedFieldSet() {
        WriteOptions opts = new WriteOptionsBuilder().addExcludedField(Example.class, "value").build();
        Set<String> excluded = opts.getExcludedFields(Example.class);
        assertThrows(UnsupportedOperationException.class, () -> excluded.add("other"));
    }

    /**
     * After {@code build()} the builder should no longer be able to modify its internal
     * collections – attempts to add more configuration will throw {@link UnsupportedOperationException}.
     */
    @Test
    void builderCannotBeModifiedAfterBuild() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(Example.class, "value");
        // Build the immutable WriteOptions instance.
        WriteOptions built = builder.build();
        // Any further mutating call on the builder must fail because the underlying
        // collections have been wrapped as unmodifiable views.
        assertThrows(UnsupportedOperationException.class, () -> builder.addIncludedField(Example.class, "other"));
        assertThrows(UnsupportedOperationException.class, () -> builder.addExcludedField(Example.class, "other"));
        assertThrows(UnsupportedOperationException.class, () -> builder.aliasTypeName(String.class, "Str"));
    }

    /**
     * Ensure that the caches are cleared during {@code build()} – the first call to
     * {@code getAccessorsForClass} after a build must succeed and produce a non‑empty list.
     * (We cannot inspect the cache directly, but the call must not throw.)
     */
    @Test
    void buildClearsCachesAndAccessorsCanBeGenerated() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();
        // This call forces the builder to (re)create the accessor list for Example.
        // If caches were not cleared correctly, a stale state could cause an exception.
        assertDoesNotThrow(() -> {
            // The accessor list must contain at least one accessor for the field "value".
            assertFalse(opts.getAccessorsForClass(Example.class).isEmpty(), "Accessor list should not be empty after build");
        });
    }

    /**
     * Verify that after {@code build()} every mutating builder method throws
     * {@link UnsupportedOperationException}.  The test covers all builder
     * mutation methods listed in the JSON test cases.
     */
    @Test
    void allBuilderMutationMethodsBecomeImmutableAfterBuild() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(Example.class, "value").addExcludedField(Example.class, "value").aliasTypeName(String.class, "Str").addCustomOption("opt", "val").addCustomWrittenClass(Example.class, mockWriter).addAccessorFactory("factory", mockAccessorFactory).addFieldFilter("fieldFilter", mockFieldFilter).addMethodFilter("methodFilter", mockMethodFilter).addNonReferenceableClass(Example.class).addNotCustomWrittenClass(Example.class).addNonStandardGetter(Example.class, "value", "getValue").addCustomWrittenClasses(Collections.singletonMap(Example.class, mockWriter)).addExcludedFields(Example.class, Collections.singleton("value")).addIncludedFields(Example.class, Collections.singleton("value")).addCustomWrittenClasses(new HashMap<>()).addCustomOption("another", "value").addNamedMethodFilter("named", Example.class, "getValue").removeAccessorFactory("factory").removeAliasTypeNamesMatching(".*").removeFieldFilter("fieldFilter").removeMethodFilter("methodFilter");
        // Build – this should seal the builder.
        builder.build();
        List<Executable> mutatingCalls = List.of(// single‑item mutation methods
        () -> builder.addIncludedField(Example.class, "other"), () -> builder.addExcludedField(Example.class, "other"), () -> builder.aliasTypeName(String.class, "Other"), () -> builder.addCustomOption("newKey", "newVal"), () -> builder.addCustomWrittenClass(Example.class, mockWriter), () -> builder.addAccessorFactory("newFactory", mockAccessorFactory), () -> builder.addFieldFilter("newFieldFilter", mockFieldFilter), () -> builder.addMethodFilter("newMethodFilter", mockMethodFilter), () -> builder.addNonReferenceableClass(Example.class), () -> builder.addNotCustomWrittenClass(Example.class), () -> builder.addNonStandardGetter(Example.class, "value", "getValue"), () -> builder.addCustomWrittenClasses(Collections.singletonMap(Example.class, mockWriter)), () -> builder.addExcludedFields(Example.class, Collections.singleton("other")), () -> builder.addIncludedFields(Example.class, Collections.singleton("other")), () -> builder.addCustomWrittenClasses(new HashMap<>()), () -> builder.addNamedMethodFilter("newNamed", Example.class, "toString"), // removal methods
        () -> builder.removeAccessorFactory("factory"), () -> builder.removeAliasTypeNamesMatching(".*Alias"), () -> builder.removeFieldFilter("fieldFilter"), () -> builder.removeMethodFilter("methodFilter"));
        // All mutating calls must throw UnsupportedOperationException.
        for (Executable exec : mutatingCalls) {
            assertThrows(UnsupportedOperationException.class, exec, "Expected UnsupportedOperationException after build() for mutating call: " + exec);
        }
    }

    /**
     * Ensure that {@code build()} clears the internal caches {@code classMetaCache}
     * and {@code accessorsCache}.  The test populates the caches first, then
     * verifies they are empty after the build.
     */
    @Test
    void buildClearsInternalCaches() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(Example.class, "value").addCustomOption("opt", "val").addCustomWrittenClass(Example.class, mockWriter).addAccessorFactory("factory", mockAccessorFactory);
        // Access the private 'options' field inside the builder.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        // Populate caches by invoking the two private methods on the options instance.
        Method deepFieldsMethod = options.getClass().getDeclaredMethod("getDeepDeclaredFields", Class.class);
        deepFieldsMethod.setAccessible(true);
        deepFieldsMethod.invoke(options, Example.class);
        Method accessorsMethod = options.getClass().getDeclaredMethod("getAccessorsForClass", Class.class);
        accessorsMethod.setAccessible(true);
        accessorsMethod.invoke(options, Example.class);
        // Verify caches are non‑empty before build.
        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        Map<?, ?> classMetaCacheBefore = (Map<?, ?>) classMetaCacheField.get(options);
        assertFalse(classMetaCacheBefore.isEmpty(), "classMetaCache should contain entries before build");
        Field accessorsCacheField = options.getClass().getDeclaredField("accessorsCache");
        accessorsCacheField.setAccessible(true);
        Map<?, ?> accessorsCacheBefore = (Map<?, ?>) accessorsCacheField.get(options);
        assertFalse(accessorsCacheBefore.isEmpty(), "accessorsCache should contain entries before build");
        // Perform the build – this should clear the caches.
        builder.build();
        // After build the caches must be empty.
        Map<?, ?> classMetaCacheAfter = (Map<?, ?>) classMetaCacheField.get(options);
        Map<?, ?> accessorsCacheAfter = (Map<?, ?>) accessorsCacheField.get(options);
        assertTrue(classMetaCacheAfter.isEmpty(), "classMetaCache should be empty after build");
        assertTrue(accessorsCacheAfter.isEmpty(), "accessorsCache should be empty after build");
    }

    /**
     * Verify that calling {@code build()} multiple times on the same builder
     * returns the exact same {@link WriteOptions} instance.
     */
    @Test
    void successiveBuildCallsReturnSameInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addIncludedField(Example.class, "value");
        WriteOptions first = builder.build();
        WriteOptions second = builder.build();
        assertSame(first, second, "Multiple calls to build() must return the same WriteOptions instance");
    }

    /**
     * Additional verification that the maps exposed via {@link WriteOptions}
     * are immutable – this time for the {@code aliases()} map (already covered
     * but kept for completeness) and the {@code customOptions} map via the
     * builder's internal view.
     */
    @Test
    void writeOptionsExposesImmutableAliasAndCustomOptionMaps() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().aliasTypeName(String.class, "Str").addCustomOption("myKey", "myValue");
        WriteOptions opts = builder.build();
        // Alias map is unmodifiable (already tested, but we assert again here).
        assertThrows(UnsupportedOperationException.class, () -> opts.aliases().put("X", "Y"));
        // Custom options are not directly exposed, but we can retrieve a value.
        // Attempting to modify via the builder after build must fail.
        assertThrows(UnsupportedOperationException.class, () -> builder.addCustomOption("anotherKey", "anotherValue"));
    }
}
