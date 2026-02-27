package com.example.todo.security;

import com.example.todo.entity.Task;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * @author PAQUIN Pierre
 */
@Aspect
@Component
public class SecurityAspect {

    private static final String INTERNAL_PREFIX = "[Internal Use] ";


    // Intercepts ALL calls to TaskRepository.save(...) using an @Around advice.
    // @Around lets us inspect and modify the arguments before the real method executes.
    @Around("execution(* com.example.todo.repository.TaskRepository.save(..))")
    public Object addPrefixForAdmins(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();

        // Check that the first argument is a Task
        if (args.length > 0 && args[0] instanceof Task) {
            applyAdminPrefix((Task) args[0]);
        }

        // Proceed with the (potentially modified) arguments to actually call save()
        return joinPoint.proceed(args);
    }

    // If the currently authenticated user is an admin, prepend "[Internal Use] " to the task description.
    // The prefix is applied only once (idempotency check via startsWith) to avoid double-prefixing on updates
    private void applyAdminPrefix(final Task task) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin && task.getDescription() != null
                && !task.getDescription().startsWith(INTERNAL_PREFIX)) {
            task.setDescription(INTERNAL_PREFIX + task.getDescription());
        }
    }
}
