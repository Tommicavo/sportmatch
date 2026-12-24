package com.epicode.sportmatch.graphql;

import com.epicode.sportmatch.exceptions.ApiException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolationException;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class GraphQlErrorAdvice {

	@GraphQlExceptionHandler
	public GraphQLError handleApiException(ApiException ex, DataFetchingEnvironment environment) {
		ErrorType type = switch (ex.getStatus()) {
			case NOT_FOUND -> ErrorType.NOT_FOUND;
			case FORBIDDEN -> ErrorType.FORBIDDEN;
			case UNAUTHORIZED -> ErrorType.UNAUTHORIZED;
			case BAD_GATEWAY -> ErrorType.INTERNAL_ERROR;
			default -> ErrorType.BAD_REQUEST;
		};
		return build(environment, type, ex.getMessage());
	}

	@GraphQlExceptionHandler({ BindException.class, ConstraintViolationException.class })
	public GraphQLError handleInvalidArguments(Exception ex, DataFetchingEnvironment environment) {
		return build(environment, ErrorType.BAD_REQUEST, "Some arguments are not valid");
	}

	private GraphQLError build(DataFetchingEnvironment environment, ErrorType type, String message) {
		return GraphqlErrorBuilder.newError(environment)
				.errorType(type)
				.message(message)
				.build();
	}
}
