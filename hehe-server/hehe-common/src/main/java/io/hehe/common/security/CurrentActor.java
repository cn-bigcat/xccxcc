package io.hehe.common.security;

/** Supplies trusted session identity to web endpoints, never from request parameters. */
public interface CurrentActor {
    Actor get();

    record Actor(Long id, Long deptId, int superAdmin) {}
}
