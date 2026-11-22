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

    /**
     * Helper that uses reflection to obtain the size of the private
     * {@code notCustomWrittenClasses} set inside {@link WriteOptionsBuilder.DefaultWriteOptions}.
     */
    private int getNotCustomWrittenClassesSetSize(WriteOptionsBuilder builder) throws Exception {
        // Access the private 'options' field of WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        // Access the private 'notCustomWrittenClasses' field of DefaultWriteOptions
        Field setField = defaultOptions.getClass().getDeclaredField("notCustomWrittenClasses");
        setField.setAccessible(true);
        Set<?> set = (Set<?>) setField.get(defaultOptions);
        return set.size();
    }

    @Test
    void setNotCustomWrittenClassesAddsAllProvidedClasses() {
        // GIVEN
        Collection<Class<?>> notCustom = Arrays.asList(String.class, Integer.class, Date.class);
        // WHEN
        WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(notCustom);
        WriteOptions opts = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance (fluent API)");
        assertTrue(opts.isNotCustomWrittenClass(String.class), "String should be marked as not‑custom‑written");
        assertTrue(opts.isNotCustomWrittenClass(Integer.class), "Integer should be marked as not‑custom‑written");
        assertTrue(opts.isNotCustomWrittenClass(Date.class), "Date should be marked as not‑custom‑written");
        // A class not in the collection must not be marked
        assertFalse(opts.isNotCustomWrittenClass(List.class), "List should NOT be marked as not‑custom‑written");
    }

    @Test
    void setNotCustomWrittenClassesReplacesPreviousValues() {
        // GIVEN first collection
        Collection<Class<?>> first = Collections.singletonList(String.class);
        builder.setNotCustomWrittenClasses(first);
        // WHEN second collection replaces the first
        Collection<Class<?>> second = Collections.singletonList(Date.class);
        builder.setNotCustomWrittenClasses(second);
        WriteOptions opts = builder.build();
        // THEN
        assertTrue(opts.isNotCustomWrittenClass(Date.class), "Date should be present after replacement");
        assertFalse(opts.isNotCustomWrittenClass(String.class), "String should have been cleared after replacement");
    }

    @Test
    void setNotCustomWrittenClassesWithEmptyCollectionClearsAll() {
        // GIVEN a non‑empty initial set
        builder.setNotCustomWrittenClasses(Arrays.asList(String.class, Integer.class));
        // WHEN an empty collection is supplied
        builder.setNotCustomWrittenClasses(Collections.emptyList());
        WriteOptions opts = builder.build();
        // THEN no class should be marked as not‑custom‑written
        assertFalse(opts.isNotCustomWrittenClass(String.class));
        assertFalse(opts.isNotCustomWrittenClass(Integer.class));
    }

    /**
     * Passing a {@code null} collection must result in a {@link NullPointerException}.
     */
    @Test
    void setNotCustomWrittenClassesNullCollectionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.setNotCustomWrittenClasses(null), "Calling with null should throw NullPointerException");
    }

    /**
     * A collection that contains {@code null} as an element should also trigger a {@link NullPointerException}.
     */
    @Test
    void setNotCustomWrittenClassesCollectionWithNullElementThrowsNPE() {
        Collection<Class<?>> collectionWithNull = new ArrayList<>();
        collectionWithNull.add(String.class);
        // deliberate null element
        collectionWithNull.add(null);
        assertThrows(NullPointerException.class, () -> builder.setNotCustomWrittenClasses(collectionWithNull), "Collection containing null element should throw NullPointerException");
    }

    /**
     * A raw collection that contains an element of the wrong type (e.g., an {@code Integer})
     * must cause a {@link ClassCastException} when {@code addAll} tries to cast it to {@code Class}.
     */
    @Test
    @SuppressWarnings("unchecked")
    void setNotCustomWrittenClassesCollectionWithWrongElementTypeThrowsCCE() {
        // Create a raw collection mixing Class and non‑Class objects
        Collection raw = new ArrayList();
        raw.add(String.class);
        // not a Class instance
        raw.add(123);
        assertThrows(ClassCastException.class, () -> builder.setNotCustomWrittenClasses(raw), "Collection containing non‑Class element should throw ClassCastException");
    }

    /**
     * Duplicate entries in the supplied collection must result in a set that contains the class only once.
     */
    @Test
    void setNotCustomWrittenClassesWithDuplicatesKeepsSingleEntry() throws Exception {
        // GIVEN a collection with the same class repeated several times
        Collection<Class<?>> dupes = Arrays.asList(Date.class, Date.class, Date.class);
        // WHEN
        builder.setNotCustomWrittenClasses(dupes);
        WriteOptions opts = builder.build();
        // THEN the class is present
        assertTrue(opts.isNotCustomWrittenClass(Date.class), "Date should be present after adding duplicates");
        // AND the internal set size is exactly 1 (no duplicates)
        int size = getNotCustomWrittenClassesSetSize(builder);
        assertEquals(1, size, "Internal notCustomWrittenClasses set should contain exactly one entry");
    }

    /**
     * The method must return the same builder instance to support fluent chaining.
     */
    @Test
    void setNotCustomWrittenClassesReturnsSameBuilderInstance() {
        WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(Collections.singletonList(Boolean.class));
        assertSame(builder, returned, "Fluent API contract violated – different instance returned");
    }
}
