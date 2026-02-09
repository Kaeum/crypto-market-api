# ADR-004: Circuit Breaker Implementation

## Status
Accepted

## Context
거래소 API는 외부 의존성이라 언제든 장애가 날 수 있다. 한 거래소가 응답하지 않을 때 다른 거래소 커넥터까지 영향받지 않도록 장애 격리가 필요하다.

## Decision Drivers
- 거래소별 독립적 장애 격리
- 설정의 유연성 (실패 임계값, 대기 시간 등)
- Spring Boot 4 호환성

## Considered Options

1. **Resilience4j Spring Boot Starter** — 어노테이션 기반으로 간편하게 적용 가능. 하지만 2025년 5월 기준 Spring Boot 4.x (Spring 7) 호환 starter가 아직 릴리스되지 않았다.

2. **Resilience4j Core (programmatic)** — starter 없이 core 모듈만 사용해서 코드로 직접 CircuitBreaker 인스턴스를 생성·관리. Boot 버전과 무관하게 동작.

3. **직접 구현** — 상태 머신을 직접 만드는 것. 학습 목적으로는 가치가 있지만 프로덕션 수준의 스레드 안전성, 타이머 관리 등을 직접 구현하는 건 투자 대비 효용이 낮다.

## Decision
Resilience4j core 모듈을 programmatic 방식으로 사용한다.

## Rationale
Boot 4 starter가 없는 상황에서 선택지는 core 직접 사용 또는 자체 구현인데, Resilience4j core는 충분히 가볍고 Boot 의존성 없이 사용할 수 있다. `CircuitBreakerRegistry`에서 거래소별 인스턴스를 꺼내 쓰는 방식이면 코드도 깔끔하다.

포트폴리오 관점에서도 "Spring Boot starter가 없어서 programmatic으로 전환했다"는 실질적인 판단을 보여줄 수 있다.

## Consequences
- `resilience4j-circuitbreaker` core 의존성만 추가 (starter 아님)
- `CircuitBreakerConfig`, `CircuitBreakerRegistry`를 Spring Bean으로 등록
- 거래소별 Circuit Breaker 인스턴스를 이름으로 관리
- 어노테이션 대신 `circuitBreaker.executeSupplier(...)` 같은 명시적 호출
- 모니터링은 actuator 연동 없이 로그 기반으로 처리 (MVP 범위)
