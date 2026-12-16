package hello.proxy.app.v1;

import org.springframework.web.bind.annotation.*;

// 컨트롤러를 인터페이스로 만들어서 사용하는 경우는 거의 없으나 아래와 같이 인터페이스로 만들 수 있긴 함
@RequestMapping // 스프링은 @Controller 또는 @RequestMapping이 있어야 스프링 컨트롤러로 인식할 수 있음
@ResponseBody
public interface OrderControllerV1 {

    @GetMapping("/v1/request")
    String request(@RequestParam("itemId") String itemId);

    @GetMapping("/v1/no-log")
    String noLog();
}
