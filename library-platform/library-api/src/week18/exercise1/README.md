Finished exercise 1 Expose Actuator metrics in Library API locally
PS C:\Users\ALVIN\lj-cit> curl.exe "http://localhost:8080/actuator/metrics/http.server.requests?tag=uri:/loans&tag=method:POST"                                         
{"name":"http.server.requests","baseUnit":"seconds","measurements":[{"statistic":"COUNT","value":201.0},{"statistic":"TOTAL_TIME","value":2.0151764},{"statistic":"MAX","value":0.573882}],"availableTags":[{"tag":"exception","values":["none"]},{"tag":"error","values":["none"]},{"tag":"outcome","values":["SUCCESS"]},{"tag":"status","values":["200"]}]}
PS C:\Users\ALVIN\lj-cit> 

For part 2
{
"name": "http.server.requests",
"baseUnit": "seconds",
"measurements": [
{
"statistic": "COUNT",
"value": 1
},
{
"statistic": "TOTAL_TIME",
"value": 0.7905193
},
{
"statistic": "MAX",
"value": 0.7905193
}
],
"availableTags": [
{
"tag": "exception",
"values": [
"none"
]
},
{
"tag": "error",
"values": [
"none"
]
},
{
"tag": "outcome",
"values": [
"SUCCESS"
]
},
{
"tag": "status",
"values": [
"200"
]
}
]
}

---

## Baseline — Find Your Slowest Endpoint

Measured **2026-12-12** on commit `d70aa49`, Spring Boot 3.4.0, `local` profile, Kafka up on `localhost:9092`, one seeded loan (`loanId=1`).

Method: Postman Collection Runner — 2 GET requests × 20 iterations, 0 ms delay (20 calls per endpoint). The app was freshly started so `COUNT` is exactly 20 per endpoint.

| Endpoint | Method | COUNT | TOTAL_TIME (s) | MAX (s) | Avg (ms) = TOTAL_TIME / COUNT × 1000 |
|---|---|---|---|---|---|
| `/loans` | GET | 20 | 0.0919158 | 0.0207402 | 4.60 |
| `/loans/{loanId}` | GET | 20 | 0.0918504 | 0.0158918 | 4.59 |

**Slowest endpoint: `GET /loans`** — highest MAX (20.74 ms) and highest TOTAL_TIME; the averages are effectively tied (~4.6 ms).

Metric queries used:

```
/actuator/metrics/http.server.requests?tag=uri:/loans&tag=method:GET&tag=status:200
/actuator/metrics/http.server.requests?tag=uri:/loans/{loanId}&tag=method:GET&tag=status:200
```

This baseline is what Section 8 will compare against.