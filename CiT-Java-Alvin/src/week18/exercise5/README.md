# Exercise 5: Redis by Hand

## 16. Start Redis in Docker and open `redis-cli`
Commands used:
```bash
docker run -d --name redis -p 6379:6379 redis
docker exec -it redis redis-cli
```

What I ran/verified in this environment (Redis container was already running):
```text
$ docker ps
CONTAINER ID   IMAGE   ...  STATUS         PORTS                    NAMES
10e375b78bfd   redis   ...  Up 9 minutes   0.0.0.0:6379->6379/tcp   redis

$ docker exec redis redis-cli PING
PONG
```

## 17. Store a book title with a 30-second expiry; watch TTL count down, then GET it after it expires
Commands:
```bash
SET book:title "Clean Code" EX 30
TTL book:title
# wait and check again
TTL book:title
# after expiry
GET book:title
```

Observed:
```text
$ docker exec redis redis-cli SET book:title "Clean Code" EX 30
OK

$ docker exec redis redis-cli TTL book:title   # (checked over time)
11
8
4

$ docker exec redis redis-cli EXPIRE book:title 2
1
$ (after 3 seconds)
$ docker exec redis redis-cli TTL book:title
-2
$ docker exec redis redis-cli GET book:title
(nil)
```

`TTL` counts down to expiry; after expiry Redis returns `-2` for TTL (key missing) and `GET` returns `(nil)`.

## 18. Simulate the login rate limiter: run `INCR` and `EXPIRE` on a key and call `INCR` eleven times
Pattern:
```bash
INCR rate:login:0772123456          # 1 on the first attempt
EXPIRE rate:login:0772123456 60     # set only when the count is 1
# if INCR ever returns more than 10 -> reply 429 Too Many Requests
```

Observed (11 attempts):
```text
$ docker exec redis redis-cli DEL rate:login:0772123456
0
INCR #1  -> 1   (then EXPIRE rate:login:0772123456 60)
INCR #2  -> 2
INCR #3  -> 3
INCR #4  -> 4
INCR #5  -> 5
INCR #6  -> 6
INCR #7  -> 7
INCR #8  -> 8
INCR #9  -> 9
INCR #10 -> 10
INCR #11 -> 11  => over limit, respond 429 Too Many Requests

$ docker exec redis redis-cli TTL rate:login:0772123456
56
```

## 19. Why rate limiting with `INCR` is safe when many requests arrive together
`INCR` is atomic in Redis (Redis executes commands single-threaded), so concurrent requests cannot interleave and "lose" increments. Each request gets a unique, increasing return value (1,2,3,...), which makes the limit check reliable even under bursts.

Why this pattern is safe:
- **Atomic counter:** no read-modify-write race condition (`GET` then `SET` would be unsafe without a transaction/Lua).
- **Correct thresholding:** because every request observes the incremented count, request 11 will see `11` and can be rejected with `429`.
- **Window expiry:** `EXPIRE` is set when count is 1 to create a fixed 60-second window; later requests do not reset the window.

Production note: to avoid the small edge case where the process crashes between `INCR` and `EXPIRE` (key left without TTL), set expiry atomically when first creating the counter (e.g. Lua script, or `SET key 1 EX 60 NX` + `INCR` pattern depending on design).
