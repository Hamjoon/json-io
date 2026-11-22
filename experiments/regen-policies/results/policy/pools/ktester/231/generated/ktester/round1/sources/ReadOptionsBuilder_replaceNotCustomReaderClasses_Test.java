package com.cedarsoftware.io;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.LinkedHashMap;
import java.util.HashMap;
// <-- added import
import java.util.AbstractCollection;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_replaceNotCustomReaderClasses_Test {

    // Dummy classes used only for testing the not‑custom‑reader logic
    static class DummyOne {
    }

    static class DummyTwo {
    }

    static class DummyThree {
    }

    /**
     * Verify that {@code replaceNotCustomReaderClasses} correctly replaces the internal
     * {@code notCustomReadClasses} set with the supplied collection.
     */
    @Test
    void testReplaceNotCustomReaderClassesReplacesSet() {
        // Arrange: a collection containing two dummy classes
        List<Class<?>> notCustom = new ArrayList<>();
        notCustom.add(DummyOne.class);
        notCustom.add(DummyTwo.class);
        // Act: build options using the method under test
        ReadOptions options = new ReadOptionsBuilder().replaceNotCustomReaderClasses(notCustom).build();
        // Assert: both classes are now reported as not‑custom reader classes
        assertTrue(options.isNotCustomReaderClass(DummyOne.class), "DummyOne should be marked as not‑custom reader class");
        assertTrue(options.isNotCustomReaderClass(DummyTwo.class), "DummyTwo should be marked as not‑custom reader class");
        // A class that was not supplied must not be marked
        assertFalse(options.isNotCustomReaderClass(DummyThree.class), "DummyThree should NOT be marked as not‑custom reader class");
    }

    /**
     * Ensure that a previous set of not‑custom reader classes is cleared
     * when {@code replaceNotCustomReaderClasses} is invoked.
     */
    @Test
    void testReplaceClearsPreviousEntries() {
        // Arrange: start with a builder that already contains DummyOne via addNotCustomReaderClass
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addNotCustomReaderClass(DummyOne.class);
        // Verify the initial state before replacement
        ReadOptions beforeReplace = builder.build();
        assertTrue(beforeReplace.isNotCustomReaderClass(DummyOne.class), "DummyOne should be present before replacement");
        // Act: replace with a collection that only contains DummyTwo
        Collection<Class<?>> replacement = Collections.singleton(DummyTwo.class);
        ReadOptions options = builder.replaceNotCustomReaderClasses(replacement).build();
        // Assert: DummyOne has been removed, DummyTwo added
        assertFalse(options.isNotCustomReaderClass(DummyOne.class), "DummyOne should have been cleared after replacement");
        assertTrue(options.isNotCustomReaderClass(DummyTwo.class), "DummyTwo should be present after replacement");
    }

    /**
     * An empty collection should result in an empty not‑custom‑reader set.
     */
    @Test
    void testReplaceWithEmptyCollectionClearsSet() {
        // Arrange: builder with a pre‑existing entry
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addNotCustomReaderClass(DummyOne.class);
        // Act: replace with an empty collection
        ReadOptions options = builder.replaceNotCustomReaderClasses(Collections.emptyList()).build();
        // Assert: the set is empty
        assertFalse(options.isNotCustomReaderClass(DummyOne.class), "DummyOne should be cleared when replacing with an empty collection");
        assertFalse(options.isNotCustomReaderClass(DummyTwo.class), "DummyTwo should not be present after replacing with an empty collection");
    }

    @Test
    void testReplaceNotCustomReaderClassesBasicFunctionality() {
        // Arrange
        List<Class<?>> notCustom = new ArrayList<>();
        notCustom.add(ArrayList.class);
        notCustom.add(HashMap.class);
        // Act
        ReadOptions options = new ReadOptionsBuilder().replaceNotCustomReaderClasses(notCustom).build();
        // Assert
        assertTrue(options.isNotCustomReaderClass(ArrayList.class), "ArrayList should be marked as not‑custom reader class");
        assertTrue(options.isNotCustomReaderClass(HashMap.class), "HashMap should be marked as not‑custom reader class");
        assertFalse(options.isNotCustomReaderClass(LinkedHashMap.class), "LinkedHashMap should NOT be marked as not‑custom reader class");
    }

    @Test
    void testReplaceNotCustomReaderClassesDuplicates() {
        // Arrange: duplicate entry for ArrayList
        List<Class<?>> notCustom = Arrays.asList(ArrayList.class, ArrayList.class);
        // Act
        ReadOptions options = new ReadOptionsBuilder().replaceNotCustomReaderClasses(notCustom).build();
        // Assert: the set contains the class only once (no NPE, no duplicate side‑effects)
        assertTrue(options.isNotCustomReaderClass(ArrayList.class), "ArrayList should be present even when supplied twice");
        assertFalse(options.isNotCustomReaderClass(HashMap.class), "HashMap should NOT be present");
    }

    @Test
    void testReplaceNotCustomReaderClassesNullCollectionThrowsNPE() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> builder.replaceNotCustomReaderClasses(null), "Passing null should result in NullPointerException");
    }

    @Test
    void testReplaceNotCustomReaderClassesCollectionWithNullElementThrowsNPE() {
        // Arrange: collection contains a null element
        List<Class<?>> listWithNull = new ArrayList<>();
        listWithNull.add(ArrayList.class);
        listWithNull.add(null);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> builder.replaceNotCustomReaderClasses(listWithNull), "Collection containing null element should cause NullPointerException");
    }

    @Test
    void testReplaceNotCustomReaderClassesFluentReturn() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        List<Class<?>> notCustom = Collections.singletonList(ArrayList.class);
        // Act
        ReadOptionsBuilder returned = builder.replaceNotCustomReaderClasses(notCustom);
        // Assert: the same instance is returned to allow method chaining
        assertSame(builder, returned, "Method should return 'this' for fluent chaining");
    }

    @Test
    void testReplaceNotCustomReaderClassesUnmodifiableCollection() {
        // Arrange: an unmodifiable set containing LinkedHashMap.class
        Set<Class<?>> modifiable = new HashSet<>(Arrays.asList(LinkedHashMap.class));
        Set<Class<?>> unmodifiable = Collections.unmodifiableSet(modifiable);
        // Act
        ReadOptions options = new ReadOptionsBuilder().replaceNotCustomReaderClasses(unmodifiable).build();
        // Assert
        assertTrue(options.isNotCustomReaderClass(LinkedHashMap.class), "LinkedHashMap should be recognized even when supplied via an unmodifiable collection");
    }

    @Test
    void testReplaceNotCustomReaderClassesIteratorThrowsRuntimeException() {
        // Arrange: custom collection whose iterator throws RuntimeException on first next()
        Collection<Class<?>> badCollection = new AbstractCollection<Class<?>>() {

            @Override
            public Iterator<Class<?>> iterator() {
                return new Iterator<Class<?>>() {

                    private boolean first = true;

                    @Override
                    public boolean hasNext() {
                        return first;
                    }

                    @Override
                    public Class<?> next() {
                        if (first) {
                            first = false;
                            throw new RuntimeException("iterator failure");
                        }
                        throw new java.util.NoSuchElementException();
                    }
                };
            }

            @Override
            public int size() {
                return 1;
            }
        };
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Act & Assert: the RuntimeException from the iterator should propagate
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.replaceNotCustomReaderClasses(badCollection), "RuntimeException from iterator should be propagated");
        assertEquals("iterator failure", thrown.getMessage());
    }
}
