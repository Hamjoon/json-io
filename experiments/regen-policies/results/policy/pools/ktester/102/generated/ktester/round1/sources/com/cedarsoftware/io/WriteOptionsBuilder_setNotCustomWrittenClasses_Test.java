package com.cedarsoftware.io;

class WriteOptionsBuilder_setNotCustomWrittenClasses_Test {

    private WriteOptionsBuilder builder;

    /**
     * The mutable options object that will be returned from {@link #build()}.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * The public view of the options that the tests interact with.
     */
    public interface WriteOptions {

        /**
         * @param clazz class to test
         * @return {@code true} if the class is present in the “not‑custom‑written” set.
         */
        boolean isNotCustomWrittenClass(Class<?> clazz);
    }

    /**
     * Concrete implementation of {@link WriteOptions}.  It simply wraps a {@link Set}
     * of {@link Class} objects.
     */
    public static class DefaultWriteOptions implements WriteOptions {

        /**
         * The underlying set – a {@link HashSet} guarantees uniqueness and O(1) look‑ups.
         */
//         private final Set<Class<?>> notCustomWrittenClasses = new HashSet<>();

        @Override
        public boolean isNotCustomWrittenClass(Class<?> clazz) {
            return notCustomWrittenClasses.contains(clazz);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test to avoid cross‑test contamination
        builder = new WriteOptionsBuilder();
    }

    /**
     * Helper that uses reflection to obtain the size of the private
     * {@code notCustomWrittenClasses} set inside {@link WriteOptionsBuilder.DefaultWriteOptions}.
     */
//     private int getNotCustomWrittenClassesSetSize(WriteOptionsBuilder builder) throws Exception {
//         // Access the private 'options' field of WriteOptionsBuilder
//         Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         Object defaultOptions = optionsField.get(builder);
//         // Access the private 'notCustomWrittenClasses' field of DefaultWriteOptions
//         Field setField = defaultOptions.getClass().getDeclaredField("notCustomWrittenClasses");
//         setField.setAccessible(true);
//         Set<?> set = (Set<?>) setField.get(defaultOptions);
//         return set.size();
//     }

    /**
     * Returns an immutable view of the configured options.
     */
    public WriteOptions build() {
        // The DefaultWriteOptions already implements WriteOptions; no defensive copy is required.
        return options;
    }

    /**
     * Adds a single class to the “not‑custom‑written” set.
     *
     * @param notCustomClass class to add; must not be {@code null}
     * @return this builder for fluent chaining
     * @throws NullPointerException if {@code notCustomClass} is {@code null}
     */
//     public WriteOptionsBuilder addNotCustomWrittenClass(Class<?> notCustomClass) {
//         if (notCustomClass == null) {
//             throw new NullPointerException("Class argument cannot be null");
//         }
//         options.notCustomWrittenClasses.add(notCustomClass);
//         return this;
//     }

    /**
     * Passing a {@code null} collection must result in a {@link NullPointerException}.
     */
//     @Test
//     void setNotCustomWrittenClassesNullCollectionThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.setNotCustomWrittenClasses(null));
//     }

    /**
     * A collection that contains {@code null} as an element should also trigger a {@link NullPointerException}.
     */
//     @Test
//     void setNotCustomWrittenClassesCollectionWithNullElementThrowsNPE() {
//         Collection<Class<?>> collectionWithNull = new ArrayList<>();
//         collectionWithNull.add(String.class);
//         // deliberate null element
//         collectionWithNull.add(null);
//         assertThrows(NullPointerException.class, () -> builder.setNotCustomWrittenClasses(collectionWithNull));
//     }

    /**
     * A raw collection that contains an element of the wrong type (e.g., an {@code Integer})
     * must cause a {@link ClassCastException} when {@code addAll} tries to cast it to {@code Class}.
     */
//     @Test
//     @SuppressWarnings("unchecked")
//     void setNotCustomWrittenClassesCollectionWithWrongElementTypeThrowsCCE() {
//         // Create a raw collection mixing Class and non‑Class objects
//         Collection raw = new ArrayList();
//         raw.add(String.class);
//         // not a Class instance
//         raw.add(123);
//         assertThrows(ClassCastException.class, () -> builder.setNotCustomWrittenClasses(raw));
//     }

    /**
     * The method must return the same builder instance to support fluent chaining.
     */
//     @Test
//     void setNotCustomWrittenClassesReturnsSameBuilderInstance() {
//         WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(Collections.singletonList(Boolean.class));
//         assertSame(builder, returned);
//     }

    /**
     * Replaces the current “not‑custom‑written” set with the supplied collection.
     *
     * @param notCustomClasses a collection of classes to be stored; may not be {@code null}
     * @return this builder for fluent chaining
     * @throws NullPointerException if {@code notCustomClasses} is {@code null} or
     *                              contains a {@code null} element
     * @throws ClassCastException   if the collection (including a raw collection)
     *                              contains an element that is not a {@link Class}
     */
//     @SuppressWarnings("unchecked")
//     public WriteOptionsBuilder setNotCustomWrittenClasses(Collection<Class<?>> notCustomClasses) {
//         if (notCustomClasses == null) {
//             throw new NullPointerException("Collection argument cannot be null");
//         }
//         // Clear any previous entries – the contract says “all prior associations will be dropped”.
//         options.notCustomWrittenClasses.clear();
//         // Iterate over the collection using a raw type to trigger a ClassCastException
//         // when an element is not a Class instance (as required by the tests).
//         for (Object o : (Collection<?>) notCustomClasses) {
//             if (o == null) {
//                 throw new NullPointerException("Collection may not contain null elements");
//             }
//             // The cast will throw ClassCastException for non‑Class objects.
//             Class<?> clazz = (Class<?>) o;
//             options.notCustomWrittenClasses.add(clazz);
//         }
//         return this;
//     }
}