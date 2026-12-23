# 봄봄 백엔드 컨벤션

## 코드와 이름

- record와 DTO의 파라미터는 줄마다 쓴다. 일반 메서드는 파라미터가 4개 이상이거나 3개여도 선언이 길면 줄을 나눈다. 체인 호출은 한 줄에 하나씩 쓴다.
- 클래스 선언 다음 줄은 비운다. 메서드는 public static, public, private static, private 순서로 둔다. 파라미터에 final을 붙이지 않는다.
- 읽기 쉬운 긍정 조건과 early return을 우선하고 복잡한 조건은 의미를 드러내는 메서드로 뽑는다. 단순 조회 외의 계산에 get 접두어를 피한다. 불필요한 축약과 메서드 이름의 객체명 반복을 피한다.
- 클래스는 명사·명사구, 메서드는 동사로 짓는다. 예를 들어 문의를 생성하는 클래스는 InquiryCreationService가 적절하다. 미완료 작업과 알려진 결함은 TODO, FIXME로 의도를 남긴다.
- 숫자 증가는 +=를 쓴다. 객체 생성은 빌더를 기본으로 하고 목적이 분명한 경우 정적 팩토리를 사용한다.

## API와 계층

- 패키지는 api/v1 아래 도메인별 controller, service, repository, domain, dto/request, dto/response로 나눈다. auth와 exception은 해당 공통 책임으로 둔다.
- Controller는 기본적으로 응답 DTO를 반환한다. 상태 코드를 동적으로 바꾸거나 헤더를 추가할 때 ResponseEntity를 쓴다. RequestBody와 ResponseBody에는 DTO를 사용한다. RequestParam이 2개 이상이면 ModelAttribute를 사용한다.
- 요청 DTO는 Controller에서 Service로 그대로 전달한다. 쿼리스트링은 별도로 전달할 수 있다. 요청값은 DTO에서, 비즈니스 규칙은 Service에서 검증한다. Service의 반환값은 DTO로 구성한다.
- DTO 이름은 Request 또는 Response로 끝낸다. 엔티티를 받아 DTO 내부에서 변환한다. 인자가 하나이면 from, 둘 이상이면 of를 사용한다.
- Service 메서드는 비즈니스 의미를 드러낸다. Controller의 메서드명은 대응하는 Service 메서드명과 맞춘다. Repository는 save, findById, deleteById 같은 JPA 이름을 따른다. Service 간 의존은 단방향으로 유지한다.

## 트랜잭션과 저장소

- Transactional은 클래스 상단에 둔다. 리스너에서 호출하는 Service 메서드를 다른 흐름에서도 재사용하면 Service는 REQUIRED, 리스너는 REQUIRES_NEW로 둔다. 해당 이벤트 전용이면 Service가 REQUIRES_NEW 경계를 맡는다. 실제 프록시를 통과하는지 확인한다.
- OSIV는 끈다. DTO 변환 시 지연 로딩이 필요한 세션의 범위를 확인한다.
- 데이터는 가능한 한 정규화한다. 테이블명에는 DB 예약어를 쓰지 않는다. Column 속성 중 nullable을 먼저 쓴다. 조회는 파생 메서드를 우선하고 필요하면 Query를 쓴다. 오름차순 정렬에서 ASC 표기는 생략한다.
- Modifying의 flushAutomatically는 벌크 SQL 직전의 명시적 flush다. 같은 트랜잭션의 보류된 변경이 조회 조건, 대상 행이나 제약조건에 영향을 주는지 확인한다. ID가 이미 확정된 단순 삭제에서 플래그를 일률적으로 요구하지 않는다. AUTO flush, 영속성 컨텍스트 크기, 잠금 시간을 고려하고 측정하지 않은 비용을 단정하지 않는다. clearAutomatically는 실행 뒤 관리 상태를 비우는 별개의 옵션이므로 미반영 변경과 후속 참조를 따로 검토한다.

## 로그인 인자

- 단순 식별, 권한 확인, 회원별 목록 조회, getReferenceById로 연관관계를 매핑하는 흐름에는 Long memberId를 사용할 수 있다. 최신 상태가 결정에 영향을 주면 ID로 필요한 시점에 DB를 조회한다.
- 최신성 요구가 낮은 프로필 표시나 세션의 회원 속성만으로 충분한 로직은 Member member를 사용할 수 있다. 같은 회원을 불필요하게 다시 조회하는지 살핀다.

## 예외와 로그

- 프로젝트의 추상화된 커스텀 예외 체계를 따른다. 실제 사용 중인 예외 타입과 ErrorDetail을 확인한다.
- CIllegalArgumentException에는 메서드 파라미터를 식별할 문맥을 담는다. ENTITY_NOT_FOUND에는 ENTITY_TYPE, FORBIDDEN_RESOURCE에는 OPERATION과 요청자·대상의 관계 등 거부 이유를 추가한다. CServerErrorException에는 파라미터 문맥과 실패한 작업을 OPERATION에 담는다. 인증키, 비밀번호, 토큰이나 민감한 본문은 문맥에 그대로 넣지 않는다. 요청 URL이나 예외 메시지에 포함된 인증키와 토큰도 로그나 Discord 알림에 노출될 수 있으므로 최종 출력 전에 가려지는지 확인한다.
- DEBUG는 개발 진단, INFO는 작업 시작·완료 등 의미 있는 정상 이벤트, WARN은 예상 가능한 실패 중 주의가 필요한 상황, ERROR는 기능 실패 등 즉각 조치가 필요한 상황에 쓴다. 환경 기본 방향은 DEV DEBUG, PROD WARN이다. traceId 등 세부 로깅 정책은 논의 중이므로 미적용만으로 필수 수정으로 올리지 않는다.

## 테스트

- 최소 보장 경로는 Service에서 Repository까지다. 단위 테스트는 기능 중요도에 따라 선택한다. Swagger 계약과 Controller 구현 일치, 검증 애노테이션 동작, 쿼리스트링 경계값을 확인해야 할 때 Controller 테스트를 검토한다.
