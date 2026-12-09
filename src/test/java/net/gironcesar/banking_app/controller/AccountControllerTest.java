package net.gironcesar.banking_app.controller;

import net.gironcesar.banking_app.dto.AccountDto;
import net.gironcesar.banking_app.exception.ResourceNotFoundException;
import net.gironcesar.banking_app.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @Test
    void createAccountReturns201WithCreatedAccount() throws Exception {
        AccountDto created = account(1L, "Ana Gomez", new BigDecimal("100.00"));
        given(accountService.createAccount(any(AccountDto.class))).willReturn(created);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountHolderName\":\"Ana Gomez\",\"balance\":100.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.accountHolderName").value("Ana Gomez"))
                .andExpect(jsonPath("$.balance").value(100.00));
    }

    @Test
    void getAccountByIdReturnsAccount() throws Exception {
        given(accountService.getAccountById(1L)).willReturn(account(1L, "Ana Gomez", new BigDecimal("250.50")));

        mockMvc.perform(get("/api/accounts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.accountHolderName").value("Ana Gomez"))
                .andExpect(jsonPath("$.balance").value(250.50));
    }

    @Test
    void getAccountByIdReturns404WhenMissing() throws Exception {
        given(accountService.getAccountById(99L))
                .willThrow(new ResourceNotFoundException("Account not found with id: 99"));

        mockMvc.perform(get("/api/accounts/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllAccountsReturnsList() throws Exception {
        given(accountService.getAllAccounts()).willReturn(List.of(
                account(1L, "Ana Gomez", new BigDecimal("10.00")),
                account(2L, "Luis Diaz", new BigDecimal("20.00"))));

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].accountHolderName").value("Ana Gomez"))
                .andExpect(jsonPath("$[1].accountHolderName").value("Luis Diaz"));
    }

    private AccountDto account(Long id, String holder, BigDecimal balance) {
        return new AccountDto(id, holder, balance);
    }
}
