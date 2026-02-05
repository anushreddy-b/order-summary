## Order Summary Using Streams + ExecutorService

### Problem Statement (Brief)
Compute three analytics from `orders.csv`:
1) Total revenue for DELIVERED orders only  
2) Revenue per city  
3) Top 3 categories by revenue (descending)  

Also compute the above three analytics in parallel using `ExecutorService`.

### Flow (High Level)
1) `OrderLoader` reads `orders.csv` into a `List<Order>`.
2) `OrderAnalytics` uses Java Streams to compute:
   - delivered revenue total
   - delivered revenue per city
   - top 3 categories by delivered revenue (sorted desc)
3) `OrderAnalytics.computeAllInParallel()` runs the three computations concurrently
   using a fixed thread pool and returns a combined result.
4) `OrderAnalyticsRunner` loads the data and prints the results.

### New Additions in This Repo
- `OrderAnalytics` (analytics methods + parallel execution)
- `OrderAnalyticsRunner` (simple main to run and print results)
- `OrderLoader` updated to accept a CSV path (defaults to `orders.csv`)

### Run
```
mvn -q clean package
java -cp target/classes com.greenko.OrderAnalyticsRunner
```
