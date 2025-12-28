# Java Multi-Threading Best Practices with Spring Boot

A comprehensive, hands-on demo project showcasing multi-threading patterns and best practices in Java 21 with Spring Boot. This project is designed as a **self-paced learning resource** with real working examples you can run and experiment with.

## 📚 Table of Contents

- [What You'll Learn](#what-youll-learn)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Multi-Threading Fundamentals](#multi-threading-fundamentals)
- [Learning Modules](#learning-modules)
  - [Module 1: @Async Methods](#module-1-async-methods)
  - [Module 2: CompletableFuture](#module-2-completablefuture)
  - [Module 3: Scheduled Tasks](#module-3-scheduled-tasks)
  - [Module 4: Parallel Streams](#module-4-parallel-streams)
  - [Module 5: Virtual Threads (Java 21)](#module-5-virtual-threads-java-21)
- [Monitoring & Observability](#monitoring--observability)
- [Testing Multi-Threaded Code](#testing-multi-threaded-code)
- [Production Considerations](#production-considerations)
- [Troubleshooting Guide](#troubleshooting-guide)
- [API Reference](#api-reference)
- [Further Reading](#further-reading)

## 🎯 What You'll Learn

This project teaches you:

- **5 Different Multi-Threading Patterns** with real-world examples
- **Thread Pool Configuration** and tuning strategies
- **Error Handling** in asynchronous contexts
- **Performance Optimization** with benchmarks
- **Monitoring and Debugging** multi-threaded applications
- **Java 21 Virtual Threads** and their benefits
- **Production-Ready Patterns** and best practices

## ✅ Prerequisites

**Required Knowledge:**
- Basic Java programming (Java 17+)
- Spring Boot fundamentals
- REST API concepts
- Command line basics

**System Requirements:**
- Java 21 or higher
- Maven 3.6+
- Your favorite IDE (IntelliJ IDEA, Eclipse, VS Code)
- curl or Postman for testing APIs

## 🚀 Getting Started

### 1. Clone and Build

```bash
git clone https://github.com/rezahazegh/demo-spring-boot-multi-threading.git
cd demo-spring-boot-multi-threading
mvn clean install
```

### 2. Run the Application

```bash
mvn spring-boot:run
```

The application starts on `http://localhost:8080`

### 3. Verify It's Running

```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{"status":"UP"}
```

### 4. Explore the Architecture

```
src/main/java/dev/hazegh/demo_spring_boot_multi_threading/
├── config/
│   └── ThreadPoolConfig.java          # Thread pool configurations
├── controller/                         # REST API endpoints
│   ├── AsyncController.java
│   ├── CompletableFutureController.java
│   ├── ParallelProcessingController.java
│   ├── VirtualThreadController.java
│   └── ScheduledTaskController.java
├── service/                            # Business logic
│   ├── AsyncService.java
│   ├── CompletableFutureService.java
│   ├── ScheduledTaskService.java
│   ├── ParallelStreamService.java
│   └── VirtualThreadService.java
├── model/                              # Data models
│   ├── Task.java
│   └── TaskStatus.java
├── dto/                                # Data transfer objects
│   ├── TaskRequest.java
│   ├── TaskResponse.java
│   ├── BatchResponse.java
│   └── PerformanceResult.java
└── exception/                          # Error handling
    └── GlobalExceptionHandler.java
```

## 🧵 Multi-Threading Fundamentals

### Why Multi-Threading Matters

Modern applications need to:
- **Handle multiple concurrent users** (web servers)
- **Perform background tasks** (email sending, report generation)
- **Process large datasets efficiently** (data analytics)
- **Scale to handle load** (thousands of requests per second)

### Common Challenges

⚠️ **Race Conditions**: Multiple threads accessing shared data
⚠️ **Deadlocks**: Threads waiting for each other indefinitely
⚠️ **Thread Safety**: Ensuring data consistency
⚠️ **Resource Exhaustion**: Too many threads consuming memory
⚠️ **Performance Overhead**: Context switching costs

### Java Concurrency Model

Java provides several concurrency APIs:

1. **Low-Level**: `Thread`, `Runnable`, `synchronized`
2. **Executor Framework**: `ExecutorService`, thread pools
3. **High-Level**: `CompletableFuture`, `@Async`, Parallel Streams
4. **Java 21**: Virtual Threads (Project Loom)

This project focuses on **high-level, production-ready patterns**.

---

## 📖 Learning Modules

### Module 1: @Async Methods

**📍 Files**: `AsyncService.java`, `AsyncController.java`

#### What is @Async?

Spring's `@Async` annotation makes methods run asynchronously in a separate thread from a thread pool. It's perfect for fire-and-forget operations or when you need results later.

#### Key Concepts

```java
@Async("asyncExecutor")
public CompletableFuture<Task> processTask(String description) {
    // This runs in a separate thread
    Thread.sleep(2000); // Simulate work
    return CompletableFuture.completedFuture(result);
}
```

**Three Return Types:**
1. `void` - Fire and forget
2. `Future<T>` - Get result later
3. `CompletableFuture<T>` - Best option, chainable

#### Configuration

See `ThreadPoolConfig.java`:

```java
@Bean(name = "asyncExecutor")
public Executor getAsyncExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(5);        // Always alive threads
    executor.setMaxPoolSize(10);        // Max threads under load
    executor.setQueueCapacity(100);     // Waiting tasks
    executor.setThreadNamePrefix("async-exec-");
    executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
    return executor;
}
```

#### 🧪 Try It Yourself

**Example 1: Simple Async Operation**

```bash
# Submit async task
curl -X POST http://localhost:8080/api/async/process \
  -H "Content-Type: application/json" \
  -d '{"description": "My first async task", "durationSeconds": 3}'
```

Response (immediate):
```json
{
  "message": "Task submitted successfully and is processing asynchronously"
}
```

**Example 2: Async with Result**

```bash
# This waits for the result
curl -X POST http://localhost:8080/api/async/process-with-result \
  -H "Content-Type: application/json" \
  -d '{"description": "Task with result", "durationSeconds": 2}'
```

**Example 3: Batch Processing**

```bash
# Process multiple tasks concurrently
curl -X POST http://localhost:8080/api/async/batch \
  -H "Content-Type: application/json" \
  -d '[
    {"description": "Task 1", "durationSeconds": 2},
    {"description": "Task 2", "durationSeconds": 3},
    {"description": "Task 3", "durationSeconds": 1}
  ]'
```

Watch the logs to see tasks running in parallel on different threads!

#### 📝 Key Takeaways

✅ Use `@Async` for I/O-bound operations (network, database, files)  
✅ Always specify executor name: `@Async("asyncExecutor")`  
✅ Return `CompletableFuture<T>` for composability  
✅ Configure appropriate thread pool sizes  
✅ Handle exceptions properly (they're not thrown to caller)

#### ⚠️ Common Mistakes

❌ Calling `@Async` method from same class (won't work - needs proxy)  
❌ Not specifying executor (uses default ForkJoinPool.commonPool())  
❌ Ignoring exceptions in void methods  
❌ Creating unbounded thread pools  
❌ Blocking the caller thread unnecessarily

---

### Module 2: CompletableFuture

**📍 Files**: `CompletableFutureService.java`, `CompletableFutureController.java`

#### What is CompletableFuture?

Java's powerful async programming API allowing you to chain, combine, and compose asynchronous operations. Think of it as JavaScript Promises for Java.

#### Key Concepts

**Creating Async Operations:**

```java
CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
    // Runs asynchronously
    return "Result";
}, customExecutor);
```

**Chaining Operations:**

```java
future
    .thenApply(result -> result.toUpperCase())     // Transform
    .thenCompose(this::anotherAsyncOperation)      // Chain another async op
    .thenAccept(System.out::println)               // Consume result
    .exceptionally(ex -> "Fallback value");        // Handle errors
```

**Combining Multiple Operations:**

```java
CompletableFuture<String> f1 = asyncOp1();
CompletableFuture<String> f2 = asyncOp2();
CompletableFuture<String> f3 = asyncOp3();

// Wait for all
CompletableFuture.allOf(f1, f2, f3).join();

// Get first completed
CompletableFuture.anyOf(f1, f2, f3).join();
```

#### 🧪 Try It Yourself

**Example 1: Simple Async Operation**

```bash
curl "http://localhost:8080/api/cf/simple?input=HelloWorld"
```

**Example 2: Chaining Operations**

```bash
# Watch logs to see operations happening on different threads
curl "http://localhost:8080/api/cf/chain?value=10"
```

Result shows: 10 → doubled to 20 → converted to string → suffix added

**Example 3: Combine Multiple Operations**

```bash
# Runs 3 tasks in parallel, returns all results
curl http://localhost:8080/api/cf/combine
```

**Example 4: Race Condition**

```bash
# Returns the fastest result
curl http://localhost:8080/api/cf/race
```

**Example 5: Error Handling**

```bash
# Success case
curl "http://localhost:8080/api/cf/error-handling?shouldFail=false"

# Failure case with fallback
curl "http://localhost:8080/api/cf/error-handling?shouldFail=true"
```

**Example 6: Timeout Handling**

```bash
# Completes in time
curl "http://localhost:8080/api/cf/timeout?durationSeconds=2"

# Times out after 3 seconds
curl "http://localhost:8080/api/cf/timeout?durationSeconds=5"
```

**Example 7: Performance Comparison**

```bash
curl http://localhost:8080/api/cf/performance
```

#### 📊 Understanding the Results

When you run the performance test, you'll see output like:

```json
{
  "testName": "CompletableFuture Parallel vs Sequential",
  "sequentialTimeMs": 3015,
  "parallelTimeMs": 1008,
  "speedupFactor": 2.99,
  "winner": "Parallel",
  "details": "Parallel execution was 2.99x faster"
}
```

This shows parallel execution is ~3x faster because tasks run concurrently!

#### 📝 Key Takeaways

✅ Always specify a custom executor (don't rely on common pool)  
✅ Use `thenApply` for synchronous transformations  
✅ Use `thenCompose` for chaining async operations  
✅ Use `allOf` when all results needed, `anyOf` for fastest  
✅ Always handle exceptions with `exceptionally()` or `handle()`  
✅ Set timeouts for operations that might hang  

#### ⚠️ Common Mistakes

❌ Not handling exceptions (silent failures)  
❌ Blocking with `.get()` instead of `.join()` in non-blocking context  
❌ Using `thenApply` instead of `thenCompose` for async operations  
❌ Not setting timeouts on external calls  
❌ Creating too many intermediate CompletableFutures

---

### Module 3: Scheduled Tasks

**📍 Files**: `ScheduledTaskService.java`, `ScheduledTaskController.java`

#### What are Scheduled Tasks?

Spring's `@Scheduled` annotation enables automatic execution of methods at fixed intervals or specific times. Perfect for background jobs, cleanup tasks, and periodic operations.

#### Key Patterns

**1. Fixed Rate** (start-to-start):

```java
@Scheduled(fixedRate = 5000, initialDelay = 5000)
public void fixedRateTask() {
    // Executes every 5 seconds
    // Next execution starts 5s after previous START
}
```

**2. Fixed Delay** (end-to-start):

```java
@Scheduled(fixedDelay = 3000)
public void fixedDelayTask() {
    // Executes 3 seconds after previous COMPLETION
    // Guarantees no overlap
}
```

**3. Cron Expression**:

```java
@Scheduled(cron = "0 0 9 * * MON-FRI")
public void businessHoursTask() {
    // Executes at 9 AM, Monday through Friday
}
```

#### Cron Expression Examples

```
"0 0 * * * *"          → Every hour at minute 0
"0 0 8 * * *"          → Every day at 8:00 AM
"0 0 0 * * MON"        → Every Monday at midnight
"0 0/30 * * * *"       → Every 30 minutes
"0 0 9-17 * * MON-FRI" → Business hours (9 AM - 5 PM, weekdays)
"0/10 * * * * ?"       → Every 10 seconds
```

#### 🧪 Try It Yourself

**The scheduled tasks start automatically when you run the application!**

Watch your console logs to see:

```
[FIXED-RATE] Execution #1 at 14:30:05.123 on thread: scheduled-1
[FIXED-DELAY] Execution #1 at 14:30:10.456 on thread: scheduled-2
[CRON] Execution #1 at 14:30:10.000 on thread: scheduled-3
```

**Monitor Execution Statistics:**

```bash
curl http://localhost:8080/api/scheduled/stats
```

Response:
```
Scheduled Task Execution Stats:
  Fixed Rate:  12 executions
  Fixed Delay: 8 executions
  Cron:        6 executions
```

**Get Information:**

```bash
curl http://localhost:8080/api/scheduled/info
```

**Reset Counters:**

```bash
curl -X POST http://localhost:8080/api/scheduled/reset
```

**View via Actuator:**

```bash
curl http://localhost:8080/actuator/scheduledtasks
```

This shows all scheduled tasks, their intervals, and next execution times!

#### 📝 Key Takeaways

✅ Use **fixedRate** for time-sensitive tasks (monitoring, heartbeats)  
✅ Use **fixedDelay** when tasks shouldn't overlap (batch processing)  
✅ Use **cron** for business-aligned schedules (daily reports)  
✅ Always catch exceptions (unhandled exceptions stop the schedule!)  
✅ Use separate thread pool for scheduled tasks  
✅ Add `initialDelay` to stagger startup load  

#### ⚠️ Common Mistakes

❌ Long-running tasks blocking other scheduled tasks  
❌ Not catching exceptions (kills the schedule)  
❌ Using fixedRate when fixedDelay needed (causes overlap)  
❌ Forgetting about timezone in cron expressions  
❌ Scheduled tasks accessing non-thread-safe resources

#### 🎯 Use Cases

- **fixedRate**: Health checks, metrics collection, heartbeats
- **fixedDelay**: Database cleanup, log rotation, batch processing
- **cron**: Daily reports, nightly backups, business hour tasks

---

### Module 4: Parallel Streams

**📍 Files**: `ParallelStreamService.java`, `ParallelProcessingController.java`

#### What are Parallel Streams?

Java Streams API with `.parallel()` splits data into chunks and processes them concurrently using the ForkJoinPool. Perfect for CPU-intensive operations on large datasets.

#### How It Works

```java
// Sequential (one thread)
list.stream()
    .filter(n -> n % 2 == 0)
    .map(n -> n * n)
    .sum();

// Parallel (multiple threads)
list.parallelStream()
    .filter(n -> n % 2 == 0)
    .map(n -> n * n)
    .sum();
```

Behind the scenes:
1. Stream splits data into chunks
2. Each chunk processed by different thread
3. Results combined (reduced) at the end
4. Uses work-stealing algorithm for load balancing

#### When to Use Parallel Streams

✅ **Good Use Cases:**
- Large datasets (1000+ elements typically)
- CPU-intensive operations per element
- Stateless operations
- Order doesn't matter

❌ **Bad Use Cases:**
- Small datasets (overhead > benefit)
- I/O-bound operations (use CompletableFuture)
- Operations with side effects
- Synchronized operations

#### 🧪 Try It Yourself

**Example 1: Simple Parallel Processing**

```bash
# Small dataset - parallel might be slower
curl "http://localhost:8080/api/parallel/simple?dataSize=100"

# Large dataset - parallel should be faster
curl "http://localhost:8080/api/parallel/simple?dataSize=10000"
```

**Example 2: When Parallel is Slower**

```bash
# Demonstrates parallel overhead with cheap operations
curl "http://localhost:8080/api/parallel/when-slower?dataSize=100"
```

Result:
```json
{
  "testName": "When Parallel is Slower",
  "dataSize": 100,
  "sequentialTimeMs": 2,
  "parallelTimeMs": 15,
  "speedupFactor": 7.5,
  "winner": "Sequential",
  "details": "Sequential was 7.50x faster. Parallel streams have overhead..."
}
```

**Example 3: Filter and Map**

```bash
curl "http://localhost:8080/api/parallel/filter-map?dataSize=10000"
```

**Example 4: Comprehensive Comparison**

```bash
# Runs multiple tests to show performance characteristics
curl http://localhost:8080/api/parallel/compare
```

**Example 5: Custom ForkJoinPool**

```bash
# Use custom parallelism level
curl "http://localhost:8080/api/parallel/custom-pool?dataSize=5000&parallelism=8"
```

**Example 6: Check Available Parallelism**

```bash
curl http://localhost:8080/api/parallel/parallelism
```

Response:
```
ForkJoinPool.commonPool() parallelism: 7
Available processors: 8
Note: Parallelism is typically (processors - 1)
```

#### 📊 Performance Analysis

From the comparison endpoint, you'll see results like:

```json
[
  {
    "testName": "When Parallel is Slower",
    "dataSize": 100,
    "sequentialTimeMs": 23,
    "parallelTimeMs": 45,
    "winner": "Sequential"
  },
  {
    "testName": "Simple Parallel Stream",
    "dataSize": 1000,
    "sequentialTimeMs": 234,
    "parallelTimeMs": 89,
    "winner": "Parallel",
    "speedupFactor": 2.63
  },
  {
    "testName": "Simple Parallel Stream",
    "dataSize": 5000,
    "sequentialTimeMs": 1156,
    "parallelTimeMs": 298,
    "winner": "Parallel",
    "speedupFactor": 3.88
  }
]
```

**Key Insight**: Parallel streams shine with larger datasets and expensive operations!

#### 📝 Key Takeaways

✅ Parallel streams best for CPU-bound operations  
✅ Need sufficient data size to overcome overhead  
✅ Operations must be stateless and side-effect free  
✅ Default parallelism = processors - 1  
✅ Always benchmark - don't assume parallel is faster  
✅ Avoid with I/O operations (use CompletableFuture instead)

#### ⚠️ Common Mistakes

❌ Using parallel for small datasets  
❌ I/O operations in parallel streams  
❌ Accessing shared mutable state  
❌ Boxing/unboxing overhead (use IntStream, LongStream)  
❌ Assuming parallel is always faster  
❌ Not measuring actual performance

---

### Module 5: Virtual Threads (Java 21)

**📍 Files**: `VirtualThreadService.java`, `VirtualThreadController.java`

#### What are Virtual Threads?

Java 21's revolutionary feature: lightweight threads managed by the JVM. Create millions of threads without the memory overhead of traditional platform threads!

#### Platform Threads vs Virtual Threads

| Aspect | Platform Threads | Virtual Threads |
|--------|-----------------|-----------------|
| Weight | ~1 MB stack | ~Few KB |
| Creation | OS-managed | JVM-managed |
| Scalability | ~Thousands | ~Millions |
| Best For | CPU-bound | I/O-bound |
| Blocking | Expensive | Cheap |
| Pool | Need pooling | No pooling needed |

#### How They Work

```java
// Creating platform thread
Thread platformThread = new Thread(() -> {
    // Work
});

// Creating virtual thread
Thread virtualThread = Thread.ofVirtual().start(() -> {
    // Work
});

// Executor with virtual threads
Executor executor = Executors.newVirtualThreadPerTaskExecutor();
```

**Key Concept**: Virtual threads are scheduled on "carrier threads" (platform threads). When a virtual thread blocks on I/O, the carrier thread picks up another virtual thread. This is the magic!

#### 🧪 Try It Yourself

**Example 1: Simple Virtual Thread Execution**

```bash
curl "http://localhost:8080/api/virtual/execute?taskCount=100"
```

**Example 2: Platform vs Virtual Comparison**

```bash
# Small scale
curl "http://localhost:8080/api/virtual/compare?taskCount=100"

# Larger scale - virtual threads shine!
curl "http://localhost:8080/api/virtual/compare?taskCount=1000"
```

Expected results:
```json
{
  "testName": "Platform vs Virtual Threads",
  "dataSize": 1000,
  "sequentialTimeMs": 12500,  // Platform threads (limited pool)
  "parallelTimeMs": 850,       // Virtual threads
  "speedupFactor": 14.7,
  "winner": "Virtual Threads",
  "details": "Virtual threads were 14.70x faster."
}
```

**Why so much faster?** Virtual threads don't need pooling. With I/O operations, they can handle massive concurrency!

**Example 3: I/O Simulation**

```bash
# Simulate 1000 concurrent I/O operations
curl "http://localhost:8080/api/virtual/io-simulation?concurrentRequests=1000"
```

**Example 4: Create Many Virtual Threads**

```bash
# Creates 10,000 virtual threads - easy!
curl http://localhost:8080/api/virtual/create-directly
```

Try this with platform threads and you'll exhaust memory!

**Example 5: Structured Concurrency**

```bash
# Java 21's structured concurrency API
curl http://localhost:8080/api/virtual/structured-concurrency
```

Structured concurrency ensures all subtasks complete before returning. No thread leaks!

**Example 6: Stress Test**

```bash
# Really test the limits
curl "http://localhost:8080/api/virtual/stress-test?threadCount=100000"
```

100,000 virtual threads? No problem!

**Example 7: Get Virtual Thread Info**

```bash
curl http://localhost:8080/api/virtual/info
```

#### 📝 Key Takeaways

✅ Perfect for I/O-bound operations (network, database, files)  
✅ Can create millions without memory issues  
✅ No need for thread pools  
✅ Simplifies async code (looks synchronous)  
✅ Blocking is cheap (carrier thread switches)  
✅ Java 21+ feature

#### ⚠️ When NOT to Use

❌ CPU-intensive tasks (use ForkJoinPool)  
❌ Long synchronized blocks (pins carrier thread)  
❌ Heavy thread-local usage  
❌ Native code that blocks

#### 🎯 Perfect Use Cases

- **Web servers**: Handle thousands of concurrent requests
- **Microservices**: Many network calls
- **Database applications**: High concurrent queries
- **File processing**: Many concurrent I/O operations
- **Real-time systems**: High-concurrency event processing

#### 📊 Real-World Impact

Traditional approach:
```
1000 requests × 200ms I/O each = need 200 threads (platform)
Memory: 200 threads × 1 MB = 200 MB
```

Virtual threads approach:
```
1000 requests × 200ms I/O each = 1000 virtual threads
Memory: 1000 threads × few KB = ~10 MB
Plus, handles blocking elegantly!
```

---

## 📊 Monitoring & Observability

### Spring Boot Actuator Endpoints

The application includes comprehensive monitoring via Spring Boot Actuator.

#### Health Check

```bash
curl http://localhost:8080/actuator/health
```

#### Thread Dump

```bash
curl http://localhost:8080/actuator/threaddump
```

Shows all threads, their states, and stack traces. Great for debugging deadlocks!

#### Metrics

```bash
# All metrics
curl http://localhost:8080/actuator/metrics

# Specific metric - thread pool
curl http://localhost:8080/actuator/metrics/executor.active

# JVM memory
curl http://localhost:8080/actuator/metrics/jvm.memory.used
```

#### Scheduled Tasks

```bash
curl http://localhost:8080/actuator/scheduledtasks
```

Shows all scheduled tasks, their intervals, and next execution times.

#### Application Environment

```bash
curl http://localhost:8080/actuator/env
```

### Logging Best Practices

The application uses thread-aware logging. Check logs to see which thread is executing what:

```
2024-12-28 14:30:15.123 [async-exec-3] INFO  AsyncService - Starting async task: abc123
2024-12-28 14:30:15.124 [custom-exec-1] INFO  CompletableFutureService - Processing on thread: custom-exec-1
```

**Configuration** (in `application.properties`):

```properties
# Show thread names in logs
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n
```

### Thread Pool Monitoring

Monitor your thread pools via Actuator or JMX:

```bash
# Check executor metrics
curl http://localhost:8080/actuator/metrics/executor.pool.size
curl http://localhost:8080/actuator/metrics/executor.queue.remaining
```

---

## 🧪 Testing Multi-Threaded Code

### Challenges

Testing concurrent code is hard because:
- **Non-determinism**: Order of execution varies
- **Timing issues**: Race conditions appear randomly
- **Hard to reproduce**: Bugs occur intermittently

### Best Practices

#### 1. Test Async Method Execution

```java
@Test
void testAsyncMethod() throws Exception {
    CompletableFuture<Task> future = asyncService.processTaskWithResult("Test", 1);
    
    Task result = future.get(5, TimeUnit.SECONDS);
    
    assertNotNull(result);
    assertEquals(TaskStatus.COMPLETED, result.getStatus());
}
```

#### 2. Test CompletableFuture Composition

```java
@Test
void testChainedOperations() {
    CompletableFuture<String> result = cfService.chainedOperations(10);
    
    String value = result.join();
    
    assertTrue(value.contains("20")); // Doubled
    assertTrue(value.contains("[Processed]"));
}
```

#### 3. Test Parallel Processing

```java
@Test
void testParallelPerformance() {
    PerformanceResult result = parallelService.simpleParallelProcessing(5000);
    
    // Parallel should be faster for large datasets
    assertTrue(result.getParallelTimeMs() < result.getSequentialTimeMs());
}
```

#### 4. Use CountDownLatch for Synchronization

```java
@Test
void testConcurrentExecution() throws Exception {
    int taskCount = 10;
    CountDownLatch latch = new CountDownLatch(taskCount);
    
    for (int i = 0; i < taskCount; i++) {
        asyncService.processTaskAsync("Task " + i);
        latch.countDown();
    }
    
    boolean completed = latch.await(10, TimeUnit.SECONDS);
    assertTrue(completed);
}
```

---

## 🏭 Production Considerations

### Thread Pool Sizing

**General Formula:**

- **I/O-bound tasks**: Pool size = Number of cores × (1 + Wait time / Service time)
- **CPU-bound tasks**: Pool size = Number of cores + 1

**Examples:**

```
CPU-bound task:
- 8 cores → Pool size = 8-9

I/O-bound task (50ms processing, 450ms waiting):
- 8 cores × (1 + 450/50) = 8 × 10 = 80 threads
```

**Configuration in** `application.properties`:

```properties
# Adjust based on your workload
app.async.core-pool-size=10
app.async.max-pool-size=20
app.async.queue-capacity=500
```

### Resource Limits

**Memory Considerations:**

- Platform thread: ~1 MB per thread
- Virtual thread: ~few KB per thread
- Queue capacity: Depends on task object size

**Set JVM Memory:**

```bash
java -Xms512m -Xmx2g -jar app.jar
```

### Backpressure Handling

Use `CallerRunsPolicy` to provide backpressure:

```java
executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
```

When queue is full, caller thread executes the task, slowing down submissions.

### Graceful Shutdown

Configured in `ThreadPoolConfig`:

```java
executor.setWaitForTasksToCompleteOnShutdown(true);
executor.setAwaitTerminationSeconds(60);
```

This ensures:
1. No new tasks accepted on shutdown
2. Existing tasks complete (up to 60s timeout)
3. Clean shutdown

### Error Handling Patterns

**For @Async:**

```java
@Async
public CompletableFuture<T> asyncMethod() {
    try {
        // Work
        return CompletableFuture.completedFuture(result);
    } catch (Exception e) {
        log.error("Error", e);
        return CompletableFuture.failedFuture(e);
    }
}
```

**For CompletableFuture:**

```java
future
    .exceptionally(ex -> {
        log.error("Failed", ex);
        return fallbackValue;
    })
    .handle((result, ex) -> {
        if (ex != null) {
            // Handle error
        }
        return result;
    });
```

---

## 🔧 Troubleshooting Guide

### Common Issues

#### 1. Thread Pool Exhaustion

**Symptoms:**
- Requests timing out
- Thread dump shows many WAITING threads
- Queue capacity reached

**Solutions:**
```bash
# Check pool metrics
curl http://localhost:8080/actuator/metrics/executor.pool.size
curl http://localhost:8080/actuator/metrics/executor.queue.remaining

# Increase pool size in application.properties
app.async.max-pool-size=20
```

#### 2. Deadlocks

**Symptoms:**
- Application hangs
- Thread dump shows BLOCKED threads
- No progress in logs

**Diagnosis:**
```bash
# Get thread dump
curl http://localhost:8080/actuator/threaddump

# Look for "waiting to lock" and circular dependencies
```

**Prevention:**
- Always acquire locks in same order
- Use timeout on lock acquisition
- Avoid nested locking

#### 3. Memory Leaks

**Symptoms:**
- Increasing memory usage
- OutOfMemoryError
- GC taking longer

**Diagnosis:**
```bash
# Check memory
curl http://localhost:8080/actuator/metrics/jvm.memory.used

# Heap dump
jmap -dump:format=b,file=heap.bin <pid>
```

**Common Causes:**
- Not clearing thread-local variables
- Unbounded queues filling up
- Task objects not being garbage collected

#### 4. @Async Not Working

**Checklist:**
- ✅ `@EnableAsync` on configuration class?
- ✅ Calling from outside the class (proxy needed)?
- ✅ Method is public?
- ✅ Not calling from within same class?

#### 5. Scheduled Tasks Not Running

**Checklist:**
- ✅ `@EnableScheduling` on configuration class?
- ✅ Method is public?
- ✅ No exceptions thrown (kills schedule)?
- ✅ Check logs for execution

```bash
curl http://localhost:8080/actuator/scheduledtasks
```

---

## 📚 API Reference

### Quick Reference: All Endpoints

#### Async Operations

```bash
POST   /api/async/process                # Fire-and-forget async
POST   /api/async/process-with-result    # Async with result
POST   /api/async/batch                  # Batch async processing
GET    /api/async/status/{id}            # Check task status
POST   /api/async/long-running           # Long-running task
GET    /api/async/test-error             # Test error handling
GET    /api/async/all                    # Get all tasks
DELETE /api/async/clear                  # Clear all tasks
```

#### CompletableFuture

```bash
GET /api/cf/simple               # Simple async operation
GET /api/cf/chain                # Chained operations
GET /api/cf/combine              # Combine multiple futures
GET /api/cf/race                 # First completed wins
GET /api/cf/error-handling       # Exception handling
GET /api/cf/advanced-error       # Advanced error handling
GET /api/cf/timeout              # Timeout handling
GET /api/cf/timeout-fallback     # Timeout with fallback
GET /api/cf/performance          # Performance comparison
```

#### Parallel Streams

```bash
GET  /api/parallel/simple         # Simple parallel processing
GET  /api/parallel/filter-map     # Filter and map operations
GET  /api/parallel/reduction      # Parallel reduction
GET  /api/parallel/custom-pool    # Custom ForkJoinPool
GET  /api/parallel/when-slower    # When parallel is slower
POST /api/parallel/process        # Process dataset
GET  /api/parallel/parallelism    # Check parallelism
GET  /api/parallel/compare        # Comprehensive comparison
```

#### Virtual Threads

```bash
GET /api/virtual/execute                # Execute with virtual threads
GET /api/virtual/compare                # Platform vs virtual comparison
GET /api/virtual/io-simulation          # Simulate I/O operations
GET /api/virtual/create-directly        # Create virtual threads directly
GET /api/virtual/structured-concurrency # Structured concurrency
GET /api/virtual/stress-test            # Stress test
GET /api/virtual/info                   # Virtual thread info
```

#### Scheduled Tasks

```bash
GET  /api/scheduled/stats  # Execution statistics
POST /api/scheduled/reset  # Reset counters
GET  /api/scheduled/info   # Information
```

#### Actuator (Monitoring)

```bash
GET /actuator/health           # Health status
GET /actuator/metrics          # All metrics
GET /actuator/threaddump       # Thread dump
GET /actuator/scheduledtasks   # Scheduled tasks info
GET /actuator/env              # Environment properties
```

---

## 🎓 Further Reading

### Official Documentation

- [Java Virtual Threads (JEP 444)](https://openjdk.org/jeps/444)
- [Spring @Async](https://docs.spring.io/spring-framework/reference/integration/scheduling.html#scheduling-annotation-support-async)
- [Spring @Scheduled](https://docs.spring.io/spring-framework/reference/integration/scheduling.html#scheduling-annotation-support-scheduled)
- [CompletableFuture JavaDoc](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html)

### Books

- "Java Concurrency in Practice" by Brian Goetz
- "Modern Java in Action" by Raoul-Gabriel Urma
- "Effective Java" by Joshua Bloch (Item 80-84)

### Online Resources

- [Baeldung: Guide to CompletableFuture](https://www.baeldung.com/java-completablefuture)
- [JVM Performance Blog](https://www.optaplanner.org/blog/)
- [Inside.java (Virtual Threads)](https://inside.java/tag/loom)

### Performance Tools

- **VisualVM**: JVM monitoring and profiling
- **JMeter**: Load testing
- **Async Profiler**: Low-overhead profiling
- **Thread Dump Analyzer**: Analyzing thread dumps

---

## 🤝 Contributing

Found an issue or want to improve the examples? Contributions welcome!

---

## 📄 License

This project is created for educational purposes.

---

## 🎯 Summary

You've now learned:

✅ **5 Multi-Threading Patterns** with working examples  
✅ **Thread Pool Configuration** for different workloads  
✅ **Performance Optimization** with benchmarks  
✅ **Error Handling** in async contexts  
✅ **Monitoring** with Spring Boot Actuator  
✅ **Java 21 Virtual Threads** for massive scalability  
✅ **Production Best Practices** for real-world applications

**Next Steps:**
1. Run the application and try all examples
2. Modify thread pool sizes and observe behavior
3. Add your own endpoints using these patterns
4. Load test with tools like JMeter
5. Monitor with Actuator in production

Happy multi-threading! 🚀

