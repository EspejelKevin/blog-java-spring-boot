package com.api.blog.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserDTO {
    private Long id;

    @NotBlank(message = "username is required")
    @Size(min = 3, max = 20, message = "username len must be between 3 and 20 characters")
    private String username;

    @NotBlank(message = "email is required")
    @Email(message = "invalid format to email field")
    private String email;

    @NotBlank(message = "password is required")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*+=])(?=\\\\S+$).{8,}$",
             message = "invalid format to password field, at least letter upper and lower, number, special character, len min 8")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
}
