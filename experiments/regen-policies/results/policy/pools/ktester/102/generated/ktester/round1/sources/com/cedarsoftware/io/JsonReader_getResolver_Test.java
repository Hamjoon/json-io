import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonReader_getResolver_Test {

    // injected into JsonReader
    @Mock
//     private Resolver mockResolver;

    // needed by the Resolver‑based ctor
    @Mock
//     private ReadOptions mockReadOptions;

    // needed by the Resolver‑based ctor
    @Mock
//     private Converter mockConverter;

    // object under test
//     private JsonReader jsonReader;

    /* --------------------------------------------------------------
       Simple concrete subclasses used by a few tests.
       --------------------------------------------------------------
    */
//     class MyJsonReader extends JsonReader {

//         MyJsonReader(Resolver resolver) {
            super(resolver);
        }
    }

//     class SubJsonReader extends JsonReader {

//         SubJsonReader(Resolver resolver) {
            super(resolver);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Resolver constructor used by JsonReader calls getReadOptions() and getConverter().
        // Stub those calls so the JsonReader ctor can complete without NPEs.
        when(mockResolver.getReadOptions()).thenReturn(mockReadOptions);
        when(mockResolver.getConverter()).thenReturn(mockConverter);
        // Create the JsonReader using the Resolver‑based constructor.
//         jsonReader = new JsonReader(mockResolver);
    }

    @AfterEach
    void teardownAfterEach() {
        jsonReader = null;
    }

    /* --------------------------------------------------------------
    Helper – use reflection to set the private final resolver field.
    --------------------------------------------------------------
     */
//     private static void setResolverField(JsonReader target, Resolver value) throws Exception {
//         Field field = JsonReader.class.getDeclaredField("resolver");
//         field.setAccessible(true);
//         // Remove final modifier if present (required for JDK 12+)
//         Field modifiersField = Field.class.getDeclaredField("modifiers");
//         modifiersField.setAccessible(true);
//         modifiersField.setInt(field, field.getModifiers() & (~Modifier.FINAL));
//         field.set(target, value);
//     }

//     @Test
//     void getResolver_returnsResolverProvidedInConstructor() {
//         Resolver actual = jsonReader.getResolver();
//         assertSame(mockResolver, actual, "JsonReader.getResolver() should return the Resolver instance supplied to the constructor");
//     }

    /* --------------------------------------------------------------
    1. Resolver field intentionally set to null via reflection.
    --------------------------------------------------------------
     */
//     @Test
//     void getResolver_returnsNullWhenResolverFieldIsNull() throws Exception {
//         JsonReader reader = new JsonReader(mockResolver);
//         setResolverField(reader, null);
//         Resolver actual = reader.getResolver();
//         assertNull(actual, "When the internal resolver field is null, getResolver() must return null");
//     }

    /* --------------------------------------------------------------
    2. Idempotence – multiple calls return the same reference.
    --------------------------------------------------------------
     */
//     @Test
//     void getResolver_multipleCallsReturnIdenticalReference() {
//         Resolver first = jsonReader.getResolver();
//         Resolver second = jsonReader.getResolver();
//         Resolver third = jsonReader.getResolver();
//         assertAll(() -> assertSame(first, second, "Second call should return the same instance as first"), () -> assertSame(first, third, "Third call should return the same instance as first"));
//     }

    /* --------------------------------------------------------------
    3. Different JsonReader instances have distinct resolvers.
    --------------------------------------------------------------
     */
//     @Test
//     void getResolver_isInstanceSpecific() {
//         Resolver resolverA = mock(Resolver.class);
//         Resolver resolverB = mock(Resolver.class);
//         when(resolverA.getReadOptions()).thenReturn(mockReadOptions);
//         when(resolverA.getConverter()).thenReturn(mockConverter);
//         when(resolverB.getReadOptions()).thenReturn(mockReadOptions);
//         when(resolverB.getConverter()).thenReturn(mockConverter);
//         JsonReader readerA = new JsonReader(resolverA);
//         JsonReader readerB = new JsonReader(resolverB);
//         assertNotSame(readerA.getResolver(), readerB.getResolver(), "Each JsonReader must keep its own Resolver instance");
//     }

    /* --------------------------------------------------------------
    4. After readObject invocation – resolver must stay unchanged.
    --------------------------------------------------------------
     */
//     @Test
//     void getResolver_afterReadObject_isUnchanged() throws Exception {
//         JsonReader spyReader = spy(new JsonReader(mockResolver));
//         doReturn(null).when(spyReader).resolveObjects(any(), any());
//         spyReader.readObject(Object.class);
//         assertSame(mockResolver, spyReader.getResolver(), "Resolver must remain unchanged after readObject()");
//     }

    /* --------------------------------------------------------------
    5. After close() – resolver must remain unchanged (including null case).
    --------------------------------------------------------------
     */
    @Test
    void getResolver_afterClose_isUnchanged() throws Exception {
        jsonReader.close();
        assertSame(mockResolver, jsonReader.getResolver(), "Resolver must remain unchanged after close()");
    }

//     @Test
//     void getResolver_afterClose_whenResolverIsNull_returnsNull() throws Exception {
//         JsonReader reader = new JsonReader(mockResolver);
//         setResolverField(reader, null);
//         reader.close();
//         assertNull(reader.getResolver(), "When resolver is null, close() must not change that state");
//     }

    /* --------------------------------------------------------------
    6. Thread‑safety – concurrent calls all see the same instance.
    --------------------------------------------------------------
     */
//     @Test
//     void getResolver_concurrentCallsAllReturnSameInstance() throws Exception {
//         final int THREAD_COUNT = 10;
//         final int CALLS_PER_THREAD = 1000;
//         ExecutorService exec = Executors.newFixedThreadPool(THREAD_COUNT);
//         List<Future<List<Resolver>>> futures = new ArrayList<>();
//         for (int i = 0; i < THREAD_COUNT; i++) {
//             futures.add(exec.submit(() -> {
//                 List<Resolver> seen = new ArrayList<>();
//                 for (int j = 0; j < CALLS_PER_THREAD; j++) {
//                     seen.add(jsonReader.getResolver());
//                 }
//                 return seen;
//             }));
//         }
//         List<Resolver> allSeen = new ArrayList<>();
//         for (Future<List<Resolver>> f : futures) {
//             allSeen.addAll(f.get());
//         }
//         exec.shutdownNow();
//         assertTrue(allSeen.stream().allMatch(r -> r == mockResolver), "All concurrent getResolver() calls must return the exact same Resolver instance");
//     }

    /* --------------------------------------------------------------
    7. Subclass behaviour – getter works unchanged in a subclass.
    --------------------------------------------------------------
     */
//     @Test
//     void getResolver_subclassReturnsProvidedResolver() {
//         Resolver customResolver = mock(Resolver.class);
//         when(customResolver.getReadOptions()).thenReturn(mockReadOptions);
//         when(customResolver.getConverter()).thenReturn(mockConverter);
//         SubJsonReader subReader = new SubJsonReader(customResolver);
//         assertSame(customResolver, subReader.getResolver(), "Subclass must return the Resolver supplied to its constructor");
//     }

    /* --------------------------------------------------------------
    8. After toJava() – resolver must stay unchanged.
    --------------------------------------------------------------
     */
    @Test
    void getResolver_afterToJava_isUnchanged() {
        Map<String, String> root = Collections.singletonMap("key", "value");
        jsonReader.toJava(Object.class, root);
        assertSame(mockResolver, jsonReader.getResolver(), "Resolver must remain unchanged after toJava()");
    }
}