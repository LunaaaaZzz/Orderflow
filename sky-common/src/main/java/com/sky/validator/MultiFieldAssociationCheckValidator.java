package com.sky.validator;

import com.sky.annotation.validation.MultiFieldAssociationCheck;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.util.StringUtils;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class MultiFieldAssociationCheckValidator implements ConstraintValidator<MultiFieldAssociationCheck, Object> {

    private String when;
    private String must;
    private String errorField;

    @Override
    public void initialize(MultiFieldAssociationCheck constraintAnnotation) {
        this.when = constraintAnnotation.when();
        this.must = constraintAnnotation.must();
        this.errorField = constraintAnnotation.errorField();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {

        if (!StringUtils.hasText(when) || !StringUtils.hasText(must)) {
            // spel Skip validation when the expression is an empty string
            return true;
        }

        ExpressionParser parser = new SpelExpressionParser(); //  Create the SpEL expression parser
        StandardEvaluationContext ctx = new StandardEvaluationContext(value);  // Create the evaluation context

        // SpelEvaluationException This exception means the SpEL expression is invalid
        Expression expressionWhen = parser.parseExpression(when);
        Boolean result = expressionWhen.getValue(ctx, Boolean.class);
        if (Boolean.TRUE.equals(result)) {
            // result true means the when condition is met
            // then the must condition has to be satisfied too
            Expression expressionMust = parser.parseExpression(must);
            result = expressionMust.getValue(ctx, Boolean.class);
            if (Boolean.TRUE.equals(result)) {
                return true;
            }
            // Replace the default class-level error with one on the specific field, to avoid duplicate errors
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode(errorField)
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}
