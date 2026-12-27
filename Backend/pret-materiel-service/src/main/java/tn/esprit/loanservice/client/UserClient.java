package tn.esprit.loanservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.loanservice.client.dto.UserDto;

/** user-service exige un JWT : BearerTokenForwarder transmet celui de la requête reçue. */
@FeignClient(name = "USER-SERVICE", configuration = BearerTokenForwarder.class)
public interface UserClient {

    @GetMapping("/api/users/{id}")
    UserDto findById(@PathVariable("id") long id);
}
