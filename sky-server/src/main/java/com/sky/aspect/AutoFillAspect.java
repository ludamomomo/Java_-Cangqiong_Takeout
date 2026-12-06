package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.enumeration.OperationType;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import com.sky.context.BaseContext;

public class AutoFillAspect {
    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotation.AutoFill)")
    public void autoFillPointCut(){

    }

    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint){
        //方法签名对象
        MethodSignature signature = (MethodSignature)joinPoint.getSignature();
        //获取方法注解
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
        //获得操作类型
        OperationType operationType = autoFill.value();

        //获得方法参数
        Object[] args = joinPoint.getArgs();

        if(args.length==0 || args==null){
            return;
        }
        Object enertity = args[0];

        LocalDateTime time = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();

        if(operationType==OperationType.INSERT){
            try {
                Method declaredMethod = enertity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                Method declaredMethod1 = enertity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method declaredMethod2 = enertity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                Method declaredMethod3 = enertity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                declaredMethod.invoke(enertity,time);
                declaredMethod1.invoke(enertity,time);
                declaredMethod2.invoke(enertity,currentId);
                declaredMethod3.invoke(enertity,currentId);

            } catch (Exception e) {

            }

        }else {
            try {
                Method declaredMethod1 = enertity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method declaredMethod3 = enertity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                declaredMethod1.invoke(enertity,time);
                declaredMethod3.invoke(enertity,currentId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

    }
}
