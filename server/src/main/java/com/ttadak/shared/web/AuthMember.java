package com.ttadak.shared.web;

import io.swagger.v3.oas.annotations.Parameter;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 컨트롤러의 {@code Long} 파라미터에 붙이면 인증한 회원의 id가 들어온다. API 문서에는 나오지 않는다. */
@Parameter(hidden = true)
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface AuthMember {

}
