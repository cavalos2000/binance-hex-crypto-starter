package dev.crypto.account.infra.adapter.out.persistence.document;

import dev.crypto.account.domain.AccountBalanceSnapshot;
import dev.crypto.account.domain.AssetBalance;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "account_balance_snapshots")
public record AccountBalanceSnapshotDocument(
    @Id String id,
    String accountId,
    Instant fetchedAt,
    List<AssetBalanceDocument> balances
) {

  public static AccountBalanceSnapshotDocument fromDomain(AccountBalanceSnapshot snapshot) {
    List<AssetBalanceDocument> balanceDocuments = snapshot.balances().stream()
        .map(AssetBalanceDocument::fromDomain)
        .toList();
    return new AccountBalanceSnapshotDocument(
        null,
        snapshot.accountId(),
        snapshot.fetchedAt(),
        balanceDocuments
    );
  }

  public AccountBalanceSnapshot toDomain() {
    List<AssetBalance> domainBalances = balances.stream()
        .map(AssetBalanceDocument::toDomain)
        .toList();
    return new AccountBalanceSnapshot(accountId, fetchedAt, domainBalances);
  }

  public record AssetBalanceDocument(String asset, String free, String locked) {

    static AssetBalanceDocument fromDomain(AssetBalance balance) {
      return new AssetBalanceDocument(
          balance.asset(),
          balance.free().toPlainString(),
          balance.locked().toPlainString()
      );
    }

    AssetBalance toDomain() {
      return new AssetBalance(
          asset,
          balanceAsBigDecimal(free),
          balanceAsBigDecimal(locked)
      );
    }

    private static java.math.BigDecimal balanceAsBigDecimal(String value) {
      return new java.math.BigDecimal(value);
    }
  }
}
