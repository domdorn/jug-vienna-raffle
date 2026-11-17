package com.dominikdorn.javavienna.portal.usecase.admin.talk;

import java.util.Optional;

import com.dominikdorn.javavienna.portal.domain.model.TalkRecord;
import com.dominikdorn.javavienna.portal.usecase.UseCase;

/** Use case for loading a single talk by id, including its resources. */
public interface GetTalkByIdUseCase extends UseCase<Long, Optional<TalkRecord>> {}
