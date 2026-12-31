package hello.proxy.pureproxy.concreteproxy.code;

import org.junit.jupiter.api.Test;

public class ConcreteProxyTest {

    @Test
    void noProxy() {
        ConcreteLogic concreteLogic = new ConcreteLogic();
        ConcreteClient client = new ConcreteClient(concreteLogic);
        client.execute();
    }

    /*

        자바의 다형성은 인터페이스를 구현하든, 아니면 클래스를 상속하든 상위 타입만 맞으면 다형성이 적용된다.
        쉽게 이야기해서 인터페이스가 없어도 프록시를 만들 수 있다는 뜻이다.
        그래서 이번에는 인터페이스가 아니라 클래스를 기반으로 상속을 받아서 프록시를 만들어보겠다.
        
        ConcreteProxyTest - addProxy() 추가
        - 여기서 핵심은 ConcreteClient의 생성자에 concreteLogic이 안라 timeProxy를 주입하는 부분이다.
        - ConcreteClient는 ConcreteLogic을 의존하는데, 다형성에 의해 ConcreteLogic에 concreteLogic도 들어갈 수 있고 timeProxy도 들어갈 수 있다.

        ConcreteLogic에 할당할 수 있는 객체
        - ConcreteLogic = concreteLogic (본인과 같은 타입을 할당)
        - ConcreteLogic = timeProxy (자식 타입을 할당)
    */
    @Test
    void addProxy() {
        ConcreteLogic concreteLogic = new ConcreteLogic();
        TimeProxy timeProxy = new TimeProxy(concreteLogic);
        ConcreteClient client = new ConcreteClient(timeProxy);
        client.execute();
    }

}
