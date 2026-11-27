package io.hehe.modules.sys.controller;

import io.hehe.common.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页提示
 *
 * @author xiaoc
 */
@RestController
public class IndexController {

    @GetMapping("/")
    public Result<String> index(){
        String tips = "你好，HeHe-Admin已启动，请启动hehe-webui，才能访问页面！";
        return new Result<String>().ok(tips);
    }
}
