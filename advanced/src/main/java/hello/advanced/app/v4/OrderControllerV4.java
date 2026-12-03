package hello.advanced.app.v4;

import hello.advanced.trace.TraceStatus;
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
*/
@RestController
@RequiredArgsConstructor
public class OrderControllerV4 {

    private final OrderServiceV4 orderService;
    private final LogTrace trace;

    @GetMapping("/v4/request")
    public String request(String itemId) {
        AbstractTemplate<String> template = new AbstractTemplate<String>(trace) {
            @Override
            protected String call() {
                orderService.orderItem(itemId);
                return "ok";
            }
        };

        return template.execute("OrderController.request()");
    }

}
