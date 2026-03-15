package anthos.samples.bankofanthos.goalsservice.dto;

public class TransactionRequestDTO {
    private String fromAccountNum;
    private String fromRoutingNum;
    private String toAccountNum;
    private String toRoutingNum;
    private Integer amount;
    private String uuid;

    public TransactionRequestDTO() {}

    public TransactionRequestDTO(String fromAccountNum, String fromRoutingNum, String toAccountNum, String toRoutingNum, Integer amount, String uuid) {
        this.fromAccountNum = fromAccountNum;
        this.fromRoutingNum = fromRoutingNum;
        this.toAccountNum = toAccountNum;
        this.toRoutingNum = toRoutingNum;
        this.amount = amount;
        this.uuid = uuid;
    }

    public String getFromAccountNum() { return fromAccountNum; }
    public void setFromAccountNum(String fromAccountNum) { this.fromAccountNum = fromAccountNum; }

    public String getFromRoutingNum() { return fromRoutingNum; }
    public void setFromRoutingNum(String fromRoutingNum) { this.fromRoutingNum = fromRoutingNum; }

    public String getToAccountNum() { return toAccountNum; }
    public void setToAccountNum(String toAccountNum) { this.toAccountNum = toAccountNum; }

    public String getToRoutingNum() { return toRoutingNum; }
    public void setToRoutingNum(String toRoutingNum) { this.toRoutingNum = toRoutingNum; }

    public Integer getAmount() { return amount; }
    public void setAmount(Integer amount) { this.amount = amount; }

    public String getUuid() { return uuid; }
    public void setUuid(String uuid) { this.uuid = uuid; }
}
