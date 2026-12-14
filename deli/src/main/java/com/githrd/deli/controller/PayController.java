package com.githrd.deli.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.math.BigDecimal;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.RequestMethod;
import org.slf4j.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import com.githrd.deli.dao.PayDao;
import com.githrd.deli.dao.YonghyunDao;
import com.githrd.deli.service.PayService;
import com.githrd.deli.service.PaymentCheck;
import com.githrd.deli.util.PageUtil;
import com.githrd.deli.vo.MembVO;
import com.githrd.deli.vo.PayVO;
import com.githrd.deli.vo.YonghyunVO;
import com.siot.IamportRestClient.IamportClient;
import com.siot.IamportRestClient.exception.IamportResponseException;
import com.siot.IamportRestClient.response.IamportResponse;
import com.siot.IamportRestClient.response.Payment;



@Controller
@RequestMapping("/payment")
public class PayController {
	@Autowired
	PayDao paDao;
	@Autowired
	YonghyunDao yDao;
	@Autowired
	PayService paSrvc;
	private static final Logger payLog = LoggerFactory.getLogger(PayController.class);
	private static final Logger PayLog = LoggerFactory.getLogger("payLog");
	
	public IamportClient api;

    private static final String PENDING = "DELI_PENDING_PAYMENT";
    private static final String CSRF = "DELI_PAYMENT_CSRF";

    private static final class PendingPayment {
        final String sid;
        final String merchantUid = "merchant_" + UUID.randomUUID().toString();
        final PayVO order;
        final int deliveryFee;
        String impUid;
        String payMethod;

        PendingPayment(String sid, PayVO order, int deliveryFee) {
            this.sid = sid;
            this.order = order;
            this.deliveryFee = deliveryFee;
        }
    }

    private String csrfToken(HttpSession session) {
        synchronized (session) {
            String token = (String) session.getAttribute(CSRF);
            if (token == null) {
                token = UUID.randomUUID().toString();
                session.setAttribute(CSRF, token);
            }
            return token;
        }
    }

    private boolean validCsrf(HttpSession session, String token) {
        Object expected = session.getAttribute(CSRF);
        return expected != null && expected.equals(token);
    }

    private PendingPayment pending(HttpSession session, String merchantUid) {
        PendingPayment attempt = (PendingPayment) session.getAttribute(PENDING);
        Object sid = session.getAttribute("SID");
        return attempt != null && attempt.sid.equals(sid)
            && attempt.merchantUid.equals(merchantUid) ? attempt : null;
    }

    private ModelAndView reject(ModelAndView mv) {
        mv.setViewName("redirect:/");
        return mv;
    }
	//	실험 페이지
	/*
	@RequestMapping("payPay.dlv")
	public ModelAndView payPay(ModelAndView mv, HttpServletRequest req, PayVO paVO, YonghyunVO yVO, HttpSession session) {
		
		String sid = (String) session.getAttribute("SID");
		paVO = paDao.selPays(paVO);
		
		String pay = req.getParameter("짜장면");
		int opay = Integer.parseInt(pay);
		
		String pay2 = req.getParameter("짬뽕");
		int opay2 = Integer.parseInt(pay2);
		
		String[] menuArr = new String[2];
		menuArr[0] = "짜장면";
		menuArr[1] = "짬뽕";
		
		int[] payArr = new int[2];	
		payArr[0] = opay;	
		payArr[1] = opay2;
		
		
		int[] menuPrice = new int[2];
		for(int i =0 ; i< payArr.length; i++) {
			Map<String, String> map = new HashMap<String, String>();
			map.put(menuArr[i], paVO.getRname());
			menuPrice[i] = paDao.selMenuPrice(map);
		}
		
		System.out.println(menuPrice);

		int[] cntArr = new int[2];
		int countCnt = 0;
		for(int i = 0; i < cntArr.length ; i++) {
			cntArr[i] = ((payArr[i] !=0) ? payArr[i] / 6000 : 0);
			countCnt = cntArr[i];
		}
		
		int[] priceArr = new int[2];
		for(int i =0 ;i< priceArr.length; i++) {
			priceArr[i] = payArr[i] / cntArr[i];
		}
		
		List<PayVO> mlist = new ArrayList<PayVO>();
		
		for(int i =0 ; i< 2; i++) {
			if(cntArr[i] == 0) {
				break;
			} else {
				PayVO pVO = new PayVO();
				pVO.setMname(menuArr[i]);
				pVO.setMprice(priceArr[i]);
				pVO.setQuantity(cntArr[i]);
				mlist.add(pVO);
			}
		}

		System.out.println(paVO);
		
		String mname = "짜장면";
		
		int mtprice = opay + opay2;
		
		paVO.setAmname(mname);
		paVO.setMyprice(mtprice);		
		
		int cnt = paDao.abnoCnt(paVO.getBno());
			
		int delpay = (paVO.getDelpay() != 0) ? paVO.getDelpay() / cnt : 0;
		paVO.setMtprice(mtprice + delpay);
		
		
		List<YonghyunVO> mVO = yDao.getMenu(yVO);
		int aprice = 0;
		for(int i = 0 ; i < mVO.size() ; i ++) {
			aprice = aprice + mVO.get(i).getMprice();
		}
		
		aprice = aprice + paVO.getMyprice();
		
		List<YonghyunVO> kVO = yDao.selRegimem(yVO);
		
		MembVO membVO = paDao.selMinfo(sid);
		mv.addObject("DLP", delpay);
		mv.addObject("PO", paVO);
		mv.addObject("MPO", membVO);
		mv.addObject("MENU", mVO);
		mv.addObject("MEMBER", kVO);		
		mv.addObject("APRICE", aprice);
		mv.addObject("COUNCNT", countCnt);
		mv.addObject("MLIST", mlist);
		
		
		mv.setViewName("payment/beforePay");
		
		
		return mv;
	}
	*/
	
    // Create a quote on the server for the existing single-menu payment flow.
    @RequestMapping("beforePay.dlv")
    public ModelAndView beforePay(ModelAndView mv, HttpSession session, PayVO paVO, YonghyunVO yVO, HttpServletRequest req) {
        String sid = (String) session.getAttribute("SID");
        if (sid == null) return reject(mv);
        MembVO member = paDao.selMinfo(sid);
        PayVO board = new PayVO();
        board.setBno(paVO.getBno());
        paVO = paDao.selPays(board);
        String menu = req.getParameter("1mname");
        if (member == null || paVO == null || menu == null || menu.trim().isEmpty()) return reject(mv);
        Integer price = paDao.findMenuPrice(paVO.getRestno(), menu);
        int count = paDao.abnoCnt(paVO.getBno());
        if (price == null || price <= 0 || count <= 0 || paVO.getDelpay() < 0) return reject(mv);

        yVO = new YonghyunVO();
        yVO.setBno(paVO.getBno());
        List<YonghyunVO> menuList = yDao.getMenu(yVO);
        List<YonghyunVO> members = yDao.selRegimem(yVO);
        // The legacy group-menu query lists restaurant menus, not committed selections.
        // Preserve the existing group display; do not treat it as an authoritative group total.
        int groupDisplay = price;
        for (int i = 0; i < menuList.size() && i < count - 1; i++) {
            groupDisplay = Math.addExact(groupDisplay, menuList.get(i).getMprice());
        }

        int deliveryFee = paVO.getDelpay() / count;
        paVO.setAmname(menu);
        paVO.setMyprice(price);
        paVO.setPickup(req.getParameter("pickup"));
        paVO.setMtprice(Math.addExact(price, deliveryFee));
        paVO.setMno(member.getMno());
        PendingPayment attempt = new PendingPayment(sid, paVO, deliveryFee);

        synchronized (session) {
            PendingPayment previous = (PendingPayment) session.getAttribute(PENDING);
            // Do not replace a verified but not yet persisted payment.
            if (previous != null && previous.sid.equals(sid) && previous.impUid != null) return reject(mv);
            session.setAttribute(PENDING, attempt);
        }
        mv.addObject("DLP", deliveryFee);
        mv.addObject("PO", paVO);
        mv.addObject("MPO", member);
        mv.addObject("MENU", menuList);
        mv.addObject("MEMBER", members);
        mv.addObject("APRICE", groupDisplay);
        mv.addObject("PAYMENT_MERCHANT_UID", attempt.merchantUid);
        mv.addObject("PAYMENT_CSRF", csrfToken(session));
        mv.addObject("IAMPORT_STORE_ID", System.getenv("IAMPORT_STORE_ID"));
        mv.setViewName("payment/beforePay");
        return mv;
    }

    @RequestMapping(value = "prepare.dlv", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, String> preparePayment(HttpSession session, String merchant_uid, String csrf) {
        Map<String, String> result = new HashMap<String, String>();
        result.put("result", "n");
        synchronized (session) {
            PendingPayment attempt = pending(session, merchant_uid);
            if (!validCsrf(session, csrf) || attempt == null || attempt.impUid != null) return result;
            try {
                String token = paSrvc.getImportToken();
                paSrvc.setHackCheck(Integer.toString(attempt.order.getMtprice()), merchant_uid, token);
                result.put("result", "y");
            } catch (RuntimeException e) {
                payLog.warn("Payment preparation failed");
            }
        }
        return result;
    }

    @RequestMapping(value = "complete.dlv", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, String> paymentComplete(HttpSession session, String imp_uid, String merchant_uid, String csrf) {
        Map<String, String> result = new HashMap<String, String>();
        result.put("result", "n");
        synchronized (session) {
            PendingPayment attempt = pending(session, merchant_uid);
            if (!validCsrf(session, csrf) || attempt == null || imp_uid == null || imp_uid.isEmpty()) return result;
            if (attempt.impUid != null) {
                if (attempt.impUid.equals(imp_uid)) result.put("result", "y");
                return result;
            }
            try {
                JsonNode payment = paSrvc.getPaidPayment(paSrvc.getImportToken(), merchant_uid);
                JsonNode amount = payment.path("amount");
                if (!imp_uid.equals(payment.path("imp_uid").asText()) || !amount.isNumber()
                    || amount.decimalValue().compareTo(BigDecimal.valueOf(attempt.order.getMtprice())) != 0
                    || !"KRW".equalsIgnoreCase(payment.path("currency").asText())
                    || payment.path("pay_method").asText().isEmpty()) {
                    return result;
                }
                attempt.impUid = imp_uid;
                attempt.payMethod = payment.path("pay_method").asText();
                result.put("result", "y");
            } catch (RuntimeException e) {
                payLog.warn("Payment verification failed");
            }
        }
        return result;
    }

    @RequestMapping(value = {"cancelPay.dlv", "canCelPay.dlv"}, method = RequestMethod.POST)
    @ResponseBody
    public int cancelPay(HttpSession session, String merchant_uid, String csrf) {
        String sid = (String) session.getAttribute("SID");
        if (sid == null || !validCsrf(session, csrf)) return -1;
        MembVO member = paDao.selMinfo(sid);
        if (member == null) return -1;
        try {
            return paSrvc.cancelOwnedOrder(merchant_uid, member.getMno());
        } catch (RuntimeException e) {
            payLog.warn("Cancellation failed or requires reconciliation");
            return -1;
        }
    }

    @RequestMapping(value = "afterPay.dlv", method = RequestMethod.POST)
    public ModelAndView afterPay(ModelAndView mv, HttpSession session, HttpServletRequest req) {
        synchronized (session) {
            PendingPayment attempt = pending(session, req.getParameter("merchant_uid"));
            if (!validCsrf(session, req.getParameter("csrf")) || attempt == null || attempt.impUid == null
                    || !attempt.impUid.equals(req.getParameter("imp_uid"))) return reject(mv);

            PayVO order = attempt.order;
            MembVO member = paDao.selMinfo(attempt.sid);
            if (member == null || member.getMno() != order.getMno()) return reject(mv);
            order.setOno(attempt.merchantUid);
            order.setRno(order.getRestno());
            order.setOprice(order.getMtprice());
            order.setOlmenu(order.getAmname());
            order.setPaym(attempt.payMethod);
            order.setRequest(req.getParameter("rq"));
            order.setOmenu(order.getAmname());
            order.setOmprice(order.getMyprice());
            order.setQuantity(1);

            YonghyunVO yVO = new YonghyunVO();
            yVO.setBno(order.getBno());
            List<YonghyunVO> menuList = yDao.getMenu(yVO);
            List<YonghyunVO> members = yDao.selRegimem(yVO);
            try {
                // Recheck provider state before persisting a verified payment.
                JsonNode payment = paSrvc.getPaidPayment(paSrvc.getImportToken(), attempt.merchantUid);
                JsonNode amount = payment.path("amount");
                if (!attempt.impUid.equals(payment.path("imp_uid").asText()) || !amount.isNumber()
                    || amount.decimalValue().compareTo(BigDecimal.valueOf(order.getMtprice())) != 0
                    || !"KRW".equalsIgnoreCase(payment.path("currency").asText())) return reject(mv);
                paSrvc.insertAllM(order);
            } catch (RuntimeException e) {
                payLog.warn("Order persistence failed; payment requires reconciliation");
                return reject(mv);
            }

            // One successful persistence per pending session payment.
            session.removeAttribute(PENDING);
            member.setResult("OK");
            mv.addObject("RQ", order.getRequest());
            mv.addObject("PO", order);
            mv.addObject("MPO", member);
            mv.addObject("MENU", menuList);
            mv.addObject("MEMBER", members);
            mv.addObject("DLP", attempt.deliveryFee);
            mv.addObject("UID", attempt.impUid);
            mv.addObject("MUID", attempt.merchantUid);
            mv.addObject("PAYMENT_CSRF", csrfToken(session));
            mv.setViewName("payment/afterPay");
            return mv;
        }
    }

	//	주문 내역 조회 폼보기 함수
	@RequestMapping("orderHistory.dlv")
	public ModelAndView orderHistory(ModelAndView mv, HttpSession session, RedirectView rv, PayVO paVO, PageUtil page) {
		String sid = (String) session.getAttribute("SID");

		
		if(sid == null) {
			rv.setUrl("/deli/member/login.dlv");
			mv.setView(rv);
			return mv;
		}
		
		MembVO membVO = paDao.selMinfo(sid);
		
		paVO.setMno(membVO.getMno());
		
		List<PayVO> list = paDao.selOdH(paVO);

		mv.addObject("LIST", list);
        mv.addObject("PAYMENT_CSRF", csrfToken(session));
		
		mv.setViewName("payment/orderHistory");
		
		return mv;
	}
	
}
