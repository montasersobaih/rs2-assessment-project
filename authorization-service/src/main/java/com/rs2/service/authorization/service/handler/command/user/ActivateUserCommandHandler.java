package com.rs2.service.authorization.service.handler.command.user;

import com.rs2.service.authorization.exception.InvalidTokenException;
import com.rs2.service.authorization.exception.UserAlreadyActivatedException;
import com.rs2.service.authorization.exception.translator.ExceptionTranslator;
import com.rs2.service.authorization.model.TokenType;
import com.rs2.service.authorization.model.dto.user.request.ActivateUserCommand;
import com.rs2.service.authorization.model.entity.AccountEntity;
import com.rs2.service.authorization.repository.TokenRepository;
import com.rs2.service.core.cqrs.CommandHandler;
import com.rs2.service.core.exception.BaseException;
import com.rs2.service.core.exception.datasource.RecordNotFoundException;
import com.rs2.service.core.exception.technical.TechnicalException;
import jakarta.persistence.NoResultException;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@Service
public class ActivateUserCommandHandler implements CommandHandler<ActivateUserCommand, String> {

    private final TokenRepository repository;

    public ActivateUserCommandHandler(TokenRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public String handle(ActivateUserCommand command) {
        AccountEntity accountEntity;

        try {
            var tokenEntity = repository.findByToken(command.token(), TokenType.ACTIVATION);
            accountEntity = tokenEntity.getAccount();
        } catch (RuntimeException ex) {
            var tException = ExceptionTranslator.translate(ex);

            if (tException instanceof RecordNotFoundException) {
                return "Invalid token";
            }

            throw tException;
        }

        if (accountEntity.isActivated()) {
            return "Already activated";
        }

        accountEntity.setActivated(true);
        return "Activated";
    }
}
