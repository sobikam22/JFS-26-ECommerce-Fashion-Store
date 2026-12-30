# Production monitoring checklist

Thresholds are example starting points; tune them to the application's normal traffic.

## Availability
- [ ] Probe `/actuator/health` every minute; alert after 3 consecutive failures.
- [ ] Track uptime against a target such as 99.9% per month.
- [ ] Alert on unexpected restarts.

## Latency
- [ ] Track p50, p95 and p99 response time for each endpoint.
- [ ] Alert if p95 stays above 500 ms for 5 minutes.
- [ ] Monitor database and external service call times.

## Errors
- [ ] Alert if 5xx responses exceed 1% of requests for 5 minutes.
- [ ] Watch for spikes in ERROR logs and validation WARN logs.
- [ ] Confirm errors can be traced by request ID.

## Resource use
- [ ] CPU above 80% for 10 minutes.
- [ ] JVM heap above 85% after garbage collection, and long GC pauses.
- [ ] Disk above 80%, including log storage.
- [ ] Busy request threads and database connection pool near their limits.

## Logs and response
- [ ] Log rotation and retention period configured; access restricted.
- [ ] No passwords, tokens or personal data in logs.
- [ ] Every alert has an owner and a short response step.
