package hello.advanced.app.v5;

import hello.advanced.trace.callback.TraceCallback;
import hello.advanced.trace.callback.TraceTemplate;
import hello.advanced.trace.logtrace.LogTrace;
import hello.advanced.trace.template.AbstractTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/*
    Controller , Service , Repository 의 코드를 잘 보면, 로그 추적기를 사용하는 구조는 모두 동일하다. 중간에
    핵심 기능을 사용하는 코드만 다를 뿐이다.
    부가 기능과 관련된 코드가 중복이니 중복을 별도의 메서드로 뽑아내면 될 것 같다. 그런데, try ~ catch 는 물론이고,
    핵심 기능 부분이 중간에 있어서 단순하게 메서드로 추출하는 것은 어렵다.
    변하는 것과 변하지 않는 것을 분리
    좋은 설계는 변하는 것과 변하지 않는 것을 분리하는 것이다.
    여기서 핵심 기능 부분은 변하고, 로그 추적기를 사용하는 부분은 변하지 않는 부분이다.
    이 둘을 분리해서 모듈화해야 한다.
    템플릿 메서드 패턴(Template Method Pattern)은 이런 문제를 해결하는 디자인 패턴이다

    템플릿 메서드 패턴 덕분에 변하는 코드와 변하지 않는 코드를 명확하게 분리했다.
    로그를 출력하는 템플릿 역할을 하는 변하지 않는 코드는 모두 AbstractTemplate에 담아두고, 변하는 코드는 자식 클래스를 만들어서 분리헀다.

    좋은 설계란?
    변경이 일어날 때 자연스럽게 드러난다.
    로그를 남기는 부분을 모아서 하나로 모듈화하고, 비즈니스 로직 부분을 분리했다.
    여기서 만약 로그를 남기는 로직을 변경해야 한다고 하면 AbstractTemplate 코드를 변경만 하면 수정이 가능하다.
    템플릿이 없는 V3 상태에서 로그를 남기는 로직을 변경해야 한다고 하면 모든 클래스를 다 찾아서 고쳐야 한다.

    단일 책임 원칙(SRP)
    V4는 단순히 템플릿 메서드 패턴을 적용해서 소스코드 몇줄을 줄인 것이 전부가 아니다.
    로그를 남기는 부분에 단일 책임 원칙(SRP)을 지킨 것이다. 변경 지점을 하나로 모아서 변경에 쉽게 대첳할 수 있는 구조를 만든 것이다.

    템플릿 메서드 디자인 패턴의 목적은 작업에서 알고리즘의 골격을 정의하고 일부 단계를 하위 클래스로 연기합니다.
        템플릿 메서드를 사용하면 하위 클래스가 알고리즘의 구조를 변경하지 않고도 알고리즘의 특정 단계를 재정의할 수 있습니다. [GOF]
    풀어서 설명하면 다음과 같음
    - 부모 클래스에 알고리즘의 골격인 템플릿을 정의하고, 일부 변경되는 로직은 자식 클래스에 정의하는 것
    - 이렇게하면 자식 클래스가 알고리즘의 전체 구조를 변경하지 않고, 특정 부분만 재정의할 수 있다.
    - 결국 상속과 오버라이딩을 통한 다형성으로 문제를 해결하는 것

    하지만, 템플릿 메서드 패턴은 상속을 사용하므로 상속에서 오는 단점을 그대로 안고간다.
    특히 자식 클래스가 부모 클래스와 컴파일 시점에 강하게 결합되는 문제가 있다.
    이것은 의존관계에 대한 문제이다. 자식 클래스 입장에서는 부모 클래스의 기능을 전혀 사용하지 않는다.
    상속을 받는 다는 것은 특정 부모 클래스를 의존하고 있다는 것이다. 자식 클래스의 extends 다음에 바로 부모 클래스가 코드상에 지정되어 있다.
    따라서 부모 클래스의 기능을 사용하든 사용하지 않든 간에 부모 클래스를 강하게 의존하게 된다. 여기서 강하게 의존한다는 뜻은
    자식 클래스의 코드에 부모 클래스의 코드가 명확하게 적혀있다는 뜻이다.
    자식 클래스 입장에서는 부모 클래스의 기능을 전혀 사용하지 않는데, 부모 클래스를 알아야한다. 이것은 좋은 설계가 아니다.
    그리고 이런 잘못된 의존관계 때문에 부모 클래스를 수정하면 자식 클래스에도 영향을 줄 수 있다.
    템플릿 메서드 패턴은 상속 구조를 사용하기 떄문에 별도의 클래스나 익명 내부 클래스를 만들어야 하는 부분도 복잡하다.
    템플릿 메서드 패턴과 비슷한 역할을 하면서 상속의 단점을 제거할 수 있는 디자인 패턴이 바로 전략 패턴이다.
*/
@RestController
public class OrderControllerV5 {

    private final OrderServiceV5 orderService;
    private final TraceTemplate template;

    public OrderControllerV5(OrderServiceV5 orderService, LogTrace trace) {
        this.orderService = orderService;
        this.template = new TraceTemplate(trace);
    }
 
    @GetMapping("/v5/request")
    public String request(String itemId) {
        return template.execute("OrderController.request()", new TraceCallback<>() {
            @Override
            public String call() {
                orderService.orderItem(itemId);
                return "ok";
            }
        });
    }

}
