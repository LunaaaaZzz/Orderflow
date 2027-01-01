package com.sky.validator;

import com.sky.annotation.validation.File;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.Objects;

public class FileValidator implements ConstraintValidator<File, MultipartFile> {

    private long maxSize;
    private String[] allowFileTypes;

    @Override
    public void initialize(File constraintAnnotation) {
        this.maxSize = constraintAnnotation.maxSize();
        this.allowFileTypes = constraintAnnotation.allowFileTypes();
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext constraintValidatorContext) {

        constraintValidatorContext.disableDefaultConstraintViolation();

        // No file in the request
        if (file == null) {
            constraintValidatorContext.buildConstraintViolationWithTemplate("Please select a file to upload")
                    .addConstraintViolation();
            return false;
        }

        // Check the file size
        if (file.getSize() > maxSize * 1024 * 1024) {
            constraintValidatorContext.buildConstraintViolationWithTemplate("File exceeds the size limit, max is: " + maxSize + "MB")
                    .addConstraintViolation();
            return false;
        }

        // Check whether the file is empty
        if (file.isEmpty()) {
            constraintValidatorContext.buildConstraintViolationWithTemplate("Empty files are not allowed")
                    .addConstraintViolation();
            return false;
        }

        // Check the file type
        if (allowFileTypes.length != 0) {
            try {
                String fileType = Objects.requireNonNull(file.getOriginalFilename()).substring(file.getOriginalFilename().lastIndexOf(".") + 1);
                boolean match = Arrays.stream(allowFileTypes).anyMatch(s -> s.equalsIgnoreCase(fileType));
                if (!match) {
                    throw new RuntimeException();
                }
            }catch (Exception e) {
                constraintValidatorContext.buildConstraintViolationWithTemplate("Unsupported file type")
                        .addConstraintViolation();
                return false;
            }
        }
        return true;
    }
}
