import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentClassFactory_Test {

    /**
     * Holds a reference to the private static field {@code BASE_CLASS_FACTORIES}.
     */
    private static Field baseClassFactoriesField;

    /**
     * The map instance extracted via reflection – used in the tests.
     */
    @SuppressWarnings("unchecked")
//     private static Map<Class<?>, JsonReader.ClassFactory> baseClassFactories;

    class Dummy {
    }

//     class Dummy {
    }

//     class Dummy {
    }

//     class Dummy {
    }

//     class Dummy {
    }

    /**
     * Simple dummy class used in several tests.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once for the whole test class.
//         baseClassFactoriesField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        baseClassFactoriesField.setAccessible(true);
//         baseClassFactories = (Map<Class<?>, JsonReader.ClassFactory>) (baseClassFactoriesField.get(null));
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the static map is empty for the next test.
        baseClassFactories.clear();
    }

    @AfterAll
    static void teardownAfterAll() throws Exception {
        // Reset accessibility – not strictly required but keeps the class tidy.
        baseClassFactoriesField.setAccessible(false);
    }

//     @Test
//     void addPermanentClassFactory_registersFactoryInStaticMap() {
//         // GIVEN
//         class Dummy {
//         }
//         JsonReader.ClassFactory dummyFactory = (c, o) -> new Dummy();
//         // WHEN
//         ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, dummyFactory);
//         // THEN
//         assertTrue(baseClassFactories.containsKey(Dummy.class), "BASE_CLASS_FACTORIES should contain the key for Dummy.class");
//         assertSame(dummyFactory, baseClassFactories.get(Dummy.class), "The stored factory must be exactly the one that was added");
//     }

//     @Test
//     void addPermanentClassFactory_overwritesExistingEntry() {
//         // GIVEN
//         class Dummy {
//         }
//         JsonReader.ClassFactory firstFactory = (r, o) -> new Dummy();
//         JsonReader.ClassFactory secondFactory = (r, o) -> new Dummy();
//         // first registration
//         ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, firstFactory);
//         assertSame(firstFactory, baseClassFactories.get(Dummy.class));
//         // WHEN – register a second factory for the same class
//         ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, secondFactory);
//         // THEN – the map should contain the second factory (overwrite semantics)
//         assertSame(secondFactory, baseClassFactories.get(Dummy.class), "The factory should be replaced by the second registration");
//     }

    /* --------------------------------------------------------------
    Null arguments – ConcurrentHashMap does not allow null keys/values.
    --------------------------------------------------------------
     */
//     @Test
//     void addPermanentClassFactory_nullSourceClass_throwsNPE() {
//         JsonReader.ClassFactory factory = (r, o) -> null;
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentClassFactory(null, factory), "Passing a null sourceClass must throw NullPointerException");
//     }

//     @Test
//     void addPermanentClassFactory_nullFactory_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentClassFactory(Integer.class, null), "Passing a null factory must throw NullPointerException");
//     }

    /* --------------------------------------------------------------
    Replace existing entry – explicit test for a concrete class (Date).
    --------------------------------------------------------------
     */
//     @Test
//     void addPermanentClassFactory_replaceExistingEntry() {
//         JsonReader.ClassFactory factoryA = (r, o) -> new Date(0);
//         JsonReader.ClassFactory factoryB = (r, o) -> new Date(1);
//         // first insertion
//         ReadOptionsBuilder.addPermanentClassFactory(Date.class, factoryA);
//         assertSame(factoryA, baseClassFactories.get(Date.class));
//         // second insertion – should replace
//         ReadOptionsBuilder.addPermanentClassFactory(Date.class, factoryB);
//         assertSame(factoryB, baseClassFactories.get(Date.class));
//     }

    /* --------------------------------------------------------------
    Multiple distinct entries – ensure they coexist.
    --------------------------------------------------------------
     */
//     @Test
//     void addPermanentClassFactory_multipleDistinctEntries() {
//         JsonReader.ClassFactory boolFactory = (r, o) -> Boolean.TRUE;
//         JsonReader.ClassFactory longFactory = (r, o) -> Long.valueOf(123L);
//         ReadOptionsBuilder.addPermanentClassFactory(Boolean.class, boolFactory);
//         ReadOptionsBuilder.addPermanentClassFactory(Long.class, longFactory);
//         assertAll(() -> assertSame(boolFactory, ReadOptionsBuilder_addPermanentClassFactory_Test.baseClassFactories.get(Boolean.class), "Boolean entry must be present"), () -> assertSame(longFactory, ReadOptionsBuilder_addPermanentClassFactory_Test.baseClassFactories.get(Long.class), "Long entry must be present"));
//     }

    /* --------------------------------------------------------------
    Primitive class key – verify that primitive types are accepted.
    --------------------------------------------------------------
     */
//     @Test
//     void addPermanentClassFactory_primitiveClassKey() {
//         JsonReader.ClassFactory primitiveIntFactory = (r, o) -> Integer.valueOf(0);
//         ReadOptionsBuilder.addPermanentClassFactory(int.class, primitiveIntFactory);
//         assertSame(primitiveIntFactory, baseClassFactories.get(int.class), "Primitive int.class should be a valid key");
//     }

    /* --------------------------------------------------------------
    Array class key – verify that array types are accepted.
    --------------------------------------------------------------
     */
//     @Test
//     void addPermanentClassFactory_arrayClassKey() {
//         JsonReader.ClassFactory stringArrayFactory = (r, o) -> new String[] { "a", "b" };
//         ReadOptionsBuilder.addPermanentClassFactory(String[].class, stringArrayFactory);
//         assertSame(stringArrayFactory, baseClassFactories.get(String[].class), "String[].class should be a valid key");
//     }

    /* --------------------------------------------------------------
    Interface class key – verify that interfaces are accepted.
    --------------------------------------------------------------
     */
//     @Test
//     void addPermanentClassFactory_interfaceClassKey() {
//         JsonReader.ClassFactory listFactory = (r, o) -> Collections.emptyList();
//         ReadOptionsBuilder.addPermanentClassFactory(List.class, listFactory);
//         assertSame(listFactory, baseClassFactories.get(List.class), "Interface List.class should be a valid key");
//     }

    /* --------------------------------------------------------------
    Concurrent addition – demonstrate thread‑safety of the underlying map.
    --------------------------------------------------------------
     */
//     @Test
//     void addPermanentClassFactory_concurrentAddition() throws Exception {
//         // Factories for two different classes
//         JsonReader.ClassFactory zoneIdFactory = (r, o) -> ZoneId.of("UTC");
//         JsonReader.ClassFactory localeFactory = (r, o) -> Locale.US;
//         // Latch to start both threads simultaneously
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(2);
//         Runnable task1 = () -> {
//             try {
//                 startLatch.await();
//                 ReadOptionsBuilder.addPermanentClassFactory(ZoneId.class, zoneIdFactory);
//             } catch (InterruptedException ignored) {
//                 // ignore
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         Runnable task2 = () -> {
//             try {
//                 startLatch.await();
//                 ReadOptionsBuilder.addPermanentClassFactory(Locale.class, localeFactory);
//             } catch (InterruptedException ignored) {
//                 // ignore
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         Thread t1 = new Thread(task1, "t1");
//         Thread t2 = new Thread(task2, "t2");
//         t1.start();
//         t2.start();
//         // Release both threads
//         startLatch.countDown();
//         // Wait for both to finish (timeout to avoid hanging tests)
//         assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Both threads should complete");
//         // Verify both entries are present
//         assertAll(() -> assertSame(zoneIdFactory, ReadOptionsBuilder_addPermanentClassFactory_Test.baseClassFactories.get(ZoneId.class), "ZoneId entry must be present after concurrent execution"), () -> assertSame(localeFactory, ReadOptionsBuilder_addPermanentClassFactory_Test.baseClassFactories.get(Locale.class), "Locale entry must be present after concurrent execution"));
//     }
}