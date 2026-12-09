package net.gironcesar.banking_app.service.impl;

import jakarta.transaction.Transactional;
import net.gironcesar.banking_app.dto.AccountDto;
import net.gironcesar.banking_app.entity.Account;
import net.gironcesar.banking_app.exception.BadRequestException;
import net.gironcesar.banking_app.exception.ResourceNotFoundException;
import net.gironcesar.banking_app.mapper.AccountMapper;
import net.gironcesar.banking_app.repository.AccountRepository;
import net.gironcesar.banking_app.service.AccountService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {
    final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountDto createAccount(AccountDto accountDto) {
        if (accountDto ==null || accountDto.accountHolderName()==null || accountDto.accountHolderName().isBlank()) {
            throw new BadRequestException("accountHolderName is required");
        }

        Account entity = new Account();
        entity.setAccountHolderName(accountDto.accountHolderName().trim());
        entity.setBalance(accountDto.balance() != null ? accountDto.balance() : BigDecimal.ZERO);

        Account saved = accountRepository.save(entity);
        return AccountMapper.mapToAccountDto(saved);
    }

    @Override
    public AccountDto getAccountById(Long id) {
        if(id==null || id<=0){
            throw new BadRequestException("Invalid Account ID: "+id);
        }//
        Account account = accountRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Account not found with id: "+id));
        return AccountMapper.mapToAccountDto(account);
    }

    @Override
    public List<AccountDto> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(AccountMapper::mapToAccountDto)
                .toList();
    }

    @Override
    @Transactional
    public AccountDto deposit(Long id, BigDecimal amount) {
        //Validar que id y amount sean válidos (amount no nulo y mayor que BigDecimal.ZERO).
        if(id==null || id<=0){
            throw new BadRequestException("Invalid account id: " + id);
        }//
        if(amount==null || amount.compareTo(BigDecimal.ZERO)<=0){
            throw new BadRequestException("Deposit amount must be greater than zero");
        }//
        //Buscar la cuenta por id y lanzar ResourceNotFoundException si no existe.
        Account account = accountRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Account not found with id: " + id));
        //Sumar el saldo usando .add(...) (nunca + ni mutación insegura) y guardar la entidad actualizada.
        BigDecimal currentBalance = account.getBalance() !=null ? account.getBalance() : BigDecimal.ZERO;
        account.setBalance(currentBalance.add(amount));

        Account saved = accountRepository.save(account);
        return AccountMapper.mapToAccountDto(saved);
    }

    @Transactional
    @Override
    public AccountDto withdraw(Long id, BigDecimal amount) {
        //Validar que id y amount sean válidos (amount no nulo y mayor que BigDecimal.ZERO).
        if(id==null || id<=0) {
            throw new BadRequestException("Invalid account id: " + id);
        }//
        if(amount == null || amount.compareTo(BigDecimal.ZERO)<=0){
            throw new BadRequestException("Withdrawal amount must be greater than zero");
        }//
        Account account = accountRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Account not found with id: " + id));

        BigDecimal currentBalance = account.getBalance() !=null ? account.getBalance() : BigDecimal.ZERO;
        if(currentBalance.compareTo(amount)<0){
            throw  new BadRequestException("Insufficient balance");
        }//
        account.setBalance(currentBalance.subtract(amount));
        Account savedAccount = accountRepository.save(account);
        return AccountMapper.mapToAccountDto(savedAccount);
    }

    @Transactional
    @Override
    public void deleteAccount(Long id) {
        if(id==null || id<=0) {
            throw new BadRequestException("Invalid account id: " + id);
        }
        Account account = accountRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Account not found with id: " + id));

        accountRepository.delete(account);
    }

}
