package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class WriteOptionsBuilder_setNotCustomWrittenClasses_Test {

    private WriteOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test to avoid cross‑test contamination
        builder = new WriteOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; builder is garbage‑collected after each test
        builder = null;
    }

    @Test
    void setNotCustomWrittenClasses_replacesExistingEntries() {
        // GIVEN – a builder that already has a not‑custom‑written class
        builder.addNotCustomWrittenClass(Object.class);
        assertTrue(builder.build().isNotCustomWrittenClass(Object.class), "Pre‑condition failed: Object should be registered as not‑custom‑written");
        // WHEN – we replace the collection with a new one
        Collection<Class<?>> newSet = Arrays.asList(String.class, Integer.class);
        builder.setNotCustomWrittenClasses(newSet);
        // THEN – only the new classes are present
        WriteOptions options = builder.build();
        assertTrue(options.isNotCustomWrittenClass(String.class), "String should be in the not‑custom list");
        assertTrue(options.isNotCustomWrittenClass(Integer.class), "Integer should be in the not‑custom list");
        assertFalse(options.isNotCustomWrittenClass(Object.class), "Object should have been removed");
    }

    @Test
    void setNotCustomWrittenClasses_acceptsEmptyCollection() {
        // GIVEN – a builder with some existing entries
        builder.addNotCustomWrittenClass(Double.class);
        assertTrue(builder.build().isNotCustomWrittenClass(Double.class));
        // WHEN – an empty collection is supplied
        builder.setNotCustomWrittenClasses(Collections.emptyList());
        // THEN – the internal set is cleared
        WriteOptions options = builder.build();
        assertFalse(options.isNotCustomWrittenClass(Double.class), "Existing entry should be cleared");
        // also verify that the internal set is indeed empty
        // (no public API to retrieve the whole set, so we check a couple of typical classes)
        assertFalse(options.isNotCustomWrittenClass(String.class));
        assertFalse(options.isNotCustomWrittenClass(Integer.class));
    }

    @Test
    void setNotCustomWrittenClasses_allowsNullElementsInCollection() {
        // The implementation does not explicitly guard against nulls, but the contract of the
        // builder expects a collection of Class objects. We verify that a null element is ignored
        // rather than causing a NPE during later checks.
        Collection<Class<?>> withNull = new ArrayList<>();
        withNull.add(null);
        withNull.add(Long.class);
        // WHEN
        builder.setNotCustomWrittenClasses(withNull);
        // THEN – the non‑null class is stored, null does not cause a failure
        WriteOptions options = builder.build();
        assertTrue(options.isNotCustomWrittenClass(Long.class), "Long should be stored");
        // The null entry cannot be queried; we simply ensure no exception was thrown.
    }

    @Test
    void setNotCustomWrittenClasses_nullCollection_throwsNPE() {
        // Passing a null collection should cause a NullPointerException because
        // addAll(null) is invoked inside the method.
        assertThrows(NullPointerException.class, () -> builder.setNotCustomWrittenClasses(null), "Expected NullPointerException when null collection is supplied");
    }

    @Test
    void setNotCustomWrittenClasses_duplicateEntries_areDeduped() throws Exception {
        // GIVEN – a collection containing duplicate class entries
        Collection<Class<?>> duplicate = Arrays.asList(Integer.class, Integer.class, Long.class);
        builder.setNotCustomWrittenClasses(duplicate);
        // WHEN – we inspect the internal Set via reflection
        Set<Class<?>> internalSet = getNotCustomWrittenSetViaReflection(builder);
        // THEN – the Set contains only unique classes and its size is 2
        assertEquals(2, internalSet.size(), "Duplicate entries should not increase the size of the internal Set");
        assertTrue(internalSet.contains(Integer.class));
        assertTrue(internalSet.contains(Long.class));
    }

    @Test
    void setNotCustomWrittenClasses_fluentReturn() {
        // Verify that the method follows the fluent API pattern.
        Collection<Class<?>> classes = Collections.singletonList(String.class);
        WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(classes);
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
    }

    @Test
    void setNotCustomWrittenClasses_secondCallReplacesPrevious() {
        // First call adds String
        builder.addNotCustomWrittenClass(String.class);
        assertTrue(builder.build().isNotCustomWrittenClass(String.class));
        // Second call replaces with ArrayList
        builder.setNotCustomWrittenClasses(Collections.singletonList(ArrayList.class));
        WriteOptions options = builder.build();
        assertTrue(options.isNotCustomWrittenClass(ArrayList.class), "ArrayList should be present after replacement");
        assertFalse(options.isNotCustomWrittenClass(String.class), "String should have been removed after replacement");
    }

    /* --------------------------------------------------------------------- *
     * Helper method to access the private Set<Class<?>> notCustomWrittenClasses *
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private Set<Class<?>> getNotCustomWrittenSetViaReflection(WriteOptionsBuilder builder) throws Exception {
        // Access the private field 'options' inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        // Access the private field 'notCustomWrittenClasses' inside DefaultWriteOptions
        Field setField = defaultOptions.getClass().getDeclaredField("notCustomWrittenClasses");
        setField.setAccessible(true);
        return (Set<Class<?>>) setField.get(defaultOptions);
    }
}
