# ADR-006: WebSocket Client for Exchange Connections

## Status
Accepted

## Context
거래소 실시간 데이터(티커, 체결)를 수신하려면 거래소 WebSocket API에 클라이언트로 접속해야 한다. Java에서 WebSocket 클라이언트를 구현하는 방법이 여러 가지 있다.

## Decision Drivers
- 추가 의존성 최소화
- Java 21의 Virtual Thread와 호환
- 자동 재연결 구현 용이성
- 거래소별 프로토콜 차이 대응 (텍스트/바이너리, 압축 등)

## Considered Options

1. **Java 11+ HttpClient WebSocket (java.net.http)** — JDK 내장. 추가 의존성 없음. 비동기 Listener 패턴. 다만 고수준 편의 기능(자동 재연결, ping/pong 관리)은 직접 구현해야 함.

2. **Spring WebSocketClient (Jetty/Tomcat)** — Spring 프레임워크의 WebSocket 클라이언트. STOMP 서버 쪽과 일관된 API지만, 거래소 연결에는 raw WebSocket이 필요해서 Spring의 STOMP 추상화는 쓸모없음.

3. **OkHttp WebSocket** — Square의 HTTP 클라이언트. WebSocket 지원 잘 되어 있고 사용법이 깔끔. 다만 OkHttp를 이것만을 위해 가져오는 건 좀 아깝다.

4. **Tyrus (JSR 356 reference implementation)** — Java EE WebSocket 스펙 구현체. 무겁고 최근 개발이 활발하지 않음.

## Decision
Java 내장 `java.net.http.HttpClient`의 WebSocket API를 사용한다.

## Rationale
이 프로젝트는 이미 Java 21을 쓰고 있고, JDK 내장 HttpClient의 WebSocket API가 충분히 쓸만하다. CompletableFuture 기반 비동기 처리를 지원하고, Virtual Thread와도 잘 어울린다.

자동 재연결이나 exponential backoff 같은 기능은 직접 구현해야 하지만 어차피 거래소별로 재연결 전략이 다를 수 있어서(구독 메시지 재전송 등) 직접 제어하는 게 나을 수 있다.

OkHttp도 좋은 선택이지만 REST 호출은 Spring의 RestClient를 쓸 거고, WebSocket만을 위해 추가 의존성을 들이는 건 불필요하다.

## Consequences
- 추가 의존성 없음
- `WebSocketConnectionManager`를 직접 구현해서 연결 관리, 재연결, 구독 처리
- 거래소별 WebSocket 핸들러가 `WebSocket.Listener` 구현
- 연결 끊김 감지 + exponential backoff 재연결 로직 필요
- 바이너리 프레임(Upbit MessagePack) 처리를 위한 추가 작업 필요할 수 있음
