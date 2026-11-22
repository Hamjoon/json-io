import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Resolver_getSealedSupplier_Test {

    /**
     * Mocked collaborators required by the Resolver constructor.
     */
    @Mock
//     private ReadOptions mockReadOptions;

    @Mock
//     private ReferenceTracker mockReferenceTracker;

    @Mock
//     private Converter mockConverter;

    /**
     * Concrete instance of the abstract Resolver used for testing.
     */
//     private Resolver resolverUnderTest;

//     class MyResolver extends Resolver {

//         MyResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

//         @Override
//         protected Object readWithFactoryIfExists(Object o, Type t) {
//             return null;
//         }

//         @Override
//         protected Object resolveArray(Type t, List<Object> l) {
//             return null;
//         }

//         @Override
//         protected void setArrayElement(Object a, int i, Object e) {
//             // no‑op
//         }

//         @Override
//         public <T> T toJavaObjects(JsonObject r, Type t) {
//             return null;
//         }

//         @Override
//         protected void traverseArray(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         protected void traverseCollection(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         public void traverseFields(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         public <T> T traverseJsonObject(JsonObject r) {
//             return null;
//         }

//         @Override
//         protected void traverseMap(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         protected void traverseObject(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         protected void traverseSpecificType(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         public boolean valueToTarget(JsonObject j) {
//             return false;
//         }

//         @Override
//         protected void cleanup() {
//             // no‑op
//         }

//         @Override
//         Object createInstance(JsonObject j) {
//             return null;
//         }

//         @Override
//         Object createInstanceUsingClassFactory(Class<?> c, JsonObject j) {
//             return null;
//         }

//         @Override
//         public Converter getConverter() {
//             return mockConverter;
//         }

//         @Override
//         public ReadOptions getReadOptions() {
//             return mockReadOptions;
//         }

//         @Override
//         public ReferenceTracker getReferences() {
//             return mockReferenceTracker;
//         }

//         @Override
//         public void push(JsonObject j) {
//             // no‑op
//         }
    }

    /**
     * Minimal concrete implementation of {@link Resolver}. All abstract
     * methods are stubbed with no‑op or {@code null} implementations because
     * the tests only exercise {@link Resolver#getSealedSupplier()}.
     */
//     private static class MinimalResolver extends Resolver {

//         MinimalResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

//         @Override
//         protected Object readWithFactoryIfExists(Object o, Type t) {
//             return null;
//         }

//         @Override
//         protected Object resolveArray(Type t, List<Object> l) {
//             return null;
//         }

//         @Override
//         protected void setArrayElement(Object a, int i, Object e) {
//             // no‑op
//         }

//         @Override
//         public <T> T toJavaObjects(JsonObject r, Type t) {
//             return null;
//         }

//         @Override
//         protected void traverseArray(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         protected void traverseCollection(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         public void traverseFields(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         public <T> T traverseJsonObject(JsonObject r) {
//             return null;
//         }

//         @Override
//         protected void traverseMap(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         protected void traverseObject(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         protected void traverseSpecificType(JsonObject j) {
//             // no‑op
//         }

//         @Override
//         public boolean valueToTarget(JsonObject j) {
//             return false;
//         }

//         @Override
//         protected void cleanup() {
//             // no‑op
//         }

//         @Override
//         Object createInstance(JsonObject j) {
//             return null;
//         }

//         @Override
//         Object createInstanceUsingClassFactory(Class<?> c, JsonObject j) {
//             return null;
//         }

//         @Override
//         public Converter getConverter() {
//             return mockConverter;
//         }

//         @Override
//         public ReadOptions getReadOptions() {
//             return mockReadOptions;
//         }

//         @Override
//         public ReferenceTracker getReferences() {
//             return mockReferenceTracker;
//         }

//         @Override
//         public void push(JsonObject j) {
//             // no‑op
//         }
    }

//     class MyResolver extends Resolver {

        MyResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Type t) {
            return null;
        }

        @Override
        protected Object resolveArray(Type t, List<Object> l) {
            return null;
        }

        @Override
        protected void setArrayElement(Object a, int i, Object e) {
            // no‑op
        }

        @Override
        public <T> T toJavaObjects(JsonObject r, Type t) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject j) {
            // no‑op
        }

        @Override
        protected void traverseCollection(JsonObject j) {
            // no‑op
        }

        @Override
        public void traverseFields(JsonObject j) {
            // no‑op
        }

        @Override
        public <T> T traverseJsonObject(JsonObject r) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject j) {
            // no‑op
        }

        @Override
        protected void traverseObject(JsonObject j) {
            // no‑op
        }

        @Override
        protected void traverseSpecificType(JsonObject j) {
            // no‑op
        }

        @Override
        public boolean valueToTarget(JsonObject j) {
            return false;
        }

        @Override
        protected void cleanup() {
            // no‑op
        }

        @Override
        Object createInstance(JsonObject j) {
            return null;
        }

        @Override
        Object createInstanceUsingClassFactory(Class<?> c, JsonObject j) {
            return null;
        }

        @Override
        public Converter getConverter() {
            return mockConverter;
        }

        @Override
        public ReadOptions getReadOptions() {
            return mockReadOptions;
        }

        @Override
        public ReferenceTracker getReferences() {
            return mockReferenceTracker;
        }

        @Override
        public void push(JsonObject j) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete resolver instance using the minimal implementation.
        resolverUnderTest = new MinimalResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        resolverUnderTest = null;
    }

//     @Test
//     void getSealedSupplier_ShouldReturnNonNullInstance() {
//         Resolver.SealedSupplier supplier = resolverUnderTest.getSealedSupplier();
//         assertNotNull(supplier, "Resolver#getSealedSupplier() must not return null");
//     }

//     @Test
//     void getSealedSupplier_ShouldReturnSameInstanceOnRepeatedCalls() {
//         Resolver.SealedSupplier first = resolverUnderTest.getSealedSupplier();
//         Resolver.SealedSupplier second = resolverUnderTest.getSealedSupplier();
//         assertSame(first, second, "Resolver#getSealedSupplier() should return the same instance on each call");
//     }

    /* --------------------------------------------------------------
    Reflection based manipulation tests
    --------------------------------------------------------------
     */
//     @Test
//     void getSealedSupplier_ReflectionReplaceWithCustomInstance() throws Exception {
//         Resolver.SealedSupplier custom = new Resolver.SealedSupplier() {
//         };
//         Field field = Resolver.class.getDeclaredField("sealedSupplier");
//         field.setAccessible(true);
//         field.set(resolverUnderTest, custom);
//         Resolver.SealedSupplier result = resolverUnderTest.getSealedSupplier();
//         assertSame(custom, result, "After reflection replacement, getSealedSupplier() must return the custom instance");
//     }

//     @Test
//     void getSealedSupplier_ReflectionSetToNullReturnsNull() throws Exception {
//         Field field = Resolver.class.getDeclaredField("sealedSupplier");
//         field.setAccessible(true);
//         field.set(resolverUnderTest, null);
//         Resolver.SealedSupplier result = resolverUnderTest.getSealedSupplier();
//         assertNull(result, "When the internal sealedSupplier field is null, getSealedSupplier() should return null");
//     }

    /* --------------------------------------------------------------
    Distinct resolver instances should have distinct suppliers
    --------------------------------------------------------------
     */
//     @Test
//     void getSealedSupplier_DistinctResolverInstances_ReturnDistinctSuppliers() {
//         Resolver secondResolver = new MinimalResolver(mockReadOptions, mockReferenceTracker, mockConverter);
//         Resolver.SealedSupplier first = resolverUnderTest.getSealedSupplier();
//         Resolver.SealedSupplier second = secondResolver.getSealedSupplier();
//         assertNotSame(first, second, "Different Resolver instances must have distinct SealedSupplier objects");
//     }

    /* --------------------------------------------------------------
    Type verification test
    --------------------------------------------------------------
     */
//     @Test
//     void getSealedSupplier_ReturnsInstanceOfInnerClass() {
//         Resolver.SealedSupplier supplier = resolverUnderTest.getSealedSupplier();
//         assertTrue(supplier instanceof Resolver.SealedSupplier, "Returned object should be an instance of Resolver$SealedSupplier");
//     }

    /* --------------------------------------------------------------
    Concurrency consistency test
    --------------------------------------------------------------
     */
//     @Test
//     void getSealedSupplier_ConcurrentCallsReturnSameInstance() throws Exception {
//         final int THREAD_COUNT = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         List<Callable<Resolver.SealedSupplier>> tasks = new ArrayList<>();
//         for (int i = 0; i < THREAD_COUNT; i++) {
//             tasks.add(() -> resolverUnderTest.getSealedSupplier());
//         }
//         List<Future<Resolver.SealedSupplier>> futures = executor.invokeAll(tasks);
//         executor.shutdown();
//         assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
//         List<Resolver.SealedSupplier> results = futures.stream().map(f -> {
//             try {
//                 return f.get();
//             } catch (Exception e) {
//                 throw new RuntimeException(e);
//             }
//         }).collect(Collectors.toList());
//         Resolver.SealedSupplier first = results.get(0);
//         for (Resolver.SealedSupplier s : results) {
//             assertSame(first, s, "All concurrent calls should return the identical SealedSupplier instance");
//         }
//     }

    /* --------------------------------------------------------------
    Subclass behaviour test
    --------------------------------------------------------------
     */
    @Test
    void getSealedSupplier_SubclassReturnsNonNullSupplier() {
        class MyResolver extends Resolver {

            MyResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
                super(ro, rt, cv);
            }

            @Override
            protected Object readWithFactoryIfExists(Object o, Type t) {
                return null;
            }

            @Override
            protected Object resolveArray(Type t, List<Object> l) {
                return null;
            }

            @Override
            protected void setArrayElement(Object a, int i, Object e) {
                // no‑op
            }

            @Override
            public <T> T toJavaObjects(JsonObject r, Type t) {
                return null;
            }

            @Override
            protected void traverseArray(JsonObject j) {
                // no‑op
            }

            @Override
            protected void traverseCollection(JsonObject j) {
                // no‑op
            }

            @Override
            public void traverseFields(JsonObject j) {
                // no‑op
            }

            @Override
            public <T> T traverseJsonObject(JsonObject r) {
                return null;
            }

            @Override
            protected void traverseMap(JsonObject j) {
                // no‑op
            }

            @Override
            protected void traverseObject(JsonObject j) {
                // no‑op
            }

            @Override
            protected void traverseSpecificType(JsonObject j) {
                // no‑op
            }

            @Override
            public boolean valueToTarget(JsonObject j) {
                return false;
            }

            @Override
            protected void cleanup() {
                // no‑op
            }

            @Override
            Object createInstance(JsonObject j) {
                return null;
            }

            @Override
            Object createInstanceUsingClassFactory(Class<?> c, JsonObject j) {
                return null;
            }

            @Override
            public Converter getConverter() {
                return mockConverter;
            }

            @Override
            public ReadOptions getReadOptions() {
                return mockReadOptions;
            }

            @Override
            public ReferenceTracker getReferences() {
                return mockReferenceTracker;
            }

            @Override
            public void push(JsonObject j) {
                // no‑op
            }
        }
        Resolver subclassResolver = new MyResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        Resolver.SealedSupplier supplier = subclassResolver.getSealedSupplier();
        assertNotNull(supplier, "Subclass of Resolver must return a non‑null SealedSupplier");
        assertSame(supplier, subclassResolver.getSealedSupplier(), "Repeated calls on subclass should return the same instance");
    }
}