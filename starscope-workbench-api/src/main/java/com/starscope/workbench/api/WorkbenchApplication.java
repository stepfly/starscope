package com.starscope.workbench.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 企业级 AI 智能工作台启动入口。
 *
 * <p>扫描根包 {@code com.starscope.workbench}，按 Maven 模块天然形成分层：
 * agent → orchestration → integration → service → api。上层依赖下层，禁止反向依赖。
 *
 * <p>基础设施开关（数据源、A2A 自动配置）统一放在 {@code application.yml} 的
 * {@code spring.autoconfigure.exclude} 中，而不是写死在注解里：
 * 这样切换部署环境只需改配置，不需要改代码、重新编译。
 *
 * @see <a href="file:../resources/application.yml">application.yml</a>
 */
@SpringBootApplication(scanBasePackages = "com.starscope.workbench")
public class WorkbenchApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkbenchApplication.class, args);
    }
}
