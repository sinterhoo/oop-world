# Master 브랜치 클래스 다이어그램

## 구조도

```
┌─────────────────────────┐
│       Theater           │
├─────────────────────────┤
│ - ticketSeller          │
├─────────────────────────┤
│ + enter(audience)       │
│   [모든 로직 처리]       │
│   - audience.getBag()   │
│   - bag.hasInvitation() │
│   - bag.setTicket()     │
│   - bag.minusAmount()   │
│   - ticketSeller.get... │
│   - ticketOffice.get... │
│   - ticketOffice.plus...│
└───────────┬─────────────┘
            │ has
            ▼
┌─────────────────────────┐
│    TicketSeller         │
├─────────────────────────┤
│ - ticketOffice          │
├─────────────────────────┤
│ [메서드 없음]            │
│ (단순 데이터 홀더)       │
└───────────┬─────────────┘
            │ has
            ▼
┌─────────────────────────┐
│    TicketOffice         │
├─────────────────────────┤
│ - tickets: List         │
│ - amount: BigDecimal    │
├─────────────────────────┤
│ + getTicket()           │
│ + plusAmount(fee)       │
└─────────────────────────┘


┌─────────────────────────┐
│       Audience          │
├─────────────────────────┤
│ - bag                   │
├─────────────────────────┤
│ [메서드 없음]            │
│ (단순 데이터 홀더)       │
└───────────┬─────────────┘
            │ has
            ▼
┌─────────────────────────┐
│         Bag             │
├─────────────────────────┤
│ - amount: BigDecimal    │
│ - ticket: Ticket        │
│ - invitation: Invitation│
├─────────────────────────┤
│ + hasInvitation()       │
│ + setTicket(ticket)     │
│ + minusAmount(fee)      │
└─────────────────────────┘


┌─────────────────────────┐
│        Ticket           │
├─────────────────────────┤
│ - fee: BigDecimal       │
└─────────────────────────┘

┌─────────────────────────┐
│      Invitation         │
├─────────────────────────┤
│ - when: OffsetDateTime  │
└─────────────────────────┘
```

## 주요 특징

### 🔴 문제점
1. **Theater가 모든 것을 제어** - God Object 패턴
   - Audience의 내부(Bag) 직접 접근
   - TicketSeller의 내부(TicketOffice) 직접 접근
   - 티켓 판매의 모든 로직을 Theater가 처리

2. **캡슐화 위반**
   - `audience.getBag().hasInvitation()` - Audience의 내부 노출
   - `ticketSeller.getTicketOffice().getTicket()` - TicketSeller의 내부 노출

3. **높은 결합도**
   - Theater가 Bag, TicketOffice의 구현 세부사항에 의존
   - Audience와 TicketSeller는 단순 데이터 홀더 역할만

4. **책임 분산 실패**
   - TicketSeller가 티켓 판매를 하지 않음
   - Audience가 티켓 구매를 하지 않음
   - Theater가 모든 비즈니스 로직 처리
