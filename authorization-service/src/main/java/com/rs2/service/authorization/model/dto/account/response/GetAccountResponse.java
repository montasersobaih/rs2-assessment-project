package com.rs2.service.authorization.model.dto.account.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.rs2.service.authorization.model.AccountSchema;

/**
 * <p><b>Project:</b> rs2-assessment-project</p>
 *
 * @author Montaser Jamal
 * @created 06-12-2026
 * @since 1.0.0
 */

@JsonIgnoreProperties("password")
public class GetAccountResponse extends AccountSchema {}
