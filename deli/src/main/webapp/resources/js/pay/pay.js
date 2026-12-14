$(document).ready(function(){
//	버튼 클릭하면 실행

    $("#pbtn").click(function(){
        var minPrice = Number($('#minPrice').val());
        var groupPrice = Number($('#Aprice').val());
        if (minPrice > groupPrice) {
            $('#id02').text('최소주문 금액에 도달하지 못했습니다');
            $('#id01').slideDown(500);
            return;
        }
        var merchantUid = $('#merchant_uid').val();
        var csrf = $('#paymentCsrf').val();
        var storeId = $('#iamportStoreId').val();
        if (!merchantUid || !csrf || !storeId || !window.IMP) {
            alert('결제 설정을 확인해 주세요.');
            return;
        }
        var button = $(this);
        if (button.data('paymentBusy')) return;
        button.data('paymentBusy', true);
        $.ajax({
            type: 'POST', url: '/deli/payment/prepare.dlv', dataType: 'json',
            data: {merchant_uid: merchantUid, csrf: csrf}
        }).done(function(prepared) {
            if (prepared.result !== 'y') {
                button.data('paymentBusy', false);
                alert('결제를 준비하지 못했습니다.');
                return;
            }
            try {
                window.IMP.init(storeId);
                window.IMP.request_pay({
                    pg: 'kakaopay', popup: true, pay_method: 'card',
                    merchant_uid: merchantUid,
                    name: $('#mymenu').val(), amount: Number($('#amount').val()),
                    buyer_email: $('#mail').val(), buyer_name: $('#name').val(),
                    buyer_tel: $('#tel').val(), buyer_addr: $('#addr').val()
                }, function(rsp) {
                    if (!rsp.success || rsp.merchant_uid !== merchantUid || !rsp.imp_uid) {
                        button.data('paymentBusy', false);
                        alert('결제가 완료되지 않았습니다. 결제 내역을 확인해 주세요.');
                        return;
                    }
                    $.ajax({
                        type: 'POST', url: '/deli/payment/complete.dlv', dataType: 'json',
                        data: {merchant_uid: merchantUid, imp_uid: rsp.imp_uid, csrf: csrf}
                    }).done(function(result) {
                        if (result.result === 'y') {
                            $('#imp_uid').val(rsp.imp_uid);
                            $('#pageFrm').submit();
                        } else {
                            alert('결제 검증에 실패했습니다. 다시 결제하지 말고 결제 내역을 확인해 주세요.');
                        }
                    }).fail(function() {
                        alert('결제 검증 통신에 실패했습니다. 다시 결제하지 말고 결제 내역을 확인해 주세요.');
                    });
                });
            } catch (e) {
                button.data('paymentBusy', false);
                alert('결제 화면을 열지 못했습니다.');
            }
        }).fail(function() {
            button.data('paymentBusy', false);
            alert('결제 준비에 실패했습니다.');
        });
    });

	$('#cbtn').click(function(){
		$(location).attr('href','/deli/');
	});
	
    function refundOrder(merchantUid) {
        if (!merchantUid || !confirm('해당 주문을 환불하시겠습니까?')) return;
        $.ajax({
            url: '/deli/payment/canCelPay.dlv', type: 'POST', dataType: 'json',
            data: {merchant_uid: merchantUid, csrf: $('#paymentCsrf').val()}
        }).done(function(count) {
            if (count === 1) {
                alert('환불 처리가 완료되었습니다.');
                $(location).attr('href', '/deli/main.dlv');
            } else {
                alert('환불을 확인하지 못했습니다. 결제 내역을 확인해 주세요.');
            }
        }).fail(function() {
            alert('환불 통신에 실패했습니다. 결제 내역을 확인해 주세요.');
        });
    }

    $('#rfbtn').click(function() { refundOrder($('#merchant_uid').val()); });

	$('.citytitle').click(function(){
		$('#search').val('');
		var city = $(this).val();
		$('#maincity').val(city);
		$('#frm').submit();
	});
	
	$('#obtn').click(function(){
		$(location).attr('href', '/deli/member/logout.dlv');
	});
	
    $('.refund-order').click(function() {
        refundOrder($(this).attr('data-merchant-uid'));
    });

	$('#total').click(function(){
		if(confirm("지금 돌아가시면 메뉴가 초기화 됩니다. 들어가시겠습니까?")) {
			$('#frm1').submit();
		} else {
			return;
		} 
	});
	
	$('#faq').click(function(){
		if(confirm("지금 돌아가시면 메뉴가 초기화 됩니다. 들어가시겠습니까?")) {	
			$(location).attr('href', '/deli/faq/board.dlv');
		} else {
			return;
		}
	});
	
});