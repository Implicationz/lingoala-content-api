package com.lingoala.content.service;

import com.lingoala.content.domain.Account;
import com.lingoala.content.dto.AccountDto;

public interface AccountService extends CrudService<AccountDto> {

    Account createCurrent();

    Account readCurrent();
}
