package com.patika.cohort3.veterinaryapp;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.patika.cohort3.veterinaryapp.controller.CustomerController;
import com.patika.cohort3.veterinaryapp.exception.AlreadyExistsException;
import com.patika.cohort3.veterinaryapp.exception.NotFoundException;
import com.patika.cohort3.veterinaryapp.mapper.CustomerMapper;
import com.patika.cohort3.veterinaryapp.service.abstracts.CustomerService;

// CustomerController is only the way in: the class under test is GlobalExceptionHandler.
@WebMvcTest(CustomerController.class)
class GlobalExceptionHandlerTest {

    private static final String VALID_CUSTOMER = """
            {
              "name": "Test Customer",
              "mpNo": "5550000000",
              "mail": "test@example.com"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private CustomerMapper customerMapper;

    @Test
    void whenNotFound_ShouldReturn404() throws Exception {
        // GIVEN
        when(customerService.getById(99L)).thenThrow(new NotFoundException("No customer found with ID 99"));

        // WHEN & THEN
        mockMvc.perform(get("/v1/customers/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("No customer found with ID 99"));
    }

    @Test
    void whenAlreadyExists_ShouldReturn409WithMessage() throws Exception {

        when(customerService.save(any())).thenThrow(new AlreadyExistsException(
                "This phone number is already in use. Please enter a different phone number."));

        mockMvc.perform(post("/v1/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_CUSTOMER))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail")
                        .value("This phone number is already in use. Please enter a different phone number."));
    }

    @Test
    void whenNameIsBlank_ShouldReturn400WithFieldError() throws Exception {

        String blankName = """
        {
          "name": "",
          "mpNo": "5550000000",
          "mail": "test@example.com"
        }
        """;

        mockMvc.perform(post("/v1/customers").contentType(MediaType.APPLICATION_JSON).content(blankName))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.name").value("Customer name cannot be blank"));
    }

    @Test
    void whenDataIntegrityViolation_ShouldReturn409WithoutSql() throws Exception {
        when(customerService.save(any())).thenThrow(new DataIntegrityViolationException(
                "ERROR: duplicate key value violates unique constraint \"customer_mp_no_key\". "
                        + "Detail: Key (mp_no)=(5550000000) already exists."));

        mockMvc.perform(post("/v1/customers").contentType(MediaType.APPLICATION_JSON).content(VALID_CUSTOMER))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("The request conflicts with existing data."))
                .andExpect(content().string(not(containsString("mp_no"))));
    }

    @Test
    void whenUnexpectedException_ShouldReturn500WithoutDetails() throws Exception {

        when(customerService.getById(1L)).thenThrow(new RuntimeException("Internal error message"));

        mockMvc.perform(get("/v1/customers/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred."))
                .andExpect(content().string(not(containsString("Internal error message"))));
    }
}
