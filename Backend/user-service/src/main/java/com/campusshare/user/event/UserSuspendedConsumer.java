package com.campusshare.user.event;

import com.campusshare.user.config.RabbitConfig;
import com.campusshare.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Désactive le compte quand la modération suspend un utilisateur. */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserSuspendedConsumer {

    private final UserService userService;

    @RabbitListener(queues = RabbitConfig.SUSPENDED_QUEUE)
    public void onUserSuspended(UserSuspendedEvent event) {
        userService.setUserStatus(event.userId(), false);
        log.info("Compte {} suspendu par la modération", event.userId());
    }
}
