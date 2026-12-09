package net.gironcesar.banking_app.controller;

import net.gironcesar.banking_app.dto.AccountDto;
import net.gironcesar.banking_app.exception.BadRequestException;
import net.gironcesar.banking_app.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    //CREATE ACCOUNT REST API
    @PostMapping
    public ResponseEntity<AccountDto> createAccount(@RequestBody AccountDto accountDto) {
        AccountDto created = accountService.createAccount(accountDto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountDto> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @GetMapping
    public ResponseEntity<List<AccountDto>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }
    //
    //Deposit REST APPI
    @PutMapping("/{id}/deposit")
    public  ResponseEntity<AccountDto>deposit(
            @PathVariable Long id,
            @RequestBody Map<String, BigDecimal>request){
        if(request == null || !request.containsKey("amount")){
            throw new BadRequestException("Request body must contain 'amount'");
        }//
        AccountDto accountDto= accountService.deposit(id, request.get("amount"));
        return ResponseEntity.ok(accountDto);
    }//
    //
    //WITHDRAW REST API
    @PutMapping("/{id}/withdraw")
    public ResponseEntity<AccountDto>withdraw(
            @PathVariable Long id,
            @RequestBody Map<String, BigDecimal>request){
        if(request == null || !request.containsKey("amount")){
            throw new BadRequestException("Request body must contain 'amount'");
        }//
        AccountDto accountDto = accountService.withdraw(id, request.get("amount"));
        return ResponseEntity.ok(accountDto);

    }

    //Delete Account REST API
    @DeleteMapping("/{id}")
    public ResponseEntity<Void>deleteAccount(@PathVariable Long id){
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
}
