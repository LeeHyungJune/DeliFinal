 <%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
 <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
 * 
 * @author 이형준
 * @since  2022.05.24
 * @version  v.1.0
 * 		
 * 					작업이력 )
 * 						2022.05.24	-	담당자 : 이형준
 * 										내용   : view 제작
 *
 --%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8"> 
<title>AfterPay</title>
<link rel="stylesheet" type="text/css" href="/deli/resources/css/user.css">
<link rel="stylesheet" type="text/css" href="/deli/resources/css/w3.css">
<script type="text/javascript" src="/deli/resources/js/jquery-3.6.0.min.js"></script>
<script type="text/javascript" src="/deli/resources/js/pay/pay.js"></script>
<!-- jQuery -->
	<script type="text/javascript" src="https://code.jquery.com/jquery-1.12.4.min.js" ></script>
<!-- iamport.payment.js -->
	<script type="text/javascript" src="https://cdn.iamport.kr/js/iamport.payment-1.2.0.js"></script>
	
<script type="text/javascript">

</script>
<style type="text/css">
body {
		background-image: url("/deli/img/main/test.png");
		background-size: 640px auto;
		background-repeat: repeat;
	}
</style>
</head>
<body>
		<div class="w3-top">
			<div class="w3-row w3-padding w3-black">
				<div class="w3-col s1">
					<form method="POST" action="/deli/board/boardList.dlv" id="frm1" name="frm1">
				    	<div class="w3-button w3-block w3-black" id="total">전체</div>
				    </form>
			    </div>
			    <div class="w3-col s1">
			    	<div class="w3-button w3-block w3-black" id="faq">FAQ</div>
			    </div>
			    <div class="w3-col s8">
			      	<div class="w3-block w3-black w3-center ft22">Delivery Project</div>
			    </div>
	<c:if test="${empty SID}">
				<div class="w3-col s1">
			    	<div class="w3-button w3-block w3-black" id="jbtn">JOIN</div>
			    </div>
			    <div class="w3-col s1">
			      	<div class="w3-button w3-block w3-black" id="lbtn">LOGIN</div>
		    	</div>
	</c:if>
	<c:if test="${not empty SID}">
			    <div class="w3-col s2">
			      	<div class="w3-button w3-block w3-black" id="obtn">LOGOUT</div>
		    	</div>
	</c:if>
		  	</div> 
		</div>
	<div class="mxw700 w3-content w3-center">
		<form method="POST" action="/deli/payment/InsertInfo.dlv" id="frm" name="frm">
			<input type="hidden" id="ono" name="ono" value="${MUID}">
			<input type="hidden" id="tel" name="tel" value="${MPO.tel}">
			<input type="hidden" id="paymentCsrf" name="csrf" value="<c:out value='${PAYMENT_CSRF}'/>">
			<input type="hidden" id="imp_uid" name="imp_uid" value="${UID}">
			<input type="hidden" id="merchant_uid" name="merchant_uid" value="${MUID}">
		<div style="margin-top: 60px;">
			<h1 class="mgb10 w3-border w3-white pdAll10" style="margin-bottom: 5px;"><strong>After Payment</strong></h1>
		</div>
		<div class="w3-col w3-light-grey">
			<div class="w3-col w3-border-bottom mgl10" align="left">
				<h3 class="w3-center w3-col">결제가 완료되었습니다.</h3>
			</div>
			<div class="w3-col w3-border-bottom mgl10" align="left">
				<h4 class="w3-center w3-col">식당 이름 : <span id="rsname">${PO.rname}</span></h4><br><br>
			</div>
			<div class="w3-col w3-border-bottom mgl10" align="left">
				<h4 class="w3-left w3-col">배달 장소 : <span id="addr"><c:out value='${PO.pickup}'/></span></h4>
			</div>
			<div class="w3-col w3-border-bottom" align="left" >
				<h4 class="mgl10">${SID} 님이 선택하신 메뉴</h4>
				<h4 class="mgl10">${PO.amname} : ${PO.myprice}</h4>
				<h4 class="mgl10">요청 사항 : <c:out value='${RQ}'/></h4>
				<h4 class="mgl10">가격 : <span >${PO.myprice}</span></h4>
			</div>
<c:forEach var="data" items="${MENU}" varStatus="status"  >
<c:set var="memb" value="${MEMBER[status.index]}" />
<c:if test="${SID ne memb.aid && memb.aid != null}">
			<div class="w3-col w3-border-bottom" align="left" >
				<h4 class="mgl10">${memb.aid} 님이 선택하신 메뉴</h4>
				<h4 id="abcdef" class="mgl10">${data.mname} : ${data.mprice}</h4>
				<h4 class="mgl10">가격 : ${data.mprice}</h4>
			</div>
</c:if> 
</c:forEach>
			<div class="w3-col w3-border-bottom" align="left" >
				<h4 class="mgl10">${SID} 님 금 액 : ${PO.myprice}</h4>
<c:forEach var="data" items="${MENU}" varStatus="status"  >
<c:set var="memb" value="${MEMBER[status.index]}" />
<c:if test="${SID ne memb.aid && memb.aid != null}">		
				<h4 class="mgl10">${memb.aid} 님 금 액 : ${data.mprice}</h4>
</c:if>
</c:forEach>
				<h4 class="mgl10">배달비  : ${PO.delpay}</h4>
			</div>
			<div class="w3-col w3-border-bottom" align="left" >	
				<h4 class="mgl10">${SID}님이 지불하신 배달비  : <span>${DLP}</span></h4>
				<h4 class="mgl10">${SID}님이 지불하신 금액  : <span>${PO.mtprice}</span></h4>
<c:forEach var="data" items="${MENU}" varStatus="status" >
<c:set var="memb" value="${MEMBER[status.index]}" />				
</c:forEach>
			</div>
		</div>
		</form>
		<div class="w3-col w3-margin-top w3-card-4 w3-center" >
			<div class="w3-half w3-button w3-deep-orange" id="rfbtn">환불하기</div>
			<div class="w3-half w3-button w3-green" id="cbtn">돌아가기</div>
		</div>
		</div>
	
</body>
</html>