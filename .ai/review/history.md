# PR 리뷰 조사 목록

원본 저장소의 열린 PR, 병합 PR, 미병합 종료 PR을 번호별로 조회했다. 전체 PR을 수록하고 변경 경로가 `backend/`인 파일이 하나라도 있으면 백엔드 변경으로 표시했다. 복합 PR의 건수는 PR 전체 기준이며 봇, 승인, 답글을 포함한다. 일반 댓글은 리뷰 제출이나 인라인 댓글과 별도로 집계했다. 2026년 12월 23일 조회 기준이다. 전체 911개 중 백엔드 변경 PR은 550개다. 이 중 리뷰 제출 또는 인라인 댓글이 있는 PR은 313개이며, 237개에는 두 기록이 모두 없다.

| PR | 백엔드 변경 | 상태 | 리뷰 제출 | 인라인 댓글 | 일반 댓글 |
| --- | --- | --- | ---: | ---: | ---: |
| [#1 \[BE\]\[BOM-13\] feat: 도메인 엔티티 생성](https://github.com/woowacourse-teams/2025-bom-bom/pull/1) | 예 | 병합 | 6 | 8 | 0 |
| [#2 \[FE\]\[BOM-7\] feat: 프론트엔드 webpack 세팅](https://github.com/woowacourse-teams/2025-bom-bom/pull/2) | — | 병합 | 0 | 0 | 0 |
| [#3 \[FE\]\[BOM-14\] feat: 라이브러리 세팅](https://github.com/woowacourse-teams/2025-bom-bom/pull/3) | — | 병합 | 2 | 0 | 0 |
| [#4 \[BE\]\[BOM-18\] feat: swagger 세팅 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/4) | 예 | 병합 | 7 | 9 | 0 |
| [#5 chore: PR 템플릿 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/5) | — | 병합 | 2 | 0 | 0 |
| [#6 \[BE\]\[BOM-23\] feat: 뉴스레터 목록 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/6) | 예 | 병합 | 6 | 8 | 0 |
| [#7 \[BE\]\[BOM-31\] feat: Global Exception 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/7) | 예 | 병합 | 2 | 0 | 0 |
| [#8 docs: gitignore 파일 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/8) | — | 병합 | 2 | 0 | 0 |
| [#9 \[BE\]\[BOM-15\] feat: 주간 목표 수정 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/9) | 예 | 병합 | 3 | 5 | 0 |
| [#10 \[BE\]\[BOM-16\] feat: 이번 주 읽은 아티클 수 갱신 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/10) | 예 | 병합 | 7 | 8 | 0 |
| [#11 \[BE\]\[BOM-21\] feat: 뉴스레터 아티클 목록 조회 API](https://github.com/woowacourse-teams/2025-bom-bom/pull/11) | 예 | 병합 | 17 | 29 | 0 |
| [#12 \[FE\]\[BOM-59\] feat: 세팅 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/12) | — | 병합 | 2 | 0 | 0 |
| [#13 \[BE\]\[BOM-60\] fix: 아티클 목록 조회 쿼리 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/13) | 예 | 병합 | 2 | 0 | 0 |
| [#14 \[BE\]\[BOM-17\] feat: 연속 읽기 & 오늘의 진행 현황 & 주간 목표 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/14) | 예 | 병합 | 6 | 8 | 0 |
| [#15 \[BE\]\[BOM-58\] feat: 구글 OAuth 로그인 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/15) | 예 | 병합 | 8 | 12 | 0 |
| [#16 \[FE\]\[BOM-38\] feat: article component 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/16) | — | 병합 | 18 | 18 | 0 |
| [#17 \[FE\]\[BOM-42\] feat: header component 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/17) | — | 병합 | 20 | 26 | 0 |
| [#18 \[FE\]\[BOM-61\] fix: stylelint 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/18) | — | 병합 | 4 | 3 | 0 |
| [#19 \[FE\]\[BOM-39\] feat: readingStatus component 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/19) | — | 병합 | 33 | 44 | 2 |
| [#20 \[BE\]\[BOM-22\] feat: 아티클 세부 정보 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/20) | 예 | 병합 | 6 | 6 | 0 |
| [#21 \[FE\]\[BOM-44\] feat chip, badge component 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/21) | — | 병합 | 4 | 2 | 2 |
| [#22 \[FE\]\[BOM-63\] feat: NewsLetterHero component 제작 ](https://github.com/woowacourse-teams/2025-bom-bom/pull/22) | — | 병합 | 9 | 11 | 1 |
| [#23 \[FE\]\[BOM-65\] feat: ReadingKingLeaderBoard component 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/23) | — | 병합 | 9 | 9 | 4 |
| [#24 \[FE\]\[BOM-43\] feat: ImageInfoCard Component 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/24) | — | 병합 | 10 | 7 | 1 |
| [#25 \[BE\]\[BOM-26\] feat: 다 읽음 갱신 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/25) | 예 | 병합 | 7 | 9 | 0 |
| [#26 \[FE\]\[BOM-70\] feat: tanstack router 세팅](https://github.com/woowacourse-teams/2025-bom-bom/pull/26) | — | 병합 | 2 | 0 | 0 |
| [#27 \[BE\]\[BOM-71\] chore: ci 파이프라인 구축](https://github.com/woowacourse-teams/2025-bom-bom/pull/27) | 예 | 병합 | 2 | 0 | 0 |
| [#28 \[BE\]\[BOM-71\] chore: ci 파이프라인 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/28) | 예 | 병합 | 2 | 0 | 0 |
| [#29 \[BE\]\[BOM-67\] chore: 개발환경(dev) 세팅 CI/CD](https://github.com/woowacourse-teams/2025-bom-bom/pull/29) | 예 | 병합 | 1 | 0 | 0 |
| [#30 \[FE\]\[BOM-45\] feat: today page 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/30) | — | 병합 | 23 | 27 | 0 |
| [#31 \[FE\]\[BOM-79\] feat: NewsLetterItemCard component 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/31) | — | 병합 | 21 | 28 | 0 |
| [#32 \[FE\]\[BOM-75\] feat: SearchInput component 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/32) | — | 병합 | 18 | 24 | 0 |
| [#33 \[FE\]\[BOM-77\] feat: select 컴포넌트 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/33) | — | 병합 | 30 | 37 | 1 |
| [#34 \[FE\]\[BOM-74\] feat: ProgressWithLabel component 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/34) | — | 병합 | 16 | 22 | 5 |
| [#35 \[FE\]\[BOM-73\] feat: Frontend CI 작성](https://github.com/woowacourse-teams/2025-bom-bom/pull/35) | — | 병합 | 2 | 0 | 0 |
| [#36 \[FE\]\[BOM-73\] feat: 자동 Asignee 및 Reviewers 배정](https://github.com/woowacourse-teams/2025-bom-bom/pull/36) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#37 \[FE\]\[BOM-73\] feat: Assignee 및 Reviewer 자동 배정](https://github.com/woowacourse-teams/2025-bom-bom/pull/37) | — | 병합 | 3 | 0 | 1 |
| [#38 \[BE\]\[BOM-87\] feat: 카테고리 별 아티클 개수 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/38) | 예 | 병합 | 5 | 4 | 0 |
| [#39 \[BE\]\[BOM-88\] feat: 로그아웃 및 회원가입 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/39) | 예 | 병합 | 7 | 11 | 0 |
| [#40 \[FE\]\[BOM-46\] feat: 뉴스레터 추천 페이지 레이아웃](https://github.com/woowacourse-teams/2025-bom-bom/pull/40) | — | 병합 | 12 | 25 | 0 |
| [#41 \[FE\]\[BOM-76\] feat: Category component 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/41) | — | 병합 | 12 | 14 | 1 |
| [#42 \[FE\]\[BOM-84\] feat: login page 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/42) | — | 병합 | 8 | 9 | 0 |
| [#43 \[FE\]\[BOM-89\] feat: today articles data fetching 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/43) | — | 병합 | 18 | 29 | 1 |
| [#44 \[FE\]\[BOM-94\] refactor: 불필요한 파일 제거 및 오타 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/44) | — | 병합 | 6 | 8 | 0 |
| [#45 \[FE\]\[BOM-95\] feat: 절대 경로 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/45) | — | 병합 | 2 | 0 | 0 |
| [#46 \[FE\]\[BOM-96\] feat: 페이지 라우팅](https://github.com/woowacourse-teams/2025-bom-bom/pull/46) | — | 병합 | 2 | 0 | 0 |
| [#47 \[BE\]\[BOM-85\] chore: DB, nginx 추가 후 CI/CD 스크립트, Dockerfile 작성](https://github.com/woowacourse-teams/2025-bom-bom/pull/47) | 예 | 병합 | 5 | 8 | 0 |
| [#48 \[FE\]\[BOM-81\] feat: article storage 페이지 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/48) | — | 병합 | 18 | 15 | 0 |
| [#49 \[BE\]\[BOM-101\] fix: 뉴스레터 이메일 길이 제한 증가](https://github.com/woowacourse-teams/2025-bom-bom/pull/49) | 예 | 병합 | 3 | 2 | 0 |
| [#50 \[FE\]\[BOM-100\] feat: api 연결](https://github.com/woowacourse-teams/2025-bom-bom/pull/50) | — | 병합 | 21 | 24 | 0 |
| [#51 \[FE\]\[BOM-82\] feat: article read 페이지 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/51) | — | 병합 | 2 | 0 | 0 |
| [#52 \[FE\]\[BOM-108\] feat: enable msw 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/52) | — | 병합 | 4 | 2 | 0 |
| [#53 \[BE\]\[BOM-93\] feat: 다 읽음 API 로직에 읽은 개수 갱신 로직 추가 & 읽기 도메인 분리](https://github.com/woowacourse-teams/2025-bom-bom/pull/53) | 예 | 병합 | 10 | 15 | 1 |
| [#54 chore: import 순서를 자동 정렬하는 규칙 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/54) | — | 병합 | 2 | 0 | 0 |
| [#55 \[FE\]\[BOM-99\] feat: login 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/55) | — | 병합 | 2 | 0 | 0 |
| [#56 \[BE\]\[BOM-110\] fix: 뉴스레터 목록 조회 반환 객체에 category 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/56) | 예 | 병합 | 3 | 0 | 0 |
| [#57 \[FE\]\[BOM-73\] fix: query string 없으면 터지는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/57) | — | 병합 | 2 | 0 | 0 |
| [#58 \[FE\]\[BOM-73\] 안읽은 뉴스테러 실제 api 연결](https://github.com/woowacourse-teams/2025-bom-bom/pull/58) | — | 병합 | 8 | 13 | 2 |
| [#59 \[FE\]\[BOM-117\] feat: category sort filter 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/59) | — | 병합 | 10 | 9 | 0 |
| [#60 \[BE\]\[BOM-122\] chore: 타임존 설정, 리소스 정리 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/60) | 예 | 병합 | 5 | 4 | 0 |
| [#61 \[BE\]\[BOM-111\] feat: argument resolver 및 내 프로필 조회 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/61) | 예 | 병합 | 6 | 9 | 0 |
| [#62 \[FE\]\[BOM-120\] 뉴스레터 default 이미지, description 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/62) | — | 병합 | 9 | 9 | 0 |
| [#63 \[BE\]\[BOM-102\] feat: 제목 검색 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/63) | 예 | 병합 | 5 | 8 | 2 |
| [#64 \[FE\]\[BOM-125\] 레이아웃 및 컴포넌트 스타일 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/64) | — | 병합 | 2 | 0 | 3 |
| [#65 \[BE\]\[BOM-128\] fix: 아티클 상세 조회 반환값에 isRead 필드 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/65) | 예 | 병합 | 2 | 0 | 0 |
| [#66 \[FE\]\[BOM-119\] feat: article read 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/66) | — | 병합 | 13 | 13 | 0 |
| [#67 \[FE\]\[BOM-119\] feat: 로그인 라우팅](https://github.com/woowacourse-teams/2025-bom-bom/pull/67) | — | 병합 | 7 | 6 | 0 |
| [#68 \[FE\]\[BOM-130\] feat: category 필터링 name으로 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/68) | — | 병합 | 2 | 0 | 0 |
| [#69 \[BE\]\[BOM-131\] feat: 구글 로그인 후 리다이렉트 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/69) | 예 | 병합 | 2 | 0 | 0 |
| [#70 \[FE\]\[BOM-137\] feat: 개수가 0 초과인 category filter만 노출되게 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/70) | — | 병합 | 4 | 2 | 0 |
| [#71 \[FE\]\[BOM-137\] feat: 뉴스레터 추천 페이지 필터링 기능](https://github.com/woowacourse-teams/2025-bom-bom/pull/71) | — | 병합 | 7 | 6 | 0 |
| [#72 \[FE\]\[BOM-139\] feat: 뉴스 레터 클릭 시 이메일 복사 후 이동](https://github.com/woowacourse-teams/2025-bom-bom/pull/72) | — | 병합 | 10 | 8 | 0 |
| [#73 \[FE\]\[BOM-135\] feat: article search 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/73) | — | 병합 | 8 | 8 | 0 |
| [#74 \[FE\]\[BOM-136\] refactor: 읽은 뉴스레터 아티클 디자인 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/74) | — | 병합 | 13 | 12 | 0 |
| [#75 \[BE\]\[BOM-140\] feat: 카테고리 별 아티클 개수 조회 시 검색 결과 반영](https://github.com/woowacourse-teams/2025-bom-bom/pull/75) | 예 | 병합 | 5 | 3 | 0 |
| [#76 \[FE\]\[BOM-146\] design: 글씨 왼쪽 정렬](https://github.com/woowacourse-teams/2025-bom-bom/pull/76) | — | 병합 | 2 | 0 | 1 |
| [#77 \[FE\]\[BOM-147\] chore: 현재 아티클은 목록에서 제외](https://github.com/woowacourse-teams/2025-bom-bom/pull/77) | — | 병합 | 2 | 0 | 0 |
| [#78 \[FE\]\[BOM-97\] feat: frontend cd 빌드 파일 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/78) | — | 병합 | 2 | 0 | 1 |
| [#79 \[FE\]\[BOM-134\] feat: EmptyLetterCard 컴포넌트 생성](https://github.com/woowacourse-teams/2025-bom-bom/pull/79) | — | 병합 | 11 | 12 | 1 |
| [#80 \[FE\]\[BOM-51\] feat: Playwright 세팅](https://github.com/woowacourse-teams/2025-bom-bom/pull/80) | — | 병합 | 10 | 9 | 1 |
| [#81 \[FE\]\[BOM-152\] test: 테스트가 깨지는 현상 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/81) | — | 병합 | 2 | 0 | 0 |
| [#82 \[BE\]\[BOM-153\] 세션 디버깅용 로그](https://github.com/woowacourse-teams/2025-bom-bom/pull/82) | 예 | 병합 | 2 | 0 | 0 |
| [#83 \[FE\]\[BOM-150\] fix: 웹팩 타입 에러 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/83) | — | 병합 | 2 | 0 | 0 |
| [#84 \[FE\]\[BOM-151\] feat: MSW 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/84) | — | 병합 | 6 | 4 | 0 |
| [#85 \[FE\]\[BOM-149\] feat: 메타 데이터 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/85) | — | 병합 | 2 | 0 | 2 |
| [#86 \[FE\]\[BOM-160\] fix: 디바운싱 타임 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/86) | — | 병합 | 0 | 0 | 0 |
| [#87 회원가입 테스트용으로 머지합니다.](https://github.com/woowacourse-teams/2025-bom-bom/pull/87) | — | 병합 | 0 | 0 | 0 |
| [#88 \[BE\]\[BOM-161\] 회원가입 시 이메일 입력](https://github.com/woowacourse-teams/2025-bom-bom/pull/88) | 예 | 병합 | 0 | 0 | 0 |
| [#89 \[FE\]\[BOM-155\] feat: 안읽은 뉴스레터 추천 UI의 빈 화면 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/89) | — | 병합 | 2 | 1 | 0 |
| [#90 \[BE\]\[BOM-143\] fix: ArgumentResolver 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/90) | 예 | 병합 | 3 | 0 | 0 |
| [#91 \[FE\]\[BOM-162\] feat: header login/signup에만 보이게 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/91) | — | 병합 | 2 | 0 | 0 |
| [#92 \[FE\]\[BOM-163\] chore: memeberId 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/92) | — | 병합 | 2 | 0 | 0 |
| [#93 \[BE\]\[BOM-164\] feat: 회원가입 시 읽기 정보 초기화](https://github.com/woowacourse-teams/2025-bom-bom/pull/93) | 예 | 미병합 종료 | 6 | 7 | 1 |
| [#94 feat: 깃헙 Reviewer 알림 슬랙봇](https://github.com/woowacourse-teams/2025-bom-bom/pull/94) | — | 병합 | 5 | 0 | 0 |
| [#95 \[BE\]\[BOM-86\] feat: 이메일 서버 구축](https://github.com/woowacourse-teams/2025-bom-bom/pull/95) | 예 | 병합 | 12 | 17 | 0 |
| [#96 Test the Slack Bot](https://github.com/woowacourse-teams/2025-bom-bom/pull/96) | — | 미병합 종료 | 0 | 0 | 0 |
| [#97 feat: 깃헙 어푸르브 알림 슬랙봇](https://github.com/woowacourse-teams/2025-bom-bom/pull/97) | — | 병합 | 2 | 0 | 0 |
| [#98 \[FE\]\[BOM-165\] feat: openapi-typescript 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/98) | — | 병합 | 2 | 0 | 0 |
| [#99 \[FE\]\[BOM-167\] feat: signup 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/99) | — | 병합 | 2 | 0 | 0 |
| [#100 \[BE\]\[BOM-156\] test: 아티클 목록 조회 API E2E 테스트 작성](https://github.com/woowacourse-teams/2025-bom-bom/pull/100) | 예 | 병합 | 6 | 4 | 2 |
| [#101 feat: 이메일 복사 시 alert](https://github.com/woowacourse-teams/2025-bom-bom/pull/101) | — | 병합 | 2 | 0 | 0 |
| [#102 \[BE\]\[BOM-164\] feat: 회원가입 시 읽기 정보 초기화](https://github.com/woowacourse-teams/2025-bom-bom/pull/102) | 예 | 병합 | 5 | 4 | 1 |
| [#103 \[FE\]\[BOM-158\] feat: EmptySearchCard 컴포넌트 생성](https://github.com/woowacourse-teams/2025-bom-bom/pull/103) | — | 병합 | 2 | 0 | 0 |
| [#104 \[FE\]\[BOM-174\] feat: login routing 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/104) | — | 병합 | 2 | 0 | 0 |
| [#105 \[FE\]\[BOM-166\] chore: 스토리북 배포](https://github.com/woowacourse-teams/2025-bom-bom/pull/105) | — | 병합 | 13 | 16 | 0 |
| [#106 \[FE\]\[BOM-174\] chore: 스토리북 빌드 및 배포 자동화](https://github.com/woowacourse-teams/2025-bom-bom/pull/106) | — | 병합 | 12 | 11 | 0 |
| [#107 \[BE\]\[BOM-186\] fix: 읽기 정보 초기화 이벤트 버그 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/107) | 예 | 병합 | 3 | 2 | 0 |
| [#108 \[FE\]\[BOM-184\] refactor: 로그인 버튼 및 사용자 프로필 이미지 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/108) | — | 병합 | 5 | 3 | 0 |
| [#109 \[FE\]\[BOM-185\] feat: login routing 기능 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/109) | — | 병합 | 4 | 2 | 0 |
| [#110 \[FE\]\[BOM-189\] fix: 스크롤이 없을 경우 바로 읽음 처리](https://github.com/woowacourse-teams/2025-bom-bom/pull/110) | — | 병합 | 12 | 11 | 0 |
| [#111 \[FE\]\[BOM-190\] feat: 내용이 짧은 ArticleCard가 단독으로 있을 경우 줄어는 현상 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/111) | — | 병합 | 2 | 0 | 2 |
| [#112 \[FE\]\[BOM-187\] feat: 검색 결과에 따른 category 개수 업데이트](https://github.com/woowacourse-teams/2025-bom-bom/pull/112) | — | 병합 | 7 | 5 | 0 |
| [#113 \[BE\]\[BOM-170\] feat: 메일 수신에 따른 구독 및 읽기 지표 관련 이벤트 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/113) | 예 | 병합 | 4 | 9 | 0 |
| [#114 \[BE\]\[BOM-175\] fix: 동적 쿼리 Querydsl로 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/114) | 예 | 병합 | 14 | 22 | 0 |
| [#115 \[FE\]\[BOM-192\] feat: stylelintrc 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/115) | — | 병합 | 2 | 0 | 0 |
| [#116 \[FE\]\[BOM-188\] feat: today page loading 처리 및 리팩토링](https://github.com/woowacourse-teams/2025-bom-bom/pull/116) | — | 병합 | 3 | 1 | 0 |
| [#117 \[FE\]\[BOM-193\] fix: route tree 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/117) | — | 병합 | 2 | 0 | 0 |
| [#118 \[FE\]\[BOM-198\] fix: 읽기 현황 컴포넌트에서 에러가 발생하는 현상 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/118) | — | 병합 | 2 | 0 | 0 |
| [#119 \[BE\]\[BOM-191\] chore: 운영 환경 CI/CD 구축](https://github.com/woowacourse-teams/2025-bom-bom/pull/119) | 예 | 병합 | 4 | 4 | 0 |
| [#120 \[BE\]\[BOM-195\] chore: 개발용 Docker Compse 분리](https://github.com/woowacourse-teams/2025-bom-bom/pull/120) | 예 | 병합 | 3 | 2 | 0 |
| [#121 \[FE\]\[BOM 183\] feat: highlight 단순 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/121) | — | 미병합 종료 | 0 | 0 | 0 |
| [#122 \[FE\]\[BOM 183\] feat: highlight 단순 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/122) | — | 병합 | 17 | 16 | 0 |
| [#123 \[FE\]\[BOM-204\] chore: routeTree.gen.ts 세미클론 스타일 충돌 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/123) | — | 병합 | 2 | 0 | 0 |
| [#124 \[FE\]\[BOM-205\] feat: svgr아이콘 컴포넌트로 교체](https://github.com/woowacourse-teams/2025-bom-bom/pull/124) | — | 병합 | 5 | 3 | 1 |
| [#125 \[FE\]\[BOM-206\] feat: 여백 및 색상 등 디자인 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/125) | — | 병합 | 2 | 0 | 0 |
| [#126 \[BE\]\[BOM-208\] feat: NewsletterDetail에 발신자 필드 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/126) | 예 | 병합 | 2 | 0 | 0 |
| [#127 hotfix: 보관함 안보임 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/127) | — | 병합 | 2 | 0 | 0 |
| [#128 \[FE\]\[BOM-178\] feat: 스크롤 위치 저장 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/128) | — | 병합 | 30 | 31 | 1 |
| [#129 \[BE\]\[BOM-196\] feat: Highlight API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/129) | 예 | 병합 | 22 | 37 | 0 |
| [#130 dev-deploy.yml 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/130) | — | 병합 | 0 | 0 | 0 |
| [#131 \[BE\]\[BOM-213\] feat: 실행 환경에 따라 리다이렉션 서버 분기](https://github.com/woowacourse-teams/2025-bom-bom/pull/131) | 예 | 병합 | 5 | 4 | 0 |
| [#132 \[FE\]\[BOM-203\] feat: 펫키우기 퍼블리싱](https://github.com/woowacourse-teams/2025-bom-bom/pull/132) | — | 병합 | 4 | 2 | 0 |
| [#133 \[FE\]\[BOM-210\] feat: favicon](https://github.com/woowacourse-teams/2025-bom-bom/pull/133) | — | 병합 | 2 | 0 | 0 |
| [#134 \[FE\]\[BOM-216\] feat: 로컬에서 로그인 시, 로컬로 redirect되게 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/134) | — | 병합 | 6 | 4 | 0 |
| [#135 \[FE\]\[BOM-221\] feat: 모메 side panel 퍼블리싱](https://github.com/woowacourse-teams/2025-bom-bom/pull/135) | — | 병합 | 2 | 0 | 0 |
| [#136 \[FE\]\[BOM-199\] feat: 로그인한 사용자의 추천페이지 배너 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/136) | — | 병합 | 34 | 33 | 0 |
| [#137 fix: auto assignee 후 slack message 되지 않는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/137) | — | 병합 | 2 | 0 | 0 |
| [#138 \[FE\]\[BOM-220\] feat: sentry 세팅](https://github.com/woowacourse-teams/2025-bom-bom/pull/138) | — | 병합 | 6 | 6 | 0 |
| [#139 \[BE\]\[BOM-212\] feat: 읽기 현황 갱신 스케줄러 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/139) | 예 | 병합 | 15 | 17 | 0 |
| [#140 \[BE\]\[BOM-200\] feat: 메모 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/140) | 예 | 병합 | 6 | 4 | 0 |
| [#141 \[FE\]\[BOM-224\] fix: 헤더 레이아웃 시프트](https://github.com/woowacourse-teams/2025-bom-bom/pull/141) | — | 미병합 종료 | 0 | 0 | 0 |
| [#142 \[FE\]\[BOM-224\] fix: 헤더 레이아웃 시프트](https://github.com/woowacourse-teams/2025-bom-bom/pull/142) | — | 병합 | 2 | 0 | 0 |
| [#143 \[BE\]\[BOM-202\] feat: 키우기 관련 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/143) | 예 | 병합 | 17 | 23 | 0 |
| [#144 \[FE\]\[BOM-199\] feat: 로그인한 사용자의 추천페이지 배너 구현 (#136)](https://github.com/woowacourse-teams/2025-bom-bom/pull/144) | — | 병합 | 0 | 0 | 0 |
| [#145 \[BE\]\[BOM-222\] feat: 북마크 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/145) | 예 | 병합 | 17 | 26 | 0 |
| [#146 \[FE\]\[BOM-217\] feat: highlight 메모 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/146) | — | 병합 | 20 | 26 | 0 |
| [#147 \[FE\]\[BOM-218\] feat: 오늘 안읽은 뉴스레터 클릭 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/147) | — | 병합 | 5 | 4 | 0 |
| [#148 \[FE\]\[BOM-182\] feat: 북마크 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/148) | — | 병합 | 16 | 21 | 0 |
| [#149 \[FE\]\[BOM-223\] feat: 펫 추가 및 애니메이션](https://github.com/woowacourse-teams/2025-bom-bom/pull/149) | — | 병합 | 10 | 8 | 1 |
| [#150 \[BE\]\[BOM-225\] refactor: Color 값 객체로 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/150) | 예 | 병합 | 4 | 3 | 0 |
| [#151 \[FE\]\[BOM-230\] feat: 로그인 안했을 시 redirect](https://github.com/woowacourse-teams/2025-bom-bom/pull/151) | — | 병합 | 2 | 0 | 0 |
| [#152 \[FE\]\[BOM-226\] fix: 아티클 내용에서만 하이라이트가 가능하게](https://github.com/woowacourse-teams/2025-bom-bom/pull/152) | — | 병합 | 8 | 7 | 0 |
| [#153 운영서버로 코드 보내기](https://github.com/woowacourse-teams/2025-bom-bom/pull/153) | 예 | 병합 | 0 | 0 | 0 |
| [#154 \[FE\]\[BOM-229\] feat: 쿼리 팩토리 도입](https://github.com/woowacourse-teams/2025-bom-bom/pull/154) | — | 미병합 종료 | 0 | 0 | 1 |
| [#155 \[FE\]\[BOM-229\] feat: 쿼리 팩토리 도입](https://github.com/woowacourse-teams/2025-bom-bom/pull/155) | — | 병합 | 16 | 15 | 0 |
| [#156 \[FE\]\[BOM-232\] hotfix: 본 서버에서 로그인 시, 개발 서버에서 로그인 되는 문제 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/156) | — | 병합 | 0 | 0 | 0 |
| [#157 \[BE\]\[BOM-173\] feat: 환경 별 Swagger 분리 및 API 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/157) | 예 | 병합 | 5 | 5 | 3 |
| [#158 \[BE\]\[BOM-236\] feat: 키우기 출석 정보 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/158) | 예 | 병합 | 5 | 5 | 0 |
| [#159 \[FE\]\[BOM-238\] feat: 보관함 페이지 페이지네이션](https://github.com/woowacourse-teams/2025-bom-bom/pull/159) | — | 미병합 종료 | 0 | 0 | 0 |
| [#160 \[FE\]\[BOM-238\] feat: 보관함 페이지 페이지네이션](https://github.com/woowacourse-teams/2025-bom-bom/pull/160) | — | 병합 | 27 | 33 | 0 |
| [#161 \[FE\]\[BOM-241\] fix: 상세 페이지 긴 문자 넘치는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/161) | — | 병합 | 4 | 2 | 1 |
| [#162 fix: 슬랙 봇 알림 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/162) | — | 병합 | 2 | 0 | 0 |
| [#163 \[FE\]\[BOM-227\] feat: 하이라이트 클릭 시, 하이라이트 삭제 및 메모 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/163) | — | 병합 | 6 | 4 | 0 |
| [#164  \[BE\]\[BOM-244\] refactor: 북마크 dto 평탄화](https://github.com/woowacourse-teams/2025-bom-bom/pull/164) | 예 | 병합 | 2 | 0 | 0 |
| [#165 \[FE\]\[BOM-240\] fix: 하이라이트 지워지는 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/165) | — | 병합 | 2 | 0 | 0 |
| [#166 \[FE\]\[BOM-248\] fix: 변환 실패 시 터지는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/166) | — | 병합 | 2 | 0 | 0 |
| [#167 \[FE\]\[BOM-246\] feat: 슬랙 알림 문구를 매혹적으로 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/167) | — | 병합 | 2 | 0 | 1 |
| [#168 \[FE\]\[BOM-247\] feat: side panel 토글 버튼 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/168) | — | 병합 | 3 | 0 | 0 |
| [#169 \[FE\]\[BOM-249\] chore: 페이지네이션 size page 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/169) | — | 병합 | 2 | 0 | 0 |
| [#170 \[FE\]\[BOM-250\] fix: 정렬 안되는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/170) | — | 병합 | 2 | 0 | 0 |
| [#171 \[FE\]\[BOM-252\] feat: 키우기 버튼 disabled](https://github.com/woowacourse-teams/2025-bom-bom/pull/171) | — | 미병합 종료 | 0 | 0 | 0 |
| [#172 \[FE\]\[BOM-252\] feat: 키우기 버튼 disabled](https://github.com/woowacourse-teams/2025-bom-bom/pull/172) | — | 병합 | 2 | 0 | 0 |
| [#173 \[FE\]\[BOM-251\] fix: 페이지 전체 깜빡임 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/173) | — | 병합 | 7 | 7 | 3 |
| [#174 \[BE\]\[BOM-237\] feat: 멤버별 하이라이트 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/174) | 예 | 병합 | 6 | 5 | 0 |
| [#175 hotfix: 메서드 파라미터 순서 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/175) | 예 | 병합 | 0 | 0 | 0 |
| [#176 \[FE\]\[BOM-234\] feat: 로그인이 필요한 페이지 접근 시, 보여주는 RequireLoginCard 컴포넌트 생성](https://github.com/woowacourse-teams/2025-bom-bom/pull/176) | — | 병합 | 3 | 0 | 0 |
| [#177 \[FE\]\[BOM-254\] feat: 메모 페이지 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/177) | — | 병합 | 6 | 6 | 1 |
| [#178 \[BE\]\[BOM-253\] feat: 레벨업(score 갱신 시 stage 함께 갱신)](https://github.com/woowacourse-teams/2025-bom-bom/pull/178) | 예 | 병합 | 9 | 11 | 0 |
| [#179 \[FE\]\[BOM-255\]: feat: react ga4 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/179) | — | 병합 | 4 | 2 | 1 |
| [#180 \[FE\]\[BOM-221\] feat: Clarity 세팅 및 설치](https://github.com/woowacourse-teams/2025-bom-bom/pull/180) | — | 병합 | 2 | 0 | 0 |
| [#181 \[BE\]\[BOM-257\] fix: 하이라이트관련 swagger 수정, offset 타입 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/181) | 예 | 병합 | 5 | 4 | 0 |
| [#182 \[BE\]\[BOM-256\] fix: 펫 정보 조회 응답 데이터 형식 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/182) | 예 | 병합 | 3 | 1 | 0 |
| [#183 \[FE\]\[BOM-258\] fix: 헤더 info 레이아웃 시프트 방지](https://github.com/woowacourse-teams/2025-bom-bom/pull/183) | — | 병합 | 4 | 2 | 0 |
| [#184 \[FE\]\[BOM-233\] refactor: 북마크 api 연결 및 토스트 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/184) | — | 병합 | 12 | 13 | 0 |
| [#185 \[BE\]\[BOM-259\] fix: 아티클 조회 페이지네이션 getTotal 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/185) | 예 | 병합 | 3 | 0 | 0 |
| [#186 \[FE\]\[BOM-260\] feat: 로그인 안했을 시 alert 뜨는 이슈, 레벨에 따른 캐릭터 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/186) | — | 병합 | 2 | 0 | 0 |
| [#187 \[FE\]\[BOM-261\] fix: 키우기 경험치 백엔드 데이터 구조 반영](https://github.com/woowacourse-teams/2025-bom-bom/pull/187) | — | 병합 | 2 | 0 | 0 |
| [#188 \[BE\]\[BOM-262\] 잘못 전달하는 ID 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/188) | 예 | 병합 | 2 | 1 | 0 |
| [#189 \[FE\]\[Bom-263\] fix: 키우기 이미지 안나오는 오류](https://github.com/woowacourse-teams/2025-bom-bom/pull/189) | — | 병합 | 2 | 0 | 0 |
| [#190 \[FE\]\[Bom-264\] feat: 메모 모아보기 클릭 시 아티클 페이지로](https://github.com/woowacourse-teams/2025-bom-bom/pull/190) | — | 병합 | 2 | 1 | 0 |
| [#191 \[FE\]\[Bom-239\] fix: 하이라이트 생성 수정 삭제할 때 하이라이트가 깜빡이는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/191) | — | 병합 | 4 | 3 | 0 |
| [#192 \[FE\]\[BOM-267\] fix: GA 오류 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/192) | — | 병합 | 4 | 1 | 0 |
| [#193 \[FE\]\[BOM-268\] fix: 총 개수 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/193) | — | 병합 | 3 | 0 | 0 |
| [#194 \[FE\]\[BOM-270\] feat: 스크롤 최상단](https://github.com/woowacourse-teams/2025-bom-bom/pull/194) | — | 병합 | 2 | 0 | 0 |
| [#195 hotfix: 하이라이트 안되는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/195) | — | 병합 | 2 | 0 | 0 |
| [#196 \[FE\]\[BOM-270\] feat: 스크롤 최상단](https://github.com/woowacourse-teams/2025-bom-bom/pull/196) | — | 병합 | 2 | 0 | 0 |
| [#197 운영서버로 코드 머지](https://github.com/woowacourse-teams/2025-bom-bom/pull/197) | 예 | 병합 | 3 | 0 | 0 |
| [#198 운영서버로 코드 머지 ](https://github.com/woowacourse-teams/2025-bom-bom/pull/198) | — | 병합 | 1 | 0 | 0 |
| [#199 슬랙봇 개선 : PR 제목에 따라 백엔드 / 프론트엔드 각각의 채널에 알림이 전송](https://github.com/woowacourse-teams/2025-bom-bom/pull/199) | — | 병합 | 3 | 0 | 0 |
| [#200 feat: openapi typescript 과정 축약](https://github.com/woowacourse-teams/2025-bom-bom/pull/200) | — | 병합 | 7 | 5 | 0 |
| [#201 \[FE\]\[BOM-194\] refactor: article read page 리팩토링](https://github.com/woowacourse-teams/2025-bom-bom/pull/201) | — | 병합 | 19 | 17 | 2 |
| [#202 \[FE\]\[BOM-284\] feat: useMediaQuery 훅](https://github.com/woowacourse-teams/2025-bom-bom/pull/202) | — | 병합 | 20 | 24 | 0 |
| [#203 \[FE\]\[BOM-194\] feat: 보관함 페이지 반응형](https://github.com/woowacourse-teams/2025-bom-bom/pull/203) | — | 병합 | 17 | 18 | 5 |
| [#204 Bom 194 아티클 읽기 컴포넌트 리팩토링](https://github.com/woowacourse-teams/2025-bom-bom/pull/204) | — | 미병합 종료 | 1 | 2 | 0 |
| [#205 \[FE\]\[BOM-277\] refactor: 헤더 반응형 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/205) | — | 병합 | 8 | 10 | 0 |
| [#206 \[FE\]\[BOM-290\] feat: 플로팅 버튼](https://github.com/woowacourse-teams/2025-bom-bom/pull/206) | — | 병합 | 11 | 11 | 0 |
| [#207 \[FE\]\[BOM-291\] feat: 무한스크롤](https://github.com/woowacourse-teams/2025-bom-bom/pull/207) | — | 병합 | 29 | 34 | 2 |
| [#208 \[FE\]\[BOM-285\] feat: 처음 서비스 접근 시, 로그인이 안되어 있다면 추천 페이지로 이동](https://github.com/woowacourse-teams/2025-bom-bom/pull/208) | — | 병합 | 2 | 0 | 0 |
| [#209 \[BE\]\[BOM-293\] feat: 아티클에서 불필요한 줄바꿈 제거 로직 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/209) | 예 | 병합 | 9 | 9 | 0 |
| [#210 \[BE\]\[BOM-294\] feat: 뉴스레터별 아티클 조회](https://github.com/woowacourse-teams/2025-bom-bom/pull/210) | 예 | 병합 | 3 | 2 | 0 |
| [#211 \[BE\]\[BOM-289\] fix: swagger에서 필수값으로 나타나도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/211) | 예 | 병합 | 11 | 14 | 0 |
| [#212 \[FE\]\[BOM-277\] refactor: 키우기, 읽기 현황 컴포넌트 반응형 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/212) | — | 병합 | 11 | 13 | 0 |
| [#213 \[BE\]\[BOM-298\] feat: 회원가입 후 자동 로그인 기능](https://github.com/woowacourse-teams/2025-bom-bom/pull/213) | 예 | 병합 | 2 | 0 | 0 |
| [#214 \[BE\]\[BOM-286\] feat: 로깅 시스템 구축](https://github.com/woowacourse-teams/2025-bom-bom/pull/214) | 예 | 병합 | 11 | 14 | 0 |
| [#215 \[FE\]\[BOM-311\] fix: 모바일 하단 nav 버튼 패딩 벗어나는 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/215) | — | 병합 | 2 | 0 | 0 |
| [#216 \[FE\]\[BOM-288\] 회원가입 UI 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/216) | — | 병합 | 34 | 32 | 0 |
| [#217 \[FE\]\[BOM-295\] feat: 북마크 모아보기](https://github.com/woowacourse-teams/2025-bom-bom/pull/217) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#218 \[FE\]\[BOM-295\] feat: 북마크 모아보기](https://github.com/woowacourse-teams/2025-bom-bom/pull/218) | — | 병합 | 11 | 19 | 0 |
| [#219 \[BE\]\[BOM-303\] feat: 뉴스레터 별 북마크 갯수 조회 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/219) | 예 | 병합 | 5 | 6 | 0 |
| [#220 \[FE\]\[BOM-320\] feat: 메모 모아보기](https://github.com/woowacourse-teams/2025-bom-bom/pull/220) | — | 병합 | 10 | 10 | 2 |
| [#221 \[FE\]\[BOM-307\] feat: 뉴스레터 추천 페이지 E2E](https://github.com/woowacourse-teams/2025-bom-bom/pull/221) | — | 미병합 종료 | 1 | 6 | 1 |
| [#222 \[FE\]\[BOM-295\] feat: PC가 아닐 때 북마크 상단으로](https://github.com/woowacourse-teams/2025-bom-bom/pull/222) | — | 병합 | 7 | 4 | 2 |
| [#223 \[FE\]\[BOM-306\] 뉴스레터 보관함 E2E](https://github.com/woowacourse-teams/2025-bom-bom/pull/223) | — | 미병합 종료 | 5 | 10 | 1 |
| [#224 \[BE\]\[BOM-301\] feat: 뉴스레터 상세 정보 반환 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/224) | 예 | 병합 | 7 | 10 | 2 |
| [#225 \[BE\]\[BOM-300\] feat: 가이드 메일을 위한 점수 증가 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/225) | 예 | 병합 | 6 | 9 | 0 |
| [#226 \[FE\] fix: 타입 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/226) | — | 병합 | 2 | 0 | 0 |
| [#227 \[BE\]\[BOM-322\] fix: 아티클/북마크 totalCount 계산 로직 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/227) | 예 | 병합 | 3 | 0 | 0 |
| [#228 \[BE\]\[BOM-287\] feat: 뉴스레터 별 하이라이트 조회 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/228) | 예 | 병합 | 10 | 14 | 1 |
| [#229 \[FE\]\[BOM-325\] PWA 설치](https://github.com/woowacourse-teams/2025-bom-bom/pull/229) | — | 병합 | 4 | 2 | 0 |
| [#230 \[BE\]\[BOM-292\] feat: 회원가입 시 닉네임, 이메일 중복 검사 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/230) | 예 | 병합 | 4 | 2 | 0 |
| [#231 \[BE\]\[BOM-327\] fix: 뉴스레터 조회 API 인터페이스에도 @Positive 어노테이션 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/231) | 예 | 병합 | 2 | 0 | 0 |
| [#232 \[FE\]\[BOM-297\] 뉴스레터 상세 모달](https://github.com/woowacourse-teams/2025-bom-bom/pull/232) | — | 병합 | 44 | 54 | 1 |
| [#233 \[BE\]\[BOM-334\] feat: 아티클 하이라이트 목록 조회 swagger 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/233) | 예 | 병합 | 2 | 0 | 0 |
| [#234 \[FE\]\[BOM-296\] 가이드 메일](https://github.com/woowacourse-teams/2025-bom-bom/pull/234) | — | 병합 | 13 | 13 | 1 |
| [#235 \[BE\]\[BOM-321\] fix: 뉴스레터 별 아티클/북마크 조회 API 형식 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/235) | 예 | 병합 | 5 | 7 | 0 |
| [#236 \[BE\]\[BOM-335\] fix: 가이드 메일 읽음 처리 API 메서드와 엔드포인트 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/236) | 예 | 병합 | 3 | 0 | 0 |
| [#237 \[FE\]\[BOM-324\] 플로팅 버튼 바텀 내부랑 겹치는 문제](https://github.com/woowacourse-teams/2025-bom-bom/pull/237) | — | 병합 | 4 | 3 | 0 |
| [#238 \[FE\]\[BOM-310\]  로그인 및 회원가입 화면 모바일 UI 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/238) | — | 병합 | 2 | 0 | 0 |
| [#239 \[FE\]\[BOM-338\] MSW 실행 시 흰화면 뜨는 이슈 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/239) | — | 병합 | 2 | 0 | 0 |
| [#240 \[BE\]\[BOM-326\] feat: 이달의 독서왕 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/240) | 예 | 병합 | 15 | 22 | 0 |
| [#241 \[BE\]\[BOM-339\] fix: 누락된 Valid 어노테이션 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/241) | 예 | 병합 | 5 | 2 | 0 |
| [#242 \[FE\]\[BOM-340\] 오늘의 뉴스레터 및 보관함 반응형 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/242) | — | 병합 | 2 | 2 | 0 |
| [#243 \[FE\]\[BOM-323\] 아티클 카드 크기 줄이기](https://github.com/woowacourse-teams/2025-bom-bom/pull/243) | — | 병합 | 3 | 0 | 0 |
| [#244 \[FE\]\[BOM-341\] 회원가입 검증 로직 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/244) | — | 병합 | 2 | 0 | 0 |
| [#245 \[BE\]\[BOM-343\] feat: 회원 탈퇴 및 soft delete 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/245) | 예 | 병합 | 7 | 11 | 0 |
| [#246 \[FE\]\[BOM-351\] 뉴스레터 상세 페이지 반응형](https://github.com/woowacourse-teams/2025-bom-bom/pull/246) | — | 병합 | 2 | 0 | 2 |
| [#247 \[FE\]\[BOM-346\] 모달 홈페이지 링크 위치 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/247) | — | 병합 | 5 | 3 | 0 |
| [#248 \[FE\]\[BOM-330\] 연령별 인기 뉴스레터 API 연결](https://github.com/woowacourse-teams/2025-bom-bom/pull/248) | — | 병합 | 3 | 2 | 0 |
| [#249 \[FE\]\[BOM-306\] 가이드에서 하이라이트 제거되지 않는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/249) | — | 병합 | 2 | 0 | 0 |
| [#250 \[BE\]\[BOM-334\] 뉴스레터랑 아티클 개수 반환 API 성능 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/250) | 예 | 병합 | 11 | 12 | 0 |
| [#251 \[FE\]\[BOM-354\] 뉴스레터 보관함 반응형 디자인 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/251) | — | 병합 | 2 | 0 | 1 |
| [#252 \[BE\]\[BOM-358\] fix: 이달의 독서왕 쿼리 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/252) | 예 | 병합 | 2 | 0 | 0 |
| [#253 \[BE\]\[BOM-337\] chore: 운영 서버 롤백 워크플로우 구축](https://github.com/woowacourse-teams/2025-bom-bom/pull/253) | — | 병합 | 3 | 2 | 0 |
| [#254 \[BE\]\[BOM-357\] chore: 운영 서버 버저닝 도입](https://github.com/woowacourse-teams/2025-bom-bom/pull/254) | 예 | 병합 | 5 | 4 | 0 |
| [#255 \[BE\]\[BOM-359\] fix: 주간 읽기 갱신 조건 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/255) | 예 | 병합 | 4 | 3 | 0 |
| [#256 \[FE\]\[BOM-361\] 반응형 디자인 반영 안된 부분 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/256) | — | 병합 | 1 | 0 | 0 |
| [#257 \[BE\]\[BOM-342\] feat: 회원가입 입력 필드 중복 검사 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/257) | 예 | 병합 | 6 | 9 | 0 |
| [#258 \[FE\]\[BOM-356\] 읽기 페이지 스크롤 진행도](https://github.com/woowacourse-teams/2025-bom-bom/pull/258) | — | 병합 | 1 | 1 | 0 |
| [#259 \[FE\]\[BOM-364\] 로그인 요청 카드의 반응형 디자인 추가 ](https://github.com/woowacourse-teams/2025-bom-bom/pull/259) | — | 병합 | 1 | 0 | 0 |
| [#260 운영서버로 코드 머지](https://github.com/woowacourse-teams/2025-bom-bom/pull/260) | 예 | 병합 | 0 | 0 | 0 |
| [#261 \[FE\]\[BOM-366\] 펫 카드 레이아웃 조정](https://github.com/woowacourse-teams/2025-bom-bom/pull/261) | — | 병합 | 0 | 0 | 0 |
| [#262 \[FE\]\[BOM-365\] 회원가입 각각 중복 체크](https://github.com/woowacourse-teams/2025-bom-bom/pull/262) | — | 병합 | 6 | 4 | 0 |
| [#263 design: 추천 페이지 UI 이전 상태로 되돌리기 및 hover 효과 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/263) | — | 병합 | 2 | 0 | 0 |
| [#264 \[FE\]\[BOM-368\] 페이지네이션에서 마지막 페이지가 추가되는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/264) | — | 병합 | 2 | 0 | 0 |
| [#265 \[FE\]\[BOM-367\] 모바일 환경 가이드의 북마크 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/265) | — | 병합 | 5 | 3 | 0 |
| [#266 \[FE\]\[BOM-370\] 읽기 페이지에서 새로고침 시 네비게이션이 오늘의 뉴스레터로 고정되는 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/266) | — | 병합 | 2 | 0 | 0 |
| [#267 \[BE\]\[BOM-355\] feat: flyway 도입](https://github.com/woowacourse-teams/2025-bom-bom/pull/267) | 예 | 미병합 종료 | 0 | 0 | 1 |
| [#268 \[FE\]\[BOM-373\] 가이드 메일 오타 fix](https://github.com/woowacourse-teams/2025-bom-bom/pull/268) | — | 병합 | 2 | 0 | 0 |
| [#269 \[BE\]\[BOM-329\] feat: 뉴스레터 구독자 수 카운트 로직 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/269) | 예 | 병합 | 15 | 24 | 2 |
| [#270 \[FE\]\[BOM-331\] 새로고침 스크롤 미복원 이슈 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/270) | — | 병합 | 2 | 0 | 0 |
| [#271 \[FE\]\[BOM-376\] 펫 비율 꺠짐 현상](https://github.com/woowacourse-teams/2025-bom-bom/pull/271) | — | 병합 | 5 | 2 | 0 |
| [#272 \[FE\]\[BOM-374\] 로고 교체 및 배너 교체](https://github.com/woowacourse-teams/2025-bom-bom/pull/272) | — | 병합 | 2 | 0 | 0 |
| [#273 \[FE\]\[BOM-375\] 카테고리 필터의 뉴스레터 이미지 크기 조정](https://github.com/woowacourse-teams/2025-bom-bom/pull/273) | — | 병합 | 1 | 0 | 0 |
| [#274 \[BE\]\[BOM-363\] feat: 1시간마다 월별 순위 갱신, 나의 순위 조회 API 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/274) | 예 | 병합 | 12 | 15 | 4 |
| [#275 \[FE\]\[BOM-377\] 모바일 하이라이트 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/275) | — | 병합 | 12 | 10 | 0 |
| [#276 \[FE\]\[BOM-378\] 토스트 제작](https://github.com/woowacourse-teams/2025-bom-bom/pull/276) | — | 병합 | 23 | 20 | 1 |
| [#277 \[FE\]\[BOM-333\] 포커스 트랩 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/277) | — | 병합 | 9 | 10 | 0 |
| [#278 hotfix: 오늘의 아티클을 읽은 경우에만 펫 점수를 올리도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/278) | 예 | 병합 | 0 | 0 | 0 |
| [#279 hotfix: 오늘 도착한 아티클의 경우만 펫 점수 올라가는 테스트 작성 및 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/279) | 예 | 병합 | 0 | 0 | 0 |
| [#280 \[FE\]\[BOM-379\] 최대 레벨 펫의 경험치 UI 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/280) | — | 병합 | 8 | 8 | 0 |
| [#281 \[BE\]\[BOM-385\] docs: Flyway sql 스크립트 수정 후 파일 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/281) | 예 | 병합 | 2 | 0 | 0 |
| [#282 \[FE\]\[BOM-388\] 애플 로그인 UI 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/282) | — | 병합 | 2 | 0 | 0 |
| [#283 \[BE\]\[BOM-386\] feat: 애플 로그인 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/283) | 예 | 병합 | 0 | 0 | 0 |
| [#284 \[BE\]\[BOM-386\] feat: add apple login](https://github.com/woowacourse-teams/2025-bom-bom/pull/284) | 예 | 병합 | 0 | 0 | 0 |
| [#285 \[BE\]\[BOM-389\] fix: MonthlyReading의 rank 컬럼명 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/285) | 예 | 병합 | 1 | 0 | 0 |
| [#286 \[BE\]\[BOM-390\] fix: 회원가입 시 birthDate 필드 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/286) | 예 | 병합 | 0 | 0 | 0 |
| [#287 \[FE\]\[BOM-383\] Expo 앱 래핑](https://github.com/woowacourse-teams/2025-bom-bom/pull/287) | — | 병합 | 0 | 0 | 0 |
| [#288 chore: 가이드 내용 고도화](https://github.com/woowacourse-teams/2025-bom-bom/pull/288) | — | 병합 | 2 | 0 | 1 |
| [#289 \[BE\]\[BOM-391\] chore: 운영 서버 CI/CD 스크립트, Docker compose 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/289) | 예 | 병합 | 1 | 0 | 0 |
| [#290 Release to Server](https://github.com/woowacourse-teams/2025-bom-bom/pull/290) | 예 | 병합 | 0 | 0 | 0 |
| [#291 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/291) | — | 병합 | 0 | 0 | 0 |
| [#292 \[FE\]\[BOM-393\] dev pwa 삭제](https://github.com/woowacourse-teams/2025-bom-bom/pull/292) | — | 병합 | 4 | 2 | 0 |
| [#293 \[FE\]\[BOM-398\] ipad 하이라이트 플로팅 툴바 위치 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/293) | — | 병합 | 2 | 0 | 0 |
| [#294 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/294) | — | 병합 | 2 | 0 | 0 |
| [#295 refactor: 태블릿일 때도 FloatingToolbar 위치 하단으로 (#293)](https://github.com/woowacourse-teams/2025-bom-bom/pull/295) | — | 병합 | 0 | 0 | 0 |
| [#296 \[BE\]\[BOM-395\] feat: 회원 탈퇴 api 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/296) | 예 | 병합 | 0 | 0 | 0 |
| [#297 \[BE\]\[BOM-395\] fix: 애플 회원가입/로그인 시 리프레시 토큰 발급 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/297) | 예 | 병합 | 0 | 0 | 0 |
| [#298 \[FE\]\[BOM-401\] 앱 로고 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/298) | — | 병합 | 2 | 0 | 0 |
| [#299 \[FE\]\[BOM-402\] GA dev 분리하기](https://github.com/woowacourse-teams/2025-bom-bom/pull/299) | — | 병합 | 5 | 3 | 0 |
| [#300 \[BE\]\[BOM-397\] fix: 랭킹 업데이트 쿼리 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/300) | 예 | 병합 | 2 | 1 | 0 |
| [#301  \[BE\]\[BOM-404\] chore: spring session jdbc 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/301) | 예 | 병합 | 2 | 0 | 0 |
| [#302 \[FE\]\[BOM-399\] feat: 주간 목표 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/302) | — | 병합 | 30 | 34 | 8 |
| [#303 \[FE\]\[BOM-382\] 뉴스레터 읽기 페이지 및 바로가기 메뉴 페이지 ux 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/303) | — | 병합 | 17 | 21 | 3 |
| [#304 \[BE\]\[BOM-395\] feat: 애플 로그인 회원 탈퇴, 토큰 철회 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/304) | 예 | 병합 | 0 | 0 | 0 |
| [#305 fix: 애플 로그인 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/305) | 예 | 병합 | 0 | 0 | 0 |
| [#306 \[FE\]\[BOM-396\] 회원탈퇴 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/306) | — | 병합 | 2 | 0 | 0 |
| [#307 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/307) | 예 | 병합 | 0 | 0 | 0 |
| [#308 \[BE\]\[BOM\] fix: 주간 목표 수정 API에 ArgumentResolver 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/308) | 예 | 병합 | 2 | 0 | 0 |
| [#309 \[BE\]\[BOM-409\] fix: 애플 로그인 로직 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/309) | 예 | 병합 | 0 | 0 | 0 |
| [#310 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/310) | 예 | 병합 | 0 | 0 | 0 |
| [#311 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/311) | — | 병합 | 1 | 0 | 0 |
| [#312 \[FE\]\[BOM-392\] SEO 관련 세팅](https://github.com/woowacourse-teams/2025-bom-bom/pull/312) | — | 병합 | 5 | 4 | 0 |
| [#313 \[FE\]\[BOM-411\] 구글 스토어 배포 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/313) | — | 병합 | 2 | 0 | 0 |
| [#314 \[FE\]\[BOM-412\] GA 코드 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/314) | — | 병합 | 6 | 5 | 0 |
| [#315 \[FE\]\[BOM-403\] 이달의 독서왕 나의 순위 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/315) | — | 병합 | 13 | 11 | 0 |
| [#316 chore: 배포 환경에 따라 robots.txt의 내용을 다르게 설정하도록 파일 분리](https://github.com/woowacourse-teams/2025-bom-bom/pull/316) | — | 병합 | 0 | 0 | 0 |
| [#317 \[FE\]\[BOM-414\] GA 추가 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/317) | — | 병합 | 0 | 0 | 0 |
| [#318 \[FE\]\[BOM-413\] seo 관련 파일 배포 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/318) | — | 병합 | 0 | 0 | 0 |
| [#319 \[FE\]\[BOM-415\] seo 설정 관련 ci 문제 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/319) | — | 병합 | 2 | 0 | 0 |
| [#320 \[FE\]\[BOM-418\] feat: React Native Webview - webviewDebuggingEnabled, pullToRefreshEnabled 활성화](https://github.com/woowacourse-teams/2025-bom-bom/pull/320) | — | 병합 | 2 | 0 | 0 |
| [#321 \[BE\]\[BOM-423\] feat: 모바일 앱에서 애플 원탭 로그인 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/321) | 예 | 병합 | 0 | 0 | 0 |
| [#322 \[FE\]\[BOM-410\] expo 앱 이름 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/322) | — | 병합 | 2 | 0 | 0 |
| [#323 \[FE\]\[BOM-422\] 소셜 로그인(구글/애플)을 RN으로 마이그레이션](https://github.com/woowacourse-teams/2025-bom-bom/pull/323) | — | 병합 | 0 | 0 | 0 |
| [#324 \[FE\]\[BOM-427\] GA user id 수집 안되는 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/324) | — | 병합 | 0 | 0 | 0 |
| [#325 \[BE\]\[BOM-425\] fix: 회원가입 시 성별 Optional 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/325) | 예 | 병합 | 2 | 1 | 0 |
| [#326 \[FE\]\[BOM-426\] 회원 가입 정보를 옵셔널로 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/326) | — | 병합 | 2 | 0 | 1 |
| [#327 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/327) | 예 | 병합 | 0 | 0 | 0 |
| [#328 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/328) | — | 병합 | 0 | 0 | 0 |
| [#329 \[FE\]\[BOM-428\] 점검 중 페이지 구현 및 배포 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/329) | — | 병합 | 7 | 8 | 1 |
| [#330 Bom 422 로그인 페이지를 rn으로 마이그레이션](https://github.com/woowacourse-teams/2025-bom-bom/pull/330) | — | 병합 | 0 | 0 | 0 |
| [#331 \[FE\]\[BOM-422\] 로그인 페이지를 rn으로 마이그레이션](https://github.com/woowacourse-teams/2025-bom-bom/pull/331) | — | 병합 | 42 | 72 | 1 |
| [#332 \[BE\]\[BOM-433\] fix: 두개의 인스턴스에서 스케줄러가 모두 실행되는 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/332) | 예 | 병합 | 2 | 0 | 0 |
| [#333 \[FE\]\[BOM-432\] 하이라이트 메모 코드 구조 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/333) | — | 병합 | 48 | 53 | 0 |
| [#334 \[FE\]\[BOM-439\] 로그인 버튼 텍스트 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/334) | — | 병합 | 2 | 0 | 0 |
| [#335 \[BE\]\[BOM-441\] fix: 스케줄러 실행 시간 감소를 위해 로직 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/335) | 예 | 병합 | 1 | 1 | 0 |
| [#336 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/336) | 예 | 병합 | 0 | 0 | 0 |
| [#337 \[BE\]\[BOM-440\] fix: 회원가입시 받는 nickname, email 정규식 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/337) | 예 | 병합 | 5 | 3 | 0 |
| [#338 \[FE\]\[BOM-429\] 채널톡 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/338) | — | 병합 | 42 | 40 | 2 |
| [#339 \[FE\]\[BOM-435\] import type 붙여주는 eslint rules 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/339) | — | 병합 | 2 | 0 | 0 |
| [#340 \[FE\]\[BOM-437\] 첫 페이지에서만 인증 확인](https://github.com/woowacourse-teams/2025-bom-bom/pull/340) | — | 병합 | 4 | 3 | 0 |
| [#341 \[FE\]\[BOM-431\] 이달의 독서왕 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/341) | — | 병합 | 22 | 21 | 0 |
| [#342 \[FE\]\[BOM-445\] GA user id 세팅 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/342) | — | 병합 | 2 | 0 | 0 |
| [#343 \[FE\]\[BOM-417\] favicon 로고 교체](https://github.com/woowacourse-teams/2025-bom-bom/pull/343) | — | 병합 | 2 | 0 | 0 |
| [#344 \[FE\]\[BOM-450\] 콘솔 에러메시지 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/344) | — | 병합 | 4 | 2 | 0 |
| [#345 \[FE\]\[BOM-436\] type명에 `-Type` Suffix 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/345) | — | 병합 | 2 | 0 | 0 |
| [#346 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/346) | 예 | 병합 | 0 | 0 | 0 |
| [#347 \[FE\]\[BOM-362\] fix: copy-webpack-plugin 이용해서 assets 복사 (가이드 페이지에서 gif 뜨지 않는 이슈 해결)](https://github.com/woowacourse-teams/2025-bom-bom/pull/347) | — | 병합 | 2 | 0 | 0 |
| [#348 \[FE\]\[BOM-405\] 로그인 안되어 있을 때 구독하기 버튼 막기](https://github.com/woowacourse-teams/2025-bom-bom/pull/348) | — | 병합 | 5 | 4 | 0 |
| [#349 \[BE\]\[BOM-355\] 인증 메일을 보낼 때 기존 뉴스레터 이메일과 다를 때도 처리할 수 있는 로직 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/349) | 예 | 병합 | 13 | 14 | 0 |
| [#350 \[FE\]\[BOM-466\] 안드로이드 구글 로그인 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/350) | — | 병합 | 9 | 9 | 0 |
| [#351 \[BE\]\[BOM-469\] feat: 아티클 목록 조회 인덱스 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/351) | 예 | 병합 | 2 | 0 | 1 |
| [#352 \[FE\]\[BOM-438\] 북마크 낙관적 업데이트에서 useDebounce 클린업 함수 제거 옵션 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/352) | — | 병합 | 7 | 5 | 0 |
| [#353 \[FE\]\[BOM-448\] svg 관리 폴더 분리](https://github.com/woowacourse-teams/2025-bom-bom/pull/353) | — | 병합 | 3 | 0 | 3 |
| [#354 \[FE\]\[BOM-443\] design: 메모 아이콘의 너비/높이 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/354) | — | 병합 | 2 | 0 | 0 |
| [#355 \[FE\]\[BOM-473\] 회원가입 후 앱 웹으로 로그인 성공 메시지 전송](https://github.com/woowacourse-teams/2025-bom-bom/pull/355) | — | 병합 | 2 | 0 | 0 |
| [#356 \[FE\]\[BOM-474\] expo 버전 업데이트](https://github.com/woowacourse-teams/2025-bom-bom/pull/356) | — | 병합 | 2 | 0 | 0 |
| [#357 \[FE\]\[BOM-451\] pretendard 폰트 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/357) | — | 병합 | 2 | 0 | 0 |
| [#358 \[BE\]\[BOM-471\] feat: 회원가입 리다이렉트 시 이메일, 이름 전달](https://github.com/woowacourse-teams/2025-bom-bom/pull/358) | 예 | 병합 | 0 | 0 | 0 |
| [#359 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/359) | 예 | 병합 | 0 | 0 | 0 |
| [#360 \[BE\]\[BOM-430\] feat: 탈퇴 회원 정보 분리 및 90일 유지 후 삭제 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/360) | 예 | 병합 | 13 | 17 | 2 |
| [#361 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/361) | 예 | 병합 | 0 | 0 | 0 |
| [#362 \[BE\]\[BOM-447\] 뉴스레터 인증 메일 테이블 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/362) | 예 | 병합 | 2 | 0 | 0 |
| [#363 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/363) | — | 병합 | 0 | 0 | 0 |
| [#364 dev -> prod](https://github.com/woowacourse-teams/2025-bom-bom/pull/364) | 예 | 병합 | 0 | 0 | 0 |
| [#365 \[FE\]\[BOM-475\] 성능 최적화 (코스 스플리팅, 이미지 포맷 변경(png to avif), minify)](https://github.com/woowacourse-teams/2025-bom-bom/pull/365) | — | 병합 | 9 | 10 | 1 |
| [#366 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/366) | 예 | 병합 | 0 | 0 | 0 |
| [#367 \[BE\]\[BOM-482\] fix: html 파싱 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/367) | 예 | 병합 | 5 | 6 | 1 |
| [#368 \[FE\]\[BOM-472\] fix: 빠진 app.config.js 설정 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/368) | — | 병합 | 2 | 0 | 0 |
| [#369 \[FE\]\[BOM-485\] expo 버전에 맞게 각 모듈 업데이트](https://github.com/woowacourse-teams/2025-bom-bom/pull/369) | — | 미병합 종료 | 1 | 0 | 0 |
| [#370 \[FE\]\[BOM-481\] 매일메일 긱뉴스 깨지는거 확인](https://github.com/woowacourse-teams/2025-bom-bom/pull/370) | — | 병합 | 4 | 2 | 0 |
| [#371 \[FE\]\[BOM-465\] 안드로이드에서 애플 로그인 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/371) | — | 병합 | 5 | 4 | 0 |
| [#372 \[FE\]\[BOM-468\] 스티비에 사용자 정보 자동 입력](https://github.com/woowacourse-teams/2025-bom-bom/pull/372) | — | 병합 | 8 | 7 | 0 |
| [#373 fix: `react-native-worklets` 설치](https://github.com/woowacourse-teams/2025-bom-bom/pull/373) | — | 미병합 종료 | 0 | 0 | 0 |
| [#374 \[BE\]\[BOM-488\] feat: 아티클 목록 조회 시에 필요한 인덱스 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/374) | 예 | 병합 | 2 | 0 | 0 |
| [#375 \[FE\]\[BOM-489\] 모바일에서 채널톡 임시 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/375) | — | 병합 | 0 | 0 | 0 |
| [#376 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/376) | — | 병합 | 0 | 0 | 0 |
| [#377 \[FE\]\[BOM-490\] 린트 에러 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/377) | — | 병합 | 0 | 0 | 0 |
| [#378 \[BE\]\[BOM-491\] feat: 랭킹에서 아티클을 읽는 즉시 반영되지 않도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/378) | 예 | 병합 | 10 | 13 | 1 |
| [#379 \[FE\]\[BOM-494\] 기존 _bombom.tsx에서 Wrapper 인증 처리로 마이그레이션](https://github.com/woowacourse-teams/2025-bom-bom/pull/379) | — | 병합 | 5 | 4 | 4 |
| [#380 \[FE\]\[BOM-495\] tanstack-router meta 태그 설정 및 index url 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/380) | — | 병합 | 3 | 0 | 1 |
| [#381 \[FE\]\[BOM-476\] 소문자만 입력 가능하게 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/381) | — | 병합 | 2 | 0 | 0 |
| [#382 \[FE\]\[BOM-453\] 스켈레톤 UI](https://github.com/woowacourse-teams/2025-bom-bom/pull/382) | — | 병합 | 41 | 60 | 0 |
| [#383 \[FE\]\[BOM-407\] chevron icon에서 사용하는 4 개의 svg를 하나로 통일](https://github.com/woowacourse-teams/2025-bom-bom/pull/383) | — | 병합 | 2 | 0 | 0 |
| [#384 \[FE\]\[BOM-497\] 웹에서 애플 로그인 버튼이 사라진 문제 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/384) | — | 병합 | 2 | 0 | 0 |
| [#385 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/385) | — | 병합 | 0 | 0 | 0 |
| [#386 \[BE\]\[BOM-500\] fix: 랭킹 업데이트 시 쿼리 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/386) | 예 | 병합 | 2 | 0 | 0 |
| [#387 \[BE\]\[BOM-503\] feat: 아티클 제목 검색에 대해 ngram index 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/387) | 예 | 미병합 종료 | 6 | 4 | 0 |
| [#388 feat: 로그인 실패 처리](https://github.com/woowacourse-teams/2025-bom-bom/pull/388) | — | 병합 | 2 | 0 | 0 |
| [#389 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/389) | — | 미병합 종료 | 0 | 0 | 0 |
| [#390 feat: 로그인 실패 처리 (#388)](https://github.com/woowacourse-teams/2025-bom-bom/pull/390) | — | 병합 | 0 | 0 | 0 |
| [#391 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/391) | 예 | 병합 | 0 | 0 | 0 |
| [#392 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/392) | 예 | 병합 | 0 | 0 | 0 |
| [#393 \[BE\]\[BOM-506\] feat: 회원가입 필드 검증 api에 형식 검증 추가, 중복 시 랜덤값 생성](https://github.com/woowacourse-teams/2025-bom-bom/pull/393) | 예 | 병합 | 17 | 22 | 0 |
| [#394 \[BE\]\[BOM-493\] test: 테스트 DB MySQL 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/394) | 예 | 병합 | 12 | 17 | 0 |
| [#395 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/395) | — | 병합 | 0 | 0 | 0 |
| [#396 \[FE\]\[BOM-510\] 회원가입 닉네임 이메일 read only로 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/396) | — | 병합 | 15 | 17 | 0 |
| [#397 \[FE\]\[BOM-479\] 아티클 본문 제외하고 선택 방지](https://github.com/woowacourse-teams/2025-bom-bom/pull/397) | — | 병합 | 2 | 0 | 0 |
| [#398 \[FE\]\[BOM-507\] 페이지 UI를 일관된 배치로 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/398) | — | 병합 | 4 | 2 | 0 |
| [#399 \[FE\]\[BOM-434\] fetcher에서 타입 변환하는 로직 제거하고 사용처에서 넣는 로직 추가(date)](https://github.com/woowacourse-teams/2025-bom-bom/pull/399) | — | 미병합 종료 | 0 | 0 | 1 |
| [#400 \[FE\]\[BOM-512\] 페이지 이동 시 empty card 보이는 현상](https://github.com/woowacourse-teams/2025-bom-bom/pull/400) | — | 미병합 종료 | 0 | 0 | 0 |
| [#401 \[FE\]\[BOM-514\] frontend 팀 공통 CLADUE.md 작성](https://github.com/woowacourse-teams/2025-bom-bom/pull/401) | — | 병합 | 2 | 0 | 0 |
| [#402 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/402) | — | 병합 | 0 | 0 | 0 |
| [#403 \[FE\]\[BOM-510\] 회원가입 버튼 텍스트 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/403) | — | 병합 | 2 | 0 | 0 |
| [#404 Client dev](https://github.com/woowacourse-teams/2025-bom-bom/pull/404) | — | 미병합 종료 | 0 | 0 | 0 |
| [#405 \[FE\]\[BOM-516\] 안드로이드 빌드 이슈 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/405) | — | 병합 | 2 | 0 | 0 |
| [#406  DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/406) | 예 | 병합 | 0 | 0 | 0 |
| [#407 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/407) | 예 | 병합 | 0 | 0 | 0 |
| [#408 \[BE\]\[BOM-509\] hotfix: 탈퇴한 멤버의 email 컬럼 길이 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/408) | 예 | 병합 | 0 | 0 | 0 |
| [#409 \[BE\]\[BOM-519\] refactor: N+1 조회 로직을 JPQL 쿼리 한 번으로 대체하여 성능 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/409) | 예 | 병합 | 4 | 2 | 0 |
| [#410 \[BE\]\[BOM-517\] fix: 회원 테이블 deleted_at 필드 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/410) | 예 | 병합 | 4 | 2 | 0 |
| [#411 \[BE\]\[BOM-522\] feat: 회원가입 시 랜덤 닉네임 생성, 이메일 검증 정규식 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/411) | 예 | 병합 | 4 | 4 | 1 |
| [#412 \[FE\]\[BOM-520\] ios 앱 로그인 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/412) | — | 병합 | 2 | 0 | 0 |
| [#413 \[FE\]\[BOM-513\] fix: 토스트 모바일에서 넘침 현상](https://github.com/woowacourse-teams/2025-bom-bom/pull/413) | — | 병합 | 2 | 0 | 0 |
| [#414 \[FE\]\[BOM-524\] 회원탈퇴 후 로그인 정보가 업데이트 되도록 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/414) | — | 병합 | 5 | 3 | 0 |
| [#415 \[FE\]\[BOM-521\] refactor: 가이드 리팩토링](https://github.com/woowacourse-teams/2025-bom-bom/pull/415) | — | 병합 | 14 | 17 | 0 |
| [#416 \[BE\]\[BOM-525\] feat: 앱 로그인 시 유니크한 닉네임, 이메일을 클라이언트에게 넘겨주도록 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/416) | 예 | 병합 | 2 | 0 | 0 |
| [#417 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/417) | 예 | 병합 | 0 | 0 | 0 |
| [#418 \[FE\]\[BOM-532\] fix: 안드로이드 빌드 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/418) | — | 병합 | 2 | 0 | 1 |
| [#419 \[FE\]\[BOM-533\] expo 버전에 맞게 패키지 업데이트](https://github.com/woowacourse-teams/2025-bom-bom/pull/419) | — | 병합 | 2 | 0 | 0 |
| [#420 \[BE\]\[BOM-527\] fix: 가이드메일 점수 가입 당일에만 오르게 수정, 쿠키 max-age 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/420) | 예 | 병합 | 3 | 2 | 0 |
| [#421 \[FE\]\[BOM-534\] chore: 회원가입 api 변경사항 반영](https://github.com/woowacourse-teams/2025-bom-bom/pull/421) | — | 병합 | 2 | 0 | 0 |
| [#422 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/422) | 예 | 병합 | 0 | 0 | 0 |
| [#423 \[FE\]\[BOM-535\] feat: 구독하러 갈 때 인앱 브라우저로 열기](https://github.com/woowacourse-teams/2025-bom-bom/pull/423) | — | 병합 | 17 | 18 | 0 |
| [#424 \[FE\]\[BOM-536\] chore: app 폴더를 frontend 변경사항 파악에 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/424) | — | 병합 | 2 | 0 | 0 |
| [#425 \[FE\]\[BOM-537\] 약관 동의 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/425) | — | 병합 | 7 | 6 | 1 |
| [#426 \[BE\]\[BOM-538\] feat: 세션 정리 스케줄러 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/426) | 예 | 병합 | 14 | 19 | 1 |
| [#427 \[FE\]\[BOM-529\] fix: 우아한테크 글자 잘리는 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/427) | — | 병합 | 10 | 9 | 2 |
| [#428 \[FE\]\[BOM-539\] chore: 랭킹 컴포넌트 캐러셀 동작 및 보드 UI 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/428) | — | 병합 | 5 | 3 | 3 |
| [#429 \[FE\]\[BOM-434\] refactor: fetcher에서 date 타입 변환 로직 분리](https://github.com/woowacourse-teams/2025-bom-bom/pull/429) | — | 병합 | 5 | 3 | 0 |
| [#430 \[FE\]\[BOM-541\] chore: 앱 설정 및 빌드 구성 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/430) | — | 병합 | 12 | 11 | 0 |
| [#431 \[FE\]\[BOM-540\] feat: carousel 스와이프 기능 추가 및 UI 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/431) | — | 병합 | 13 | 14 | 0 |
| [#432 \[FE\]\[BOM-542\] chore: 터치 디바이스 핀치 줌 방지](https://github.com/woowacourse-teams/2025-bom-bom/pull/432) | — | 병합 | 2 | 0 | 0 |
| [#433 \[FE\]\[BOM-499\] 안드로이드 뒤로가기 누름 방지](https://github.com/woowacourse-teams/2025-bom-bom/pull/433) | — | 병합 | 14 | 16 | 0 |
| [#434 \[FE\]\[BOM-543\] refactor: 불필요한 옵션 및 파일 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/434) | — | 미병합 종료 | 3 | 2 | 0 |
| [#435 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/435) | 예 | 병합 | 0 | 0 | 0 |
| [#436 \[FE\]\[BOM-466\] fix: 안드로이드에서 구글 로그인 안되는 이슈 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/436) | — | 병합 | 5 | 4 | 1 |
| [#437 \[FE\]\[BOM-545\] chore: 개발 및 운영 환경에 따른 환경 변수 관리](https://github.com/woowacourse-teams/2025-bom-bom/pull/437) | — | 병합 | 2 | 0 | 1 |
| [#438 \[FE\]\[BOM-546\] docs: 앱 개발 문서(eas,expo,debugging) 작성](https://github.com/woowacourse-teams/2025-bom-bom/pull/438) | — | 미병합 종료 | 2 | 1 | 1 |
| [#439 \[FE\]\[BOM-547\] chore: frontend, app 모노레포로 마이그레이션](https://github.com/woowacourse-teams/2025-bom-bom/pull/439) | — | 병합 | 22 | 30 | 0 |
| [#440 \[FE\]\[BOM-548\] fix: 검색 결과 없을 때 search input 사라지는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/440) | — | 병합 | 2 | 0 | 0 |
| [#441 \[FE\]\[BOM-549\] fix: 버전 체크 로직 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/441) | — | 병합 | 10 | 9 | 0 |
| [#442 \[BE\]\[BOM-544\] refactor: OAuth2 관련 코드 - 세션 관리 / 쿠키 관리 / 외부 요청 클래스 생성하여 리팩터링](https://github.com/woowacourse-teams/2025-bom-bom/pull/442) | 예 | 미병합 종료 | 7 | 9 | 1 |
| [#443 \[FE\]\[BOM-550\] IOS 가이드메일 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/443) | — | 병합 | 3 | 1 | 0 |
| [#444 \[FE\]\[BOM-551\] fix: 뉴스레터 상세 정보 모달이 열린 상태에서 뒤로가기를 누르면 스크롤이 잠기는 문제 해결 ](https://github.com/woowacourse-teams/2025-bom-bom/pull/444) | — | 병합 | 8 | 6 | 0 |
| [#445 \[FE\]\[BOM-515\] 안드로이드 하이라이트 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/445) | — | 병합 | 8 | 8 | 0 |
| [#446 \[BE\]\[BOM-554\] feat: 뉴스레터 구독자 수 테이블 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/446) | 예 | 병합 | 5 | 4 | 0 |
| [#447 \[BE\]\[BOM-555\] feat: 이메일 서버 GENDER NONE 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/447) | 예 | 병합 | 1 | 0 | 0 |
| [#448 \[BE\]\[BOM-559\] feat: 구독 방법 컬럼 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/448) | 예 | 병합 | 3 | 0 | 0 |
| [#449 Revert "\[BE\]\[BOM-559\] feat: 구독 방법 컬럼 추가"](https://github.com/woowacourse-teams/2025-bom-bom/pull/449) | 예 | 병합 | 0 | 0 | 0 |
| [#450 Revert "\[BE\]\[BOM-554\] feat: 뉴스레터 구독자 수 테이블 추가"](https://github.com/woowacourse-teams/2025-bom-bom/pull/450) | 예 | 병합 | 0 | 0 | 0 |
| [#451 \[BE\]\[BOM-554\] feat: 뉴스레터 구독자 수 테이블 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/451) | 예 | 병합 | 0 | 0 | 0 |
| [#452 \[BE\]\[BOM-559\] feat: 구독 방법 컬럼 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/452) | 예 | 병합 | 0 | 0 | 0 |
| [#453 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/453) | 예 | 병합 | 0 | 0 | 0 |
| [#454 \[BE\]\[BOM-557\] feat: 회원 정보 수정 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/454) | 예 | 병합 | 14 | 21 | 0 |
| [#455 \[FE\]\[BOM-556\] 마이페이지 개발](https://github.com/woowacourse-teams/2025-bom-bom/pull/455) | — | 병합 | 9 | 26 | 0 |
| [#456 \[FE\]\[BOM-528\] chore: 모바일 환경에서 뉴스레터 개수를 5개로 제한](https://github.com/woowacourse-teams/2025-bom-bom/pull/456) | — | 병합 | 19 | 21 | 1 |
| [#457 \[BE\]\[BOM-561\] feat: 지난 뉴스레터 목록 조회, 상세 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/457) | 예 | 병합 | 14 | 16 | 0 |
| [#458  \[BE\]\[BOM-564\] feat: 회원가입 시 개발 디스코드에 알림이 오도록 하는 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/458) | 예 | 병합 | 10 | 9 | 0 |
| [#459 \[FE\]\[BOM-562\] 지난 뉴스레터](https://github.com/woowacourse-teams/2025-bom-bom/pull/459) | — | 병합 | 21 | 22 | 1 |
| [#460 \[FE\]\[BOM-565\] stylelint 적용 안되는 오류 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/460) | — | 병합 | 1 | 0 | 0 |
| [#461 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/461) | 예 | 병합 | 0 | 0 | 0 |
| [#462 \[FE\]\[BOM-576\] chore: Carousel의 무한 슬라이딩을 옵셔널로 변경하고, 뉴스레터 캐러셀의 무한 슬라이딩 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/462) | — | 병합 | 19 | 19 | 3 |
| [#463 refactor: scrollRestoration 옵션 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/463) | — | 병합 | 2 | 0 | 0 |
| [#464 \[BE\]\[BOM-575\] feat: 구독 방법 응답에 추가 ](https://github.com/woowacourse-teams/2025-bom-bom/pull/464) | 예 | 병합 | 3 | 0 | 0 |
| [#465 \[FE\]\[BOM-578\] refactor: 지난 뉴스레터 보완](https://github.com/woowacourse-teams/2025-bom-bom/pull/465) | — | 병합 | 15 | 14 | 3 |
| [#466 \[BE\]\[BOM-581\] feat: 지난 뉴스레터 공개 허용인지 검사 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/466) | 예 | 병합 | 7 | 6 | 0 |
| [#467 \[BE\]\[BOM-582\] feat: 내 뉴스레터 구독 목록](https://github.com/woowacourse-teams/2025-bom-bom/pull/467) | 예 | 병합 | 9 | 9 | 0 |
| [#468 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/468) | 예 | 병합 | 0 | 0 | 0 |
| [#469 \[BE\]\[BOM-591\] fix: category String으로 넘겨주도록 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/469) | 예 | 병합 | 2 | 0 | 0 |
| [#470 \[FE\]\[BOM-580\] 트렌디한 뉴스레터 모달 열리면 스크롤 최상단으로 올라가는 현상](https://github.com/woowacourse-teams/2025-bom-bom/pull/470) | — | 병합 | 2 | 0 | 2 |
| [#471 \[BE\]\[BOM-592\] fix: 디스코드 알림 Connection reset 버그 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/471) | 예 | 병합 | 4 | 3 | 0 |
| [#472 DEV -> PROD  ](https://github.com/woowacourse-teams/2025-bom-bom/pull/472) | 예 | 병합 | 0 | 0 | 0 |
| [#473 \[FE\]\[BOM-601\] 추천 페이지 검색 기능](https://github.com/woowacourse-teams/2025-bom-bom/pull/473) | — | 병합 | 8 | 5 | 4 |
| [#474 \[FE\]\[BOM-585\] 휴대폰 웹앱에서 앱 설치 유도](https://github.com/woowacourse-teams/2025-bom-bom/pull/474) | — | 병합 | 15 | 16 | 1 |
| [#475 Bom 602 ssr](https://github.com/woowacourse-teams/2025-bom-bom/pull/475) | — | 미병합 종료 | 0 | 0 | 0 |
| [#476 \[FE\]\[BOM-602\] 크롤링 봇을 위한 템플릿 파일](https://github.com/woowacourse-teams/2025-bom-bom/pull/476) | — | 병합 | 2 | 0 | 0 |
| [#477 \[BE\]\[BOM-558\] feat: 아티클 삭제 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/477) | 예 | 병합 | 14 | 18 | 0 |
| [#478 \[FE\]\[BOM-596\] feat: 아티클 삭제 UI](https://github.com/woowacourse-teams/2025-bom-bom/pull/478) | — | 병합 | 14 | 21 | 0 |
| [#479 \[FE\]\[BOM-603\] 생년월일과 성별을 disabled합니다.](https://github.com/woowacourse-teams/2025-bom-bom/pull/479) | — | 병합 | 6 | 7 | 3 |
| [#480 \[BE\]\[BOM-597\] feat: 구독 취소 링크 추출](https://github.com/woowacourse-teams/2025-bom-bom/pull/480) | 예 | 병합 | 11 | 14 | 0 |
| [#481 \[BE\]\[BOM-511\] feat: blue-green 무중단 배포](https://github.com/woowacourse-teams/2025-bom-bom/pull/481) | 예 | 병합 | 3 | 0 | 2 |
| [#482 \[BE\]\[BOM-609\] hotfix: 회원가입 시 랜덤값 생성 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/482) | 예 | 병합 | 8 | 8 | 0 |
| [#483 \[FE\]\[BOM-604\] feat: 아티클 삭제 기능](https://github.com/woowacourse-teams/2025-bom-bom/pull/483) | — | 병합 | 27 | 34 | 6 |
| [#484 \[BE\]\[BOM-598\] feat: email 도착시 알림 기능을 위한 로직 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/484) | 예 | 병합 | 12 | 17 | 0 |
| [#485 \[BE\]\[BOM-610\] fix: 삭제된 아티클에 대한 하이라이트 조회 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/485) | 예 | 병합 | 5 | 4 | 0 |
| [#486 \[FE\]\[BOM-605\] fix: 스크롤할 때 트렌디한 뉴스레터가 움직이는 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/486) | — | 병합 | 3 | 1 | 0 |
| [#487 \[FE\]\[BOM-612\] fix: 웹 북마크 살리기](https://github.com/woowacourse-teams/2025-bom-bom/pull/487) | — | 병합 | 4 | 2 | 0 |
| [#488 \[FE\]\[BOM-594\] feat: 휴재 뉴스레터 숨기기](https://github.com/woowacourse-teams/2025-bom-bom/pull/488) | — | 병합 | 4 | 2 | 0 |
| [#489 \[FE\]\[BOM-611\] refactor: 서비스의 주요 페이지 접근성 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/489) | — | 병합 | 3 | 0 | 0 |
| [#490 \[FE\]\[BOM-605\] fix: 스크롤할 때 트렌디한 뉴스레터가 움직이는 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/490) | — | 병합 | 0 | 0 | 0 |
| [#491 \[FE\]\[BOM-614\] 검색 아이콘 누르면 검색 버튼 커지도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/491) | — | 병합 | 14 | 14 | 2 |
| [#492 \[BE\]\[BOM-615\] feat: 구독 취소 URL 컬럼 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/492) | 예 | 병합 | 2 | 0 | 0 |
| [#493 \[FE\]\[BOM-616\] 홍보 배너 만들기](https://github.com/woowacourse-teams/2025-bom-bom/pull/493) | — | 병합 | 5 | 2 | 0 |
| [#494 \[FE\]\[BOM-617\] 앱 호환되지 않는 이슈 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/494) | — | 병합 | 4 | 3 | 0 |
| [#495 \[BE\]\[BOM-618\] chore: 운영 서버 수동 배포 workflow 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/495) | — | 병합 | 2 | 0 | 0 |
| [#496 \[FE\]\[BOM-595\] fix: 스티비 중에 정보가 바로 채워지지 않는 뉴스레터 오류](https://github.com/woowacourse-teams/2025-bom-bom/pull/496) | — | 병합 | 2 | 0 | 0 |
| [#497 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/497) | 예 | 병합 | 0 | 0 | 0 |
| [#498 \[FE\]\[BOM-621\] fix: 아티클 삭제 post로 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/498) | — | 병합 | 1 | 0 | 0 |
| [#499 \[BE\]\[BOM-620\] fix: 아티클 삭제 시 요청 메서드 및 엔드포인트 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/499) | 예 | 병합 | 2 | 0 | 0 |
| [#500 fix: 아티클 삭제 시 요청 메서드 및 엔드포인트 수정 (#499)](https://github.com/woowacourse-teams/2025-bom-bom/pull/500) | 예 | 병합 | 0 | 0 | 0 |
| [#501 \[BE\]\[BOM-598\] keyword를 통해 아티클 개수 계산할 때 아티클 타이틀만 고려하도록 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/501) | 예 | 병합 | 0 | 0 | 0 |
| [#502 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/502) | 예 | 병합 | 0 | 0 | 0 |
| [#503 \[FE\]\[BOM-622\] 보관함 페이지 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/503) | — | 병합 | 2 | 0 | 0 |
| [#504 \[FE\]\[BOM-624\] 보관함 삭제 안되는 이슈 & 삭제 후 선택 상태 초기화 안되는 이슈](https://github.com/woowacourse-teams/2025-bom-bom/pull/504) | — | 병합 | 0 | 0 | 0 |
| [#505 \[BE\]\[BOM-625\] fix: 하이라이트 관련 조회 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/505) | 예 | 병합 | 2 | 0 | 1 |
| [#506 \[FE\]\[BOM-626\] 삭제된 아티클 메모 비활성화](https://github.com/woowacourse-teams/2025-bom-bom/pull/506) | — | 병합 | 8 | 6 | 2 |
| [#507 \[FE\]\[BOM-627\] 이전 뉴스레터 클릭하면 안가지는 문제](https://github.com/woowacourse-teams/2025-bom-bom/pull/507) | — | 병합 | 10 | 16 | 0 |
| [#508  \[BE\]\[BOM-587\] feat: 알림 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/508) | 예 | 병합 | 32 | 58 | 1 |
| [#509 \[BE\]\[BOM-628\] feat: 알림 관련 스키마 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/509) | 예 | 병합 | 2 | 0 | 0 |
| [#510 \[BE\]\[BOM-629\] fix: Member의 profileImageUrl 길이 제한 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/510) | 예 | 병합 | 2 | 0 | 0 |
| [#511 \[FE\]\[BOM-563\] feat: 앱 push 알림 기능](https://github.com/woowacourse-teams/2025-bom-bom/pull/511) | — | 병합 | 31 | 33 | 2 |
| [#512 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/512) | 예 | 병합 | 0 | 0 | 0 |
| [#513 \[BE\]\[BOM-630\] feat: 회원별 디바이스 알림 설정 상태 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/513) | 예 | 병합 | 3 | 2 | 0 |
| [#514 \[BE\]\[BOM-631\] refactor: fcm 로직 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/514) | 예 | 병합 | 3 | 0 | 0 |
| [#515 \[FE\]\[BOM-633\] chore: 정적 index.html 파일 위치 이동](https://github.com/woowacourse-teams/2025-bom-bom/pull/515) | — | 병합 | 5 | 3 | 0 |
| [#516 \[FE\]\[BOM-632\] feat: 알림 기능 api 연결](https://github.com/woowacourse-teams/2025-bom-bom/pull/516) | — | 미병합 종료 | 9 | 9 | 0 |
| [#517 \[FE\]\[BOM-632\] feat: 알림 기능 api 연결](https://github.com/woowacourse-teams/2025-bom-bom/pull/517) | — | 병합 | 53 | 72 | 0 |
| [#518 feat: 검색할 때 내용도 검색 범위에 포함되록 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/518) | 예 | 병합 | 0 | 0 | 0 |
| [#519 \[FE\]\[BOM-637\] ga 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/519) | — | 병합 | 12 | 13 | 0 |
| [#520 \[FE\]\[BOM-634\] feat: 알림 토글 UI 및 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/520) | — | 미병합 종료 | 0 | 0 | 0 |
| [#521 \[FE\]\[BOM-636\] chore: webpack빌드 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/521) | — | 병합 | 8 | 6 | 1 |
| [#522 feat: Article 검색 성능 개선을 위한 Full-Text 인덱스 도입](https://github.com/woowacourse-teams/2025-bom-bom/pull/522) | 예 | 병합 | 0 | 0 | 0 |
| [#523 Revert "feat: Article 검색 성능 개선을 위한 Full-Text 인덱스 도입"](https://github.com/woowacourse-teams/2025-bom-bom/pull/523) | 예 | 병합 | 0 | 0 | 0 |
| [#524  feat: Article 검색 성능 개선을 위한 Full-Text 인덱스 도입 ](https://github.com/woowacourse-teams/2025-bom-bom/pull/524) | 예 | 병합 | 0 | 0 | 0 |
| [#525 \[BOM-639\] refactor: 이벤트 발행을 하나로 통일 후 각 리스너에서 처리하도록 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/525) | 예 | 병합 | 3 | 3 | 0 |
| [#526 \[BE\]\[BOM-599\] feat: 뉴스레터 목록/상세 조회 시 구독 여부 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/526) | 예 | 병합 | 8 | 8 | 0 |
| [#527 \[FE\]\[BOM-640\] feat: 점검중 페이지 리다이렉트 로직 복구](https://github.com/woowacourse-teams/2025-bom-bom/pull/527) | — | 병합 | 8 | 5 | 0 |
| [#528 \[BE\]\[BOM-643\] fix: 아티클 도착 알림 관련 정보가 저장되지 않는 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/528) | 예 | 병합 | 8 | 6 | 0 |
| [#529 \[BE\]\[BOM-644\] fix: 뉴스레터 목록 조회 시 결과가 나오지 않는 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/529) | 예 | 병합 | 1 | 0 | 0 |
| [#530 \[FE\]\[BOM-635\] refactor: 뉴스레터 목록 검색 로직 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/530) | — | 병합 | 2 | 0 | 0 |
| [#531 \[FE\]\[BOM-634\] feat: 알림 토글 UI 및 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/531) | — | 병합 | 21 | 27 | 0 |
| [#532 \[BE\]\[BOM-638\] fix: 스케줄러 중복 실행 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/532) | 예 | 병합 | 5 | 5 | 0 |
| [#533 \[BE\]\[BOM-648\] fix: 무한 알림 버그 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/533) | 예 | 병합 | 3 | 0 | 0 |
| [#534 \[FE\]\[BOM-645\] feat: 뉴스레터 상세 모달 스켈레톤 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/534) | — | 병합 | 10 | 9 | 0 |
| [#535 \[BE\]\[BOM-642\] 구독 취소 API](https://github.com/woowacourse-teams/2025-bom-bom/pull/535) | 예 | 병합 | 10 | 24 | 0 |
| [#536 \[BE\]\[BOM-651\]feat: cors 필터 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/536) | 예 | 병합 | 1 | 0 | 0 |
| [#537 \[BE\]\[BOM-649\] feat: 지난 뉴스레터 목록/상세 조회 모든 케이스 지원하도록 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/537) | 예 | 병합 | 10 | 11 | 0 |
| [#538 \[FE\]\[BOM-653\] feat: 검색 api 분리](https://github.com/woowacourse-teams/2025-bom-bom/pull/538) | — | 병합 | 9 | 7 | 0 |
| [#539 \[BE\]\[BOM-658\] 검색 api 분리](https://github.com/woowacourse-teams/2025-bom-bom/pull/539) | 예 | 병합 | 4 | 2 | 0 |
| [#540 \[FE\]\[Bom-647\] feat: 뉴스레터 목록에 구독 여부 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/540) | — | 병합 | 5 | 6 | 0 |
| [#541 \[FE\]\[BOM-660\] 뉴스레터 구독 취소 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/541) | — | 미병합 종료 | 1 | 1 | 0 |
| [#542 feat: UNION 쿼리로 검색 성능 최적화 및 date 필터 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/542) | 예 | 병합 | 0 | 0 | 0 |
| [#543 \[FE\]\[BOM-659\] feat: 지난 뉴스레터 일부분만 표기](https://github.com/woowacourse-teams/2025-bom-bom/pull/543) | — | 미병합 종료 | 0 | 0 | 0 |
| [#544 \[BE\]\[BOM-661\] feat: Redirect URL 동적 적용](https://github.com/woowacourse-teams/2025-bom-bom/pull/544) | 예 | 병합 | 6 | 8 | 0 |
| [#545 revert:recent article search optimization](https://github.com/woowacourse-teams/2025-bom-bom/pull/545) | 예 | 병합 | 0 | 0 | 0 |
| [#546 \[BOM-664\] feat: 검색 기능 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/546) | 예 | 병합 | 13 | 20 | 0 |
| [#547 \[FE\]\[BOM-663\] feat: 뉴스레터 구독 형태 UI 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/547) | — | 병합 | 4 | 3 | 0 |
| [#548 \[BE\]\[BOM-666\] fix: 파라미터 검증 불일치로 인한 Controller 에러 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/548) | 예 | 미병합 종료 | 2 | 3 | 1 |
| [#549 \[BE\]\[BOM-667\] feat: 검색용 순수 텍스트 컬럼(contentText) 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/549) | 예 | 병합 | 11 | 11 | 1 |
| [#550 EMAIL SERVER -> MAIN](https://github.com/woowacourse-teams/2025-bom-bom/pull/550) | 예 | 병합 | 0 | 0 | 0 |
| [#551 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/551) | 예 | 병합 | 0 | 0 | 0 |
| [#552 \[FE\]\[BOM-669\]feat: 서버 이전 작업으로 인한 모달 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/552) | — | 미병합 종료 | 0 | 0 | 0 |
| [#553 hotfix: Maildir 접근을 위해 컨테이너 UID/GID를 1000(ec2-user)으로 통일](https://github.com/woowacourse-teams/2025-bom-bom/pull/553) | 예 | 병합 | 0 | 0 | 0 |
| [#554 \[BE\]\[BOM-679\] hotfix: 관리자 아티클 복사 오류 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/554) | 예 | 병합 | 2 | 0 | 0 |
| [#555 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/555) | 예 | 병합 | 0 | 0 | 0 |
| [#556 \[BE\]\[BOM-684\] hotfix: 검색 조회기능 이전으로 복구](https://github.com/woowacourse-teams/2025-bom-bom/pull/556) | 예 | 병합 | 0 | 0 | 0 |
| [#557 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/557) | 예 | 병합 | 0 | 0 | 0 |
| [#558 \[BE\]\[BOM-686\] fix: 뉴스레터 구독 목록 조회 버그 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/558) | 예 | 병합 | 3 | 3 | 0 |
| [#559 \[BE\]\[BOM-687\] fix: 중복 슬래시 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/559) | 예 | 병합 | 3 | 0 | 0 |
| [#560 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/560) | 예 | 병합 | 0 | 0 | 0 |
| [#561 \[BE\]\[BOM-695\] fix: 구독 취소 API 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/561) | 예 | 병합 | 3 | 0 | 0 |
| [#562 \[BE\]\[BOM-688\] hotfix: fcm API 관련 CORS 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/562) | 예 | 병합 | 0 | 0 | 0 |
| [#563 \[BE\]\[BOM-698\] hotfix : 검색시에 뉴스레터 통계가 잘못나오는 버그 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/563) | 예 | 병합 | 0 | 0 | 0 |
| [#564 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/564) | 예 | 병합 | 0 | 0 | 0 |
| [#565 \[BE\]\[BOM-701\] feat: 최신 아티클 저장 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/565) | 예 | 병합 | 12 | 16 | 1 |
| [#566 \[BE\]\[BOM-667\] feat: 검색용 순수 텍스트 컬럼 content text 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/566) | 예 | 병합 | 0 | 0 | 0 |
| [#567 \[BE\]\[BOM-696\] feat: Authority 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/567) | 예 | 병합 | 9 | 7 | 1 |
| [#568 \[BE\]\[BOM-704\] hotfix: 뉴스레터 검색시 통계가 중복되어서 나오는 버그 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/568) | 예 | 병합 | 0 | 0 | 0 |
| [#569 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/569) | 예 | 병합 | 0 | 0 | 0 |
| [#570 \[BE\]\[BOM-705\] feat: 아티클 개수 제한 경고 설정 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/570) | 예 | 병합 | 16 | 22 | 2 |
| [#571 \[BE\]\[BOM-706\] chore: 코드 리뷰 시간을 단축시키기 위해 pr 알림 생성](https://github.com/woowacourse-teams/2025-bom-bom/pull/571) | — | 병합 | 0 | 0 | 0 |
| [#572 PR 테스트](https://github.com/woowacourse-teams/2025-bom-bom/pull/572) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#573 디코 pr 알림테스트](https://github.com/woowacourse-teams/2025-bom-bom/pull/573) | — | 미병합 종료 | 3 | 0 | 1 |
| [#574 \[BE\]\[BOM-714\] feat: 공지 목록 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/574) | 예 | 병합 | 14 | 14 | 0 |
| [#575 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/575) | 예 | 병합 | 0 | 0 | 0 |
| [#576 \[BE\]\[BOM-734\] chore: 트레이스 수집 비율 조정](https://github.com/woowacourse-teams/2025-bom-bom/pull/576) | 예 | 병합 | 3 | 0 | 0 |
| [#577 \[BE\]\[BOM-736\] feat: 랭킹 업데이트 시인성 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/577) | 예 | 병합 | 7 | 8 | 0 |
| [#578 \[BE\]\[BOM-748\] chore: 백엔드 리뷰어 자동 배정](https://github.com/woowacourse-teams/2025-bom-bom/pull/578) | — | 병합 | 0 | 0 | 0 |
| [#579 \[BE\]\[BOM-749\] fix: 회원가입 직후 회원 수 카운트 누락 가능성 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/579) | 예 | 병합 | 2 | 0 | 0 |
| [#580 \[BE\]\[BOM-755\] fix: 구독 목록 조회 시 subscriptionId 누락 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/580) | 예 | 병합 | 2 | 0 | 1 |
| [#581 \[BE\]\[BOM-758\] chore:  D-n 라벨을 하루가 지날 때마다 차감한 라벨로 교체해주는 로직 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/581) | — | 병합 | 2 | 0 | 0 |
| [#582 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/582) | 예 | 병합 | 0 | 0 | 0 |
| [#583 \[BE\]\[BOM-763\] fix: prod 배포 시크릿 주입 방식 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/583) | — | 병합 | 2 | 0 | 0 |
| [#584 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/584) | 예 | 병합 | 0 | 0 | 1 |
| [#585 PR 라벨 변경 테스트](https://github.com/woowacourse-teams/2025-bom-bom/pull/585) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#586 Revert "DEV -> PROD"](https://github.com/woowacourse-teams/2025-bom-bom/pull/586) | 예 | 병합 | 0 | 0 | 0 |
| [#587 Revert "\[BE\]\[BOM-763\] fix: prod 배포 시크릿 주입 방식 수정"](https://github.com/woowacourse-teams/2025-bom-bom/pull/587) | — | 병합 | 0 | 0 | 0 |
| [#588 \[BE\]\[BOM-654\] feat: 아티클 자동 삭제 스케줄러 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/588) | 예 | 병합 | 24 | 30 | 1 |
| [#589 \[BE\]\[BOM-779\] feat: 전체 챌린지 테이블 스키마 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/589) | 예 | 병합 | 6 | 7 | 0 |
| [#590 \[BOM-780\] refactor: 지난 뉴스레터 관리 Role 기반 관리로 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/590) | 예 | 병합 | 6 | 4 | 0 |
| [#591 \[BOM-783\] feat: 챌린지  관련 도메인 생성](https://github.com/woowacourse-teams/2025-bom-bom/pull/591) | 예 | 병합 | 4 | 4 | 0 |
| [#592 \[BE\]\[BOM-786\] feat: 챌린지 전체 조회 API](https://github.com/woowacourse-teams/2025-bom-bom/pull/592) | 예 | 병합 | 10 | 29 | 0 |
| [#593 \[BOM-784\] feat: 챌린지 상세 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/593) | 예 | 병합 | 17 | 20 | 0 |
| [#594 \[BOM-782\] feat: 챌린지 한 줄 코멘트 목록 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/594) | 예 | 병합 | 11 | 15 | 0 |
| [#595 fix: prod 배포 시크릿 주입 방식 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/595) | — | 병합 | 0 | 0 | 0 |
| [#596 \[BOM-791\] feat: 사용자 챌린지 진행 상황 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/596) | 예 | 병합 | 13 | 13 | 0 |
| [#597 \[BOM-803\] feat: 챌린지 신청 가능 여부 조회 api](https://github.com/woowacourse-teams/2025-bom-bom/pull/597) | 예 | 병합 | 8 | 7 | 0 |
| [#598 \[BOM-804\] feat: 챌린지 신청 및 취소 API 구현 ](https://github.com/woowacourse-teams/2025-bom-bom/pull/598) | 예 | 병합 | 7 | 8 | 0 |
| [#599 \[BOM-802\] feat: 팀 진행 상황 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/599) | 예 | 병합 | 15 | 19 | 0 |
| [#600 \[BOM-800\] feat: 챌린지 코멘트 대상 아티클 목록 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/600) | 예 | 병합 | 7 | 6 | 0 |
| [#601 \[BOM-806\] feat: 스케줄러로 탈락, 쉴드 사용 처리 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/601) | 예 | 병합 | 12 | 12 | 0 |
| [#602 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/602) | 예 | 병합 | 0 | 0 | 0 |
| [#603 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/603) | 예 | 병합 | 0 | 0 | 0 |
| [#604 \[BOM-787\] feat: 챌린지 한 줄 코멘트 작성 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/604) | 예 | 병합 | 22 | 24 | 1 |
| [#605 \[BOM-811\] feat: 아티클을 읽었을 때 챌린지 todo 업데이트](https://github.com/woowacourse-teams/2025-bom-bom/pull/605) | 예 | 병합 | 10 | 11 | 0 |
| [#606 \[BEM-826\] feat: 데일리 가이드 api 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/606) | 예 | 병합 | 0 | 0 | 0 |
| [#607 \[BOM-832\] fix: 챌린지 조회시 시작전 혹은 참여중만 필터링](https://github.com/woowacourse-teams/2025-bom-bom/pull/607) | 예 | 병합 | 0 | 0 | 0 |
| [#608 \[BOM-833\] feat: day 1 데일리 가이드 수행만으로 완료 처리](https://github.com/woowacourse-teams/2025-bom-bom/pull/608) | 예 | 병합 | 0 | 0 | 0 |
| [#609 hotfix: day1 미션을 완료하면 progress도 반영되도록 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/609) | 예 | 병합 | 0 | 0 | 0 |
| [#610 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/610) | 예 | 병합 | 0 | 0 | 0 |
| [#611 \[BEM-826\] feat: 데일리 가이드 api 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/611) | 예 | 미병합 종료 | 3 | 14 | 1 |
| [#612 \[BOM-839\] fix: 챌린지 아티클 읽음 처리 시 오늘 온 아티클 조건 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/612) | 예 | 병합 | 5 | 5 | 0 |
| [#613 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/613) | 예 | 병합 | 0 | 0 | 0 |
| [#614 Revert "\[BEM-826\] feaat: 데일리 가이드 api 구현 (#606)"](https://github.com/woowacourse-teams/2025-bom-bom/pull/614) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#615 \[BOM-844\] feat: 인용구 길이 제한 증가 및 코멘트 작성 시 길이 검증](https://github.com/woowacourse-teams/2025-bom-bom/pull/615) | 예 | 병합 | 6 | 8 | 2 |
| [#616 \[BOM-846\] feat: 현황판 페이지 네이션 api](https://github.com/woowacourse-teams/2025-bom-bom/pull/616) | 예 | 병합 | 9 | 19 | 0 |
| [#617 \[BOM-849\] fix: 한 줄 코멘트 목록 조회 시 팀 구분 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/617) | 예 | 병합 | 2 | 0 | 0 |
| [#618 feat: 데일리 가이드 코멘트 목록 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/618) | 예 | 병합 | 8 | 9 | 0 |
| [#619 \[BOM-858\] feat: 데일리 가이드 타입 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/619) | 예 | 병합 | 2 | 0 | 0 |
| [#620 hotfix: 챌린지에서 주말에는 읽기 체크가 되지 않도록 수정 ](https://github.com/woowacourse-teams/2025-bom-bom/pull/620) | 예 | 병합 | 2 | 0 | 0 |
| [#621 \[BOM-859\] hotfix: 챌린지 탈락 처리 스케줄러 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/621) | 예 | 병합 | 4 | 2 | 1 |
| [#622 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/622) | 예 | 병합 | 0 | 0 | 0 |
| [#623 \[BOM-856\] fix: 주말에 한 줄 코멘트 추가 시 예외처리 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/623) | 예 | 병합 | 2 | 0 | 0 |
| [#624 \[BOM-855\] feat: 한 줄 코멘트 수정 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/624) | 예 | 병합 | 9 | 9 | 0 |
| [#625 \[BOM-868\] feat: COMING_SOON 상태 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/625) | 예 | 병합 | 2 | 0 | 0 |
| [#626 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/626) | 예 | 병합 | 0 | 0 | 0 |
| [#627 \[BOM-870\] feat: 구독 취소 자동화 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/627) | 예 | 병합 | 21 | 25 | 3 |
| [#628 \[BOM-877\] feat: 한 줄 코멘트 목록 조회 시 코멘트 아이디 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/628) | 예 | 병합 | 3 | 0 | 0 |
| [#629 \[BOM-878\] feat: 챌린지 도메인 엔티티 설계](https://github.com/woowacourse-teams/2025-bom-bom/pull/629) | 예 | 병합 | 8 | 9 | 2 |
| [#630 \[BOM-874\] feat: 챌린지 코멘트 좋아요 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/630) | 예 | 병합 | 14 | 18 | 0 |
| [#631 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/631) | 예 | 병합 | 0 | 0 | 0 |
| [#632 \[BOM-886\] feat: 사용자의 챌린지 데일리 가이드 코멘트 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/632) | 예 | 병합 | 5 | 6 | 0 |
| [#633 \[BOM-889\] hotfix: 검색 결과에서 최근 아티클도 조회할 수 있도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/633) | 예 | 병합 | 3 | 2 | 1 |
| [#634 \[BOM-890\] hotifx: 최근 아티클 생성할 때 article id 주입](https://github.com/woowacourse-teams/2025-bom-bom/pull/634) | 예 | 병합 | 0 | 0 | 0 |
| [#635 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/635) | 예 | 병합 | 0 | 0 | 0 |
| [#636 \[BOM-891\] feat: 이달의 독서왕에 뱃지 조회 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/636) | 예 | 병합 | 6 | 28 | 0 |
| [#637 \[BOM-900\] feat: 이메일 처리 방식 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/637) | 예 | 병합 | 4 | 4 | 0 |
| [#638 \[BOM-904\] feat: 챌린지 수료증 정보 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/638) | 예 | 병합 | 8 | 8 | 0 |
| [#639 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/639) | 예 | 병합 | 0 | 0 | 0 |
| [#640 \[BOM-908\] fix: 챌린지 전체 조회 중도 탈락 필드 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/640) | 예 | 병합 | 2 | 0 | 0 |
| [#641 \[BOM-909\] feat: 챌린지 코멘트 답글 작성/조회 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/641) | 예 | 병합 | 14 | 16 | 0 |
| [#642 \[BOM-911\] feat: 내 랭킹 조회 시 뱃지 조회 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/642) | 예 | 병합 | 5 | 11 | 0 |
| [#643 \[BOM-916\] feat: 챌린지 수료 시, 챌린지 기간이 짧으면 뱃지 주지 않도록 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/643) | 예 | 병합 | 2 | 0 | 0 |
| [#644 \[BOM-918\] fix: 회원 정합성 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/644) | 예 | 병합 | 3 | 0 | 0 |
| [#645 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/645) | 예 | 병합 | 0 | 0 | 0 |
| [#646 \[BOM - 923\] feat: 아웃박스 패턴 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/646) | 예 | 병합 | 9 | 11 | 0 |
| [#647 \[BOM-918\] fix: 회원 정합성 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/647) | 예 | 병합 | 2 | 0 | 0 |
| [#648 \[BOM-907\] feat: 구독 자동 취소에 AWS lambda](https://github.com/woowacourse-teams/2025-bom-bom/pull/648) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#649 \[BOM-924\] feat: 구독 자동 취소 AWS lambda로 구현 및 재시도 알림](https://github.com/woowacourse-teams/2025-bom-bom/pull/649) | 예 | 병합 | 0 | 0 | 0 |
| [#650 \[BOM-924\] feat: 구독 자동 취소 AWS lambda로 구현 및 재시도 알림](https://github.com/woowacourse-teams/2025-bom-bom/pull/650) | 예 | 병합 | 22 | 29 | 1 |
| [#651 \[BOM-913\] feat: 챌린지 코멘트 답글 비공개/공개 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/651) | 예 | 병합 | 5 | 3 | 1 |
| [#652 \[BOM-931\] hotfix: 챌린지 1일차 투두 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/652) | 예 | 병합 | 0 | 0 | 0 |
| [#653 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/653) | 예 | 병합 | 0 | 0 | 0 |
| [#654 \[BOM-929\] refactor: 뉴스레터 그룹화를 통한 챌린지 구조 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/654) | 예 | 병합 | 8 | 7 | 0 |
| [#655 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/655) | 예 | 병합 | 0 | 0 | 0 |
| [#656 \[BOM-947\] feat: 알림 설정 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/656) | 예 | 병합 | 9 | 13 | 0 |
| [#657 \[BOM-948\] feat: 챌린지 랜딩 조회 api](https://github.com/woowacourse-teams/2025-bom-bom/pull/657) | 예 | 병합 | 3 | 2 | 0 |
| [#658 \[BOM-949\] chore: MemberNotificationSetting 테이블생성 flyway 스크립트 작성](https://github.com/woowacourse-teams/2025-bom-bom/pull/658) | 예 | 병합 | 0 | 0 | 0 |
| [#659 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/659) | 예 | 병합 | 0 | 0 | 0 |
| [#660 \[BOM-926\] feat : 선착순 이벤트 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/660) | 예 | 병합 | 0 | 0 | 0 |
| [#661 \[BOM-953\] feat: reCapcha API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/661) | 예 | 병합 | 0 | 0 | 0 |
| [#662 \[BOM-955\] chore: ArticleArrivalNotificationFailed 테이블 생성 스크립트 작성](https://github.com/woowacourse-teams/2025-bom-bom/pull/662) | 예 | 병합 | 0 | 0 | 0 |
| [#663 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/663) | 예 | 병합 | 0 | 0 | 0 |
| [#664 \[BOM-957\] chore: 이벤트 관련 테이블 생성 flyway 스크립트 작성](https://github.com/woowacourse-teams/2025-bom-bom/pull/664) | 예 | 병합 | 0 | 0 | 0 |
| [#665 \[BOM-951\] feat: 이벤트 알림 자동 발송 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/665) | 예 | 병합 | 0 | 0 | 0 |
| [#666 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/666) | 예 | 병합 | 0 | 0 | 0 |
| [#667 \[BOM-959\] hotfix: 명시적인 save 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/667) | 예 | 병합 | 0 | 0 | 0 |
| [#668 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/668) | 예 | 병합 | 0 | 0 | 0 |
| [#669 Revert "\[BOM-924\] feat: 구독 자동 취소 AWS lambda로 구현 및 재시도 알림"](https://github.com/woowacourse-teams/2025-bom-bom/pull/669) | 예 | 병합 | 0 | 0 | 0 |
| [#670 \[BOM-936\] feat: 알림 구조 리팩토링 및 챌린지 TODO 미완료 참여자에게 알림 전송](https://github.com/woowacourse-teams/2025-bom-bom/pull/670) | 예 | 병합 | 0 | 0 | 0 |
| [#671 \[BOM-971\] feat: 챌린지 추가 신청](https://github.com/woowacourse-teams/2025-bom-bom/pull/671) | 예 | 병합 | 2 | 2 | 0 |
| [#672 \[BOM-956\] feat: 챌린지 시작 날 알림 전송](https://github.com/woowacourse-teams/2025-bom-bom/pull/672) | 예 | 병합 | 0 | 0 | 0 |
| [#673 \[BOM-968\] feat: 챌린지 시작 날짜에 알림 저장 스케줄러 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/673) | 예 | 병합 | 1 | 0 | 0 |
| [#674 \[BOM-972\] feat: 챌린지 전체 조회 시 추가 신청 가능 챌린지 포함](https://github.com/woowacourse-teams/2025-bom-bom/pull/674) | 예 | 병합 | 0 | 0 | 0 |
| [#675 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/675) | 예 | 병합 | 0 | 0 | 0 |
| [#676 \[BOM-975\] fix: 알림 엔티티 생성자에서 불필요한 컬럼 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/676) | 예 | 병합 | 0 | 0 | 0 |
| [#677 \[BOM-924\] feat: 구독 자동 취소 aws lambda로 구현 및 재시도, 알림](https://github.com/woowacourse-teams/2025-bom-bom/pull/677) | 예 | 병합 | 0 | 0 | 0 |
| [#678 \[BOM-967\] feat: 챌린지 todo 미완료 알림 저장 스케줄러 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/678) | 예 | 병합 | 0 | 0 | 0 |
| [#679 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/679) | 예 | 병합 | 0 | 0 | 0 |
| [#680 \[BOM-976\] feat: 챌린지 todo 리마인더 알림 2번 전송하도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/680) | 예 | 병합 | 0 | 0 | 0 |
| [#681 \[BOM-977\] feat: 챌린지 TODO 알림 2번 추가하도록 스케줄러 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/681) | 예 | 병합 | 0 | 0 | 0 |
| [#682 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/682) | 예 | 병합 | 0 | 0 | 0 |
| [#683 \[BOM-781\] feat: 뉴스레터 상태 추가 (발행중,휴재,폐간)](https://github.com/woowacourse-teams/2025-bom-bom/pull/683) | 예 | 병합 | 8 | 8 | 0 |
| [#684 \[BOM-986\] feat: 챌린지 추가 신청을 위한 신청 단계 필드 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/684) | 예 | 병합 | 0 | 0 | 0 |
| [#685 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/685) | 예 | 병합 | 0 | 0 | 0 |
| [#686 \[BOM-989\] fix: 챌린지 비공개 답글 개수 버그 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/686) | 예 | 병합 | 6 | 6 | 0 |
| [#687 \[BOM-990\] feat: 쿠폰 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/687) | 예 | 병합 | 9 | 12 | 0 |
| [#688 \[BOM-992\] chore: 비동기 스레드풀 모니터링 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/688) | 예 | 병합 | 2 | 0 | 0 |
| [#689 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/689) | 예 | 병합 | 0 | 0 | 0 |
| [#690 \[BOM-995\] feat: 팀 평균 달성률을 전체 기간 단위에서 하루 단위로 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/690) | 예 | 병합 | 3 | 2 | 0 |
| [#691 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/691) | 예 | 병합 | 0 | 0 | 0 |
| [#692 \[BOM-994\] fix: 알림 설정 위해 converter 로직 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/692) | 예 | 병합 | 2 | 0 | 0 |
| [#693 \[BOM-1004\] fix: 챌린지 TODO 완료 시에도 알림이 오는 버그 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/693) | 예 | 병합 | 1 | 0 | 0 |
| [#694 \[BOM-1003\] feat: 뉴스레터 목록 조회 응답에 카테고리 목록 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/694) | 예 | 병합 | 3 | 2 | 0 |
| [#695 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/695) | 예 | 병합 | 0 | 0 | 0 |
| [#696 \[BOM-1005\] feat: 챌린지 코멘트 작성 가능 후보를 오늘 도착한 아티클이 아닌 오늘 읽은 아티클로](https://github.com/woowacourse-teams/2025-bom-bom/pull/696) | 예 | 병합 | 0 | 0 | 0 |
| [#697 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/697) | 예 | 병합 | 0 | 0 | 0 |
| [#698 \[BOM-1007\] feat: 둘러보기 페이지용 챌린지 조회 api](https://github.com/woowacourse-teams/2025-bom-bom/pull/698) | 예 | 병합 | 8 | 17 | 0 |
| [#699 \[BOM-1003\] feat: 뉴스레터 카테고리 필터링을 서버에서 하도록 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/699) | 예 | 병합 | 0 | 0 | 0 |
| [#700 DEV->PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/700) | 예 | 병합 | 0 | 0 | 0 |
| [#701 \[BOM-1017\] 유효하지 않은 토큰일 때 토큰 삭제](https://github.com/woowacourse-teams/2025-bom-bom/pull/701) | 예 | 병합 | 5 | 4 | 0 |
| [#702 \[BOM-1016\] feat: 챌린지 스트릭 구현 및 코멘트 응답에 firstCompletion 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/702) | 예 | 병합 | 12 | 13 | 0 |
| [#703 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/703) | 예 | 병합 | 0 | 0 | 0 |
| [#704 \[BOM-1020\] feat: 챌린지 스트릭 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/704) | 예 | 병합 | 2 | 1 | 1 |
| [#705 \[BOM-1025\] feat: 챌린지 아티클 읽기 기준 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/705) | 예 | 병합 | 2 | 0 | 1 |
| [#706 \[BOM-1017\] feat: 유효하지 않은 토큰일 때 토큰 삭제](https://github.com/woowacourse-teams/2025-bom-bom/pull/706) | 예 | 병합 | 7 | 4 | 2 |
| [#707 \[BOM-1027\] refactor: 데일리 가이드 코멘트 생성 로직 분리 및 구조 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/707) | 예 | 병합 | 5 | 6 | 1 |
| [#708 \[BOM-1029\] fix: 챌린지 completed days 오류 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/708) | 예 | 병합 | 1 | 0 | 0 |
| [#709 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/709) | 예 | 병합 | 0 | 0 | 0 |
| [#710 \[BOM-1030\] feat: 블로그 관련 entity 세팅](https://github.com/woowacourse-teams/2025-bom-bom/pull/710) | 예 | 병합 | 18 | 21 | 0 |
| [#711 \[BOM-1031\] feat: 연속 읽기 랭킹 조회 api](https://github.com/woowacourse-teams/2025-bom-bom/pull/711) | 예 | 병합 | 23 | 34 | 0 |
| [#712 \[BOM-1037\] feat: 스트릭 조회 API에 오늘 미완료 데이터 포함하도록 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/712) | 예 | 병합 | 0 | 0 | 0 |
| [#713 \[BOM-1041\] feat: 챌린지 시작 이후 참여자 팀 자동 배정](https://github.com/woowacourse-teams/2025-bom-bom/pull/713) | 예 | 병합 | 2 | 0 | 0 |
| [#714 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/714) | 예 | 병합 | 0 | 0 | 0 |
| [#715 \[BOM-1033\] feat: 블로그 글 목록 및 상세조회 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/715) | 예 | 병합 | 6 | 8 | 0 |
| [#716 \[BOM-1043\] feat: 챌린지 미참여 알림 생성 시 streak, 마지막 날 여부 저장](https://github.com/woowacourse-teams/2025-bom-bom/pull/716) | 예 | 병합 | 9 | 12 | 0 |
| [#717 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/717) | 예 | 병합 | 0 | 0 | 0 |
| [#718 \[BOM-1049\] feat: 챌린지 미참여 알림 메시지 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/718) | 예 | 병합 | 9 | 10 | 0 |
| [#719 hotifx: 회원가입 과정에서 pendingMember 세션 유실 문제 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/719) | 예 | 병합 | 1 | 0 | 0 |
| [#720 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/720) | 예 | 병합 | 0 | 0 | 0 |
| [#721 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/721) | 예 | 병합 | 0 | 0 | 0 |
| [#722 \[BOM-1059\] feat: 스트릭 뱃지 발급 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/722) | 예 | 병합 | 12 | 15 | 0 |
| [#723 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/723) | 예 | 병합 | 0 | 0 | 0 |
| [#724 \[BOM-1069\] feat: 구독 취소 url 파싱 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/724) | 예 | 병합 | 10 | 7 | 5 |
| [#725 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/725) | 예 | 병합 | 0 | 0 | 0 |
| [#726 \[BOM-1076\] feat: 랭킹 조회시 스트릭 뱃지 포함하도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/726) | 예 | 병합 | 17 | 16 | 0 |
| [#727 \[BOM-1079\] feat: 매일메일 구독 api 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/727) | 예 | 병합 | 13 | 13 | 3 |
| [#728 \[BOM-1087\] feat: seo 전용 블로그 글 조회 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/728) | 예 | 열림 | 5 | 2 | 3 |
| [#729 \[BOM-1089\] feat: 매일메일 구독 확인 api 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/729) | 예 | 병합 | 8 | 8 | 0 |
| [#730 \[BOM-1093\] chore: PR 자동화 설정값 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/730) | — | 병합 | 3 | 0 | 0 |
| [#731 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/731) | 예 | 병합 | 0 | 0 | 0 |
| [#732 \[BOM-1097\] feat: 매일메일 구독자 수 집계 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/732) | 예 | 병합 | 9 | 9 | 0 |
| [#733 \[BOM-1098\] fix: 주말에는 스트릭이 초기화 되지 않도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/733) | 예 | 병합 | 5 | 4 | 0 |
| [#734 \[BOM-1099\] refactor: 자주쓰는 메서드 유틸화](https://github.com/woowacourse-teams/2025-bom-bom/pull/734) | 예 | 병합 | 6 | 11 | 0 |
| [#735 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/735) | 예 | 병합 | 0 | 0 | 0 |
| [#736 \[BOM-1090\] 매일메일 발행 로직 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/736) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#737 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/737) | 예 | 병합 | 0 | 0 | 0 |
| [#738 \[BOM-1103\] chore: 로컬 환경에서의 logback 설정 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/738) | 예 | 병합 | 2 | 0 | 0 |
| [#739 \[BOM-1090\] feat: 매일메일 발행 로직 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/739) | 예 | 병합 | 3 | 3 | 0 |
| [#740  \[BOM-1090\] feat: 매일메일 발행 로직 구현(스키마)](https://github.com/woowacourse-teams/2025-bom-bom/pull/740) | 예 | 병합 | 4 | 8 | 0 |
| [#741 \[BOM-1106\] feat: 매일메일 초기 서비스 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/741) | 예 | 병합 | 7 | 23 | 0 |
| [#742 \[BOM-1109\] test: 연속 읽기 초기화 테스트 날짜 의존성 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/742) | 예 | 병합 | 2 | 0 | 0 |
| [#743 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/743) | 예 | 병합 | 0 | 0 | 0 |
| [#744 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/744) | 예 | 병합 | 0 | 0 | 0 |
| [#745 hotfix: 모범답안 글자 수 초과](https://github.com/woowacourse-teams/2025-bom-bom/pull/745) | 예 | 병합 | 1 | 0 | 0 |
| [#746 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/746) | 예 | 병합 | 0 | 0 | 0 |
| [#747 hotfix: 명세 변경 contentId 기준 조회](https://github.com/woowacourse-teams/2025-bom-bom/pull/747) | 예 | 병합 | 0 | 0 | 0 |
| [#748 Dev -> Prod](https://github.com/woowacourse-teams/2025-bom-bom/pull/748) | 예 | 병합 | 0 | 0 | 0 |
| [#749 \[BOM-1113\] fix: 매일메일 답변 API를 아티클 기준으로 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/749) | 예 | 병합 | 0 | 0 | 0 |
| [#750 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/750) | 예 | 병합 | 0 | 0 | 0 |
| [#751 \[BOM-1120\] fix: 연속읽기 기준 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/751) | 예 | 병합 | 4 | 3 | 0 |
| [#752 \[BOM-1117\] feat: 구독 취소 url 파싱 실패 알림](https://github.com/woowacourse-teams/2025-bom-bom/pull/752) | 예 | 병합 | 7 | 11 | 0 |
| [#753 \[BOM-1121\] feat: 구독 취소 url 파싱 패턴 외부 관리](https://github.com/woowacourse-teams/2025-bom-bom/pull/753) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#754 \[BOM-1121\] feat: 구독 취소 url 파싱 패턴 외부 관리](https://github.com/woowacourse-teams/2025-bom-bom/pull/754) | 예 | 병합 | 6 | 13 | 1 |
| [#755 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/755) | 예 | 병합 | 0 | 0 | 0 |
| [#756 \[BOM-1123\] chore: 스프링 부트 패치 버전 업데이트 및 일부 의존성 불일치 버전 교정](https://github.com/woowacourse-teams/2025-bom-bom/pull/756) | 예 | 병합 | 2 | 0 | 0 |
| [#757 \[BOM-1122\] feat: 읽기 카운트 증가 제한 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/757) | 예 | 병합 | 32 | 46 | 1 |
| [#758 \[BOM-1110\] feat: 매일메일 구독 API 통합](https://github.com/woowacourse-teams/2025-bom-bom/pull/758) | 예 | 병합 | 21 | 23 | 1 |
| [#759 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/759) | 예 | 병합 | 0 | 0 | 0 |
| [#760 Email -> Main](https://github.com/woowacourse-teams/2025-bom-bom/pull/760) | 예 | 병합 | 0 | 0 | 0 |
| [#761 SUB -> MAIN](https://github.com/woowacourse-teams/2025-bom-bom/pull/761) | 예 | 병합 | 0 | 0 | 0 |
| [#762 \[BOM-1127\] chore: Lambda 클라이언트 인증을 IAM Role 방식으로 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/762) | 예 | 병합 | 2 | 1 | 1 |
| [#763 Revert "\[BOM-1127\] chore: Lambda 클라이언트 인증을 IAM Role 방식으로 변경"](https://github.com/woowacourse-teams/2025-bom-bom/pull/763) | 예 | 병합 | 0 | 0 | 0 |
| [#764 \[BOM-1127\] chore: 구독 자동 취소 람다 호출 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/764) | 예 | 병합 | 0 | 0 | 0 |
| [#765 \[BOM-1128\] feat: 공휴일 전용 쉴드 생성](https://github.com/woowacourse-teams/2025-bom-bom/pull/765) | 예 | 병합 | 6 | 7 | 1 |
| [#766 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/766) | 예 | 병합 | 0 | 0 | 0 |
| [#767 \[BOM-1137\] docs: 챌린지 리뷰 mock api 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/767) | 예 | 병합 | 2 | 0 | 2 |
| [#768 \[BOM-1138\] feat: 구독 취소 url 파싱 앵커 직전 키워드 처리](https://github.com/woowacourse-teams/2025-bom-bom/pull/768) | 예 | 병합 | 0 | 0 | 0 |
| [#769 \[BOM-1141\] chore: OpenAPI 코드 생성 기반 구축](https://github.com/woowacourse-teams/2025-bom-bom/pull/769) | 예 | 병합 | 3 | 16 | 3 |
| [#770 \[BOM-1137\] docs: 챌린지 리뷰 Mock API 명세 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/770) | 예 | 병합 | 2 | 0 | 0 |
| [#771 \[BOM-1143\] feat: 챌린지 리뷰 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/771) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#772 \[BOM-1143\] feat: 챌린지 리뷰 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/772) | 예 | 병합 | 21 | 24 | 4 |
| [#773 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/773) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#774 \[BOM-1147\] hotfix: 리뷰와 코멘트 동시 참여 처리 안되는 문제 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/774) | 예 | 병합 | 0 | 0 | 0 |
| [#775 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/775) | 예 | 병합 | 0 | 0 | 0 |
| [#776 \[BOM-1141\] feat: open api 기반 서버 코드 맛보기](https://github.com/woowacourse-teams/2025-bom-bom/pull/776) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#777 Open API 기반 서버 코드 맛보기](https://github.com/woowacourse-teams/2025-bom-bom/pull/777) | 예 | 미병합 종료 | 1 | 8 | 1 |
| [#778 \[BOM-1148\] feat: 마이페이지를 위한 엔티티 및 랭킹 저장 로직 추가 (5/31 오전까지 머지 필수)](https://github.com/woowacourse-teams/2025-bom-bom/pull/778) | 예 | 병합 | 8 | 13 | 0 |
| [#779 \[BOM-1145\] feat: 공휴일 연속읽기 깨짐 방지](https://github.com/woowacourse-teams/2025-bom-bom/pull/779) | 예 | 병합 | 2 | 0 | 0 |
| [#780 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/780) | 예 | 병합 | 0 | 0 | 0 |
| [#781 \[BOM-1155\] feat: 연속 읽기 보호막 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/781) | 예 | 병합 | 12 | 26 | 0 |
| [#782 \[BOM-1150\] refactor: 리뷰 목록 조회 api 응답 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/782) | 예 | 병합 | 7 | 6 | 0 |
| [#783 \[BOM-1157\] feat: 마이페이지 월간 리포트 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/783) | 예 | 병합 | 10 | 21 | 0 |
| [#784 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/784) | 예 | 병합 | 0 | 0 | 0 |
| [#785 \[BOM-1160\] feat: 마이페이지 랭킹 기록 api](https://github.com/woowacourse-teams/2025-bom-bom/pull/785) | 예 | 병합 | 11 | 13 | 0 |
| [#786 \[BOM-1161\] feat: 마이페이지 월별 카테고리 통계 api](https://github.com/woowacourse-teams/2025-bom-bom/pull/786) | 예 | 병합 | 12 | 19 | 0 |
| [#787 \[BOM-1141\] feat: open api 기반 서버 코드 생성 환경 구축](https://github.com/woowacourse-teams/2025-bom-bom/pull/787) | 예 | 병합 | 0 | 0 | 0 |
| [#788 \[BOM-1163\] refactor: 테스트 코드 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/788) | 예 | 병합 | 2 | 0 | 0 |
| [#789 Dev -> Prod](https://github.com/woowacourse-teams/2025-bom-bom/pull/789) | 예 | 병합 | 0 | 0 | 0 |
| [#790 \[BOM-1170\] feat: 연속 읽기 보호막 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/790) | 예 | 병합 | 3 | 4 | 0 |
| [#791 \[BOM-1170\] feat: 연속 읽기 랭킹에 보호막 현황 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/791) | 예 | 미병합 종료 | 0 | 0 | 0 |
| [#792 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/792) | 예 | 병합 | 0 | 0 | 0 |
| [#793 \[BOM-1171\] feat: 마이페이지 챌린지 API](https://github.com/woowacourse-teams/2025-bom-bom/pull/793) | 예 | 병합 | 21 | 40 | 2 |
| [#794 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/794) | 예 | 병합 | 0 | 0 | 0 |
| [#795 \[BOM-1179\] fix: AI Breakfast 구독 해제 링크 파싱 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/795) | 예 | 병합 | 1 | 0 | 0 |
| [#796 \[BOM-1174\] test: 테스트 코드 작성 기준 및 실행 안정성 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/796) | 예 | 병합 | 4 | 6 | 0 |
| [#797 Dev -> Prod](https://github.com/woowacourse-teams/2025-bom-bom/pull/797) | 예 | 병합 | 0 | 0 | 0 |
| [#798 feat: 읽지 않은 아티클 조회 옵션 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/798) | 예 | 병합 | 2 | 0 | 0 |
| [#799 \[BOM-1182\] feat: 백엔드 PR 리뷰어 자동 배정 워크플로우 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/799) | — | 미병합 종료 | 0 | 0 | 0 |
| [#800 \[BOM-1107\] chore: 배포 워크플로우 롤백 과정 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/800) | 예 | 병합 | 6 | 5 | 3 |
| [#801 \[BE\]\[BOM-1131\] 탈퇴 시 회원 관련 데이터 정리 보완](https://github.com/woowacourse-teams/2025-bom-bom/pull/801) | 예 | 병합 | 11 | 16 | 2 |
| [#802 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/802) | 예 | 병합 | 0 | 0 | 1 |
| [#803 dev CI/CD 테스트](https://github.com/woowacourse-teams/2025-bom-bom/pull/803) | 예 | 병합 | 0 | 0 | 1 |
| [#804 \[BE\]\[BOM-1199\] 월간 읽기 랭킹 쿼리 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/804) | 예 | 병합 | 1 | 0 | 1 |
| [#805  -> DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/805) | 예 | 병합 | 1 | 3 | 1 |
| [#806 \[BE\]\[BOM-1201\] 아티클 검색에서 article 테이블만 사용하도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/806) | 예 | 병합 | 1 | 5 | 1 |
| [#807 \[BOM-1200\] feat: FAQ 조회 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/807) | 예 | 병합 | 10 | 10 | 1 |
| [#808 \[BOM-1202\] recent article 저장 로직 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/808) | 예 | 병합 | 1 | 6 | 1 |
| [#809 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/809) | 예 | 병합 | 0 | 0 | 1 |
| [#810 feat: Apple 로그인 사용자 이전 준비](https://github.com/woowacourse-teams/2025-bom-bom/pull/810) | 예 | 병합 | 0 | 0 | 1 |
| [#811 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/811) | 예 | 병합 | 1 | 1 | 1 |
| [#812 fix: 애플 회원 마이그레이션을 위해 transfer_sub 발급 실패 시 해당 회원 건너뛰도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/812) | 예 | 병합 | 0 | 0 | 1 |
| [#813 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/813) | 예 | 병합 | 1 | 1 | 1 |
| [#814 feat: 애플 회원 sub(provider_id) 값 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/814) | 예 | 병합 | 0 | 0 | 1 |
| [#815 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/815) | 예 | 병합 | 1 | 2 | 1 |
| [#816 \[BOM-1213\] fix: OAuth 미가입 사용자 회원가입 리다이렉트 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/816) | 예 | 병합 | 0 | 0 | 1 |
| [#817 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/817) | 예 | 병합 | 0 | 0 | 1 |
| [#818 feat: FAQ 카테고리별 필터링 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/818) | 예 | 병합 | 3 | 6 | 1 |
| [#819 \[BOM-1221\] feat: 세션 관리 시간 연장](https://github.com/woowacourse-teams/2025-bom-bom/pull/819) | 예 | 병합 | 2 | 0 | 6 |
| [#820 DEV -> PROD ](https://github.com/woowacourse-teams/2025-bom-bom/pull/820) | 예 | 병합 | 0 | 0 | 1 |
| [#821 \[BOM-1230\] refactor: 연속 읽기 랭킹의 배지 조회 범위 축소](https://github.com/woowacourse-teams/2025-bom-bom/pull/821) | 예 | 병합 | 1 | 0 | 1 |
| [#822 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/822) | 예 | 병합 | 0 | 0 | 1 |
| [#823 \[BOM-1225\]feat: 1대1 문의 기능 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/823) | 예 | 병합 | 10 | 29 | 1 |
| [#824 \[BE\]\[BOM-1233\] feat:OAuth 로그인 실패 진단 로그 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/824) | 예 | 병합 | 2 | 2 | 2 |
| [#825 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/825) | 예 | 병합 | 0 | 0 | 1 |
| [#826 \[BOM-1227\] feat: 공지사항 api 응답 리팩터링](https://github.com/woowacourse-teams/2025-bom-bom/pull/826) | 예 | 병합 | 8 | 12 | 1 |
| [#827 \[BOM-1236\] 챌린지 코멘트 작성 응답에 수료 기준 도달 여부 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/827) | 예 | 병합 | 1 | 0 | 1 |
| [#828 \[BOM-1225\] feat: 1:1 문의 알림 기능](https://github.com/woowacourse-teams/2025-bom-bom/pull/828) | 예 | 병합 | 9 | 15 | 2 |
| [#829 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/829) | 예 | 병합 | 1 | 1 | 1 |
| [#830 \[BOM-1225\] feat: 문의 답변 FCM 알림 발송 기능 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/830) | 예 | 병합 | 14 | 20 | 1 |
| [#831 \[BOM-1238\] feat: FCM 서버 CPU 개선을 위한 알림 거부 처리 정책 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/831) | 예 | 병합 | 3 | 2 | 2 |
| [#832 \[BE\] docs: 봄봄 LLM Wiki 진입점 연결](https://github.com/woowacourse-teams/2025-bom-bom/pull/832) | — | 미병합 종료 | 0 | 0 | 1 |
| [#833 \[BE\]\[BOM-1243\] feat:뉴스레터 신청·좋아요 API 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/833) | 예 | 병합 | 0 | 0 | 1 |
| [#834 \[BOM-1225\] 문의 채팅방 단건 조회 API 구현](https://github.com/woowacourse-teams/2025-bom-bom/pull/834) | 예 | 병합 | 2 | 0 | 1 |
| [#835 \[BOM-1225\] feat: 문의 메시지 알림 스키마 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/835) | 예 | 병합 | 1 | 0 | 1 |
| [#836 fix: FCM 빌드 실패 문제 해결, fcm-server PR CI 워크플로우 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/836) | 예 | 병합 | 0 | 0 | 1 |
| [#837 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/837) | 예 | 병합 | 1 | 4 | 1 |
| [#838 \[BE\] chore: 운영 OTel 로그를 Loki로 직접 전송](https://github.com/woowacourse-teams/2025-bom-bom/pull/838) | 예 | 미병합 종료 | 1 | 0 | 1 |
| [#839 \[BE\] feat: spring servlet의 multipart 크기 예외 핸들러 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/839) | 예 | 병합 | 2 | 0 | 2 |
| [#840 fix: 문의 알림 필드 변경 후 엔티티 save하도록 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/840) | 예 | 병합 | 6 | 7 | 1 |
| [#841 \[BE\] fix: 디스코드 웹훅 설정 Parameter Store 참조로 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/841) | 예 | 열림 | 0 | 0 | 1 |
| [#842 \[BE\] chore: 메일 서버 DB 설정을 Parameter Store로 이전](https://github.com/woowacourse-teams/2025-bom-bom/pull/842) | 예 | 병합 | 0 | 0 | 0 |
| [#843 fix: FCM 데이터베이스 정보 파라미터 스토어에서 주입하도록 변경](https://github.com/woowacourse-teams/2025-bom-bom/pull/843) | 예 | 병합 | 0 | 0 | 1 |
| [#844 \[BOM-1263\] fix: 운영 application.yml을 빌드 산출물에서 분리하고 배포 시 주입](https://github.com/woowacourse-teams/2025-bom-bom/pull/844) | 예 | 병합 | 0 | 0 | 1 |
| [#845 \[BOM-1263\] ci: dev 이미지 저장소를 DockerHub에서 ECR로 전환](https://github.com/woowacourse-teams/2025-bom-bom/pull/845) | 예 | 병합 | 0 | 0 | 1 |
| [#846 \[BOM-1263\] fix: dev 배포에 Discord 웹훅 환경변수 주입](https://github.com/woowacourse-teams/2025-bom-bom/pull/846) | 예 | 병합 | 0 | 0 | 1 |
| [#847 \[BOM-1263\] ci: 블루그린 JAR 아티팩트 업로드 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/847) | — | 병합 | 0 | 0 | 1 |
| [#848 \[BOM-1263\] ci: 블루그린 아티팩트 업로드와 운영 설정 시크릿 사용 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/848) | — | 병합 | 0 | 0 | 1 |
| [#849 \[BOM-1263\] feat: 블루그린 수동 롤백 추가 및 레거시 배포 스크립트 삭제](https://github.com/woowacourse-teams/2025-bom-bom/pull/849) | 예 | 미병합 종료 | 0 | 0 | 1 |
| [#850 \[BE\] fix: 인증 보안 강화 및 Apple 로그인 유지](https://github.com/woowacourse-teams/2025-bom-bom/pull/850) | 예 | 병합 | 2 | 4 | 2 |
| [#851 \[BE\] \[refactor\]: FCM 배포 워크플로우 헬스체크 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/851) | — | 미병합 종료 | 1 | 0 | 1 |
| [#852 \[BOM-1265\] chore: 운영 서버 G1GC 전환과 메모리 상한 조정](https://github.com/woowacourse-teams/2025-bom-bom/pull/852) | 예 | 병합 | 0 | 0 | 1 |
| [#853 \[BOM-1271\] ci: 구글 로그인 키 재발급과 람다 키 제거](https://github.com/woowacourse-teams/2025-bom-bom/pull/853) | 예 | 병합 | 1 | 0 | 1 |
| [#854 \[BOM-1272\] ci: 운영 배포를 ECS 방식으로 전환](https://github.com/woowacourse-teams/2025-bom-bom/pull/854) | 예 | 병합 | 0 | 0 | 1 |
| [#855 \[BOM-1272\] ci: ECS 배포 테스트·빌드 병렬화와 arm64 단일 빌드](https://github.com/woowacourse-teams/2025-bom-bom/pull/855) | 예 | 병합 | 0 | 0 | 1 |
| [#856 \[BOM-1273\] perf: CDS로 앱 기동 단축과 배포 방식 이름 inplace 정리](https://github.com/woowacourse-teams/2025-bom-bom/pull/856) | 예 | 병합 | 0 | 0 | 1 |
| [#857 \[BOM-1274\] perf: 블루그린 배포 전 ECS 서버 미리 증설](https://github.com/woowacourse-teams/2025-bom-bom/pull/857) | 예 | 병합 | 0 | 0 | 1 |
| [#858 feat: 구독취소 Lambda 호출 전 Web Risk로 피싱·악성 URL 검사](https://github.com/woowacourse-teams/2025-bom-bom/pull/858) | 예 | 병합 | 0 | 0 | 1 |
| [#859 \[BE\] fix: 메일 서버 실패 메일 이동과 처리 지연 수정 (BOM-1261)](https://github.com/woowacourse-teams/2025-bom-bom/pull/859) | 예 | 병합 | 0 | 0 | 1 |
| [#860 \[BE\] fix: parsing-failed로 옮길 때 실패 원인 로그 추가 (BOM-1261)](https://github.com/woowacourse-teams/2025-bom-bom/pull/860) | 예 | 병합 | 0 | 0 | 1 |
| [#861 \[BE\] feat: 메일 서버 스케줄러 스레드 증설과 이미지 SHA 태그 배포 (BOM-1261)](https://github.com/woowacourse-teams/2025-bom-bom/pull/861) | 예 | 병합 | 0 | 0 | 1 |
| [#862 \[BE\]\[BOM-1261\] feat: 메일 중복 저장 방지 received_mail 테이블 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/862) | 예 | 병합 | 0 | 0 | 1 |
| [#863 \[BE\] feat: 메일 서버 중복 저장 방지 (BOM-1261)](https://github.com/woowacourse-teams/2025-bom-bom/pull/863) | 예 | 병합 | 0 | 0 | 1 |
| [#864 \[BOM-1261\] feat: 메일 중복 저장 방지 received_mail 테이블 추가 (운영)](https://github.com/woowacourse-teams/2025-bom-bom/pull/864) | 예 | 병합 | 0 | 0 | 1 |
| [#865 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/865) | 예 | 병합 | 0 | 0 | 1 |
| [#866 \[BE\] hotfix: 아티클 본문 저장 시 contents_text를 65,000바이트로 truncate](https://github.com/woowacourse-teams/2025-bom-bom/pull/866) | 예 | 미병합 종료 | 0 | 0 | 1 |
| [#867 \[BE\] hotfix: 아티클 본문 저장 시 contents_text를 65,000바이트로 truncate](https://github.com/woowacourse-teams/2025-bom-bom/pull/867) | 예 | 병합 | 0 | 0 | 1 |
| [#868 \[BOM-1277\] feat: 이미지 rate limit 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/868) | 예 | 병합 | 5 | 8 | 1 |
| [#869 fix: 문의 답변 알림 스케줄러 시간 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/869) | 예 | 병합 | 0 | 0 | 1 |
| [#870 \[BOM-1286\] feat: 1대1 문의 기능 1차 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/870) | 예 | 병합 | 7 | 8 | 1 |
| [#871 feat: FCM 알림 유형별 analytics label 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/871) | 예 | 병합 | 2 | 2 | 1 |
| [#872 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/872) | 예 | 병합 | 0 | 0 | 1 |
| [#873 \[BOM-1309\] hotfix: 로그인 요청마다 하루 한 번 세션 쿠키 재발급](https://github.com/woowacourse-teams/2025-bom-bom/pull/873) | 예 | 병합 | 0 | 0 | 1 |
| [#874 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/874) | 예 | 병합 | 0 | 0 | 1 |
| [#875 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/875) | 예 | 병합 | 0 | 0 | 1 |
| [#876 \[BOM-1309\] hotfix: 세션 쿠키 재발급 시 세션 속성 저장 제거로 동시 요청 500 해결](https://github.com/woowacourse-teams/2025-bom-bom/pull/876) | 예 | 병합 | 0 | 0 | 1 |
| [#877 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/877) | 예 | 병합 | 0 | 0 | 1 |
| [#878 \[BOM-1314\] feat: 공휴일 외부 api 연동](https://github.com/woowacourse-teams/2025-bom-bom/pull/878) | 예 | 병합 | 0 | 0 | 1 |
| [#879 \[BOM-1319\] feat: 가입 경로 질문과 첫 구독 추천 API 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/879) | 예 | 병합 | 0 | 0 | 2 |
| [#880 \[BOM-1319\] feat: 분석 배치에 가입 경로 테이블과 분석 뷰 SQL 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/880) | 예 | 병합 | 0 | 0 | 1 |
| [#881 \[BOM-1319\] feat: 가입 경로 질문 기준 시각을 배포 시각으로 자동 설정](https://github.com/woowacourse-teams/2025-bom-bom/pull/881) | 예 | 병합 | 0 | 0 | 2 |
| [#882 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/882) | 예 | 병합 | 0 | 0 | 1 |
| [#883 \[BE\] feat: 뉴스레터 다국어 조회 지원](https://github.com/woowacourse-teams/2025-bom-bom/pull/883) | 예 | 병합 | 2 | 2 | 1 |
| [#884 \[BOM-1311\] feat: 문의 기능 2차 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/884) | 예 | 병합 | 11 | 11 | 1 |
| [#885 \[BE\] 공지 영어 번역 조회 지원](https://github.com/woowacourse-teams/2025-bom-bom/pull/885) | 예 | 병합 | 0 | 0 | 1 |
| [#886 \[BOM-1327\] feat: 순위 이력 값과 최근 연속 읽기 기록 API 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/886) | 예 | 병합 | 8 | 13 | 5 |
| [#887 \[BOM-1326\] feat: 알림 지표용 열림·기기별 발송 로그 테이블 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/887) | 예 | 병합 | 0 | 0 | 2 |
| [#888 \[BOM-1326\] feat: 알림 열림 기록과 어드민 알림 지표 집계 API 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/888) | 예 | 열림 | 8 | 14 | 2 |
| [#889 \[BOM-1329\] feat: 문해력 평가 이벤트 API 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/889) | 예 | 병합 | 0 | 0 | 1 |
| [#890 \[BOM-1329\] fix: 문해력 평가 도전장 기본 미리보기 이미지 경로 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/890) | 예 | 병합 | 0 | 0 | 1 |
| [#891 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/891) | 예 | 병합 | 0 | 0 | 1 |
| [#892 \[BOM-1329\] feat: 분석 배치에 문해력 평가 시도 테이블과 분석 뷰 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/892) | 예 | 미병합 종료 | 0 | 0 | 1 |
| [#893 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/893) | 예 | 병합 | 0 | 0 | 1 |
| [#894 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/894) | 예 | 병합 | 0 | 0 | 1 |
| [#895 \[BOM-1327\] fix: 리뷰 반영 (오늘 판정 기준, 기록 시작일 설정, 인덱스 제거)](https://github.com/woowacourse-teams/2025-bom-bom/pull/895) | 예 | 병합 | 0 | 0 | 1 |
| [#896 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/896) | 예 | 병합 | 0 | 0 | 1 |
| [#897 \[BOM-1329\] feat: 가입할 때 비회원 문해력 평가 기록을 새 회원에 연결](https://github.com/woowacourse-teams/2025-bom-bom/pull/897) | 예 | 병합 | 1 | 0 | 4 |
| [#898 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/898) | 예 | 병합 | 0 | 0 | 1 |
| [#899 \[BOM-1314\] fix: 공휴일 동기화를 날짜와 월 단위로 정리](https://github.com/woowacourse-teams/2025-bom-bom/pull/899) | 예 | 병합 | 0 | 0 | 1 |
| [#900 \[BOM-1334\] ci: 서버 무관 변경에는 dev 배포와 PR 빌드를 돌리지 않음](https://github.com/woowacourse-teams/2025-bom-bom/pull/900) | — | 병합 | 0 | 0 | 1 |
| [#901 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/901) | — | 병합 | 0 | 0 | 1 |
| [#902 \[BOM-1336\] fix: 챌린지 스트릭 응답의 OpenAPI 스키마 이름 충돌 수정](https://github.com/woowacourse-teams/2025-bom-bom/pull/902) | 예 | 병합 | 1 | 0 | 1 |
| [#903 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/903) | 예 | 병합 | 0 | 0 | 1 |
| [#904 \[BOM-1329\] feat: 문해력 평가 시작 화면에 시작한 사람 수 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/904) | 예 | 병합 | 0 | 0 | 1 |
| [#905 \[BOM-1337\] feat: 공개 공지 단건 조회 API 추가](https://github.com/woowacourse-teams/2025-bom-bom/pull/905) | 예 | 병합 | 1 | 0 | 1 |
| [#906 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/906) | 예 | 병합 | 0 | 0 | 1 |
| [#907 \[BOM-1345\] feat: 회원가입 시 사용자 언어 저장 및 회원 조회 응답에 포함](https://github.com/woowacourse-teams/2025-bom-bom/pull/907) | 예 | 병합 | 0 | 0 | 1 |
| [#908 \[BOM-1335\] 메일 서버 구독 해지 패턴을 DB에서 매시 갱신](https://github.com/woowacourse-teams/2025-bom-bom/pull/908) | 예 | 병합 | 0 | 0 | 1 |
| [#909 fix: FCM 서버 로그 레벨을 INFO로 낮춤](https://github.com/woowacourse-teams/2025-bom-bom/pull/909) | 예 | 열림 | 0 | 0 | 1 |
| [#910 DEV -> PROD](https://github.com/woowacourse-teams/2025-bom-bom/pull/910) | 예 | 병합 | 0 | 0 | 1 |
| [#911 \[BOM-1340\] 문의 3차 개선](https://github.com/woowacourse-teams/2025-bom-bom/pull/911) | 예 | 열림 | 0 | 0 | 1 |
