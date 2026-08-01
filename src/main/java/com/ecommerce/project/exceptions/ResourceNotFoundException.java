package com.ecommerce.project.exceptions;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends RuntimeException {
    String resourcename;
    String field;
    String fieldname;
    Long fieldid;

    public ResourceNotFoundException() {
    }

    public ResourceNotFoundException( String resourcename, String field, String fieldname) {
        super(String.format("%s not found with %s : %s",resourcename,field,fieldname));
        this.resourcename = resourcename;
        this.field = field;
        this.fieldname = fieldname;
    }

    public ResourceNotFoundException(String resourcename, String field, Long fieldid) {
        super(String.format("%s not found with %s : %d",resourcename,field,fieldid));
        this.resourcename = resourcename;
        this.field = field;
        this.fieldid = fieldid;
    }
}
