package com.pacman.generator;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.backends.headless.HeadlessApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

@SpringBootApplication
public class MazeGeneratorApplication {

    public static void main(String[] args) {
        HeadlessApplicationConfiguration config = new HeadlessApplicationConfiguration();
        new HeadlessApplication(new ApplicationListener() {
            @Override public void create() {}
            @Override public void resize(int width, int height) {}
            @Override public void render() {}
            @Override public void pause() {}
            @Override public void resume() {}
            @Override public void dispose() {}
        }, config);

        Gdx.gl = (GL20) Proxy.newProxyInstance(
                MazeGeneratorApplication.class.getClassLoader(),
                new Class[]{GL20.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        Class<?> returnType = method.getReturnType();
                        if (returnType == int.class) return 0;
                        if (returnType == boolean.class) return false;
                        if (returnType == float.class) return 0f;
                        if (returnType == double.class) return 0d;
                        if (returnType == byte.class) return (byte) 0;
                        if (returnType == short.class) return (short) 0;
                        if (returnType == long.class) return 0L;
                        if (returnType == char.class) return '\0';
                        return null; // 处理 void 或对象返回
                    }
                }
        );
        Gdx.gl20 = Gdx.gl;

        SpringApplication.run(MazeGeneratorApplication.class, args);
    }
}
