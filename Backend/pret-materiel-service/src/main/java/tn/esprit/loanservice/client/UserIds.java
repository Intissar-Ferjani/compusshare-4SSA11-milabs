package tn.esprit.loanservice.client;

import java.util.OptionalLong;
import java.util.UUID;

/**
 * user-service identifie un utilisateur par un nombre (Long), les autres services par un UUID.
 * Convention : l'utilisateur 5 correspond à 00000000-0000-0000-0000-000000000005.
 */
public final class UserIds {

    private UserIds() {}

    /** Vide si l'UUID ne suit pas la convention, donc ne désigne aucun compte de user-service. */
    public static OptionalLong toUserServiceId(UUID userId) {
        long id = userId.getLeastSignificantBits();
        return userId.getMostSignificantBits() == 0 && id > 0 ? OptionalLong.of(id) : OptionalLong.empty();
    }
}
