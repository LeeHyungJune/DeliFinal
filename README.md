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
