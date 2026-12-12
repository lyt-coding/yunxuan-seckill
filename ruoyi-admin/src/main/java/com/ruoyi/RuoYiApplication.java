package com.ruoyi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 云选秒杀启动程序
 */
@EnableScheduling
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class RuoYiApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(RuoYiApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  云选秒杀启动成功   ლ(´ڡ`ლ)ﾞ  \n" +
                "  __   __  _   _ \n" +
                "  \\ \\ / / | | | |\n" +
                "   \\ V /  | | | |\n" +
                "    | |   | |_| |\n" +
                "    |_|    \\___/   YunXuan Seckill");
    }
}
