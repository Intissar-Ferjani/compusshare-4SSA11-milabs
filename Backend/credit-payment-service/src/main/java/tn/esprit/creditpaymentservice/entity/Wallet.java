package tn.esprit.creditpaymentservice.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

/** Wallet document stored in MongoDB. */
@Document(collection = "wallets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet {

    public static final int STANDARD_CAP = 100;
    public static final int PREMIUM_CAP = 300;
    public static final int WELCOME_CREDITS = 10;

    @Id
    @Builder.Default
    private UUID id = UUID.randomUUID();

    @Indexed(unique = true)
    private UUID userId;

    @Builder.Default
    private int balance = WELCOME_CREDITS;

    @Builder.Default
    private int cap = STANDARD_CAP;

    public void debit(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (this.balance < amount) {
            throw new IllegalStateException("Insufficient credits");
        }
        this.balance -= amount;
    }

    public int creditWithCap(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        int newBalance = Math.min(this.cap, this.balance + amount);
        int actualAdded = newBalance - this.balance;
        this.balance = newBalance;
        return actualAdded;
    }

    public void upgradeToPremium() {
        this.cap = PREMIUM_CAP;
    }

    public void downgradeToStandard() {
        this.cap = STANDARD_CAP;
    }
}
