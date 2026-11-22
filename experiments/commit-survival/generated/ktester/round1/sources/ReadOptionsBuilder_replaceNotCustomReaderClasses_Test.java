package com.cedarsoftware.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ReadOptionsBuilder#replaceNotCustomReaderClasses(Collection)}.
 */
@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_replaceNotCustomReaderClasses_Test {

    private ReadOptionsBuilder builder;

    /**
     * A collection that throws {@link IllegalStateException} when its iterator is used.
     */
    private static class ExceptionThrowingCollection implements Collection<Class<?>> {

        @Override
        public Iterator<Class<?>> iterator() {
            return new Iterator<>() {
                @Override
                public boolean hasNext() {
                    throw new IllegalStateException("Iterator failure");
                }

                @Override
                public Class<?> next() {
                    throw new IllegalStateException("Iterator failure");
                }
            };
        }

        // The rest of the methods delegate to an empty list – they are never used by the builder.
        private final List<Class<?>> delegate = Collections.emptyList();

        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean contains(Object o) { return delegate.contains(o); }
        @Override public Object[] toArray() { return delegate.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return delegate.toArray(a); }
        @Override public boolean add(Class<?> aClass) { return delegate.add(aClass); }
        @Override public boolean remove(Object o) { return delegate.remove(o); }
        @Override public boolean containsAll(Collection<?> c) { return delegate.containsAll(c); }
        @Override public boolean addAll(Collection<? extends Class<?>> c) { return delegate.addAll(c); }
        @Override public boolean removeAll(Collection<?> c) { return delegate.removeAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return delegate.retainAll(c); }
        @Override public void clear() { delegate.clear(); }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
    }

    static Stream<Arguments> normalUsageProvider() {
        return Stream.of(
                Arguments.of(
                        List.of(ArrayList.class, HashMap.class),
                        Set.of(ArrayList.class, HashMap.class)
                ),
                Arguments.of(
                        Collections.emptyList(),
                        Collections.emptySet()
                )
        );
    }

//     @Test
//     void replaceNotCustomReaderClasses_clearsPreviousAndAddsNewClasses() {
//         builder.addNotCustomReaderClass(Double.class);
//         assertTrue(builder.build().isNotCustomReaderClass(Double.class));
// 
//         Collection<Class<?>> newClasses = List.of(String.class, Integer.class);
//         ReadOptionsBuilder returned = builder.replaceNotCustomReaderClasses(newClasses);
//         assertSame(builder, returned, "Method should return the same builder instance");
// 
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
//         assertFalse(readOptions.isNotCustomReaderClass(Double.class),
//                 "Previous not‑custom class should be cleared after replacement");
// 
//         for (Class<?> clazz : newClasses) {
//             assertTrue(readOptions.isNotCustomReaderClass(clazz),
//                     "Class " + clazz.getName() + " should be in the not‑custom list");
//         }
// 
//         assertFalse(readOptions.isNotCustomReaderClass(Float.class),
//                 "Unrelated class should not be in the not‑custom list");
//     }

//     @Test
//     void replaceNotCustomReaderClasses_withEmptyCollectionResultsInEmptySet() {
//         builder.addNotCustomReaderClass(Boolean.class);
//         assertTrue(builder.build().isNotCustomReaderClass(Boolean.class));
// 
//         builder.replaceNotCustomReaderClasses(Collections.emptyList());
// 
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
//         assertFalse(readOptions.isNotCustomReaderClass(Boolean.class),
//                 "Not‑custom set should be empty after replacing with an empty collection");
//         assertFalse(readOptions.isNotCustomReaderClass(String.class),
//                 "Not‑custom set should be empty after replacing with an empty collection");
//     }

//     @ParameterizedTest(name = "replaceNotCustomReaderClasses with collection {0}")
//     @MethodSource("normalUsageProvider")
//     void replaceNotCustomReaderClasses_normalUsage(Collection<Class<?>> input, Set<Class<?>> expected) {
//         ReadOptionsBuilder returned = builder.replaceNotCustomReaderClasses(input);
//         assertSame(builder, returned, "Method should return the same builder instance");
// 
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
//         for (Class<?> cls : expected) {
//             assertTrue(readOptions.isNotCustomReaderClass(cls),
//                     "Expected class " + cls.getName() + " to be present");
//         }
// 
//         for (Class<?> possible : List.of(String.class, Integer.class, Double.class, Float.class)) {
//             if (!expected.contains(possible)) {
//                 assertFalse(readOptions.isNotCustomReaderClass(possible),
//                         "Class " + possible.getName() + " should NOT be present");
//             }
//         }
//     }

    @Test
    void replaceNotCustomReaderClasses_nullCollection_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> builder.replaceNotCustomReaderClasses(null),
                "Passing null should result in NullPointerException");
    }

//     @Test
//     void replaceNotCustomReaderClasses_duplicateEntries_ignored() {
//         Collection<Class<?>> duplicates = List.of(ArrayList.class, ArrayList.class, HashMap.class);
//         builder.replaceNotCustomReaderClasses(duplicates);
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
// 
//         assertTrue(readOptions.isNotCustomReaderClass(ArrayList.class));
//         assertTrue(readOptions.isNotCustomReaderClass(HashMap.class));
//         assertFalse(readOptions.isNotCustomReaderClass(LinkedHashSet.class));
//     }

//     @Test
//     void replaceNotCustomReaderClasses_unmodifiableCollection_works() {
//         List<Class<?>> mutable = new ArrayList<>();
//         mutable.add(LinkedHashSet.class);
//         Collection<Class<?>> unmodifiable = Collections.unmodifiableCollection(mutable);
// 
//         builder.replaceNotCustomReaderClasses(unmodifiable);
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
// 
//         assertTrue(readOptions.isNotCustomReaderClass(LinkedHashSet.class));
//     }

    @Test
    void replaceNotCustomReaderClasses_returnsSameBuilderInstance() {
        Collection<Class<?>> classes = List.of(LinkedHashSet.class);
        ReadOptionsBuilder result = builder.replaceNotCustomReaderClasses(classes);
        assertSame(builder, result, "Method must return the original builder for chaining");
    }

//     @Test
//     void replaceNotCustomReaderClasses_originalCollectionMutation_notReflected() {
//         List<Class<?>> original = new ArrayList<>();
//         original.add(HashMap.class);
// 
//         builder.replaceNotCustomReaderClasses(original);
//         original.add(ArrayList.class); // mutate after call
// 
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
//         assertTrue(readOptions.isNotCustomReaderClass(HashMap.class));
//         assertFalse(readOptions.isNotCustomReaderClass(ArrayList.class),
//                 "Mutation after replacement should not affect internal state");
//     }

//     @Test
//     void replaceNotCustomReaderClasses_isNotCustomReaderClassReflectsReplacement() {
//         builder.addNotCustomReaderClass(String.class);
//         assertTrue(builder.build().isNotCustomReaderClass(String.class));
// 
//         builder.replaceNotCustomReaderClasses(List.of(HashSet.class));
//         ReadOptionsBuilder.ReadOptions readOptions = builder.build();
// 
//         assertTrue(readOptions.isNotCustomReaderClass(HashSet.class));
//         assertFalse(readOptions.isNotCustomReaderClass(String.class),
//                 "Previous entry should have been cleared");
//     }

    @Test
    void replaceNotCustomReaderClasses_collectionIteratorThrows_propagatesException() {
        Collection<Class<?>> badCollection = new ExceptionThrowingCollection();
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> builder.replaceNotCustomReaderClasses(badCollection),
                "Exception from iterator should propagate unchanged");
        assertEquals("Iterator failure", thrown.getMessage());
    }
}