# ADR-002: Time-series Storage

## Status
Accepted

## Context
OHLCV 캔들 데이터, 티커 스냅샷 등 시계열 성격의 데이터를 저장하고 시간 범위 기반 쿼리를 효율적으로 처리해야 한다.

## Decision Drivers
- 시간 범위 조회 성능 (최근 N시간의 1분봉 등)
- 데이터 리텐션 정책 적용 용이성
- 운영 복잡도 (별도 인프라 최소화)
- 기존 PostgreSQL과의 호환성

## Considered Options

1. **Plain PostgreSQL + 파티셔닝** — 네이티브 테이블 파티셔닝으로 시간 기반 분할. 추가 인프라 불필요하지만 파티션 관리, 자동 압축, 연속 집계 등을 직접 구현해야 함.

2. **TimescaleDB** — PostgreSQL 확장이라 기존 PG 위에 올리면 됨. hypertable 기반 자동 청크 분할, 데이터 리텐션 정책, continuous aggregate 등 시계열 전용 기능 내장.

3. **InfluxDB** — 전용 시계열 DB. 쓰기 성능이 뛰어나지만 별도 인프라 + 별도 쿼리 언어(Flux/InfluxQL). JPA와 통합 불가.

## Decision
TimescaleDB를 사용한다.

## Rationale
InfluxDB는 성능 면에서 매력적이지만 완전히 별도의 인프라이고, JPA 생태계와 통합할 수 없다. 이 프로젝트는 시계열 데이터만 다루는 게 아니라 API Key, 마켓 정보 등 관계형 데이터도 함께 저장하므로 PostgreSQL 기반이 자연스럽다.

TimescaleDB는 PostgreSQL 확장이라 `timescale/timescaledb` Docker 이미지만 쓰면 되고, JDBC 드라이버도 표준 PG 드라이버 그대로 사용한다. Flyway 마이그레이션에서 `SELECT create_hypertable(...)` 호출로 hypertable 생성이 가능하다.

plain PG 파티셔닝 대비 자동 청크 관리, `drop_chunks()` 기반 리텐션, continuous aggregate 같은 기능을 공짜로 얻는다.

## Consequences
- Docker 이미지가 `postgres` → `timescale/timescaledb:latest-pg16`로 변경
- Flyway 마이그레이션에서 TimescaleDB 확장 활성화 및 hypertable 생성 필요
- JPA의 `ddl-auto`로는 hypertable을 만들 수 없으므로 스키마 관리는 전적으로 Flyway에 위임
- Testcontainers에서도 TimescaleDB 이미지를 사용해야 함
