/*
 * trade → payment 호출 흐름 설계
 * 
 * [PassTradeService] → [PaymentService]
 * 
 * 1. 거래 요청 시:
 *    PassTradeService.requestTrade()
 *    └─ PaymentService.prepare(PaymentRequest)
 *       └─ return PaymentResponse (paymentId, status="PREPARED")
 * 
 * 2. 거래 완료 시:
 *    PassTradeService.completeTrade()
 *    └─ PaymentService.complete(paymentId)
 *       └─ return PaymentResponse (status="COMPLETED")
 * 
 * 호출 방식:
 * - PaymentService를 @Autowired로 주입
 * - DTO 기반 통신 (PaymentRequest/PaymentResponse)
 * - payment 패키지 내부 구현은 trade에서 알 수 없음
 * 
 * 예시 코드:
 * 
 * @Service
 * public class PassTradeService {
 *     private final PaymentService paymentService;
 *     
 *     public void requestTrade() {
 *         PaymentRequest request = new PaymentRequest();
 *         request.setUserId(buyerId);
 *         request.setAmount(totalAmount);
 *         
 *         PaymentResponse response = paymentService.prepare(request);
 *         // response.getPaymentId() 사용
 *     }
 *     
 *     public void completeTrade() {
 *         PaymentResponse response = paymentService.complete(paymentId);
 *         // response.getPaymentStatus() 확인
 *     }
 * }
 */