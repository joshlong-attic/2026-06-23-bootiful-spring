# Bootiful Spring *Boop*: A Dogumentary

Josh Long
Spring Developer Advocate
Java Champion
Kotlin Google Developer Expert (GDE, alumnus)
Microsoft MVP (alumnus)

Youtube:    "Coffee and Software": 
            https://www.youtube.com/@coffeesoftware

LinkedIn:   https://linkedin.com/in/joshlong

E-mail:     josh@joshlong.com

Bluesky:    @starbuxman.joshlong.com

Twitter/X:  @starbuxman

Code:       https://github.com/joshlong-attic/2026-06-23-bootiful-spring


## the benefits of transaction manager
- kafka
- rabbitmq
- jpa
- jdbc
- jms
- neo4j
- mongodb
- redis
- jta

```java
txId = start()

doWork(txId)
doMoreWorkd(txId)

try {
    commit(txId)
}
catch() {
    rollback(txId)
}
```


## in java 21+++ (best in java 24++)
### NO virtual threads
Total:    20.1147 secs
Slowest:  15.1072 secs (300%!!)
Fastest:  5.0062 secs
Average:  7.5534 secs
Requests/sec: 1.9886 (~2 RPS)
  
### YES virtual threads  
Total:  10.1312 secs
Slowest:  5.1210 secs
Fastest:  5.0092 secs
Average:  5.0653 secs
Requests/sec: 3.9482