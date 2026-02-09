# ADR-003: Exchange Data Normalization Strategy

## Status
Accepted

## Context
Binance, Upbit, Bithumb 각 거래소는 API 응답 포맷이 전부 다르다. 심볼 표기법(BTCUSDT vs KRW-BTC vs BTC_KRW), 필드명, 타임스탬프 단위, 가격/수량 자릿수 등이 모두 제각각이다. 이걸 단일 도메인 모델로 정규화하는 전략이 필요하다.

## Decision Drivers
- 거래소 추가 시 기존 코드 영향 최소화
- 정규화 로직의 테스트 용이성
- 도메인 모델의 거래소 종속성 제거

## Considered Options

1. **공통 Normalizer 하나로 처리** — if-else 또는 switch로 거래소별 분기. 단순하지만 거래소가 늘어날수록 분기가 복잡해지고 테스트하기 어려움.

2. **거래소별 Normalizer 분리** — 각 거래소마다 전용 Normalizer 구현체. 거래소별 DTO를 받아서 공통 도메인 객체로 변환. 각각 독립적으로 테스트 가능.

3. **Generic 매핑 프레임워크 사용 (MapStruct 등)** — 매핑 프레임워크로 자동 변환. 필드명만 다른 경우엔 좋지만, 심볼 반전(Upbit), 타임스탬프 단위 변환 등 로직이 들어가면 오히려 복잡해짐.

## Decision
거래소별 전용 Normalizer를 각각 구현한다.

## Rationale
거래소 API 간의 차이가 단순한 필드명 매핑 수준이 아니다.

- Binance: `BTCUSDT` → base/quote 분리에 규칙 필요, 타임스탬프 ms
- Upbit: `KRW-BTC` → quote-base 순서가 반전, WebSocket 기본 MessagePack
- Bithumb: 캔들 응답의 필드 순서가 `[ts, open, close, high, low, vol]`로 close가 high/low 앞에 옴

이런 거래소별 특수성은 각 Normalizer 안에 캡슐화하는 게 맞다. 거래소 DTO는 각 거래소 패키지에 두고, 공통 도메인 모델(`Ticker`, `Candle`, `Trade`)은 domain 패키지에 둔다.

MapStruct 같은 매핑 프레임워크는 1:1 필드 매핑에는 좋지만 여기선 커스텀 로직이 많아서 그냥 직접 변환 메서드 쓰는 게 낫다.

## Consequences
- 거래소당 Normalizer 클래스 하나씩 추가
- 거래소별 원본 응답 DTO가 별도로 존재 (Binance DTO, Upbit DTO 등)
- Normalizer는 순수 변환 로직만 가지므로 mock 없이 단위 테스트 가능
- 거래소를 새로 추가할 때: DTO + Normalizer + Connector만 구현하면 됨
