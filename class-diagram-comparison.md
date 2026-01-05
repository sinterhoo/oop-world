# Master vs Feature/Theater-oop-v2 클래스 다이어그램 비교

## 📊 핵심 차이점 요약

| 구분 | Master 브랜치 | Feature/Theater-oop-v2 브랜치 |
|------|---------------|-------------------------------|
| **설계 패턴** | 절차적 프로그래밍 스타일 | 객체지향 프로그래밍 스타일 |
| **Theater 역할** | 모든 로직 처리 (God Object) | 조율자 (단순 위임) |
| **TicketSeller 역할** | 데이터 홀더만 | 티켓 판매 책임 수행 |
| **Audience 역할** | 데이터 홀더만 | 티켓 구매 책임 수행 |
| **캡슐화** | 위반 (내부 직접 접근) | 준수 (메서드 통한 접근) |
| **결합도** | 높음 | 낮음 |
| **응집도** | 낮음 | 높음 |

## 🔄 메서드 변경 사항

### Theater 클래스
**Master:**
```java
public void enter(Audience audience) {
    // 13줄의 복잡한 로직
    // - Audience의 Bag 직접 접근
    // - TicketSeller의 TicketOffice 직접 접근
    // - 모든 비즈니스 로직 처리
}
```

**Feature:**
```java
public void enter(Audience audience) {
    ticketSeller.sellTicket(audience);  // 단순 위임
}
```

**변화:** 13줄 → 1줄 (92% 감소) ✨

---

### TicketSeller 클래스
**Master:**
```java
// 메서드 없음 (단순 데이터 홀더)
```

**Feature:**
```java
public void sellTicket(Audience audience) {
    BigDecimal money = audience.buyTicket(ticketOffice.getTicket());
    ticketOffice.plusAmount(money);
}
```

**변화:** 티켓 판매 책임 부여 ✨

---

### Audience 클래스
**Master:**
```java
// 메서드 없음 (단순 데이터 홀더)
```

**Feature:**
```java
public boolean hasInvitation() {
    return this.bag.hasInvitation();
}

public BigDecimal buyTicket(Ticket ticket) {
    if (bag.hasInvitation()) {
        bag.removeInvitation();
        bag.setTicket(ticket);
        return BigDecimal.ZERO;
    }
    this.bag.minusAmount(ticket.getFee());
    this.bag.setTicket(ticket);
    return ticket.getFee();
}
```

**변화:** 티켓 구매 책임 부여 ✨

---

### Bag 클래스
**Master:**
```java
// invitation 필드: final
```

**Feature:**
```java
@NonFinal
Invitation invitation;

public void removeInvitation() {
    this.invitation = null;
}
```

**변화:** 초대장 제거 기능 추가 ✨

---

## 🎯 객체지향 원칙 비교

### 1. 단일 책임 원칙 (SRP)
| Master | Feature |
|--------|---------|
| ❌ Theater가 모든 책임 | ✅ 각 클래스가 하나의 책임 |

### 2. 캡슐화 원칙
| Master | Feature |
|--------|---------|
| ❌ `audience.getBag().hasInvitation()` | ✅ `audience.hasInvitation()` |
| ❌ `ticketSeller.getTicketOffice().getTicket()` | ✅ `ticketSeller.sellTicket()` |

### 3. Tell, Don't Ask
| Master | Feature |
|--------|---------|
| ❌ 데이터를 묻고 Theater가 처리 | ✅ 행동을 요청하고 객체가 처리 |

### 4. Law of Demeter (디미터 법칙)
| Master | Feature |
|--------|---------|
| ❌ `audience.getBag().setTicket()` (2단계) | ✅ `audience.buyTicket()` (1단계) |

---

## 📈 메서드 호출 체인 비교

### Master 브랜치 (Theater.enter)
```
Theater
  ├─> audience.getBag()
  │     └─> bag.hasInvitation()
  │     └─> bag.setTicket()
  │     └─> bag.minusAmount()
  └─> ticketSeller.getTicketOffice()
        └─> ticketOffice.getTicket()
        └─> ticketOffice.plusAmount()
```
**특징:** Theater가 모든 객체의 내부를 알고 직접 조작

### Feature 브랜치 (Theater.enter)
```
Theater
  └─> ticketSeller.sellTicket()
        ├─> audience.buyTicket()
        │     └─> bag (내부 처리)
        └─> ticketOffice.plusAmount()
```
**특징:** 각 객체가 자신의 데이터를 직접 관리

---

## 🏆 개선 효과

### 1. 코드 복잡도
- **Master:** Theater.enter() = 13줄 (Cyclomatic Complexity: 2)
- **Feature:** Theater.enter() = 1줄 (Cyclomatic Complexity: 1)

### 2. 의존성
- **Master:** Theater → Audience, Bag, TicketSeller, TicketOffice, Ticket (5개)
- **Feature:** Theater → TicketSeller, Audience (2개)

### 3. 변경 영향도
**시나리오: Bag 내부 구조 변경**
- **Master:** Theater 코드 수정 필요 ❌
- **Feature:** Audience만 수정, Theater는 영향 없음 ✅

**시나리오: 할인 정책 추가**
- **Master:** Theater에 조건문 추가, 복잡도 증가 ❌
- **Feature:** Audience.buyTicket()에 로직 추가, 캡슐화 유지 ✅

---

## 💡 리팩토링 패턴

이번 변경은 다음 리팩토링 패턴을 적용한 것입니다:

1. **메서드 추출 (Extract Method)**
   - Theater의 복잡한 로직 → TicketSeller.sellTicket(), Audience.buyTicket()

2. **기능 이동 (Move Method)**
   - 티켓 판매 로직: Theater → TicketSeller
   - 티켓 구매 로직: Theater → Audience

3. **위임 숨기기 (Hide Delegate)**
   - Theater가 Bag, TicketOffice를 직접 접근 → 중간 객체를 통해 접근

4. **임시 변수를 메서드 호출로 전환 (Replace Temp with Query)**
   - Bag 상태 확인 → Audience.hasInvitation() 메서드

---

## 📚 참고: 오브젝트(조영호) 관점

이 변경은 "오브젝트" 책의 1장 예제를 구현한 것으로 보입니다:

- **Before (Master):** 절차적 프로그래밍 - 데이터와 프로세스 분리
- **After (Feature):** 객체지향 프로그래밍 - 데이터와 프로세스 통합

**핵심 메시지:**
> "객체는 자신의 데이터를 스스로 처리해야 한다"

---

## 🎬 결론

Feature/Theater-oop-v2 브랜치는 Master 브랜치 대비:
- ✅ 더 나은 캡슐화
- ✅ 더 낮은 결합도
- ✅ 더 높은 응집도
- ✅ 더 쉬운 유지보수
- ✅ 더 명확한 책임 분리
- ✅ 더 유연한 확장성

**추천:** Feature 브랜치를 Main으로 머지 권장 🚀
