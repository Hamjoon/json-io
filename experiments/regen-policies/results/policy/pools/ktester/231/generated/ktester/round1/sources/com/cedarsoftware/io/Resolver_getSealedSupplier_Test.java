import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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
     * Concrete instance of Resolver used in the tests.
     */
//     private Resolver resolver;

//     class LocalCustomSealedSupplier extends Resolver.SealedSupplier {
    }

    /**
     * Simple concrete subclass that satisfies the abstract contract of {@link Resolver}.
     * This class is not used directly by the tests but is kept to illustrate a possible
     * concrete implementation if needed.
     */
    @SuppressWarnings("unused")
//     private static class TestResolver extends Resolver {

//         TestResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

//         @Override
//         protected Object readWithFactoryIfExists(Object o, Type compType) {
//             return null;
//         }

//         @Override
//         protected Object resolveArray(Type suggestedType, List<Object> list) {
//             return null;
//         }

//         @Override
//         protected void setArrayElement(Object array, int index, Object element) {
//             // no‑op
//         }

//         @Override
//         public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
//             return null;
//         }

//         @Override
//         protected void traverseArray(JsonObject jsonObj) {
//             // no‑op
//         }

//         @Override
//         protected void traverseCollection(JsonObject jsonObj) {
//             // no‑op
//         }

//         @Override
//         public void traverseFields(JsonObject jsonObj) {
//             // no‑op
//         }

//         @Override
//         public <T> T traverseJsonObject(JsonObject root) {
//             return null;
//         }

//         @Override
//         protected void traverseMap(JsonObject jsonObj) {
//             // no‑op
//         }

//         @Override
//         protected void traverseObject(JsonObject jsonObj) {
//             // no‑op
//         }

//         @Override
//         protected void traverseSpecificType(JsonObject jsonObj) {
//             // no‑op
//         }

//         @Override
//         public boolean valueToTarget(JsonObject jsonObject) {
//             return false;
//         }

//         @Override
//         protected void cleanup() {
//             // no‑op
//         }

//         @Override
//         Object createInstance(JsonObject jsonObj) {
//             return null;
//         }

//         @Override
//         Object createInstanceUsingClassFactory(Class<?> c, JsonObject jsonObj) {
//             return null;
//         }

//         @Override
//         public Converter getConverter() {
//             return null;
//         }

//         @Override
//         public ReadOptions getReadOptions() {
//             return null;
//         }

//         @Override
//         public ReferenceTracker getReferences() {
//             return null;
//         }

//         @Override
//         public void push(JsonObject jsonObject) {
//             // no‑op
//         }
    }

    /* -----------------------------------------------------------------
     * Simple concrete subclasses of the sealed supplier for reflection tests.
     * -----------------------------------------------------------------
     */
//     class LocalCustomSealedSupplier extends Resolver.SealedSupplier {
    }

//     class CustomSealedSupplier extends Resolver.SealedSupplier {
    }

//     class LocalCustomSealedSupplier extends Resolver.SealedSupplier {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the library's concrete implementation (ObjectResolver).
//         resolver = new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        resolver = null;
    }

//     @Test
//     void getSealedSupplier_returnsNonNullInstance() {
//         // Act
//         SealedSupplier supplier = resolver.getSealedSupplier();
//         // Assert
//         assertNotNull(supplier, "Resolver#getSealedSupplier() should never return null");
//     }

//     @Test
//     void getSealedSupplier_returnsSameInstanceOnMultipleCalls() {
//         // Act
//         SealedSupplier firstCall = resolver.getSealedSupplier();
//         SealedSupplier secondCall = resolver.getSealedSupplier();
//         // Assert
//         assertSame(firstCall, secondCall, "Resolver#getSealedSupplier() should return the same SealedSupplier instance on each call");
//     }

    /* --------------------------------------------------------------
    Reflection replacement with a custom subclass
    --------------------------------------------------------------
     */
//     @Test
//     void getSealedSupplier_returnsCustomSubclassAfterReflectionReplacement() throws Exception {
//         // Arrange: create a custom subclass of the sealed supplier
//         class LocalCustomSealedSupplier extends Resolver.SealedSupplier {
//         }
//         LocalCustomSealedSupplier custom = new LocalCustomSealedSupplier();
//         // Use reflection to replace the private field
//         Field field = Resolver.class.getDeclaredField("sealedSupplier");
//         field.setAccessible(true);
//         field.set(resolver, custom);
//         // Act
//         SealedSupplier result = resolver.getSealedSupplier();
//         // Assert
//         assertSame(custom, result, "After reflection replacement, getSealedSupplier() must return the new instance");
//         assertTrue(result instanceof LocalCustomSealedSupplier, "Returned instance should be of the custom subclass type");
//     }

    /* --------------------------------------------------------------
    Null field handling (set the private field to null)
    --------------------------------------------------------------
     */
//     @Test
//     void getSealedSupplier_returnsNullWhenFieldSetToNullViaReflection() throws Exception {
//         // Arrange: set the private sealedSupplier field to null
//         Field field = Resolver.class.getDeclaredField("sealedSupplier");
//         field.setAccessible(true);
//         field.set(resolver, null);
//         // Act
//         SealedSupplier result = resolver.getSealedSupplier();
//         // Assert
//         assertNull(result, "When the internal sealedSupplier field is null, getSealedSupplier() should return null");
//     }

    /* --------------------------------------------------------------
    Subclass instance consistency (anonymous concrete subclass)
    --------------------------------------------------------------
     */
//     @Test
//     void getSealedSupplier_sameInstanceOnAnonymousSubclass() {
//         // Create an anonymous subclass of Resolver (uses the same TestResolver implementation)
//         Resolver anonymousResolver = new Resolver(mockReadOptions, mockReferenceTracker, mockConverter) {
// 
//             @Override
//             protected Object readWithFactoryIfExists(Object o, Type compType) {
//                 return null;
//             }
// 
//             @Override
//             protected Object resolveArray(Type suggestedType, List<Object> list) {
//                 return null;
//             }
// 
//             @Override
//             protected void setArrayElement(Object array, int index, Object element) {
//                 // no‑op
//             }
// 
//             @Override
//             public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
//                 return null;
//             }
// 
//             @Override
//             protected void traverseArray(JsonObject jsonObj) {
//                 // no‑op
//             }
// 
//             @Override
//             protected void traverseCollection(JsonObject jsonObj) {
//                 // no‑op
//             }
// 
//             @Override
//             public void traverseFields(JsonObject jsonObj) {
//                 // no‑op
//             }
// 
//             @Override
//             public <T> T traverseJsonObject(JsonObject root) {
//                 return null;
//             }
// 
//             @Override
//             protected void traverseMap(JsonObject jsonObj) {
//                 // no‑op
//             }
// 
//             @Override
//             protected void traverseObject(JsonObject jsonObj) {
//                 // no‑op
//             }
// 
//             @Override
//             protected void traverseSpecificType(JsonObject jsonObj) {
//                 // no‑op
//             }
// 
//             @Override
//             public boolean valueToTarget(JsonObject jsonObject) {
//                 return false;
//             }
// 
//             @Override
//             protected void cleanup() {
//                 // no‑op
//             }
// 
//             @Override
//             Object createInstance(JsonObject jsonObj) {
//                 return null;
//             }
// 
//             @Override
//             Object createInstanceUsingClassFactory(Class<?> c, JsonObject jsonObj) {
//                 return null;
//             }
// 
//             @Override
//             public Converter getConverter() {
//                 return null;
//             }
// 
//             @Override
//             public ReadOptions getReadOptions() {
//                 return null;
//             }
// 
//             @Override
//             public ReferenceTracker getReferences() {
//                 return null;
//             }
// 
//             @Override
//             public void push(JsonObject jsonObject) {
//                 // no‑op
//             }
//         };
//         // Act
//         SealedSupplier first = anonymousResolver.getSealedSupplier();
//         SealedSupplier second = anonymousResolver.getSealedSupplier();
//         // Assert
//         assertSame(first, second, "Anonymous subclass must return the same SealedSupplier instance on repeated calls");
//     }

    /* --------------------------------------------------------------
    Concurrency safety – multiple threads reading the field
    --------------------------------------------------------------
     */
//     @Test
//     void getSealedSupplier_concurrentAccessReturnsIdenticalInstance() throws Exception {
//         final int THREAD_COUNT = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         try {
//             Callable<SealedSupplier> task = resolver::getSealedSupplier;
//             List<Future<SealedSupplier>> futures = new ArrayList<>();
//             for (int i = 0; i < THREAD_COUNT; i++) {
//                 futures.add(executor.submit(task));
//             }
//             Set<SealedSupplier> distinctInstances = new HashSet<>();
//             for (Future<SealedSupplier> f : futures) {
//                 distinctInstances.add(f.get());
//             }
//             assertEquals(1, distinctInstances.size(), "All concurrent calls must return the identical SealedSupplier instance");
//         } finally {
//             executor.shutdownNow();
//         }
//     }

    /* --------------------------------------------------------------
    After state‑changing operations (e.g., push)
    --------------------------------------------------------------
     */
//     @Test
//     void getSealedSupplier_unchangedAfterStateChangingOperation() {
//         // Capture the original instance
//         SealedSupplier before = resolver.getSealedSupplier();
//         // Perform a state‑changing operation – push a mocked JsonObject
//         JsonObject mockJson = mock(JsonObject.class);
//         resolver.push(mockJson);
//         // Retrieve the supplier again
//         SealedSupplier after = resolver.getSealedSupplier();
//         // Verify that the instance is unchanged
//         assertSame(before, after, "State‑changing methods should not replace the internal sealedSupplier instance");
//     }

    /* --------------------------------------------------------------
    Reflection replacement with a dynamic proxy
    --------------------------------------------------------------
     */
    @Test
    void getSealedSupplier_returnsProxyWhenFieldReplacedWithProxy() throws Exception {
        // Assume SealedSupplier is an interface (or at least we can proxy its public methods)
        SealedSupplier real = resolver.getSealedSupplier();
        InvocationHandler handler = (proxy, method, args) -> method.invoke(real, args);
        Object proxyInstance = Proxy.newProxyInstance(SealedSupplier.class.getClassLoader(), new Class<?>[] { SealedSupplier.class }, handler);
        // Replace the private field with the proxy
        Field field = Resolver.class.getDeclaredField("sealedSupplier");
        field.setAccessible(true);
        field.set(resolver, proxyInstance);
        // Act
        SealedSupplier result = resolver.getSealedSupplier();
        // Assert
        assertSame(proxyInstance, result, "When the sealedSupplier field is replaced by a proxy, getSealedSupplier() must return that proxy");
        assertTrue(Proxy.isProxyClass(result.getClass()), "Returned instance should be a dynamic proxy");
    }

    /* --------------------------------------------------------------
    Null reference handling – invoking on a null Resolver
    --------------------------------------------------------------
     */
    @Test
    void getSealedSupplier_onNullResolverThrowsNPE() {
        Resolver nullResolver = null;
        assertThrows(NullPointerException.class, () -> nullResolver.getSealedSupplier(), "Calling getSealedSupplier() on a null reference should throw NullPointerException");
    }

    /* --------------------------------------------------------------
    Subclass instance consistency (concrete subclass)
    --------------------------------------------------------------
     */
    @Test
    void getSealedSupplier_sameInstanceOnConcreteSubclass() {
        // Use another concrete Resolver implementation (ObjectResolver) – it behaves the same as the one in @BeforeEach
        Resolver anotherResolver = new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        SealedSupplier first = anotherResolver.getSealedSupplier();
        SealedSupplier second = anotherResolver.getSealedSupplier();
        assertSame(first, second, "Concrete subclass must return the same SealedSupplier instance on repeated calls");
    }
}