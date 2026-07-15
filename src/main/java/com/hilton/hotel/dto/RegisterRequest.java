package com.hilton.hotel.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "First Name is Required")
    @Size(min = 2, max = 50, message = "First name has to be between 2-50 characters")
    private String FirstName;

    @NotBlank(message = "Last Name is Required")
    @Size(min = 2, max = 50, message = "Last name has to be between 2-50 characters")
    private String LastName;

    @Email(message = "Email must be a vaild email format")
    private String email;

    @NotBlank(message = "password is required")
    @Size(min =8,max = 100, message = "password must be 8-100 characters")
    private String password;
}
