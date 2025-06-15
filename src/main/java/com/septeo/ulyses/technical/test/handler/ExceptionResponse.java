package com.septeo.ulyses.technical.test.handler;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExceptionResponse {
    private String buisnessErrorDescription;
    private String error;
}