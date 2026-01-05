# Feature/Theater-oop-v2 브랜치 클래스 다이어그램

## 구조도

```
┌─────────────────────────┐
│       Theater           │
├─────────────────────────┤
│ - ticketSeller          │
├─────────────────────────┤
│ + enter(audience)       │
│   {단순 위임}            │
│   ticketSeller.         │
│     sellTicket(audience)│
└───────────┬─────────────┘
            │ has
            ▼
┌─────────────────────────┐
│    TicketSeller         │  ✨ 책임 부여
├─────────────────────────┤
│ - ticketOffice          │
├─────────────────────────┤
│ + sellTicket(audience)  │  ← 새로운 메서드
│   {티켓 판매 로직}       │
│   money = audience.     │
│     buyTicket(ticket)   │
│   ticketOffice.         │
│     plusAmount(money)   │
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
│       Audience          │  ✨ 책임 부여
├─────────────────────────┤
│ - bag                   │
├─────────────────────────┤
│ + hasInvitation()       │  ← 새로운 메서드
│ + buyTicket(ticket)     │  ← 새로운 메서드
│   : BigDecimal          │
│   {티켓 구매 로직}       │
│   if (hasInvitation)    │
│     bag.removeInvitation│
│     bag.setTicket       │
│     return ZERO         │
│   else                  │
│     bag.minusAmount     │
│     bag.setTicket       │
│     return fee          │
└───────────┬─────────────┘
            │ has
            ▼
┌─────────────────────────┐
│         Bag             │
├─────────────────────────┤
│ - amount: BigDecimal    │
│ - ticket: Ticket        │
│ - invitation: Invitation│  @NonFinal (수정 가능)
├─────────────────────────┤
│ + hasInvitation()       │
│ + setTicket(ticket)     │
│ + minusAmount(fee)      │
│ + removeInvitation()    │  ← 새로운 메서드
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

## 상호작용 흐름

```
Theater.enter(audience)
    │
    └──> TicketSeller.sellTicket(audience)
             │
             ├──> Audience.buyTicket(ticket)
             │        │
             │        ├──> Bag.hasInvitation()
             │        ├──> Bag.removeInvitation()  [초대장이 있으면]
             │        ├──> Bag.minusAmount()       [초대장이 없으면]
             │        └──> Bag.setTicket()
             │        └──> return money
             │
             └──> TicketOffice.plusAmount(money)
```

## 주요 개선사항

### ✅ 해결된 문제점
1. **책임의 적절한 분산**
   - TicketSeller: 티켓 판매 책임 (`sellTicket`)
   - Audience: 티켓 구매 책임 (`buyTicket`)
   - Theater: 입장 조율 책임만 (단순 위임)

2. **캡슐화 강화**
   - Theater가 더 이상 Audience의 Bag에 직접 접근 안 함
   - Theater가 더 이상 TicketSeller의 TicketOffice에 직접 접근 안 함
   - 각 객체가 자신의 데이터를 직접 관리

3. **낮은 결합도**
   - Theater는 구현 세부사항을 몰라도 됨
   - 인터페이스(메서드)를 통한 협력
   - Tell, Don't Ask 원칙 준수

4. **높은 응집도**
   - 각 클래스가 자신의 역할에 집중
   - 관련 데이터와 행동이 함께 위치

5. **변경 용이성**
   - Bag의 구현 변경 시 Audience만 수정
   - TicketOffice의 구현 변경 시 TicketSeller만 수정
   - Theater는 영향받지 않음
