# ADR-001: Message Broker Selection

## Status
Accepted

## Context
거래소 커넥터가 수집한 시세 데이터를 REST API, WebSocket 서빙 레이어, DB 저장, Redis 캐시 등 여러 소비자에게 전달해야 한다. 커넥터와 소비자 사이에 비동기 메시징 계층이 필요하다.

## Decision Drivers
- 여러 소비자가 같은 데이터를 독립적으로 처리 (fan-out)
- 커넥터 장애 시 데이터 유실 방지
- 로컬 개발 환경의 구성 복잡도
- 향후 재사용 가능성

## Considered Options

1. **Redis Streams** — Redis에 이미 의존하고 있으니 추가 인프라 없이 사용 가능. consumer group 지원. 다만 메시지 보존/replay 기능이 Kafka에 비해 제한적이고, 대량 데이터 처리 시 Redis에 부하가 집중된다.

2. **Apache Kafka** — 검증된 분산 이벤트 스트리밍 플랫폼. consumer group 기반 fan-out, 메시지 보존, replay 가능. KRaft 모드로 Zookeeper 없이 단일 노드 운영 가능. 다만 JVM 기반이라 메모리 소비가 큼.

3. **RabbitMQ** — AMQP 기반 전통적인 메시지 브로커. 라우팅이 유연하지만 이 프로젝트에서는 단순한 topic 기반 pub/sub만 필요해서 오버스펙.

## Decision
Apache Kafka (KRaft mode)를 사용한다.

## Rationale
Redis Streams가 인프라 측면에서 가장 간단하지만, 시계열 데이터를 다루는 이 프로젝트의 특성상 메시지 보존과 replay가 중요하다. 거래소 데이터 수집 과정에서 consumer 쪽에 문제가 생겼을 때 offset 기반으로 재처리할 수 있어야 한다.

KRaft 모드 덕분에 Zookeeper 의존성이 없어져서 docker-compose 구성이 단순해졌다. 단일 브로커로도 개발/MVP 목적에는 충분하다.

RabbitMQ는 AMQP의 유연한 라우팅이 강점이지만, 여기서는 `market.ticker`, `market.trade`, `market.candle` 같은 단순 토픽 구조면 된다.

## Consequences
- Docker Compose에 Kafka 컨테이너 추가 (메모리 ~512MB 이상 필요)
- Spring Kafka 의존성 추가
- 로컬 개발 시 Kafka가 기동될 때까지 대기 필요
- 테스트 시 Testcontainers로 Kafka 인스턴스 사용
