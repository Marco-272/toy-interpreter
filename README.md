# Toy Interpreter

A concurrent interpreter for a small imperative language, written in Java. Programs are built directly as an abstract syntax tree in code. A scheduler executes them one step at a time, running every thread of the toy program in parallel on an `ExecutorService`.

## Features

- **Types:** `int`, `bool`, `string`, and `Ref` (a reference to a heap value, nestable, e.g. `Ref Ref int`)
- **Expressions**
  - Arithmetic: `+`, `-`, `*`, `/`
  - Logic: `&&`, `||`
  - Relational: `<`, `<=`, `==`, `!=`, `>`, `>=`
  - Variables, literal values, and heap reads (`rH`)
- **Statements**
  - Variable declaration and assignment
  - `print`
  - `if / else`
  - `while`
  - Statement composition and `nop`
  - File operations: `openRFile`, `readFile`, `closeRFile`
  - Heap operations: `new`, `wH`
  - **`fork(Stmt)`**: starts a new thread
- **Concurrency:** each thread is its own program state, with a scheduler that runs one step of every thread per round
- **Thread-safe shared structures:** heap, output list, and file table
- **Garbage collector:** runs between rounds. The safe version follows references transitively from the symbol tables of **all** threads.
- **Execution logging:** every program state of every thread is logged before and after each round to `log*.txt`
- **Text menu** for choosing which example program to run

## Program State

Each thread of the toy program is a `PrgState` with a unique id.

| Component    | Description                                       | Scope                |
|--------------|---------------------------------------------------|----------------------|
| `id`         | Unique number identifying the thread              | per thread           |
| `ExeStack`   | Stack of statements still to execute              | per thread           |
| `SymTable`   | Variable name to value                            | per thread (copied on `fork`) |
| `Heap`       | Address to value, with addresses allocated from 1 | shared by all threads |
| `FileTable`  | Open files (string name to `BufferedReader`)      | shared by all threads |
| `Out`        | List of printed values                            | shared by all threads |

## Concurrency

### The `fork` statement

`fork(Stmt)` creates a new program state (a new thread) whose execution stack contains `Stmt`. The child:

- gets a **copy** of the parent's `SymTable`, so a later change of a variable in one thread is not seen by the other
- **shares** the same `Heap`, `FileTable` and `Out` objects
- gets a new unique id

`fork` can be combined with any other statement: inside a compound statement, an `if`, a `while`, or another `fork`.

### The scheduler

The `Controller` executes the program in rounds. In each round it:

1. removes completed threads (empty execution stack)
2. runs the garbage collector, using the `SymTable`s of all remaining threads as roots
3. logs every thread's state
4. runs **one step of every thread in parallel** through `ExecutorService.invokeAll`
5. adds the threads created by `fork` (they take part from the next round on)
6. logs every thread's state again

The program ends when all threads have completed. The executor is always shut down, including after an error. If a statement fails in a worker thread, the original interpreter exception is unwrapped from the `ExecutionException` and reported to the menu.

### Thread safety

`MyHeap`, `MyList` and `MyDictionary` have synchronized methods, so concurrent `new` statements get distinct heap addresses and concurrent prints do not lose values. Program state ids come from a synchronized generator. Each thread's `ExeStack` and `SymTable` are only touched by that thread.

> **Note:** when two threads print in the same round, the order of their values in `Out` can change from one run to the next. The tests do not depend on that order.

## Requirements

- JDK 25 (configured through the Gradle toolchain in `build.gradle.kts`)
- No manual Gradle install needed; use the included wrapper

## Build and Run

```bash
# Build: compile and run all tests
./gradlew build

# Run the interpreter (interactive menu)
./gradlew run

# Run only the tests
./gradlew test
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

The `run` task reads from standard input and uses the project root as the working directory, so the file example can find `test.in` and the log files are written there.

## Usage

When started, the program shows a menu:

```
   0: exit
   1: <program 1>
   2: <program 2>
 ...
  11: <program 11>
Input the option:
```

Enter a number to run that example. The state of every thread is printed after each round and logged to `logN.txt`. Each example can only be run once per session.

## Example Programs

| #  | Program |
|----|---------|
| 1  | `int v; v=2; print(v)` |
| 2  | `int a; int b; a=2+3*5; b=a+1; print(b)` |
| 3  | `bool a; int v; a=true; (if a then v=2 else v=3); print(v)` |
| 4  | Open `test.in`, read two integers, print them, close the file |
| 5  | `a=5; b=7;` print the smaller of the two using `<` |
| 6  | `Ref int v; new(v,20); Ref Ref int a; new(a,v); print(v); print(a)` |
| 7  | Same as 6, but print `rH(v)` and `rH(rH(a))+5` |
| 8  | `new(v,20); print(rH(v)); wH(v,30); print(rH(v)+5)` |
| 9  | Re-allocating `v` after `a` points to it, then `print(rH(rH(a)))` (garbage collector demo) |
| 10 | `v=4; while (v>0) {print(v); v=v-1}; print(v)` |
| 11 | **Fork demo:** `int v; Ref int a; v=10; new(a,22); fork(wH(a,30); v=32; print(v); print(rH(a))); print(v); print(rH(a))` |

### Expected result of example 11

| Component | Final value |
|-----------|-------------|
| Main thread `SymTable` | `{v -> 10, a -> (1, int)}` |
| Child thread `SymTable` | `{v -> 32, a -> (1, int)}` |
| `Heap` | `{1 -> 30}` |
| `Out` | `{10, 30, 32, 30}` (the order of values printed in the same round may vary) |

The main thread keeps `v = 10` because the child works on a copy of the `SymTable`, while both threads see the heap write `wH(a, 30)` because the heap is shared.

## Writing Your Own Program

Programs are composed from statement and expression objects in `view/Examples.java`. For instance, `int v; v = 2; print(v)` is:

```java
IStatement prg = new CompStatement(
        new VarDeclStatement("v", new IntType()),
        new CompStatement(
                new AssignmentStatement("v", new ValueExp(new IntValue(2))),
                new PrintStatement(new VarExp("v"))
        )
);
```

To run code in a new thread, wrap it in a fork: `new ForkStatement(body)`. Add the program to the `programs` list in `Main.java` to make it appear in the menu.

## Notes and Limitations

- Programs are written as Java AST construction code; there is no source-text parser.
- There is no static type checker. Type errors are detected at runtime and reported as exceptions.
- `readFile` returns `0` at end of file and expects one integer per line.
- The scheduler uses a fixed pool of 2 worker threads, so threads of the toy program are multiplexed over them.
- There are no synchronization primitives (locks, semaphores) in the toy language itself yet, so programs with racing threads can give different output orderings between runs.
