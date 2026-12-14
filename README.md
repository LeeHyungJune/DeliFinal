# DeliFinal

공동 배달 주문을 위한 웹 애플리케이션 팀 프로젝트입니다. [원본 프로젝트](https://github.com/laoioal/DeliFinal)를 Fork하여 개인 개발 기여 이력을 정리한 저장소입니다.

## 프로젝트 정보

- 개발 시기: 2022년 7월 (커밋 기록 기준)
- 개발 형태: 팀 프로젝트
- 담당 영역: 결제 연동 및 주문정보 처리

## 기술 스택

| 구분 | 기술 |
| --- | --- |
| Language | Java 8 |
| Framework | Spring MVC 4.3 |
| Database | Oracle |
| SQL Mapper | MyBatis |
| Frontend | JSP, JavaScript, jQuery, AJAX |
| Payment | Iamport(현 포트원), KakaoPay |
| Build Tool | Maven |

## 담당 업무

### 외부 결제 서비스 연동

- 아임포트를 활용한 카카오페이 결제 연동 기능 개발 참여
- 결제 요청 및 응답 관련 코드 수정
- 결제 전후 주문정보 전달 처리
- 최소 주문금액 확인 관련 JavaScript 코드 수정

### 공동 주문 처리

- 공동 주문 참여 인원에 따른 주문금액 산정 로직 수정
- 메뉴명 및 주문금액 요청 파라미터 연계
- 픽업 장소 정보의 결제 전후 화면 연계 및 주문 내역 저장
- Controller, VO, MyBatis SQL, JSP를 통한 주문정보 처리 개선

## 결제 모듈 처리 흐름

아래는 팀 프로젝트의 결제 모듈 전체 흐름이며, 모든 기능을 개인이 단독 구현했다는 의미는 아닙니다.

1. 사용자 주문 메뉴 선택
2. 주문금액 및 배달비 산정
3. 최소 주문금액 확인
4. 아임포트를 통한 카카오페이 결제 요청
5. 결제 결과 및 식별자 수신
6. REST API를 통한 결제정보 조회
7. 주문정보 저장 및 결제 완료 화면 표시

결제 실패 또는 취소 시 결제 취소 API를 호출하는 기능도 팀 프로젝트에 포함되어 있습니다.

## 주요 소스코드

| 파일 | 역할 |
| --- | --- |
| [PayController.java](deli/src/main/java/com/githrd/deli/controller/PayController.java) | 결제 요청 및 결과 처리 |
| [PayService.java](deli/src/main/java/com/githrd/deli/service/PayService.java) | 외부 결제 REST API 통신 |
| [PayDao.java](deli/src/main/java/com/githrd/deli/dao/PayDao.java) | 주문 및 결제 데이터 접근 |
| [PayVO.java](deli/src/main/java/com/githrd/deli/vo/PayVO.java) | 결제 데이터 전달 |
| [PaySQL.xml](deli/src/main/java/com/githrd/deli/sql/PaySQL.xml) | 주문정보 DB 연동 |
| [pay.js](deli/src/main/webapp/resources/js/pay/pay.js) | 카카오페이 결제 요청 및 응답 처리 |
| [beforePay.jsp](deli/src/main/webapp/WEB-INF/views/payment/beforePay.jsp) | 결제 요청 화면 |
| [afterPay.jsp](deli/src/main/webapp/WEB-INF/views/payment/afterPay.jsp) | 결제 완료 화면 |

## 주요 개인 기여 이력

| 날짜 | 작업 내용 | 커밋 |
| --- | --- | --- |
| 2022.07.25 | 메뉴명 및 주문금액 요청 파라미터 수정 | [0bb6b5b](https://github.com/laoioal/DeliFinal/commit/0bb6b5b62bd74147c425070280519c5630939a47) |
| 2022.07.26 | 픽업 장소 연계 및 DB 저장 | [647cba5](https://github.com/laoioal/DeliFinal/commit/647cba5609059567a1299ea6c052ecefbc861fea) |
| 2022.07.26 | 공동 주문금액 산정 로직 수정 | [a45a408](https://github.com/laoioal/DeliFinal/commit/a45a4081a21fb5177092e8b6497dda596219d14a) |
| 2022.07.26 | 결제 JavaScript 수정 | [16485ac](https://github.com/laoioal/DeliFinal/commit/16485ac927f7ec19b7e5771a570f54efa373aaa0) |

## 개발 경험

- 외부 결제 API와 웹 애플리케이션 간 연동
- Spring MVC 기반 Controller, Service, DAO 구조 활용
- Oracle 및 MyBatis를 이용한 데이터 처리
- 팀 프로젝트 환경에서 Git을 활용한 협업 및 형상관리

## 결제 보안 개선 (security-refactoring)

2022년 프로젝트의 결제 처리 구조를 재검토하고, 기존 Java 8 / Spring MVC 환경에서 보안 개선을 진행했습니다. 이 브랜치는 검토용이며 운영 배포를 전제로 하지 않습니다.

- 서버 REST API 인증정보를 `IAMPORT_API_KEY`, `IAMPORT_API_SECRET` 환경변수로 분리하고, 브라우저 SDK의 공개 가맹점 식별자는 `IAMPORT_STORE_ID` 환경변수로 설정합니다. 실제 값을 Git에 커밋하지 않습니다.
- 서버에서 생성한 주문번호와 DB 메뉴 가격·배달비를 세션에 저장하고 결제 전 사전등록 및 결제 후 결제번호·상태·금액·통화를 검증합니다. 주문 저장은 검증된 세션 데이터만 사용합니다.
- Access Token은 서버 내부에서만 사용하고 응답, JSP, JavaScript에서 제거했습니다.
- 결제 완료 및 취소는 POST와 세션 CSRF 검증을 요구합니다. 취소는 로그인한 주문 소유자의 활성 주문을 DB에서 잠근 후 요청하며, 결제 API 성공이 확인된 경우에만 주문 상태를 변경합니다.
- 외부 통신 타임아웃, HTTP 및 API 응답 검증, 트랜잭션 실패 시 예외 전파를 추가했습니다.

### 검증 및 제한 사항

- 실결제, 테스트 결제, Oracle 연동 및 전체 Maven 빌드는 아직 검증하지 않았습니다. 기존 가맹점 인증정보가 과거 커밋과 원본 저장소에 남아 있으므로 소유자가 폐기/재발급해야 합니다.
- 현재 구조는 단일 메뉴·단일 세션 결제 흐름을 기준으로 합니다. 공동 주문 최소금액의 정확한 서버 검증은 기존 메뉴 조회가 식당 전체 메뉴를 반환하는 구조를 개선한 후 적용해야 합니다.
- 세션 유실·여러 탭·서버 재시작·결제 성공 후 DB 저장 실패 시의 복구, DB 유니크 제약/영속 결제 상태 및 웹훅 기반 멱등성은 후속 과제입니다. 취소 API 성공 후 DB 오류가 발생하면 별도 대사가 필요합니다.
- 모바일 리다이렉트 결제 흐름은 이 브랜치에서 지원/검증하지 않았습니다. 전체 저장소의 추가 인증정보와 라이브러리 취약점도 별도 점검해야 합니다.

### 수동 검증 계획

1. 환경변수 누락 시 결제 준비 요청이 실패하고 비밀값이 응답에 포함되지 않는지 확인
2. 정상적인 단일 메뉴 테스트 결제 및 주문 저장 확인
3. 브라우저 금액·주문번호·결제 식별자 변경 및 CSRF 누락 요청이 거부되는지 확인
4. 다른 회원의 주문 취소 및 중복 주문 저장 요청이 거부되는지 확인
5. 결제 API 타임아웃·실패 응답에서 주문 상태가 변경되지 않는지 확인
6. 주문 저장 실패 시 DB 트랜잭션 롤백 및 결제 대사 필요 여부 확인
