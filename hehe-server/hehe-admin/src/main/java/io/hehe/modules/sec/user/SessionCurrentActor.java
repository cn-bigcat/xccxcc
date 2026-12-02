package io.hehe.modules.sec.user;

import io.hehe.common.security.CurrentActor;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.exception.HeheException;
import org.springframework.stereotype.Component;

@Component
public class SessionCurrentActor implements CurrentActor {
    @Override
    public Actor get() {
        UserDetail user = SecurityUser.getUser();
        if (user.getId() == null || user.getSuperAdmin() == null) {
            throw new HeheException(ErrorCode.UNAUTHORIZED);
        }
        return new Actor(user.getId(), user.getDeptId(), user.getSuperAdmin());
    }
}
