# ADR-005: API Authentication & Rate Limiting

## Status
Accepted

## Context
공개 API지만 남용 방지를 위해 인증과 속도 제한이 필요하다. 실제 시세 API 서비스(CoinGecko, CoinMarketCap 등)처럼 API Key 기반 인증 + 플랜별 rate limit 구조를 구현한다.

## Decision Drivers
- 구현 단순성 (OAuth2까지는 필요 없음)
- 플랜별 차등 제한 (FREE, BASIC, PRO)
- 분산 환경에서도 동작하는 rate limiting
- 클라이언트가 제한 상태를 알 수 있어야 함

## Considered Options

### 인증
1. **API Key (헤더)** — `X-API-Key` 헤더로 전달. 구현 간단, 대부분의 데이터 API가 이 방식 사용.
2. **JWT** — 토큰 기반 인증. 사용자 세션 관리가 필요한 경우 적합하지만 이 프로젝트에서는 과잉.
3. **OAuth2 Client Credentials** — 머신 간 인증에 적합하지만 인증 서버 구축이 필요해서 오버스펙.

### Rate Limiting
1. **Redis Sliding Window Counter** — Redis MULTI/EXEC로 원자적 처리. 분산 환경에서도 동작하고 정확도가 높음.
2. **Bucket4j** — Token bucket 라이브러리. Redis, Hazelcast 등과 연동 가능하지만 추가 의존성.
3. **Spring Cloud Gateway Rate Limiter** — Gateway가 필요. 단일 서비스에서는 과잉.

## Decision
API Key 헤더 인증 + Redis sliding window rate limiting을 직접 구현한다.

## Rationale
API Key는 이 서비스의 사용 패턴에 가장 적합하다. 클라이언트가 키를 발급받고 요청마다 헤더에 포함하는 단순한 흐름. JWT나 OAuth2는 사용자 인증/인가가 복잡한 경우에 적합한데, 여기서는 "이 키가 유효한가"와 "어떤 플랜인가"만 확인하면 된다.

Rate limiting은 Redis sliding window를 직접 구현한다. Lua 스크립트나 MULTI/EXEC로 원자적 카운팅이 가능하고, 키 구조도 단순하다. Bucket4j 같은 라이브러리도 고려했지만 sliding window 하나 구현하는 데 라이브러리까지 끌어오는 건 좀 과하다.

API Key 포맷은 `{keyId}.{secret}` 형태. keyId로 DB 조회해서 플랜 정보를 가져오고, secret을 해시 비교한다.

### 플랜별 제한
| Plan | Rate Limit |
|------|-----------|
| FREE | 60 req/min |
| BASIC | 300 req/min |
| PRO | 1000 req/min |

### 응답 헤더
```
X-RateLimit-Limit: 60
X-RateLimit-Remaining: 45
X-RateLimit-Reset: 1700000000
```

## Consequences
- Spring Security 필터 체인에 커스텀 필터 2개 추가 (인증, rate limit)
- API Key 저장을 위한 DB 테이블 필요
- Redis에 rate limit 카운터 저장 (키 TTL로 자동 정리)
- `/api/v1/markets`, `/api/v1/exchanges` 같은 공개 엔드포인트는 인증 제외
- secret은 DB에 평문 저장하지 않고 SHA-256 해시 저장
