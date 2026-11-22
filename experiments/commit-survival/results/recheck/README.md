# Reruns of lost test methods

These files are not produced by the experiment run. Under the experiment's rule a test method that fails once is counted as lost and is not run again. The reruns below check what the lost methods do at later commits. They cover the one-time-generation run only.

Method, the same for all three files: check out the commit, build it with the project's Maven build (tests skipped), compile the frozen test sources of *t* against it with JDK 25 (a test file that does not compile is removed and the compile is repeated), and run each test class in its own JVM with the JUnit console launcher. A generated test file is compiled and run on its own.

| File | What was rerun | Where |
|---|---|---|
| `dev118-recheck.csv` | the 276 Dev methods lost at #118 (22dde9cf) | #102 (cc6bf54b), #118 (22dde9cf), #231 (32b011eb) |
| `dev118-window.csv` | the same 276 methods, one row per commit | 40 commits from #104 to #225; `java_util` is the java-util version the commit depends on, `removed_files` the developer test files of *t* that do not compile at that commit |
| `dead-recheck.csv` | every method lost by the last commit: Dev 581, KTester 651, Ouédraogo 387 | *t* (a6f9b6bb) as a control, and #299 (7ca09df5) |

Results:

- `dev118-recheck.csv`: 276 pass at #102, 276 fail at #118, 276 pass at #231.
- `dev118-window.csv`: 276 pass at each of the 8 commits from #104 to #117 (d52b8185); 189 fail and 87 pass at #119 (9c5cef3f); 276 pass at #120 (3266953f) and at each of the 30 later commits up to #225.
- `dead-recheck.csv`, at #299: Dev 290 pass, 37 fail, 254 do not compile; KTester 44 pass, 135 fail, 472 do not compile (one of the 651 also fails the control at *t*); Ouédraogo 1 passes, 52 fail, 334 do not compile.
