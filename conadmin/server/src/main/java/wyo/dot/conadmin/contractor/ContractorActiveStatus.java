package wyo.dot.conadmin.contractor;

public enum ContractorActiveStatus {
  ACTIVE,
  INACTIVE;

  public static ContractorActiveStatus fromString(String value) {
    return ContractorActiveStatus.valueOf(value.toUpperCase());
  }
}
