# Personal HTTPS Server

## Framework Decision 
- Maximum control over every aspect of server implementation without framework overhead.
- Direct use of HTTPSServer and SSLContext providing transparency in TLS handling, Thread management and HTTP/2 negotiation.

## Non-Functional Requirement

### Performance Target
- 10,000+ Concurrent connections.
- 50,000+ requests/second.
- p95 < 10ms and p99 < 50ms.
- Below 512MB heap under normal load.

### Protocol Requirement
- TLS - 1.2 and 1.3 with strong cipher suites.
- ALPN negotiation with h2 support.
- Connection reuse for persistent client.

### Operational Requirement
- Graceful Shutdown.
- Request Timeout {30 seconds default}.
- Idle Connection Timeout {60 seconds default}.

### Observability
- Metrics - Prometheus export.
- Logging - Logging with CorrelationID.
- Health Check

### Security
- Rate Limiting - Per IP per token.
- Circuit Breaker for Repeat Offenders.