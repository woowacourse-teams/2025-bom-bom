# 백엔드 PR 리뷰

PR의 변경 줄, 실제 호출 경로, 사용자나 운영에 미치는 결과를 함께 확인한다. PR 본문의 Review Point마다 확인 결과와 근거를 적는다. 테스트를 읽은 것과 직접 실행한 것을 구분한다. 자동 리뷰는 한국어 COMMENT로 게시한다.

## 심각도와 근거

- Critical은 데이터 손실, 권한 침해, 서비스 중단처럼 심각한 결과가 발생하는 경로가 확인될 때 쓴다.
- Major는 재현 조건과 잘못된 동작을 구체적으로 설명할 수 있는 버그에 쓴다.
- Minor는 팀이 정한 컨벤션 위반이나 좁은 범위의 개선이다. 같은 규칙의 반복은 한 건으로 모으고 우선순위 높은 세 건까지만 적는다.

## 지적하지 말 것

기존 코드 전반의 정리, 개인 취향, 측정 근거 없는 성능 주장, formatter가 자동으로 잡는 항목은 생략한다. 참고 사례는 이번 변경에도 같은 조건이 성립할 때만 적용한다.

## 기존 리뷰에서 확인한 사례

리뷰는 제안과 작성자의 답글을 함께 읽는다. 수정했다고 명시한 결론과 그 PR에서만 유지하기로 한 예외를 구분한다. 아래 사례는 같은 호출 경로와 조건이 있을 때 참고한다. 전체 PR의 조사 범위와 리뷰 건수는 [조사 목록](history.md)에 있다.

- 벌크 삭제에서 처음에는 일관성을 위해 강제 flush를 켜자는 의견이 있었지만, 논의 후 정합성에 필요한 경우에만 사용하기로 하고 해당 옵션을 제거했다. 리뷰어는 앞선 제안과 마지막 합의를 구분한다. [#477 제안](https://github.com/woowacourse-teams/2025-bom-bom/pull/477#discussion_r2443897579), [#477 최종 합의와 수정 커밋](https://github.com/woowacourse-teams/2025-bom-bom/pull/477#discussion_r2445520209)
- 예외 문맥은 팀에서 논의한 ENTITY_TYPE, OPERATION 기준을 따른다. 요청 경계에서는 유효하지 않은 ID나 누락된 필드를 검증하고, API 문서에서 생성된 타입이 실제 HTTP 입력과 맞는지 확인한다. [#214 예외 기준](https://github.com/woowacourse-teams/2025-bom-bom/pull/214#discussion_r2275839314), [#53 ID 검증](https://github.com/woowacourse-teams/2025-bom-bom/pull/53#discussion_r2222104718), [#181 Swagger 타입](https://github.com/woowacourse-teams/2025-bom-bom/pull/181#discussion_r2259089943)
- 시간에 의존하는 판정은 테스트에서 기준 시각을 고정할 수 있어야 한다. 비동기 처리에서 실제 읽은 날짜가 중요하면 이벤트 소비 시각과 사용자 행동 시각이 달라지는 경우를 확인한다. [#671 Clock 주입](https://github.com/woowacourse-teams/2025-bom-bom/pull/671#discussion_r2823211876), [#757 이벤트 시각](https://github.com/woowacourse-teams/2025-bom-bom/pull/757#discussion_r3217433141)
- 페이징 목록에서 말하는 ‘마지막 메시지’가 미리보기·커서·읽음 판정에서 같은 레코드를 뜻하는지 확인한다. 실제 서비스의 정렬 계약을 먼저 읽는다. [#870 정렬 기준 논의](https://github.com/woowacourse-teams/2025-bom-bom/pull/870#discussion_r4629828760), [#884 후속 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/884#discussion_r4691360758)
- 이벤트가 REQUIRES_NEW로 커밋한 데이터는 바깥 테스트 트랜잭션의 롤백 후에도 남을 수 있다. 독립 실행과 전체 테스트에서 같은 결과가 나도록 격리 방식을 확인한다. [#274 테스트 격리](https://github.com/woowacourse-teams/2025-bom-bom/pull/274#discussion_r2323926163), [#570 전파 속성과 재사용](https://github.com/woowacourse-teams/2025-bom-bom/pull/570#discussion_r2609619072)
- 설정 키를 추가하면 어떤 프로필이 그 값을 읽는지, 배포·CI에서 어떤 경로로 제공하는지 확인한다. 시크릿 값 자체를 PR에 요구하지 않는다. [#69 설정 논의](https://github.com/woowacourse-teams/2025-bom-bom/pull/69)
- 구현이 비슷해도 한 API가 보장해야 하는 원자성이 다르면 별도 서비스 메서드를 둘 근거가 된다. 조회 횟수와 메모리 처리 사이의 선택에는 실제 데이터 상한을 반영한다. [#225 트랜잭션 경계](https://github.com/woowacourse-teams/2025-bom-bom/pull/225), [#227 북마크 개수 상한](https://github.com/woowacourse-teams/2025-bom-bom/pull/227)
- AFTER_COMMIT 후속 작업의 쓰기가 커밋되는지, 부가 기능 실패 때 어떤 변경까지 롤백해야 하는지 확인한다. 호출 빈도 제한값은 실제 사용 분포와 제품 정책에 비춰 검토한다. [#528 이벤트 리스너](https://github.com/woowacourse-teams/2025-bom-bom/pull/528), [#757 읽기 처리](https://github.com/woowacourse-teams/2025-bom-bom/pull/757)
- 중복 저장을 허용하는 API는 같은 요청 두 건이 경합해도 최종 응답과 저장 상태가 계약대로인지 확인한다. 예외를 잡은 트랜잭션이 커밋되는지도 본다. 탈퇴 때 자유 입력을 지우고 통계용 분류를 유지했던 결정은 해당 데이터 정책의 사례다. [#879 반영 내역](https://github.com/woowacourse-teams/2025-bom-bom/pull/879#issuecomment-7084607384)
- 배지 조회 인덱스를 검토할 때 상위 회원을 먼저 좁히는 범위, 회원별 정렬, 쓰기 비용과 실제 실행 계획을 함께 살핀다. 필터 조합마다 인덱스 하나를 요구하지 않는다. [#804 설계 논의](https://github.com/woowacourse-teams/2025-bom-bom/pull/804#issuecomment-5255289986)
- 알림 수신을 거부한 회원은 재시도해도 발송할 수 없다. 재시도 가능한 장애와 사용자 정책에 따라 종료한 건을 나눠 실패 집계와 후속 작업을 확인한다. [#831 처리 결과](https://github.com/woowacourse-teams/2025-bom-bom/pull/831#issuecomment-5925388566)
- OAuth 가입처럼 주 작업과 선택적인 후속 작업이 함께 있으면, 후속 작업 실패 때 상태 코드, 로그인 상태, DB 저장 결과가 유지되는지 검증한다. 서비스 호출 횟수만 확인하는 테스트로 대체하면 이 회귀를 놓친다. [#897 테스트 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/897#issuecomment-7342189504)

- 문의방 생성에서는 공백만 있는 메시지와 빈 이미지 목록이 동시에 들어오는 경로를 확인했다. 여러 유효한 입력 형태를 지원하는 API는 각각의 조합을 테스트한다. 서비스 이름과 책임은 생성 흐름이 속한 도메인을 기준으로 판단한다. [PR #884](https://github.com/woowacourse-teams/2025-bom-bom/pull/884)
- 알림 통계에서는 집계 실패가 실제 발송까지 막는지, 기기 시도 횟수와 알림 건수의 분모가 섞이는지 확인했다. 엔티티 인덱스와 실제 마이그레이션도 대조했다. [PR #888](https://github.com/woowacourse-teams/2025-bom-bom/pull/888)
- 공휴일 동기화에서는 월말과 연말 경계, 빈 응답에서 기존 데이터 보존, 실행 월과 실패 이유를 알림에서 식별할 수 있는지 확인했다. [PR #878](https://github.com/woowacourse-teams/2025-bom-bom/pull/878)

## 문장 작성 기준

발생 조건, 결과, 수정 방향을 간결하게 쓴다. 재리뷰에서는 이전 지적과 사람의 답글을 현재 코드와 대조하고 고쳐진 문제를 중복 게시하지 않는다.

## 실행 설정

저장소 Actions secret에 CLAUDE_CODE_OAUTH_TOKEN을 등록한다. 워크플로가 대상 브랜치에 들어간 뒤 같은 저장소의 backend/ 변경 PR을 열거나 갱신하면 실행된다. claude-review 라벨로 재실행할 수 있다. 검증된 결과는 별도 게시 작업에서 PR에 남긴다.
