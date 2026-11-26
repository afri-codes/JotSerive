package tz.com.jotStakeholder.jotStakeHolderService.validation;


import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.response.Response;
import tz.com.jotStakeholder.jotStakeHolderService.response.ResponseCode;
import tz.com.jotStakeholder.jotStakeHolderService.response.ResponseError;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@Aspect
@Component
@RequiredArgsConstructor
public class ValidationAspect {

    private final Validator validator;

    @Around("@annotation(ValidateInputs) || @within(ValidateInputs)")
    public Object validate(ProceedingJoinPoint joinPoint) throws Throwable {

        List<ResponseError> errors = new ArrayList<>();

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object[] args = joinPoint.getArgs();

        //validate dtos
        for (Object arg : args) {
            if (arg == null) continue;
            validator.validate(arg).stream()
                    .map(v -> new ResponseError(
                            v.getPropertyPath().toString(),
                            v.getMessage()
                    ))
                    .forEach(errors::add);
        }

        //validate method parameters
        validator.forExecutables()
                .validateParameters(joinPoint.getTarget(), method, args)
                .stream()
                .map(v -> new ResponseError(
                        v.getPropertyPath().toString(),
                        v.getMessage()
                ))
                .forEach(errors::add);

        if (!errors.isEmpty()) {
            Response<?> response = new Response<>();
            response.setStatus(false);
            response.setCode(ResponseCode.VALIDATION_ERROR);
            response.setMessage(errors.get(0).getError());
            response.setErrors(errors);
            return response;
        }
        return joinPoint.proceed();
    }
}
